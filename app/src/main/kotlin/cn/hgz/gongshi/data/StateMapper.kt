package cn.hgz.gongshi.data

import cn.hgz.gongshi.engine.DayRecord
import cn.hgz.gongshi.engine.Deduction
import cn.hgz.gongshi.engine.Goal
import cn.hgz.gongshi.engine.Job
import cn.hgz.gongshi.engine.Json
import cn.hgz.gongshi.engine.JsonValue
import cn.hgz.gongshi.engine.Member
import cn.hgz.gongshi.engine.Meta
import cn.hgz.gongshi.engine.Payout
import cn.hgz.gongshi.engine.Profile
import cn.hgz.gongshi.engine.Rate
import cn.hgz.gongshi.engine.Remind
import cn.hgz.gongshi.engine.WorkState
import cn.hgz.gongshi.engine.asArr
import cn.hgz.gongshi.engine.asObj
import cn.hgz.gongshi.engine.asStr
import cn.hgz.gongshi.engine.defaultState
import cn.hgz.gongshi.engine.jsonStr

/**
 * Pure mapping between the engine [WorkState] and Room rows.
 * Preserves order, business ids, nullable fields, legacy numeric-day markers
 * and the original field presence of payouts (note may be absent).
 */
object StateMapper {
    fun stateToRows(state: WorkState): StateRows {
        var nextId = 1L
        fun id(): Long = nextId++

        val memberRows = ArrayList<MemberEntity>()
        val jobRows = ArrayList<JobEntity>()
        val rateRows = ArrayList<RateEntity>()
        val dayRows = ArrayList<DayEntity>()
        val costRows = ArrayList<DayCostEntity>()
        val payoutRows = ArrayList<PayoutEntity>()
        val deductionRows = ArrayList<DeductionEntity>()

        state.members.forEachIndexed { mi, member ->
            val memberRowId = id()
            memberRows.add(
                MemberEntity(
                    rowId = memberRowId,
                    memberId = member.id,
                    name = member.name,
                    color = member.color,
                    goalType = member.goal?.type,
                    goalValue = member.goal?.value,
                    goalMonth = member.goal?.month,
                    sortOrder = mi,
                )
            )
            member.jobs.forEachIndexed { ji, job ->
                val jobRowId = id()
                jobRows.add(
                    JobEntity(
                        rowId = jobRowId,
                        memberRowId = memberRowId,
                        jobId = job.id,
                        name = job.name,
                        color = job.color,
                        sortOrder = ji,
                    )
                )
                job.rates.forEachIndexed { ri, rate ->
                    rateRows.add(
                        RateEntity(
                            rowId = id(),
                            jobRowId = jobRowId,
                            effectiveFrom = rate.effectiveFrom,
                            rate = rate.rate,
                            sortOrder = ri,
                        )
                    )
                }
                job.days.forEach { (date, record) ->
                    val dayRowId = id()
                    dayRows.add(
                        DayEntity(
                            rowId = dayRowId,
                            jobRowId = jobRowId,
                            date = date,
                            hours = record.hours,
                            note = record.note,
                            rawNumber = record.rawNumber,
                            tagsJson = record.tags?.let { tags ->
                                Json.stringify(JsonValue.Arr(tags.map { jsonStr(it) }.toMutableList()))
                            },
                            sortOrder = dayRows.size,
                        )
                    )
                    record.costs?.forEach { (name, amount) ->
                        costRows.add(
                            DayCostEntity(
                                rowId = id(),
                                dayRowId = dayRowId,
                                name = name,
                                amount = amount,
                                sortOrder = costRows.size,
                            )
                        )
                    }
                }
                job.payouts.forEachIndexed { pi, payout ->
                    payoutRows.add(
                        PayoutEntity(
                            rowId = id(),
                            jobRowId = jobRowId,
                            payoutId = payout.id,
                            date = payout.date,
                            amount = payout.amount,
                            method = payout.method,
                            note = payout.note,
                            notePresent = payout.notePresent,
                            sortOrder = pi,
                        )
                    )
                }
                job.deductions.forEachIndexed { di, deduction ->
                    deductionRows.add(
                        DeductionEntity(
                            rowId = id(),
                            jobRowId = jobRowId,
                            deductionId = deduction.id,
                            date = deduction.date,
                            amount = deduction.amount,
                            kind = deduction.kind,
                            note = deduction.note,
                            sortOrder = di,
                        )
                    )
                }
            }
        }

        val meta = state.meta
        val extraObj = JsonValue.Obj()
        for ((k, v) in meta.extra) extraObj.fields[k] = v
        val extraJson = if (extraObj.fields.isEmpty()) null else Json.stringify(extraObj)
        val metaRow = MetaEntity(
            id = 1,
            profileYear = state.profile.year,
            activeMember = meta.activeMember,
            activeJob = meta.activeJob,
            createdAt = meta.createdAt,
            updatedAt = meta.updatedAt,
            accent = meta.accent,
            remindEnabled = meta.remind?.enabled,
            remindGapDays = meta.remind?.gapDays,
            extraJson = extraJson,
        )

        return StateRows(
            members = memberRows,
            jobs = jobRows,
            rates = rateRows,
            days = dayRows,
            dayCosts = costRows,
            payouts = payoutRows,
            deductions = deductionRows,
            meta = metaRow,
        )
    }

