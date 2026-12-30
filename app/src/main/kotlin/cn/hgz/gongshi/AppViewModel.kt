package cn.hgz.gongshi

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.content.res.Configuration
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import cn.hgz.gongshi.data.GongshiDatabase
import cn.hgz.gongshi.data.LedgerRepository
import cn.hgz.gongshi.engine.ACCENT_IDS
import cn.hgz.gongshi.engine.Backup
import cn.hgz.gongshi.engine.COST_NAMES
import cn.hgz.gongshi.engine.DayRecord
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.Exporter
import cn.hgz.gongshi.engine.Goal
import cn.hgz.gongshi.engine.ImportMode
import cn.hgz.gongshi.engine.JCOLORS
import cn.hgz.gongshi.engine.Job
import cn.hgz.gongshi.engine.MCOLORS
import cn.hgz.gongshi.engine.Member
import cn.hgz.gongshi.engine.Payout
import cn.hgz.gongshi.engine.Deduction
import cn.hgz.gongshi.engine.Rate
import cn.hgz.gongshi.engine.XlsxReader
import cn.hgz.gongshi.engine.Remind
import cn.hgz.gongshi.engine.WorkState
import cn.hgz.gongshi.engine.defaultJob
import cn.hgz.gongshi.engine.defaultState
import cn.hgz.gongshi.engine.deepCopy
import cn.hgz.gongshi.widget.RemindService
import cn.hgz.gongshi.widget.WidgetProvider
import cn.hgz.gongshi.widget.WidgetStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job as CoroutineJob
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.time.LocalDate
import java.time.Instant
import kotlin.math.floor

class AppData(val work: WorkState, val rev: Long = 0L)

data class ToastMsg(val text: String, val id: Long = System.nanoTime())

data class RippleSpec(val id: Long, val color: Color, val x: Float = 0.5f, val y: Float = 0.5f)

data class ConfirmRequest(
    val title: String,
    val message: String,
    val confirmText: String = "确定",
    val danger: Boolean = false,
    val onConfirm: () -> Unit,
)

sealed interface Sheet {
    data class Profile(val unused: Int = 0) : Sheet
    data object Members : Sheet
    data class MemberEdit(val id: String) : Sheet
    data object Jobs : Sheet
    data class JobEdit(val id: String) : Sheet
    data object Goal : Sheet
    data class Keypad(val date: String) : Sheet
    data class DayEdit(val date: String) : Sheet
    data class QuickFill(val date: String) : Sheet
    data object Rates : Sheet
    data object Pay : Sheet
    data object Ded : Sheet
    data object Privacy : Sheet
    data object Permissions : Sheet
    data object Filing : Sheet
    data class MonthDetail(val month: Int) : Sheet
}

