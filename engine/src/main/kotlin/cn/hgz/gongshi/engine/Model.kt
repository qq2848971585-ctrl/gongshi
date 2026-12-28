package cn.hgz.gongshi.engine

import java.time.LocalDate

val MCOLORS = listOf("#F97316", "#3B82F6", "#10B981", "#8B5CF6", "#EC4899", "#EAB308")
val JCOLORS = MCOLORS
val COST_NAMES = listOf("路费", "吃饭", "住宿", "工地", "充电", "加油")
val ACCENT_IDS = listOf("amber", "rose", "teal", "indigo", "graphite")
const val TAG_ALL = "all"

data class Profile(
    var year: Int = LocalDate.now().year,
)

data class Goal(
    var type: String = "hours",
    var value: Double = 0.0,
    var month: String = "",
)

data class Rate(
    var effectiveFrom: String,
    var rate: Double,
)

data class DayRecord(
    var hours: Double = 0.0,
    var note: String = "",
    var costs: LinkedHashMap<String, Double>? = null,
    var tags: List<String>? = null,
    /** Legacy flat backups (5.25 migrateState) keep numeric day values as-is; they are ignored by calculations. */
    var rawNumber: Boolean = false,
)

data class Payout(
    var id: String? = null,
    var date: String = "",
    var amount: Double = 0.0,
    var method: String = "",
    var note: String = "",
    /** Preserve whether the source object had a note field (Excel import creates payouts without note). */
    var notePresent: Boolean = true,
)

data class Deduction(
    var id: String? = null,
    var date: String = "",
    var amount: Double = 0.0,
    var kind: String = "其它",
    var note: String = "",
)

data class Job(
    var id: String = "j1",
    var name: String = "工作",
    var color: String = JCOLORS[0],
    override val rates: MutableList<Rate> = mutableListOf(),
    override val days: LinkedHashMap<String, DayRecord> = LinkedHashMap(),
    override val payouts: MutableList<Payout> = mutableListOf(),
    override val deductions: MutableList<Deduction> = mutableListOf(),
) : Ledger

data class Member(
    var id: String = "m1",
    var name: String = "我",
    var color: String = MCOLORS[0],
    var goal: Goal? = null,
    val jobs: MutableList<Job> = mutableListOf(),
)

data class Remind(
    var enabled: Boolean = true,
    var gapDays: Int = 3,
)

data class Meta(
    var activeMember: String? = null,
    var activeJob: String? = null,
    var createdAt: String? = null,
    var updatedAt: String? = null,
    var accent: String? = null,
    var remind: Remind? = null,
    val extra: LinkedHashMap<String, JsonValue> = LinkedHashMap(),
)

data class WorkState(
    var v: Int = 3,
    var profile: Profile = Profile(),
    val members: MutableList<Member> = mutableListOf(),
    var meta: Meta = Meta(),
) {
    fun activeMember(): Member? {
        if (members.isEmpty()) return null
        val id = meta.activeMember
        return members.firstOrNull { it.id == id } ?: members.first()
    }

    fun activeJob(): Job? {
        val m = activeMember() ?: return null
        val list = m.jobs
        if (list.isEmpty()) return null
        val id = meta.activeJob
        if (id == TAG_ALL) return null
        return list.firstOrNull { it.id == id } ?: list.first()
    }

    fun isAllJobs(): Boolean = meta.activeJob == TAG_ALL

    fun viewLedger(): Ledger {
        val m = activeMember() ?: return EmptyLedger
        if (m.jobs.isEmpty()) return EmptyLedger
        if (isAllJobs()) return Engine.mergedJob(m.jobs)
        return activeJob() ?: m.jobs.first()
    }

    fun activeMemberName(): String = activeMember()?.name ?: ""

    fun normalize() {
        var mid = 0
        if (members.isEmpty()) {
            members.add(
                Member(
                    id = "m1", name = "我", color = MCOLORS[0], goal = null,
                    jobs = mutableListOf(defaultJob())
                )
            )
        }
        members.forEachIndexed { i, m ->
            if (m.id.isBlank()) m.id = "m" + (i + 1)
            if (m.name.isBlank()) m.name = "成员 " + (i + 1)
            if (m.color.isBlank()) m.color = MCOLORS[i % MCOLORS.size]
            if (m.jobs.isEmpty()) m.jobs.add(defaultJob())
            m.jobs.forEachIndexed { ji, j ->
                if (j.id.isBlank()) j.id = "j" + (ji + 1)
                if (j.name.isBlank()) j.name = "单位 " + (ji + 1)
                if (j.color.isBlank()) j.color = JCOLORS[ji % JCOLORS.size]
            }
        }
        if (meta.activeMember.isNullOrBlank() || members.none { it.id == meta.activeMember }) {
            meta.activeMember = members.first().id
        }
        val am = activeMember()!!
        if (meta.activeJob.isNullOrBlank()) meta.activeJob = am.jobs.first().id
        if (meta.activeJob != TAG_ALL && am.jobs.none { it.id == meta.activeJob }) {
            meta.activeJob = am.jobs.first().id
        }
        v = 3
    }
}

