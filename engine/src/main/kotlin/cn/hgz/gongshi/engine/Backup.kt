package cn.hgz.gongshi.engine

import kotlin.random.Random

enum class ImportMode { MERGE, REPLACE }

data class ImportResult(
    val kind: String,
    val members: Int = 0,
    val jobs: Int = 0,
    val days: Int = 0,
    val payouts: Int = 0,
    val deductions: Int = 0,
)

object Backup {
    fun export(state: WorkState): String = Json.stringify(state.toJson(), pretty = true)

    fun exportJsonValue(state: WorkState): JsonValue = state.toJson()

    fun parseBackup(text: String): WorkState {
        val root = Json.parse(text)
        val obj = root.asObj() ?: throw IllegalArgumentException("这不是本 App 的备份文件")
        return parseState(obj)
    }

    private fun genId(prefix: String): String {
        val chars = "0123456789abcdefghijklmnopqrstuvwxyz"
        val sb = StringBuilder(prefix).append(System.currentTimeMillis())
        repeat(4) { sb.append(chars[Random.nextInt(chars.length)]) }
        return sb.toString()
    }

    private fun truthy(v: JsonValue?): Boolean = when (v) {
        null, JsonValue.Null -> false
        is JsonValue.Bool -> v.value
        is JsonValue.Str -> v.value.isNotEmpty()
        is JsonValue.Num -> v.value != 0.0 && !v.value.isNaN()
        is JsonValue.Arr -> true
        is JsonValue.Obj -> true
    }

    private fun jsIntParse(v: String?): Int? {
        if (v == null) return null
        val m = Regex("^\\s*([+-]?\\d+)").find(v) ?: return null
        return m.groupValues[1].toIntOrNull()
    }

    private fun sliceStr(s: String, n: Int): String = if (s.length > n) s.substring(0, n) else s