@Stable
class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("gongshi_settings", Context.MODE_PRIVATE)
    private val repository = LedgerRepository(GongshiDatabase.get(application))
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val saveMutex = Mutex()
    private val widgetMutex = Mutex()

    var loaded by mutableStateOf(false)
        private set
    var data by mutableStateOf(AppData(defaultState(), 0L))
        private set
    var privacyAccepted by mutableStateOf(prefs.getBoolean(LegacyMigration.KEY_PRIVACY, false))
        private set
    var migrationRequired by mutableStateOf(false)
        private set
    var pendingRoute by mutableStateOf<String?>(null)
    private var rev = 0L
    private var lastCommittedState: WorkState? = null
    private var lastHasData: Boolean = false
    private val backupFile = File(application.filesDir, "last_backup.json")
    private val appCtx: Context get() = getApplication<Application>().applicationContext
    var accent by mutableStateOf("amber")
        private set
    var themePref by mutableStateOf("auto")
        private set
    var animMode by mutableStateOf(
        prefs.getString("anim_mode", "full")?.takeIf { it == "full" || it == "simple" } ?: "full"
    )
        private set
    var page by mutableIntStateOf(0)
    var sheet by mutableStateOf<Sheet?>(null)
    /** Source capsule bounds in window coordinates for the fluid note-morph transition. */
    var noteMorphRect by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    var noteCardRect by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    var confirm by mutableStateOf<ConfirmRequest?>(null)
    var toast by mutableStateOf<ToastMsg?>(null)
        private set
    var ripple by mutableStateOf<RippleSpec?>(null)
        private set
    /** Incremented when a month goal transitions from not-done to done (or data changes to a done state). */
    var goalCelebrateId by mutableIntStateOf(0)
        private set
    var goalCelebrateVisibleId by mutableIntStateOf(0)
        private set
    /** Last goal key and its completion state (in-memory): confetti plays on a not-done -> done transition. */
    private var prevGoalKey: String? = null
    private var prevGoalDone: Boolean = false
    private var pendingCelebrateKey: String? = null
    private var pendingCelebrateMember: String? = null

    /** Called by the home page when it is visible and the goal is complete. Plays confetti once per transition. */
    fun consumeGoalCelebration(memberId: String, key: String) {
        if (pendingCelebrateKey == key && pendingCelebrateMember == memberId + "|" + key) {
            pendingCelebrateKey = null
            pendingCelebrateMember = null
            val newId = goalCelebrateId + 1
            goalCelebrateId = newId
            goalCelebrateVisibleId = newId
            scope.launch {
                delay(4800)
                if (goalCelebrateVisibleId == newId) goalCelebrateVisibleId = 0
            }
        }
    }

    /** Whether a freshly completed goal is waiting for the home page; UI observes this and shows confetti. */
    val hasGoalCelebrationReady: Boolean get() = pendingCelebrateKey != null

    /** True when a celebration was triggered and has not yet been consumed by the home page. */
    val hasPendingGoalCelebration: Boolean get() = pendingCelebrateKey != null

    /** Returns the pending key for the home page, or null if the current goal is not complete / already handled. */
    private fun pendingKeyForCurrentState(key: String, done: Boolean): String? {
        if (!done) return null
        if (pendingCelebrateKey == key) return key
        return null
    }

    // Home
    var chartOpen by mutableStateOf(false)

    // Calendar
    var calYear by mutableIntStateOf(LocalDate.now().year)
    var calMonth by mutableIntStateOf(LocalDate.now().monthValue)
    var calMode by mutableStateOf("cal")
    var filter by mutableStateOf("all")
    var calSelecting by mutableStateOf(false)
    var selectedDates by mutableStateOf<Set<String>>(emptySet())
    var selVal by mutableStateOf("")

    val work: WorkState get() = data.work

    private var toastJob: CoroutineJob? = null
    private var widgetJob: CoroutineJob? = null

    init {
        accent = prefs.getString("accent", "amber")?.takeIf { it in ACCENT_IDS } ?: "amber"
        themePref = prefs.getString("theme", "auto")?.takeIf { it == "auto" || it == "light" || it == "dark" } ?: "auto"
        scope.launch {
            val loadedState = withContext(Dispatchers.IO) {
                try {
                    repository.loadState()
                } catch (e: Exception) {
                    null
                }
            }
            val st = loadedState ?: defaultState()
            if (st.meta.accent != null && st.meta.accent in ACCENT_IDS && prefs.getString("accent", null) == null) {
                accent = st.meta.accent!!
            }
            data = AppData(st, ++rev)
            calYear = LocalDate.now().year
            calMonth = LocalDate.now().monthValue
            lastCommittedState = st.deepCopy()
            lastHasData = dataWeight(st) > 0
            migrationRequired = LegacyMigration.needsMigration(appCtx)
            // Baseline the goal state after loading so an already-complete goal on cold start doesn't fire confetti.
            currentGoalState()?.let { st ->
                prevGoalKey = st.first
                prevGoalDone = st.second
            }
            loaded = true
            if (loadedState == null) {
                val snapshot = st.deepCopy()
                scope.launch(Dispatchers.IO) {
                    saveMutex.withLock { runCatching { repository.saveState(snapshot) } }
                }
            }
            onMainReady()
        }
    }

    private fun dataWeight(st: WorkState): Int {
        var n = 0
        for (m in st.members) for (j in m.jobs) {
            n += j.days.size + j.payouts.size + j.deductions.size
        }
        return n
    }

    override fun onCleared() {
        super.onCleared()
        scope.cancel()
    }

    private fun snapshotOf(st: WorkState): WorkState = st.deepCopy()

    private fun commit() {
        val w = work
        w.meta.updatedAt = Instant.now().toString()
        val prev = lastCommittedState
        val prevHasData = lastHasData
        val frozen = w.deepCopy()
        lastCommittedState = frozen
        lastHasData = dataWeight(w) > 0
        data = AppData(w, ++rev)
        checkGoalCelebration()
        // JSON export/backup write, Room persistence and widget snapshot/broadcasts all run off the main thread.
        scope.launch {
            saveMutex.withLock {
                withContext(Dispatchers.IO) {
                    if (prev != null && prevHasData) {
                        runCatching { backupFile.writeText(Backup.export(prev)) }
                    }
                    runCatching { repository.saveState(frozen) }
                }
            }
        }
        syncWidgetSnapshot(frozen)
    }

    private fun recompute() {
        data = AppData(work, ++rev)
        checkGoalCelebration()
    }

    private fun currentGoalState(): Pair<String, Boolean>? {
        val w = work
        val member = w.activeMember() ?: return null
        val g = member.goal ?: return null
        if (!(g.value > 0)) return null
        val y = LocalDate.now().year
        val m = LocalDate.now().monthValue
        if (g.month.isNotEmpty() && g.month != "$y-${Engine.pad(m)}") return null
        val ledger = Engine.viewOf(w)
        val ms = Engine.monthStats(ledger, y, m)
        val cur = if (g.type == "money") ms.cents / 100.0 else ms.hours
        val done = cur / g.value >= 1f
        val key = "${member.id}|${g.type}|${y}-${Engine.pad(m)}|${g.month}"
        return key to done
    }

    private fun checkGoalCelebration() {
        val st = currentGoalState()
        if (st == null) {
            prevGoalKey = null
            prevGoalDone = false
            pendingCelebrateKey = null
            pendingCelebrateMember = null
            return
        }
        val (key, done) = st
        val becameDone = done && prevGoalKey == key && !prevGoalDone
        if (becameDone) {
            pendingCelebrateKey = key
            pendingCelebrateMember = key
        } else if (!done) {
            pendingCelebrateKey = null
            pendingCelebrateMember = null
        }
        prevGoalKey = key
        prevGoalDone = done
    }

    /** Returns true when a pending celebration exists for the current home page state; marks it as armed. */
    fun isGoalCelebrationPending(key: String): Boolean = pendingCelebrateKey == key

    /** Returns the pending celebration key (or null) for the current state. */
    val goalCelebrateKey: String? get() {
        val st = currentGoalState() ?: return null
        return pendingKeyForCurrentState(st.first, st.second)
    }

    fun resetGoalCelebrationTracking() {
        prevGoalKey = null
        prevGoalDone = false
        pendingCelebrateKey = null
        pendingCelebrateMember = null
    }

    fun refresh() {
        recompute()
    }

    fun showToast(text: String) {
        val msg = ToastMsg(text)
        toast = msg
        toastJob?.cancel()
        toastJob = scope.launch {
            delay(1900)
            if (toast?.id == msg.id) toast = null
        }
    }

    fun dismissToast() {
        toast = null
    }

    fun askConfirm(
        title: String,
        message: String,
        confirmText: String = "确定",
        danger: Boolean = false,
        onConfirm: () -> Unit,
    ) {
        confirm = ConfirmRequest(title, message, confirmText, danger, onConfirm)
    }

    private fun systemDarkNow(): Boolean =
        getApplication<Application>().resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES

    private fun animateRipple(targetBg: Color, apply: () -> Unit) {
        if (ripple != null) {
            apply()
            return
        }
        val id = System.nanoTime()
        ripple = RippleSpec(id, targetBg)
        scope.launch {
            delay(400)
            apply()
            delay(300)
            if (ripple?.id == id) ripple = null
        }
    }

    fun setAccent(id: String, ox: Float = 0.5f, oy: Float = 0.5f) {
        if (id !in ACCENT_IDS || id == accent) return
        if (animMode == "simple") {
            ripple = null
            accent = id
            work.meta.accent = id
            prefs.edit().putString("accent", id).apply()
            commit()
            return
        }
        val dark = when (themePref) {
            "dark" -> true
            "light" -> false
            else -> systemDarkNow()
        }
        val bg = if (dark) Color(0xFF16120F) else Color(0xFFFBF7F2)
        if (ripple != null) { ripple = null }
        val rid = System.nanoTime()
        ripple = RippleSpec(rid, bg, ox, oy)
        scope.launch {
            delay(400)
            if (ripple?.id != rid) return@launch
            accent = id
            work.meta.accent = id
            prefs.edit().putString("accent", id).apply()
            commit()
            delay(300)
            if (ripple?.id == rid) ripple = null
        }
    }

    fun setThemePref(pref: String, ox: Float = 0.5f, oy: Float = 0.5f) {
        if (pref != "auto" && pref != "light" && pref != "dark") return
        val fromDark = when (themePref) {
            "dark" -> true
            "light" -> false
            else -> systemDarkNow()
        }
        val nextDark = when (pref) {
            "dark" -> true
            "light" -> false
            else -> systemDarkNow()
        }
        if (fromDark == nextDark) {
            themePref = pref
            prefs.edit().putString("theme", pref).apply()
            syncWidgetSnapshot()
            return
        }
        if (animMode == "simple") {
            ripple = null
            themePref = pref
            prefs.edit().putString("theme", pref).apply()
            syncWidgetSnapshot()
            return
        }
        val bg = if (nextDark) Color(0xFF16120F) else Color(0xFFFBF7F2)
        ripple = null
        val rid = System.nanoTime()
        ripple = RippleSpec(rid, bg, ox, oy)
        scope.launch {
            delay(400)
            if (ripple?.id != rid) return@launch
            themePref = pref
            prefs.edit().putString("theme", pref).apply()
            syncWidgetSnapshot()
            delay(300)
            if (ripple?.id == rid) ripple = null
        }
    }

    fun updateAnimMode(mode: String) {
        if (mode != "full" && mode != "simple") return
        if (animMode == mode) return
        ripple = null
        animMode = mode
        prefs.edit().putString("anim_mode", mode).apply()
    }

    fun closeSheet() { sheet = null }

    fun updateMemberColor(id: String, color: String) {
        val m = work.members.firstOrNull { it.id == id } ?: return
        if (m.color == color) return
        m.color = color
        commit()
    }

    fun updateJobColor(id: String, color: String) {
        val j = Engine.jobs(work).firstOrNull { it.id == id } ?: return
        if (j.color == color) return
        j.color = color
        commit()
    }

    fun setTodayFromKeypad(raw: String) {
        val v = Engine.sanitize(raw.toDoubleOrNull() ?: 0.0)
        sheet = null
        setTodayHours(v)
        showToast(if (v > 0) "今天记 ${Engine.hoursShort(v)} h" else "今天记 0 h")
    }

    fun quickFill(date: String, raw: String) {
        val v = Engine.sanitize(raw.toDoubleOrNull() ?: 0.0)
        if (v < 0 || v > 24) {
            showToast("工时要在 0–24 之间")
            return
        }
        sheet = null
        saveHoursOnly(date, v)
    }

    // ---------------- navigation / calendar state ----------------

    fun goPage(index: Int) {
        if (index in 0..4) page = index
    }

    fun switchCalMode(mode: String) { calMode = mode }
    fun switchFilter(f: String) { filter = f }

    fun calPrev() {
        selectedDates = emptySet()
        if (calMonth <= 1) { calMonth = 12; calYear -= 1 } else calMonth -= 1
    }

    fun calNext() {
        selectedDates = emptySet()
        if (calMonth >= 12) { calMonth = 1; calYear += 1 } else calMonth += 1
    }

    fun toggleSelecting() {
        calSelecting = !calSelecting
        selectedDates = emptySet()
        selVal = ""
    }

    fun togglePick(date: String) {
        selectedDates = if (date in selectedDates) selectedDates - date else selectedDates + date
    }

    fun selectAllMonth() {
        val n = Engine.daysInMonth(calYear, calMonth)
        val all = (1..n).map { Engine.ds(calYear, calMonth, it) }.toSet()
        selectedDates = if (selectedDates.size == n) emptySet() else all
    }

    fun cancelSelect() {
        calSelecting = false
        selectedDates = emptySet()
        selVal = ""
    }

    // ---------------- write guard (all-jobs view) ----------------

    private fun ensureWritable(): Boolean {
        val w = work
        if (w.isAllJobs()) {
            val j = Engine.jobs(w).firstOrNull() ?: return false
            w.meta.activeJob = j.id
            showToast("已切到「${j.name}」再记")
            return true
        }
        return true
    }

    // ---------------- home / day ----------------

    fun setTodayHours(h: Double) {
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        val t = Engine.today()
        val cur = job.days[t]
        val v = Engine.sanitize(h)
        if (v <= 0.0 && cur?.note.isNullOrEmpty()) {
            job.days.remove(t)
        } else {
            job.days[t] = DayRecord(hours = v, note = cur?.note ?: "")
        }
        commit()
    }

    fun saveHoursOnly(date: String, h: Double) {
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        val cur = job.days[date]
        val v = Engine.sanitize(h)
        if (v <= 0.0) {
            if (cur?.note.isNullOrEmpty()) job.days.remove(date)
            else job.days[date] = DayRecord(hours = 0.0, note = cur!!.note)
        } else {
            job.days[date] = DayRecord(hours = v, note = cur?.note ?: "")
        }
        commit()
        val md = date.substring(5).replace('-', '/')
        showToast("$md 记 ${Engine.hoursShort(v)} h")
    }

    fun saveDay(date: String, hours: Double, note: String, costs: Map<String, Double>) {
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        val h = Engine.sanitize(hours)
        val n = note.trim()
        val cs = LinkedHashMap<String, Double>()
        for (tag in COST_NAMES) {
            val v = costs[tag] ?: 0.0
            if (v.isFinite() && v > 0) cs[tag] = floor(v * 100.0 + 0.5) / 100.0
        }
        if (h <= 0.0 && n.isEmpty() && cs.isEmpty()) {
            job.days.remove(date)
        } else {
            job.days[date] = DayRecord(hours = h, note = n, costs = if (cs.isEmpty()) null else cs)
        }
        commit()
        sheet = null
        val md = date.substring(5)
        showToast("已保存 $md · ${Engine.hoursShort(h)} h")
    }

    fun deleteDay(date: String) {
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        job.days.remove(date)
        commit()
        sheet = null
        showToast("已删除")
    }

    fun batchFill() {
        val dates = selectedDates
        if (dates.isEmpty()) {
            showToast("先选日期")
            return
        }
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        var raw = selVal.trim().toDoubleOrNull()
        if (raw == null || !raw.isFinite()) raw = 8.0
        val v = Engine.sanitize(raw)
        if (v < 0.0 || v > 24.0) {
            showToast("工时要在 0–24 之间")
            return
        }
        for (k in dates) {
            val cur = job.days[k]
            if (v <= 0.0) {
                if (!cur?.note.isNullOrEmpty()) job.days[k] = DayRecord(hours = 0.0, note = cur!!.note)
                else job.days.remove(k)
            } else {
                job.days[k] = DayRecord(hours = v, note = cur?.note ?: "")
            }
        }
        calSelecting = false
        selectedDates = emptySet()
        selVal = ""
        commit()
        showToast("已填入 ${dates.size} 天 · ${Engine.hours(v)} h")
    }

    // ---------------- profile / goal ----------------

    fun updateProfile(nameRaw: String, yearRaw: String) {
        val name = nameRaw.trim().ifEmpty { "我" }.take(20)
        work.activeMember()?.let { it.name = name }
        val yy = yearRaw.trim().toIntOrNull()
        if (yy != null && yy in 1970..2200) {
            work.profile.year = yy
            calYear = yy
            if (calMonth !in 1..12) calMonth = 1
        }
        commit()
        sheet = null
        showToast("已保存：$name · ${work.profile.year} 年")
    }

    fun saveGoal(type: String, value: Double, onlyThisMonth: Boolean) {
        val now = LocalDate.now()
        val month = if (onlyThisMonth) "${now.year}-${Engine.pad(now.monthValue)}" else ""
        work.activeMember()?.goal = Goal(type = type, value = value, month = month)
        commit()
        sheet = null
        val v = if (value == floor(value)) value.toLong().toString() else value.toString()
        showToast("目标已保存：" + if (type == "money") "¥$v" else "$v h")
    }

    fun clearGoal() {
        work.activeMember()?.goal = null
        commit()
        sheet = null
        showToast("已清除月目标")
    }

    // ---------------- members ----------------

    fun pickMember(id: String) {
        val m = work.members.firstOrNull { it.id == id } ?: return
        work.meta.activeMember = id
        work.meta.activeJob = m.jobs.firstOrNull()?.id ?: ""
        commit()
        sheet = null
        showToast("已切到「${m.name}」")
    }

    private fun newMemberId(): String {
        var n = work.members.size + 1
        var id: String
        do { id = "m${n++}" } while (work.members.any { it.id == id })
        return id
    }

    fun addMember(): String {
        val id = newMemberId()
        val m = Member(
            id = id,
            name = "成员 ${work.members.size + 1}",
            color = MCOLORS[work.members.size % MCOLORS.size],
            goal = null,
            jobs = mutableListOf(defaultJob()),
        )
        work.members.add(m)
        work.meta.activeMember = id
        work.meta.activeJob = m.jobs[0].id
        commit()
        return id
    }

    fun saveMember(id: String, nameRaw: String, color: String) {
        val m = work.members.firstOrNull { it.id == id } ?: return
        val nv = nameRaw.trim()
        if (nv.isNotEmpty()) m.name = nv.take(20)
        if (color.isNotBlank()) m.color = color
        commit()
        sheet = null
        showToast("已保存成员")
    }

    fun confirmDeleteMember(id: String) {
        val members = work.members
        if (members.size <= 1) {
            showToast("至少要留一个成员")
            return
        }
        val m = members.firstOrNull { it.id == id } ?: return
        val md = m.jobs.sumOf { it.days.size }
        val mh = m.jobs.sumOf { Engine.yearStats(it, work.profile.year).hours }
        askConfirm(
            title = "删除成员",
            message = "删除成员「${m.name}」？\nTA 的 $md 天、${Engine.hours(mh)} h 记录会一起删掉，不可撤销。",
            confirmText = "删除",
            danger = true,
        ) {
            askConfirm(
                title = "再次确认",
                message = "再确认一次：真的删除「${m.name}」和 TA 的全部数据？",
                confirmText = "确认删除",
                danger = true,
            ) {
                deleteMember(id)
            }
        }
    }

    private fun deleteMember(id: String) {
        val name = work.members.firstOrNull { it.id == id }?.name ?: ""
        work.members.removeAll { it.id == id }
        if (work.members.none { it.id == work.meta.activeMember }) {
            val first = work.members.firstOrNull()
            work.meta.activeMember = first?.id
            work.meta.activeJob = first?.jobs?.firstOrNull()?.id
        }
        commit()
        sheet = null
        showToast("已删除「$name」")
    }

    // ---------------- jobs ----------------

    fun pickJob(id: String) {
        work.meta.activeJob = id
        commit()
        sheet = null
        showToast(if (id == "all") "全部单位（只读）" else "已切到「${Engine.activeJob(work)?.name ?: ""}」")
    }

    private fun newJobId(): String {
        val list = Engine.jobs(work)
        var n = list.size + 1
        var id: String
        do { id = "j${n++}" } while (list.any { it.id == id })
        return id
    }

    fun addJob(): String {
        val list = Engine.jobs(work)
        val id = newJobId()
        val j = Job(
            id = id,
            name = "单位 ${list.size + 1}",
            color = JCOLORS[list.size % JCOLORS.size],
        )
        work.activeMember()?.jobs?.add(j)
        work.meta.activeJob = id
        commit()
        return id
    }

    fun saveJob(id: String, nameRaw: String, color: String) {
        val j = Engine.jobs(work).firstOrNull { it.id == id } ?: return
        val nv = nameRaw.trim()
        if (nv.isNotEmpty()) j.name = nv.take(20)
        if (color.isNotBlank()) j.color = color
        commit()
        sheet = null
        showToast("已保存单位")
    }

    fun confirmDeleteJob(id: String) {
        val list = Engine.jobs(work)
        if (list.size <= 1) {
            showToast("至少要留一个单位")
            return
        }
        val j = list.firstOrNull { it.id == id } ?: return
        val ys = Engine.yearStats(j, work.profile.year)
        askConfirm(
            title = "删除工作单位",
            message = "删除「${j.name}」？\n它的 ${Engine.hours(ys.hours)} h 工时和 ${ys.payCount} 笔发薪会一起删掉，不可撤销。",
            confirmText = "删除",
            danger = true,
        ) {
            deleteJob(id)
        }
    }

    private fun deleteJob(id: String) {
        val name = Engine.jobs(work).firstOrNull { it.id == id }?.name ?: ""
        work.activeMember()?.jobs?.removeAll { it.id == id }
        val list = Engine.jobs(work)
        if (list.none { it.id == work.meta.activeJob }) {
            work.meta.activeJob = list.firstOrNull()?.id
        }
        commit()
        sheet = null
        showToast("已删除「$name」")
    }

    // ---------------- rates / payouts / deductions ----------------

    fun saveRateForm(base: Double?, nw: Double?, dt: String) {
        if (!ensureWritable()) return
        if (base == null || !(base > 0)) {
            showToast("原时薪要填大于 0 的数")
            return
        }
        val job = Engine.activeJob(work) ?: return
        val prevFirst = job.rates.sortedWith(compareBy { it.effectiveFrom }).firstOrNull()?.effectiveFrom ?: ""
        val anchor = if (prevFirst.isNotEmpty() && (dt.isEmpty() || prevFirst < dt)) prevFirst else "1970-01-01"
        val list = arrayListOf(Rate(effectiveFrom = anchor, rate = base))
        if (nw != null && nw > 0 && dt.isNotEmpty()) {
            list.add(Rate(effectiveFrom = dt, rate = nw))
        } else if (nw != null && nw > 0 && dt.isEmpty()) {
            showToast("填了调薪后时薪，还要选调薪日")
            return
        } else if (!(nw != null && nw > 0) && dt.isNotEmpty()) {
            showToast("选了调薪日，还要填调薪后时薪")
            return
        }
        job.rates.clear()
        job.rates.addAll(list)
        commit()
        if (nw != null && nw > 0 && dt.isNotEmpty()) {
            showToast("已设置：$dt 起按 ¥${"%.2f".format(nw)}，之前 ¥${"%.2f".format(base)}")
        } else {
            showToast("已更新为 ¥${"%.2f".format(base)}（本年未调薪）")
        }
    }

    fun saveRates(list: List<Pair<String, Double>>) {
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        val clean = list
            .filter { it.first.isNotBlank() && it.second > 0 }
            .sortedWith(compareBy { it.first })
            .map { Rate(effectiveFrom = it.first.trim(), rate = it.second) }
        job.rates.clear()
        job.rates.addAll(clean)
        commit()
        sheet = null
        showToast("时薪已更新，金额已重算")
    }

    fun confirmDeletePayout(target: Payout) {
        askConfirm("删除发薪记录", "删除这笔发薪记录？", confirmText = "删除", danger = true) {
            if (!ensureWritable()) return@askConfirm
            val list = Engine.activeJob(work)?.payouts ?: return@askConfirm
            val idx = list.indexOfFirst { it === target }.let { if (it >= 0) it else list.indexOfFirst { it.id != null && it.id == target.id } }
            if (idx >= 0) {
                list.removeAt(idx)
                commit()
                showToast("已删除")
            }
        }
    }

    fun confirmDeleteDeduction(target: Deduction) {
        askConfirm("删除扣款记录", "删除这笔扣款记录？", confirmText = "删除", danger = true) {
            if (!ensureWritable()) return@askConfirm
            val list = Engine.activeJob(work)?.deductions ?: return@askConfirm
            val idx = list.indexOfFirst { it === target }.let { if (it >= 0) it else list.indexOfFirst { it.id != null && it.id == target.id } }
            if (idx >= 0) {
                list.removeAt(idx)
                commit()
                showToast("已删除，待发已恢复")
            }
        }
    }

    fun addPayout(date: String, amount: Double, method: String, note: String) {
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        job.payouts.add(
            Payout(
                id = "p" + System.currentTimeMillis(),
                date = date,
                amount = amount,
                method = method,
                note = note,
                notePresent = true,
            )
        )
        commit()
        sheet = null
        showToast("已记 ${Engine.money(floor(amount * 100.0 + 0.5))}")
    }

    fun confirmDeletePayout(id: String?) {
        if (id == null) return
        askConfirm("删除发薪记录", "删除这笔发薪记录？", confirmText = "删除", danger = true) {
            if (!ensureWritable()) return@askConfirm
            Engine.activeJob(work)?.payouts?.removeAll { it.id == id }
            commit()
            showToast("已删除")
        }
    }

    fun addDeduction(date: String, amount: Double, kind: String, note: String) {
        if (!ensureWritable()) return
        val job = Engine.activeJob(work) ?: return
        job.deductions.add(
            Deduction(
                id = "d" + System.currentTimeMillis(),
                date = date,
                amount = amount,
                kind = kind.ifBlank { "其它" },
                note = note,
            )
        )
        commit()
        sheet = null
        showToast("已记扣款 ${Engine.money(floor(amount * 100.0 + 0.5))}，待发相应减少")
    }

    fun confirmDeleteDeduction(id: String?) {
        if (id == null) return
        askConfirm("删除扣款记录", "删除这笔扣款记录？", confirmText = "删除", danger = true) {
            if (!ensureWritable()) return@askConfirm
            Engine.activeJob(work)?.deductions?.removeAll { it.id == id }
            commit()
            showToast("已删除，待发已恢复")
        }
    }

    fun setRemind(enabled: Boolean, gapDays: Int) {
        work.meta.remind = if (enabled) Remind(enabled = true, gapDays = gapDays) else Remind(enabled = false, gapDays = 3)
        commit()
        showToast(if (enabled) "连续 $gapDays 天没记就提醒你" else "已关闭断记提醒")
    }

    // ---------------- M3: privacy / migration / widgets / SAF / backup ----------------

    private fun systemDarkForWidget(): Boolean = when (themePref) {
        "dark" -> true
        "light" -> false
        else -> systemDarkNow()
    }

    fun syncWidgetSnapshot() {
        syncWidgetSnapshot(work.deepCopy())
    }

    private fun syncWidgetSnapshot(state: WorkState) {
        if (!loaded && lastCommittedState == null) return
        val accentNow = accent
        val darkNow = systemDarkForWidget()
        // Coalesce bursts of commits into the latest snapshot, without blocking UI frames on JSON/binder work.
        widgetJob?.cancel()
        widgetJob = scope.launch {
            widgetMutex.withLock {
                withContext(Dispatchers.IO) {
                    try {
                        val json = WidgetStore.buildSnapshotJson(state, accentNow, darkNow)
                        WidgetStore.putSnapshot(appCtx, json)
                        WidgetProvider.refreshAll(appCtx)
                    } catch (_: Throwable) {}
                }
            }
        }
    }

    private fun applyPendingWidgetAdds(): Int {
        if (!loaded) return 0
        val raw = WidgetStore.takePending(appCtx)
        if (raw.isBlank() || raw == "[]") return 0
        val arr = try { JSONArray(raw) } catch (_: Exception) { return 0 }
        if (arr.length() == 0) return 0
        val w = work
        if (w.isAllJobs()) {
            val j = Engine.jobs(w).firstOrNull() ?: return 0
            w.meta.activeJob = j.id
        }
        val job = w.activeJob() ?: Engine.jobs(w).firstOrNull() ?: return 0
        val dateRe = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        var n = 0
        for (i in 0 until arr.length()) {
            val q = arr.optJSONObject(i) ?: continue
            val date = q.optString("date", "")
            if (!dateRe.matches(date)) continue
            val op = q.optString("op", "add")
            val h = q.optDouble("h", 0.0)
            val cur = job.days[date]
            val curH = cur?.hours ?: 0.0
            val v = Engine.sanitize(if (op == "set") h else curH + h)
            if (v <= 0.0 && (cur?.note ?: "").isEmpty()) job.days.remove(date)
            else job.days[date] = DayRecord(hours = v, note = cur?.note ?: "")
            n++
        }
        if (n > 0) {
            commit()
            showToast("已合并小部件里记的 $n 笔")
        }
        return n
    }

    private fun onMainReady() {
        if (!loaded || !privacyAccepted || migrationRequired) return
        applyPendingWidgetAdds()
        syncWidgetSnapshot()
        try { RemindService.maybeNotify(appCtx) } catch (_: Throwable) {}
    }

    fun onAppResume() {
        if (!loaded) return
        if (privacyAccepted && !migrationRequired) {
            applyPendingWidgetAdds()
            scope.launch(Dispatchers.IO) {
                runCatching { WidgetProvider.refreshAll(appCtx) }
            }
            try { RemindService.maybeNotify(appCtx) } catch (_: Throwable) {}
        }
    }

    fun acceptPrivacy() {
        prefs.edit().putBoolean(LegacyMigration.KEY_PRIVACY, true).apply()
        privacyAccepted = true
        migrationRequired = LegacyMigration.needsMigration(appCtx)
        onMainReady()
    }

    private fun applyMigrationSettings(settings: LegacyMigration.Settings) {
        accent = settings.accent
        themePref = settings.themePref
        prefs.edit()
            .putString("accent", settings.accent)
            .putString("theme", settings.themePref)
            .apply()
        work.meta.accent = settings.accent
        work.meta.remind = settings.remind
    }

    private fun finishMigration() {
        LegacyMigration.markMigrationDone(appCtx)
        LegacyMigration.markPendingDelete(appCtx)
        migrationRequired = false
        commit()
        onMainReady()
    }

    fun completeMigrationWithImport(text0: String) {
        val text = text0.removePrefix("\uFEFF")
        val res = try {
            Backup.importJson(work, text, ImportMode.REPLACE)
        } catch (e: Exception) {
            showToast(importErrorMessage(e))
            return
        }
        val settings = LegacyMigration.resolveSettings(appCtx, text)
        applyMigrationSettings(settings)
        calYear = work.profile.year
        calMonth = LocalDate.now().monthValue
        finishMigration()
        showToast(importResultMessage(res))
    }

    fun completeMigrationEmpty() {
        val settings = LegacyMigration.resolveSettings(appCtx, null)
        applyMigrationSettings(settings)
        finishMigration()
        showToast("已跳过旧数据迁移")
    }

    fun migrationImportUri(uri: Uri) {
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    appCtx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                }.getOrNull()
            }
            if (text == null) showToast("读取文件失败")
            else completeMigrationWithImport(text)
        }
    }

    private fun importResultMessage(r: cn.hgz.gongshi.engine.ImportResult): String = when (r.kind) {
        "members" -> "导入完成：${r.members} 个成员 · ${r.days} 天记录"
        "jobs" -> "导入完成：${r.jobs} 个单位 · ${r.days} 天记录"
        else -> "导入完成：${r.days} 天 · ${r.payouts} 笔发薪" +
            (if (r.deductions > 0) " · ${r.deductions} 笔扣款" else "")
    }

    private fun importErrorMessage(e: Exception): String {
        val m = e.message ?: ""
        return if (m.contains("备份")) m else "JSON 解析失败：" + m.take(40)
    }

    fun importFromUri(uri: Uri, mode: ImportMode) {
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                runCatching { appCtx.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
            }
            if (bytes == null) { showToast("读取文件失败"); return@launch }
            val isZip = bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()
            if (isZip) {
                try {
                    val wb = XlsxReader.parseWorkbook(bytes)
                    val got = XlsxReader.extract(wb)
                    if (!ensureWritable()) return@launch
                    val (nd, np) = Backup.applyXlsx(work, got, mode)
                    resetGoalCelebrationTracking()
                    commit()
                    showToast("从 Excel 读入 $nd 天 · $np 笔发薪")
                } catch (e: Exception) {
                    showToast("导入失败：" + (e.message ?: ""))
                }
            } else {
                val text = bytes.toString(Charsets.UTF_8).removePrefix("\uFEFF")
                try {
                    val res = Backup.importJson(work, text, mode)
                    calYear = work.profile.year
                    calMonth = LocalDate.now().monthValue
                    resetGoalCelebrationTracking()
                    commit()
                    showToast(importResultMessage(res))
                } catch (e: Exception) {
                    showToast(importErrorMessage(e))
                }
            }
        }
    }

    private suspend fun writeUri(uri: Uri, bytes: ByteArray): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val out = appCtx.contentResolver.openOutputStream(uri, "w") ?: error("无法写入")
            out.use { it.write(bytes) }
        }.isSuccess
    }

    fun exportJsonTo(uri: Uri) {
        val state = work.deepCopy()
        scope.launch {
            val text = withContext(Dispatchers.IO) { runCatching { Backup.export(state) }.getOrNull() }
            if (text == null) { showToast("导出失败"); return@launch }
            val ok = writeUri(uri, text.toByteArray(Charsets.UTF_8))
            showToast(if (ok) "JSON 已导出" else "导出失败")
        }
    }

    fun exportCsvTo(uri: Uri) {
        val state = work.deepCopy()
        scope.launch {
            val text = withContext(Dispatchers.IO) { runCatching { Exporter.buildCsv(state) }.getOrNull() }
            if (text == null) { showToast("导出失败"); return@launch }
            val ok = writeUri(uri, text.toByteArray(Charsets.UTF_8))
            showToast(if (ok) "CSV 已导出（Excel 可直接打开）" else "导出失败")
        }
    }

    fun exportXlsxTo(uri: Uri) {
        val state = snapshotOf(work)
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    val tpl = appCtx.assets.open("template.xlsx").use { it.readBytes() }
                    Exporter.buildTemplateXlsx(state, tpl)
                }.getOrNull()
            }
            if (bytes == null) { showToast("导出失败"); return@launch }
            val ok = writeUri(uri, bytes)
            val kb = (bytes.size + 1023) / 1024
            showToast(if (ok) "已导出 Excel（$kb KB，7 个工作表）" else "导出失败")
        }
    }

    fun restoreLastBackup() {
        scope.launch {
            val raw = withContext(Dispatchers.IO) {
                runCatching { if (backupFile.exists()) backupFile.readText() else null }.getOrNull()
            }
            if (raw.isNullOrEmpty()) { showToast("没有可恢复的备份"); return@launch }
            val parsed = withContext(Dispatchers.IO) {
                val st = try { Backup.parseBackup(raw) } catch (_: Exception) { null }
                if (st == null) null else st to dataWeight(st)
            }
            if (parsed == null) { showToast("备份文件读不出来"); return@launch }
            val st = parsed.first
            val n = parsed.second
            if (n <= 0) { showToast("备份里也是空的"); return@launch }
            askConfirm(
                title = "恢复上次备份",
                message = "用上一次自动备份覆盖当前数据？\n备份里有 $n 条记录。",
                confirmText = "恢复",
                danger = true,
            ) {
                performRestore(st, raw, n)
            }
        }
    }

    private fun performRestore(st: WorkState, raw: String, n: Int) {
        resetGoalCelebrationTracking()
        data = AppData(st, ++rev)
        lastCommittedState = st.deepCopy()
        lastHasData = dataWeight(st) > 0
        calYear = st.profile.year
        calMonth = LocalDate.now().monthValue
        st.meta.accent?.let { a ->
            if (a in ACCENT_IDS) {
                accent = a
                prefs.edit().putString("accent", a).apply()
            }
        }
        scope.launch {
            saveMutex.withLock {
                withContext(Dispatchers.IO) { runCatching { repository.saveState(st) } }
            }
        }
        syncWidgetSnapshot()
        showToast("已恢复 $n 条记录")
    }

    /** 清除全部本地数据（含隐私同意记录、设置、自动备份和小部件缓存），旧 WebView 仅标记待下次冷启动清理。 */
    fun wipeAllLocalData() {
        scope.launch {
            withContext(Dispatchers.IO) {
                saveMutex.withLock {
                    runCatching { repository.clearAll() }
                }
                runCatching { if (backupFile.exists()) backupFile.delete() }
                val hadLegacy = LegacyMigration.hasLegacyData(appCtx)
                prefs.edit().clear().apply()
                appCtx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().apply()
                appCtx.getSharedPreferences("gongshi_remind", Context.MODE_PRIVATE).edit().clear().apply()
                if (hadLegacy) LegacyMigration.markPendingDelete(appCtx)
            }
            val st = defaultState()
            resetGoalCelebrationTracking()
            data = AppData(st, ++rev)
            lastCommittedState = st.deepCopy()
            lastHasData = false
            accent = "amber"
            themePref = "auto"
            animMode = "full"
            privacyAccepted = false
            migrationRequired = false
            sheet = null
            confirm = null
            page = 0
            chartOpen = false
            calYear = LocalDate.now().year
            calMonth = LocalDate.now().monthValue
            calMode = "cal"
            filter = "all"
            calSelecting = false
            selectedDates = emptySet()
            selVal = ""
            try { appCtx.getSystemService(NotificationManager::class.java)?.cancel(0x1e1f) } catch (_: Exception) {}
            widgetJob?.cancel()
            widgetMutex.withLock {
                withContext(Dispatchers.IO) { runCatching { WidgetProvider.refreshAll(appCtx) } }
            }
        }
    }

    fun handleRoute(route: String?) {
        if (!route.isNullOrEmpty()) pendingRoute = route
    }

    fun consumePendingRoute() {
        val route = pendingRoute ?: return
        pendingRoute = null
        when (route) {
            "add" -> { page = 0; sheet = Sheet.Keypad(Engine.today()) }
            "wage" -> page = 3
            "cal" -> page = 1
            "stat" -> page = 2
        }
    }

    fun resetData() {
        resetGoalCelebrationTracking()
        val w = work
        val targets: List<Job> = if (w.isAllJobs()) Engine.jobs(w) else listOfNotNull(Engine.activeJob(w))
        for (j in targets) {
            j.days.clear()
            j.payouts.clear()
            j.deductions.clear()
        }
        commit()
        showToast("已清空")
    }

    fun notYet(msg: String) {
        showToast(msg)
    }
}