/** Fast in-memory snapshot for background persistence/widget sync without JSON round-trips on the main thread. */
fun WorkState.deepCopy(): WorkState {
    val copiedMembers = ArrayList<Member>(members.size)
    for (m in members) {
        val copiedJobs = ArrayList<Job>(m.jobs.size)
        for (j in m.jobs) {
            val copiedRates = ArrayList<Rate>(j.rates.size)
            for (r in j.rates) copiedRates.add(r.copy())
            val copiedDays = LinkedHashMap<String, DayRecord>(j.days.size.coerceAtLeast(1) * 2)
            for ((k, d) in j.days) {
                copiedDays[k] = d.copy(
                    costs = d.costs?.let { LinkedHashMap(it) },
                    tags = d.tags?.toList(),
                )
            }
            val copiedPayouts = ArrayList<Payout>(j.payouts.size)
            for (p in j.payouts) copiedPayouts.add(p.copy())
            val copiedDeductions = ArrayList<Deduction>(j.deductions.size)
            for (d in j.deductions) copiedDeductions.add(d.copy())
            copiedJobs.add(
                Job(
                    id = j.id,
                    name = j.name,
                    color = j.color,
                    rates = copiedRates,
                    days = copiedDays,
                    payouts = copiedPayouts,
                    deductions = copiedDeductions,
                )
            )
        }
        copiedMembers.add(
            Member(
                id = m.id,
                name = m.name,
                color = m.color,
                goal = m.goal?.let { Goal(type = it.type, value = it.value, month = it.month) },
                jobs = copiedJobs,
            )
        )
    }
    val srcMeta = meta
    val copiedMeta = Meta(
        activeMember = srcMeta.activeMember,
        activeJob = srcMeta.activeJob,
        createdAt = srcMeta.createdAt,
        updatedAt = srcMeta.updatedAt,
        accent = srcMeta.accent,
        remind = srcMeta.remind?.let { Remind(enabled = it.enabled, gapDays = it.gapDays) },
        extra = LinkedHashMap(srcMeta.extra),
    )
    return WorkState(
        v = v,
        profile = Profile(year = profile.year),
        members = copiedMembers,
        meta = copiedMeta,
    )
}

fun defaultJob(id: String = "j1", name: String = "工作"): Job =
    Job(id = id, name = name, color = JCOLORS[0])

fun defaultState(year: Int = LocalDate.now().year): WorkState {
    val now = java.time.Instant.now().toString()
    return WorkState(
        v = 3,
        profile = Profile(year),
        members = mutableListOf(
            Member(
                id = "m1", name = "我", color = MCOLORS[0], goal = null,
                jobs = mutableListOf(defaultJob())
            )
        ),
        meta = Meta(activeMember = "m1", activeJob = "j1", createdAt = now, updatedAt = now),
    )
}

// -------- JSON encoding / parsing of model --------

fun WorkState.toJson(): JsonValue.Obj {
    val profileObj = jsonObj("year" to jsonInt(profile.year))
    val membersArr = JsonValue.Arr(members.map { it.toJson() as JsonValue }.toMutableList())
    return jsonObj(
        "v" to jsonInt(v),
        "profile" to profileObj,
        "members" to membersArr,
        "meta" to meta.toJson(),
    )
}

fun Member.toJson(): JsonValue.Obj = jsonObj(
    "id" to jsonStr(id),
    "name" to jsonStr(name),
    "color" to jsonStr(color),
    "goal" to (goal?.toJson() ?: JsonValue.Null),
    "jobs" to JsonValue.Arr(jobs.map { it.toJson() as JsonValue }.toMutableList()),
)

fun Goal.toJson(): JsonValue.Obj = jsonObj(
    "type" to jsonStr(type),
    "value" to jsonNum(value),
    "month" to jsonStr(month),
)

fun Job.toJson(): JsonValue.Obj {
    val ratesArr = JsonValue.Arr(rates.map { it.toJson() as JsonValue }.toMutableList())
    val daysObj = JsonValue.Obj(LinkedHashMap<String, JsonValue>().also { m ->
        for ((k, d) in days) m[k] = d.toJson()
    })
    return jsonObj(
        "id" to jsonStr(id),
        "name" to jsonStr(name),
        "color" to jsonStr(color),
        "rates" to ratesArr,
        "days" to daysObj,
        "payouts" to JsonValue.Arr(payouts.map { it.toJson() as JsonValue }.toMutableList()),
        "deductions" to JsonValue.Arr(deductions.map { it.toJson() as JsonValue }.toMutableList()),
    )
}