    fun importJson(state: WorkState, text: String, mode: ImportMode): ImportResult {
        val root = Json.parse(text)
        val obj = root.asObj() ?: throw IllegalArgumentException("这不是本 App 的备份文件")
        val hasDaysObj = obj.fields["days"] is JsonValue.Obj
        val hasJobs = obj.fields["jobs"] is JsonValue.Arr
        val hasMembers = obj.fields["members"] is JsonValue.Arr
        if (!hasDaysObj && !hasJobs && !hasMembers) {
            throw IllegalArgumentException("这不是本 App 的备份文件")
        }

        val membersArr = obj.fields["members"].asArr()
        if (membersArr != null && membersArr.items.isNotEmpty()) {
            adoptImportedMembers(state, obj, mode)
            var tot = 0
            for (m in state.members) for (j in m.jobs) tot += j.days.size
            return ImportResult("members", members = state.members.size, days = tot)
        }

        val jobsArr = obj.fields["jobs"].asArr()
        if (jobsArr != null && jobsArr.items.isNotEmpty()) {
            adoptImportedJobs(state, obj, mode)
            obj.fields["profile"].asObj()?.let { po ->
                val nm = po.fields["name"].asStr()
                if (!nm.isNullOrEmpty()) state.activeMember()?.let { it.name = sliceStr(nm, 20) }
                val yy = jsIntParse(po.fields["year"]?.let { rawText(it) })
                if (yy != null && yy in 1970..2200) state.profile.year = yy
            }
            val nJobs = Engine.jobs(state).size
            val nDays = Engine.jobs(state).sumOf { it.days.size }
            return ImportResult("jobs", jobs = nJobs, days = nDays)
        }

        // Legacy flat backup: operate on the active job only.
        if (state.isAllJobs()) {
            val first = Engine.jobs(state).firstOrNull()
            if (first != null) state.meta.activeJob = first.id
        }
        val job = state.activeJob() ?: Engine.jobs(state).firstOrNull()
            ?: defaultJob().also { state.activeMember()?.jobs?.add(it) }

        if (mode == ImportMode.REPLACE) {
            job.days.clear()
            job.payouts.clear()
            job.deductions.clear()
        }

        var nd = 0
        val daysObj = obj.fields["days"].asObj()
        if (daysObj != null) {
            val dateRe = Regex("^\\d{4}-\\d{2}-\\d{2}$")
            for ((k, v) in daysObj.fields) {
                if (!dateRe.matches(k)) continue
                var h = 0.0
                var note = ""
                var costsVal: JsonValue? = null
                when (v) {
                    is JsonValue.Num -> h = v.value
                    is JsonValue.Obj -> {
                        h = v.fields["hours"].asNum() ?: 0.0
                        note = v.fields["note"].asStr() ?: ""
                        if (v.fields["costs"] is JsonValue.Obj) costsVal = v.fields["costs"]
                    }
                    else -> {}
                }
                h = Engine.sanitize(h)
                val cur = job.days[k]
                if (h == 0.0 && note.isEmpty() && !hasCosts(costsVal.asObj())) {
                    if (mode == ImportMode.REPLACE) job.days.remove(k)
                    continue
                }
                if (costsVal == null && cur?.costs != null) costsVal = costsJson(cur.costs!!)
                val rec = DayRecord(hours = h, note = note)
                if (mode == ImportMode.MERGE && cur != null) {
                    rec.note = if (note.isNotEmpty()) note else cur.note
                }
                val cst = costsVal.asObj()
                if (cst != null) {
                    val keep = LinkedHashMap<String, Double>()
                    for (t in COST_NAMES) {
                        val x = cst.fields[t].asNum() ?: 0.0
                        if (x > 0) keep[t] = jsRound(x * 100.0) / 100.0
                    }
                    if (keep.isNotEmpty()) rec.costs = keep
                }
                job.days[k] = rec
                nd++
            }
        }

        val seenP = HashSet<String>()
        for (p in job.payouts) seenP.add(p.date + "|" + formatJsNumber(p.amount) + "|" + p.method)
        var np = 0
        obj.fields["payouts"].asArr()?.items?.forEach { pv ->
            val p = pv.asObj() ?: return@forEach
            val date = p.fields["date"].asStr() ?: ""
            val amount = p.fields["amount"].asNum() ?: 0.0
            if (date.isEmpty() || !(amount > 0)) return@forEach
            val method = p.fields["method"].asStr() ?: ""
            val key = date + "|" + formatJsNumber(amount) + "|" + method
            if (seenP.contains(key)) return@forEach
            val id = p.fields["id"].asStr()?.takeIf { it.isNotEmpty() } ?: genId("p")
            job.payouts.add(Payout(id, date, amount, method, p.fields["note"].asStr() ?: ""))
            seenP.add(key)
            np++
        }

        val seenD = HashSet<String>()
        for (d in job.deductions) seenD.add(d.date + "|" + formatJsNumber(d.amount) + "|" + d.kind)
        var ndd = 0
        obj.fields["deductions"].asArr()?.items?.forEach { pv ->
            val p = pv.asObj() ?: return@forEach
            val date = p.fields["date"].asStr() ?: ""
            val amount = p.fields["amount"].asNum() ?: 0.0
            if (date.isEmpty() || !(amount > 0)) return@forEach
            val kind = p.fields["kind"].asStr()?.takeIf { it.isNotEmpty() } ?: "其它"
            val key = date + "|" + formatJsNumber(amount) + "|" + kind
            if (seenD.contains(key)) return@forEach
            seenD.add(key)
            val id = p.fields["id"].asStr()?.takeIf { it.isNotEmpty() } ?: genId("d")
            job.deductions.add(Deduction(id, date, amount, kind, p.fields["note"].asStr() ?: ""))
            ndd++
        }

        val ratesArr = obj.fields["rates"].asArr()
        if (ratesArr != null && ratesArr.items.isNotEmpty()) {
            job.rates.clear()
            for (rv in ratesArr.items) {
                val ro = rv.asObj() ?: continue
                val from = ro.fields["effectiveFrom"].asStr() ?: continue
                val rate = ro.fields["rate"].asNum() ?: 0.0
                if (from.isNotEmpty() && rate > 0) job.rates.add(Rate(from, rate))
            }
        }

        obj.fields["profile"].asObj()?.let { po ->
            val nm = po.fields["name"].asStr()
            if (!nm.isNullOrEmpty()) state.activeMember()?.let { it.name = sliceStr(nm, 20) }
            val yy = jsIntParse(po.fields["year"]?.let { rawText(it) })
            if (yy != null && yy in 1970..2200) state.profile.year = yy
        }
        return ImportResult("legacy", days = nd, payouts = np, deductions = ndd)
    }

    private fun rawText(v: JsonValue): String = when (v) {
        is JsonValue.Str -> v.value
        is JsonValue.Num -> v.raw
        is JsonValue.Bool -> v.value.toString()
        else -> ""
    }

