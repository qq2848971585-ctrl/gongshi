package cn.hgz.gongshi.data

import androidx.room.withTransaction
import cn.hgz.gongshi.engine.Backup
import cn.hgz.gongshi.engine.ImportMode
import cn.hgz.gongshi.engine.ImportResult
import cn.hgz.gongshi.engine.WorkState

/**
 * Transactional persistence for the 6.0 ledger. Reads and writes happen
 * inside Room transactions so import/replace operations never leave partial
 * state behind. Order, ids and optional fields are preserved by [StateMapper].
 */
class LedgerRepository(private val db: GongshiDatabase) {
    private val dao = db.dao()

    suspend fun loadState(): WorkState? = db.withTransaction {
        val rows = StateRows(
            members = dao.members(),
            jobs = dao.jobs(),
            rates = dao.rates(),
            days = dao.days(),
            dayCosts = dao.dayCosts(),
            payouts = dao.payouts(),
            deductions = dao.deductions(),
            meta = dao.meta(),
        )
        StateMapper.rowsToState(rows)
    }

    suspend fun saveState(state: WorkState) {
        db.withTransaction {
            replaceAll(StateMapper.stateToRows(state))
        }
    }

    suspend fun exportJson(): String? = loadState()?.let { Backup.export(it) }

    /**
     * Load current state (or [initial] when empty), apply JSON import in memory,
     * then persist atomically. Returns the import result and resulting state.
     */
    suspend fun importJson(
        text: String,
        mode: ImportMode,
        initial: () -> WorkState,
    ): Pair<ImportResult, WorkState> = db.withTransaction {
        val current = loadStateInTransaction() ?: initial()
        val result = Backup.importJson(current, text, mode)
        replaceAll(StateMapper.stateToRows(current))
        result to current
    }

    /** Delete every row (used by 清除全部本地数据). */
    suspend fun clearAll() {
        db.withTransaction { replaceAll(StateRows(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), null)) }
    }

    private suspend fun loadStateInTransaction(): WorkState? {
        val rows = StateRows(
            members = dao.members(),
            jobs = dao.jobs(),
            rates = dao.rates(),
            days = dao.days(),
            dayCosts = dao.dayCosts(),
            payouts = dao.payouts(),
            deductions = dao.deductions(),
            meta = dao.meta(),
        )
        return StateMapper.rowsToState(rows)
    }

    private suspend fun replaceAll(rows: StateRows) {
        dao.clearDayCosts()
        dao.clearDays()
        dao.clearRates()
        dao.clearPayouts()
        dao.clearDeductions()
        dao.clearJobs()
        dao.clearMembers()
        dao.clearMeta()

        if (rows.members.isNotEmpty()) dao.insertMembers(rows.members)
        if (rows.jobs.isNotEmpty()) dao.insertJobs(rows.jobs)
        if (rows.rates.isNotEmpty()) dao.insertRates(rows.rates)
        if (rows.days.isNotEmpty()) dao.insertDays(rows.days)
        if (rows.dayCosts.isNotEmpty()) dao.insertDayCosts(rows.dayCosts)
        if (rows.payouts.isNotEmpty()) dao.insertPayouts(rows.payouts)
        if (rows.deductions.isNotEmpty()) dao.insertDeductions(rows.deductions)
        rows.meta?.let { dao.insertMeta(it) }
    }
}
