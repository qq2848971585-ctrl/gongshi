package cn.hgz.gongshi.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import cn.hgz.gongshi.engine.Backup
import cn.hgz.gongshi.engine.ImportMode
import cn.hgz.gongshi.engine.TAG_ALL
import cn.hgz.gongshi.engine.asObj
import cn.hgz.gongshi.engine.parseState
import cn.hgz.gongshi.engine.toJson
import cn.hgz.gongshi.engine.Json
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LedgerRepositoryTest {
    private lateinit var db: GongshiDatabase
    private lateinit var repo: LedgerRepository

    private fun fixture(name: String): String =
        javaClass.getResourceAsStream("/fixtures/$name.json")!!.use { it.readBytes().toString(Charsets.UTF_8) }

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, GongshiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LedgerRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun emptyDatabaseReturnsNull() = runBlocking {
        assertNull(repo.loadState())
        assertNull(repo.exportJson())
    }

    @Test
    fun saveAndLoadRoundTripPreservesFullExportAndOrdering() = runBlocking {
        val original = Backup.parseBackup(fixture("v3-main"))
        repo.saveState(original)
        val restored = repo.loadState()
        assertNotNull(restored)
        restored!!
        assertEquals(Backup.export(original), Backup.export(restored))
        assertEquals(repo.exportJson(), Backup.export(original))
        // Ids, rate order, day order and nullable payout ids survive Room.
        assertEquals(original.members.map { it.id }, restored.members.map { it.id })
        assertEquals(original.members[0].jobs[0].rates, restored.members[0].jobs[0].rates)
        assertEquals(original.members[0].jobs[0].days.keys.toList(), restored.members[0].jobs[0].days.keys.toList())
        assertEquals(original.members[0].jobs[0].payouts, restored.members[0].jobs[0].payouts)

        // Overwrite with "all" active job and verify it persists.
        restored.meta.activeJob = TAG_ALL
        repo.saveState(restored)
        assertEquals(TAG_ALL, repo.loadState()!!.meta.activeJob)
    }

    @Test
    fun importJsonPersistsAtomicallyAndRollsBackOnFailure() = runBlocking {
        val base = Backup.parseBackup(fixture("legacy-flat"))
        repo.saveState(base)
        val (result, merged) = repo.importJson(fixture("v3-main"), ImportMode.MERGE) { base }
        assertEquals("members", result.kind)
        assertEquals(3, result.members)
        val exp = Json.parse(fixture("main-into-legacy-merge"))
        assertEquals(Backup.exportJsonValue(parseState(exp.asObj()!!)).let { Json.stringify(it) }, Json.stringify(merged.toJson()))
        assertEquals(Backup.exportJsonValue(parseState(exp.asObj()!!)).let { Json.stringify(it) }, Json.stringify(repo.loadState()!!.toJson()))

        val before = repo.exportJson()
        try {
            repo.importJson("{not valid json", ImportMode.REPLACE) { merged }
            throw AssertionError("expected import failure")
        } catch (e: IllegalArgumentException) {
            // expected
        }
        assertEquals(before, repo.exportJson())
        try {
            repo.importJson("{\"v\":3}", ImportMode.REPLACE) { merged }
            throw AssertionError("expected import failure")
        } catch (e: IllegalArgumentException) {
            // expected
        }
        assertEquals(before, repo.exportJson())
    }

    @Test
    fun legacyReplaceImportOnlyTouchesActiveJobAndPersists() = runBlocking {
        val base = Backup.parseBackup(fixture("v3-main"))
        repo.saveState(base)
        val (result, _) = repo.importJson(fixture("legacy-flat"), ImportMode.REPLACE) { base }
        assertEquals("legacy", result.kind)
        val after = repo.loadState()!!
        assertEquals(2, after.members.size)
        assertEquals(3, after.members.sumOf { it.jobs.size })
        val active = after.activeJob()!!
        assertTrue(active.days.keys.all { it.startsWith("2025-") })
        assertTrue(active.payouts.any { it.date == "2025-02-01" })
        assertTrue(active.deductions.any { it.date == "2025-03-01" })
        // Other jobs/members are untouched.
        assertEquals(base.members[1].jobs[0].days, after.members[1].jobs[0].days)
    }

    @Test
    fun saveReplacesAllRowsWithoutOrphans() = runBlocking {
        val full = Backup.parseBackup(fixture("v3-main"))
        repo.saveState(full)
        val rowsFull = StateMapper.stateToRows(repo.loadState()!!)
        assertEquals(rowsFull.jobs.size, repo.loadState()!!.members.sumOf { it.jobs.size })

        // Collapse to a single member/job/day and verify old rows are deleted via replaceAll.
        val min = Backup.parseBackup(fixture("legacy-flat"))
        val m = min.members.first()
        val j = m.jobs.first()
        j.days.keys.retainAll(setOf("2025-01-03"))
        repo.saveState(min)
        val restored = repo.loadState()!!
        assertEquals(1, restored.members.size)
        assertEquals(1, restored.members[0].jobs.size)
        assertEquals(1, restored.members[0].jobs[0].days.size)
        assertTrue(restored.members[0].jobs[0].payouts.isNotEmpty())
    }
}