    private fun hasCosts(obj: JsonValue.Obj?) = COST_NAMES.any { (obj?.fields?.get(it).asNum() ?: 0.0) > 0 }

    private fun costsJson(costs: Map<String, Double>): JsonValue.Obj {
        val o = JsonValue.Obj()
        for ((k, v) in costs) o.fields[k] = jsonNum(v)
        return o
    }

    private fun payloadLike(j: JsonValue.Obj, i: Int): Job {
        val id = j.fields["id"].asStr()?.takeIf { it.isNotEmpty() } ?: ("j" + (i + 1))
        val name = j.fields["name"].asStr()?.takeIf { it.isNotEmpty() } ?: ("单位 " + (i + 1))
        val color = j.fields["color"].asStr()?.takeIf { it.isNotEmpty() } ?: JCOLORS[i % JCOLORS.size]
        val job = Job(id = id, name = name, color = color)
        val ratesArr = j.fields["rates"].asArr()
        if (ratesArr != null) {
            for (rv in ratesArr.items) {
                val ro = rv.asObj() ?: continue
                val from = ro.fields["effectiveFrom"].asStr() ?: continue
                val rate = ro.fields["rate"].asNum() ?: 0.0
                if (from.isNotEmpty() && rate > 0) job.rates.add(Rate(from, rate))
            }
        }
        job.days.putAll(parseDays(j.fields["days"].asObj()))
        job.payouts.addAll(parsePayouts(j.fields["payouts"].asArr()))
        job.deductions.addAll(parseDeductions(j.fields["deductions"].asArr()))
        return job
    }

    private fun cleanJobs(src: JsonValue?): MutableList<Job> {
        val arr = src.asArr()
        val out = mutableListOf<Job>()
        if (arr != null) {
            arr.items.forEachIndexed { i, jv ->
                val jo = jv.asObj() ?: return@forEachIndexed
                out.add(payloadLike(jo, i))
            }
        }
        if (out.isEmpty()) out.add(defaultJob())
        return out
    }

    private fun newMemberId(state: WorkState): String {
        var n = state.members.size + 1
        var id: String
        do {
            id = "m" + n
            n++
        } while (state.members.any { it.id == id })
        return id
    }

    private fun makeMember(state: WorkState, name: String): Member {
        val m = Member(
            id = newMemberId(state), name = name.ifEmpty { "新成员" },
            color = MCOLORS[state.members.size % MCOLORS.size], goal = null,
            jobs = mutableListOf(defaultJob()),
        )
        return m
    }

    private fun newJobId(jobs: List<Job>): String {
        var n = jobs.size + 1
        var id: String
        do {
            id = "j" + n
            n++
        } while (jobs.any { it.id == id })
        return id
    }

    private fun makeJob(jobs: List<Job>, name: String): Job =
        Job(
            id = newJobId(jobs), name = name.ifEmpty { "新单位" },
            color = JCOLORS[jobs.size % JCOLORS.size],
        )