fun Rate.toJson(): JsonValue.Obj = jsonObj(
    "effectiveFrom" to jsonStr(effectiveFrom),
    "rate" to jsonNum(rate),
)

fun DayRecord.toJson(): JsonValue {
    if (rawNumber) return jsonNum(hours)
    val o = jsonObj(
        "hours" to jsonNum(hours),
        "note" to jsonStr(note),
    )
    if (costs != null) {
        val c = JsonValue.Obj(LinkedHashMap<String, JsonValue>().also { m ->
            for ((k, v) in costs!!) m[k] = jsonNum(v)
        })
        o.fields["costs"] = c
    }
    if (tags != null && costs == null) {
        o.fields["tags"] = JsonValue.Arr(tags!!.map { JsonValue.Str(it) as JsonValue }.toMutableList())
    }
    return o
}

fun Payout.toJson(): JsonValue.Obj {
    val o = JsonValue.Obj()
    if (id != null) o.fields["id"] = jsonStr(id)
    o.fields["date"] = jsonStr(date)
    o.fields["amount"] = jsonNum(amount)
    o.fields["method"] = jsonStr(method)
    if (notePresent || note.isNotEmpty()) o.fields["note"] = jsonStr(note)
    return o
}

fun Deduction.toJson(): JsonValue.Obj {
    val o = JsonValue.Obj()
    if (id != null) o.fields["id"] = jsonStr(id)
    o.fields["date"] = jsonStr(date)
    o.fields["amount"] = jsonNum(amount)
    o.fields["kind"] = jsonStr(kind)
    o.fields["note"] = jsonStr(note)
    return o
}

fun Remind.toJson(): JsonValue.Obj = jsonObj(
    "enabled" to jsonBool(enabled),
    "gapDays" to jsonInt(gapDays),
)

fun Meta.toJson(): JsonValue.Obj {
    val o = JsonValue.Obj()
    if (activeMember != null) o.fields["activeMember"] = jsonStr(activeMember)
    if (activeJob != null) o.fields["activeJob"] = jsonStr(activeJob)
    if (createdAt != null) o.fields["createdAt"] = jsonStr(createdAt)
    if (updatedAt != null) o.fields["updatedAt"] = jsonStr(updatedAt)
    if (accent != null) o.fields["accent"] = jsonStr(accent)
    if (remind != null) o.fields["remind"] = remind!!.toJson()
    for ((k, v) in extra) if (!o.fields.containsKey(k)) o.fields[k] = v
    return o
}

fun parseState(obj: JsonValue.Obj): WorkState {
    val state = WorkState()
    state.v = obj.int("v", 3)
    val pObj = obj.fields["profile"].asObj()
    state.profile.year = pObj?.int("year", LocalDate.now().year) ?: LocalDate.now().year

    val metaObj = obj.fields["meta"].asObj()
    val meta = Meta()
    if (metaObj != null) {
        meta.activeMember = metaObj.fields["activeMember"].asStr()
        meta.activeJob = metaObj.fields["activeJob"].asStr()
        meta.createdAt = metaObj.fields["createdAt"].asStr()
        meta.updatedAt = metaObj.fields["updatedAt"].asStr()
        meta.accent = metaObj.fields["accent"].asStr()
        val rObj = metaObj.fields["remind"].asObj()
        if (rObj != null) {
            meta.remind = Remind(
                enabled = rObj.fields["enabled"]?.asBool() ?: true,
                gapDays = rObj.fields["gapDays"]?.asNum()?.toInt() ?: 3,
            )
        }
        for ((k, v) in metaObj.fields) {
            if (k !in setOf("activeMember", "activeJob", "createdAt", "updatedAt", "accent", "remind", "goal")) {
                meta.extra[k] = v
            }
        }
    }
    state.meta = meta

    val membersArr = obj.fields["members"].asArr()
    if (membersArr != null && membersArr.items.isNotEmpty()) {
        membersArr.items.forEachIndexed { i, mv ->
            val mo = mv.asObj() ?: return@forEachIndexed
            val m = Member(
                id = mo.str("id", "m" + (i + 1)),
                name = mo.str("name", "成员 " + (i + 1)),
                color = mo.str("color", MCOLORS[i % MCOLORS.size]),
                goal = parseGoal(mo.fields["goal"]),
            )
            val jobsArr = mo.fields["jobs"].asArr()
            if (jobsArr != null) {
                jobsArr.items.forEachIndexed { ji, jv ->
                    val jo = jv.asObj() ?: return@forEachIndexed
                    m.jobs.add(parseJob(jo, ji))
                }
            }
            state.members.add(m)
        }
    } else {
        // Legacy flat or jobs[] structure → members[] (5.25 migrateState)
        val legacyName = pObj?.fields?.get("name").asStr() ?: "我"
        val legacyGoal = parseGoal(metaObj?.fields?.get("goal"))
        val m = Member(id = "m1", name = legacyName, color = MCOLORS[0], goal = legacyGoal)
        val jobsArr = obj.fields["jobs"].asArr()
        if (jobsArr != null && jobsArr.items.isNotEmpty()) {
            jobsArr.items.forEachIndexed { ji, jv ->
                jv.asObj()?.let { m.jobs.add(parseJob(it, ji)) }
            }
        } else if (obj.fields.containsKey("days") || obj.fields.containsKey("rates") || obj.fields.containsKey("payouts")) {
            val j = defaultJob()
            j.rates.addAll(parseRates(obj.fields["rates"].asArr()))
            j.days.putAll(parseDays(obj.fields["days"].asObj()))
            j.payouts.addAll(parsePayouts(obj.fields["payouts"].asArr()))
            j.deductions.addAll(parseDeductions(obj.fields["deductions"].asArr()))
            m.jobs.add(j)
        }
        state.members.add(m)
    }
    state.normalize()
    return state
}

