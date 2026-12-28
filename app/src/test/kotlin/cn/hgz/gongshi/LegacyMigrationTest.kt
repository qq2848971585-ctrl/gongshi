package cn.hgz.gongshi

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LegacyMigrationTest {
    private lateinit var ctx: Context
    private lateinit var dir: java.io.File

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences(LegacyMigration.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
        dir = LegacyMigration.legacyWebViewDir(ctx)
        dir.deleteRecursively()
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
        ctx.getSharedPreferences(LegacyMigration.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun seedSnapshot(accent: String?, remind: JSONObject?, dark: Boolean?) {
        val o = JSONObject()
        if (accent != null) o.put("accent", accent)
        if (remind != null) o.put("remind", remind)
        if (dark != null) o.put("dark", dark)
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit()
            .putString("snapshot", o.toString()).commit()
    }

    @Test
    fun legacyWebViewNeedsMigrationThenPendingDeleteCleansOnNextColdStart() {
        assertFalse(LegacyMigration.needsMigration(ctx))
        dir.mkdirs()
        java.io.File(dir, "Default/IndexedDB/x").apply { parentFile?.mkdirs(); writeText("x") }
        assertTrue(LegacyMigration.hasLegacyData(ctx))
        assertTrue(LegacyMigration.needsMigration(ctx))
        LegacyMigration.markMigrationDone(ctx)
        assertFalse(LegacyMigration.needsMigration(ctx))
        LegacyMigration.markPendingDelete(ctx)
        assertTrue(LegacyMigration.isPendingDelete(ctx))
        assertTrue(dir.exists()) // not deleted until next cold start
        LegacyMigration.cleanupIfPending(ctx)
        assertFalse(dir.exists())
        assertFalse(LegacyMigration.isPendingDelete(ctx))
    }

    @Test
    fun settingsPriorityJsonOverSnapshotThenDefaults() {
        val snapshotDark = true
        seedSnapshot("teal", JSONObject().put("enabled", true).put("gap", 7), snapshotDark)

        val fromJson = LegacyMigration.resolveSettings(
            ctx,
            """{"meta":{"accent":"rose","remind":{"enabled":true,"gapDays":5}}}""",
        )
        assertEquals("rose", fromJson.accent)
        assertTrue(fromJson.remind.enabled)
        assertEquals(5, fromJson.remind.gapDays)

        val fromSnap = LegacyMigration.resolveSettings(ctx, null)
        assertEquals("teal", fromSnap.accent)
        assertEquals(7, fromSnap.remind.gapDays)
        val sysDark = ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES
        assertEquals(if (snapshotDark == sysDark) "auto" else "dark", fromSnap.themePref)

        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
        val defaults = LegacyMigration.resolveSettings(ctx, null)
        assertEquals("amber", defaults.accent)
        assertEquals(3, defaults.remind.gapDays)
        assertTrue(defaults.remind.enabled)
        assertEquals("auto", defaults.themePref)
    }

    @Test
    fun invalidSettingsFallBackSafely() {
        seedSnapshot("nope", JSONObject().put("enabled", false).put("gap", 0), null)
        val s = LegacyMigration.resolveSettings(ctx, """{"meta":{"accent":"bogus","remind":{"enabled":false,"gapDays":9}}}""")
        assertEquals("amber", s.accent)
        assertFalse(s.remind.enabled)
        assertEquals(3, s.remind.gapDays)
        assertEquals("auto", s.themePref)
    }
}