    private fun mergeInto(dst: Job, src: JsonValue.Obj) {
        val daysObj = src.fields["days"].asObj()
        if (daysObj != null) {
            for ((k, v) in daysObj.fields) {
                var h = 0.0
                var note = ""
                var c2: JsonValue.Obj? = null
                if (v is JsonValue.Num) h = v.value
                else if (v is JsonValue.Obj) {
                    h = v.fields["hours"].asNum() ?: 0.0
                    note = v.fields["note"].asStr() ?: ""
                    c2 = v.fields["costs"].asObj()
                }
                h = Engine.sanitize(h)
                if (h == 0.0 && note.isEmpty() && !hasCosts(c2)) continue
                val rec = DayRecord(hours = h, note = note)
                if (c2 != null) {
                    val kc = LinkedHashMap<String, Double>()
                    for (t in COST_NAMES) {
                        val x = c2.fields[t].asNum() ?: 0.0
                        if (x > 0) kc[t] = jsRound(x * 100.0) / 100.0
                    }
                    if (kc.isNotEmpty()) rec.costs = kc
                }
                dst.days[k] = rec
            }
        }
        src.fields["payouts"].asArr()?.items?.forEach { pv ->
            val p = pv.asObj() ?: return@forEach
            val date = p.fields["date"].asStr() ?: ""
            val amount = p.fields["amount"].asNum() ?: 0.0
            if (date.isEmpty() || !(amount > 0)) return@forEach
            if (dst.payouts.any { it.date == date && it.amount == amount }) return@forEach
            val id = p.fields["id"].asStr()?.takeIf { it.isNotEmpty() } ?: genId("p")
            dst.payouts.add(Payout(id, date, amount, p.fields["method"].asStr() ?: "", p.fields["note"].asStr() ?: ""))
        }
        src.fields["deductions"].asArr()?.items?.forEach { pv ->
            val p = pv.asObj() ?: return@forEach
            val date = p.fields["date"].asStr() ?: ""
            val amount = p.fields["amount"].asNum() ?: 0.0
            if (date.isEmpty() || !(amount > 0)) return@forEach
            if (dst.deductions.any { it.date == date && it.amount == amount }) return@forEach
            val kind = p.fields["kind"].asStr()?.takeIf { it.isNotEmpty() } ?: "其它"
            val id = p.fields["id"].asStr()?.takeIf { it.isNotEmpty() } ?: genId("d")
            dst.deductions.add(Deduction(id, date, amount, kind, p.fields["note"].asStr() ?: ""))
        }
        val ratesArr = src.fields["rates"].asArr()
        if (ratesArr != null && ratesArr.items.isNotEmpty()) {
            dst.rates.clear()
            for (rv in ratesArr.items) {
                val ro = rv.asObj() ?: continue
                val from = ro.fields["effectiveFrom"].asStr() ?: continue
                val rate = ro.fields["rate"].asNum() ?: 0.0
                if (from.isNotEmpty() && rate > 0) dst.rates.add(Rate(from, rate))
            }
        }
    }

    private fun adoptImportedMembers(state: WorkState, obj: JsonValue.Obj, mode: ImportMode) {
        val imported = obj.fields["members"].asArr()!!.items
        if (mode == ImportMode.REPLACE) {
            val out = mutableListOf<Member>()
            imported.forEachIndexed { i, mv ->
                val mo = mv.asObj() ?: return@forEachIndexed
                out.add(
                    Member(
                        id = mo.fields["id"].asStr()?.takeIf { it.isNotEmpty() } ?: ("m" + (i + 1)),
                        name = mo.fields["name"].asStr()?.takeIf { it.isNotEmpty() } ?: ("成员 " + (i + 1)),
                        color = mo.fields["color"].asStr()?.takeIf { it.isNotEmpty() } ?: MCOLORS[i % MCOLORS.size],
                        goal = parseGoal(mo.fields["goal"]),
                        jobs = cleanJobs(mo.fields["jobs"]),
                    )
                )
            }
            state.members.clear()
            state.members.addAll(out)
            val metaObj = obj.fields["meta"].asObj()
            val wantMem = metaObj?.fields?.get("activeMember").asStr() ?: state.meta.activeMember
            if (state.members.any { it.id == wantMem }) state.meta.activeMember = wantMem
            else state.meta.activeMember = state.members.first().id
            val am = state.members.firstOrNull { it.id == state.meta.activeMember } ?: state.members.first()
            if (am.jobs.none { it.id == state.meta.activeJob }) state.meta.activeJob = am.jobs.first().id
            return
        }
        imported.forEachIndexed { i, mv ->
            val src = mv.asObj() ?: return@forEachIndexed
            val srcName = src.fields["name"].asStr()
            var dst = state.members.firstOrNull { it.name == srcName }
            if (dst == null) {
                dst = makeMember(state, srcName ?: ("成员 " + (i + 1)))
                val sc = src.fields["color"].asStr()
                if (!sc.isNullOrEmpty()) dst.color = sc
                state.members.add(dst)
            }
            src.fields["jobs"].asArr()?.items?.forEach { jsv ->
                val js = jsv.asObj() ?: return@forEach
                val jsName = js.fields["name"].asStr()
                var dj = dst!!.jobs.firstOrNull { it.name == jsName }
                if (dj == null) {
                    dj = Job(
                        id = "j" + (dst.jobs.size + 1),
                        name = jsName?.takeIf { it.isNotEmpty() } ?: "单位",
                        color = js.fields["color"].asStr()?.takeIf { it.isNotEmpty() }
                            ?: JCOLORS[dst.jobs.size % JCOLORS.size],
                    )
                    dst.jobs.add(dj)
                }
                mergeInto(dj, js)
            }
            val srcGoal = src.fields["goal"].asObj()
            if (srcGoal != null && dst.goal == null) dst.goal = parseGoal(srcGoal)
        }
    }