    fun rowsToState(rows: StateRows): WorkState? {
        if (rows.members.isEmpty() && rows.meta == null) return null

        val costByDay = rows.dayCosts.groupBy { it.dayRowId }
        val rateByJob = rows.rates.groupBy { it.jobRowId }
        val dayByJob = rows.days.groupBy { it.jobRowId }
        val payoutByJob = rows.payouts.groupBy { it.jobRowId }
        val deductionByJob = rows.deductions.groupBy { it.jobRowId }
        val jobsByMember = rows.jobs.groupBy { it.memberRowId }

        val members = rows.members.sortedBy { it.sortOrder }.map { m ->
            val jobs = jobsByMember[m.rowId].orEmpty().sortedBy { it.sortOrder }.map { j ->
                val rates = rateByJob[j.rowId].orEmpty().sortedBy { it.sortOrder }
                    .map { Rate(it.effectiveFrom, it.rate) }
                val days = LinkedHashMap<String, DayRecord>()
                dayByJob[j.rowId].orEmpty().sortedBy { it.sortOrder }.forEach { d ->
                    val tags = d.tagsJson?.let { text ->
                        try {
                            Json.parse(text).asArr()?.items?.mapNotNull { it.asStr() }
                        } catch (e: Exception) {
                            null
                        }
                    }
                    val costs = costByDay[d.rowId]?.sortedBy { it.sortOrder }?.takeIf { it.isNotEmpty() }
                        ?.let { list ->
                            val map = LinkedHashMap<String, Double>()
                            for (c in list) map[c.name] = c.amount
                            map
                        }
                    days[d.date] = DayRecord(
                        hours = d.hours,
                        note = d.note,
                        costs = costs,
                        tags = tags,
                        rawNumber = d.rawNumber,
                    )
                }
                val payouts = payoutByJob[j.rowId].orEmpty().sortedBy { it.sortOrder }
                    .map { Payout(it.payoutId, it.date, it.amount, it.method, it.note, it.notePresent) }
                    .toMutableList()
                val deductions = deductionByJob[j.rowId].orEmpty().sortedBy { it.sortOrder }
                    .map { Deduction(it.deductionId, it.date, it.amount, it.kind, it.note) }
                    .toMutableList()
                Job(
                    id = j.jobId,
                    name = j.name,
                    color = j.color,
                    rates = rates.toMutableList(),
                    days = days,
                    payouts = payouts,
                    deductions = deductions,
                )
            }.toMutableList()
            val goal = if (m.goalType != null) {
                Goal(type = m.goalType, value = m.goalValue ?: 0.0, month = m.goalMonth ?: "")
            } else null
            Member(
                id = m.memberId,
                name = m.name,
                color = m.color,
                goal = goal,
                jobs = jobs,
            )
        }.toMutableList()

        val metaRow = rows.meta
        val state = WorkState(
            profile = Profile(year = metaRow?.profileYear ?: defaultState().profile.year),
            members = members,
            meta = Meta(
                activeMember = metaRow?.activeMember,
                activeJob = metaRow?.activeJob,
                createdAt = metaRow?.createdAt,
                updatedAt = metaRow?.updatedAt,
                accent = metaRow?.accent,
                remind = if (metaRow?.remindEnabled != null) {
                    Remind(enabled = metaRow.remindEnabled, gapDays = metaRow.remindGapDays ?: 3)
                } else null,
            ),
        )
        val extraJson = metaRow?.extraJson
        if (!extraJson.isNullOrBlank()) {
            try {
                val obj = Json.parse(extraJson).asObj()
                if (obj != null) {
                    for ((k, v) in obj.fields) state.meta.extra[k] = v
                }
            } catch (_: Exception) {
            }
        }
        return state
    }
}