fun parseGoal(v: JsonValue?): Goal? {
    val o = v.asObj() ?: return null
    return Goal(
        type = o.str("type", "hours"),
        value = o.num("value", 0.0),
        month = o.str("month", ""),
    )
}

fun parseRates(arr: JsonValue.Arr?): List<Rate> {
    if (arr == null) return emptyList()
    val out = mutableListOf<Rate>()
    for (rv in arr.items) {
        val ro = rv.asObj() ?: continue
        val from = ro.fields["effectiveFrom"].asStr() ?: continue
        val rate = ro.fields["rate"].asNum() ?: continue
        out.add(Rate(from, rate))
    }
    return out
}

fun parseDays(obj: JsonValue.Obj?): LinkedHashMap<String, DayRecord> {
    val out = LinkedHashMap<String, DayRecord>()
    if (obj == null) return out
    for ((k, v) in obj.fields) out[k] = parseDay(v)
    return out
}

fun parseDay(v: JsonValue?): DayRecord {
    if (v is JsonValue.Num) return DayRecord(hours = v.value, note = "", rawNumber = true)
    val o = v.asObj() ?: return DayRecord()
    val hours = o.fields["hours"].asNum() ?: 0.0
    val note = o.fields["note"].asStr() ?: ""
    var costs: LinkedHashMap<String, Double>? = null
    val cObj = o.fields["costs"].asObj()
    if (cObj != null) {
        val m = LinkedHashMap<String, Double>()
        for ((k, cv) in cObj.fields) {
            val d = cv.asNum() ?: continue
            m[k] = d
        }
        costs = m
    }
    var tags: List<String>? = null
    val tArr = o.fields["tags"].asArr()
    if (tArr != null) tags = tArr.items.mapNotNull { it.asStr() }
    return DayRecord(hours = if (hours.isFinite()) hours else 0.0, note = note, costs = costs, tags = tags)
}

fun parsePayouts(arr: JsonValue.Arr?): List<Payout> {
    if (arr == null) return emptyList()
    val out = mutableListOf<Payout>()
    for (pv in arr.items) {
        val o = pv.asObj() ?: continue
        out.add(
            Payout(
                id = o.fields["id"].asStr(),
                date = o.str("date", ""),
                amount = o.num("amount", 0.0),
                method = o.str("method", ""),
                note = o.str("note", ""),
                notePresent = o.fields.containsKey("note"),
            )
        )
    }
    return out
}

fun parseDeductions(arr: JsonValue.Arr?): List<Deduction> {
    if (arr == null) return emptyList()
    val out = mutableListOf<Deduction>()
    for (pv in arr.items) {
        val o = pv.asObj() ?: continue
        out.add(
            Deduction(
                id = o.fields["id"].asStr(),
                date = o.str("date", ""),
                amount = o.num("amount", 0.0),
                kind = o.str("kind", "其它"),
                note = o.str("note", ""),
            )
        )
    }
    return out
}

fun parseJob(jo: JsonValue.Obj, index: Int): Job {
    val j = Job(
        id = jo.str("id", "j" + (index + 1)),
        name = jo.str("name", "单位 " + (index + 1)),
        color = jo.str("color", JCOLORS[index % JCOLORS.size]),
    )
    j.rates.addAll(parseRates(jo.fields["rates"].asArr()))
    j.days.putAll(parseDays(jo.fields["days"].asObj()))
    j.payouts.addAll(parsePayouts(jo.fields["payouts"].asArr()))
    j.deductions.addAll(parseDeductions(jo.fields["deductions"].asArr()))
    return j
}