    private fun adoptImportedJobs(state: WorkState, obj: JsonValue.Obj, mode: ImportMode) {
        val member = state.activeMember() ?: return
        val imported = obj.fields["jobs"].asArr()!!.items
        if (mode == ImportMode.REPLACE) {
            val metaObj = obj.fields["meta"].asObj()
            val keepId = metaObj?.fields?.get("activeJob").asStr()
            val out = mutableListOf<Job>()
            imported.forEachIndexed { i, jv ->
                val jo = jv.asObj() ?: return@forEachIndexed
                val j = Job(
                    id = jo.fields["id"].asStr()?.takeIf { it.isNotEmpty() } ?: ("j" + (i + 1)),
                    name = jo.fields["name"].asStr()?.takeIf { it.isNotEmpty() } ?: ("单位 " + (i + 1)),
                    color = jo.fields["color"].asStr()?.takeIf { it.isNotEmpty() } ?: JCOLORS[i % JCOLORS.size],
                )
                jo.fields["rates"].asArr()?.items?.forEach { rv ->
                    val ro = rv.asObj() ?: return@forEach
                    val from = ro.fields["effectiveFrom"].asStr() ?: return@forEach
                    val rate = ro.fields["rate"].asNum() ?: 0.0
                    if (from.isNotEmpty() && rate > 0) j.rates.add(Rate(from, rate))
                }
                j.days.putAll(parseDays(jo.fields["days"].asObj()))
                j.payouts.addAll(parsePayouts(jo.fields["payouts"].asArr()))
                j.deductions.addAll(parseDeductions(jo.fields["deductions"].asArr()))
                out.add(j)
            }
            member.jobs.clear()
            member.jobs.addAll(out)
            state.meta.activeJob = if (keepId != null && out.any { it.id == keepId }) keepId else out.first().id
            return
        }
        for (jv in imported) {
            val src = jv.asObj() ?: continue
            val srcId = src.fields["id"].asStr()
            val srcName = src.fields["name"].asStr()
            var dst = (if (!srcId.isNullOrEmpty()) member.jobs.firstOrNull { it.id == srcId } else null)
                ?: member.jobs.firstOrNull { it.name == srcName }
            if (dst == null) {
                dst = makeJob(member.jobs, srcName ?: "导入单位")
                val sc = src.fields["color"].asStr()
                if (!sc.isNullOrEmpty()) dst.color = sc
                member.jobs.add(dst)
            }
            mergeInto(dst, src)
        }
    }

    // ---- Excel import (same merge/replace rules as 5.25 applyXlsx) ----
    fun applyXlsx(state: WorkState, got: XlsxExtract, mode: ImportMode): Pair<Int, Int> {
        val job = state.activeJob() ?: Engine.jobs(state).firstOrNull() ?: return 0 to 0
        var nd = 0
        var np = 0
        if (mode == ImportMode.REPLACE) {
            job.days.clear()
            job.payouts.clear()
            job.deductions.clear()
        }
        for ((k, v) in got.days) {
            val h = Engine.sanitize(v.hours)
            val note = if (v.note.isNotEmpty()) v.note else (got.notes[k] ?: "")
            val cur = job.days[k]
            if (h == 0.0 && note.isEmpty()) continue
            val rec = if (cur != null && mode == ImportMode.MERGE) {
                cur.copy(
                    rawNumber = false,
                    hours = if (h > 0) h else cur.hours,
                    note = if (note.isNotEmpty()) note else cur.note,
                )
            } else DayRecord(hours = h, note = note)
            job.days[k] = rec
            nd++
        }
        val seen = HashSet<String>()
        for (p in job.payouts) seen.add(p.date + "|" + formatJsNumber(p.amount))
        for (p in got.payouts) {
            val key = p.date + "|" + formatJsNumber(p.amount)
            if (seen.contains(key)) continue
            seen.add(key)
            job.payouts.add(Payout(id = null, date = p.date, amount = p.amount, method = "", note = "", notePresent = false))
            np++
        }
        if (got.rates.isNotEmpty() && (mode == ImportMode.REPLACE || job.rates.isEmpty())) {
            job.rates.clear()
            job.rates.addAll(got.rates)
        }
        return nd to np
    }
}
