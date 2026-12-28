package cn.hgz.gongshi.widget

import android.content.Context
import android.view.LayoutInflater
import cn.hgz.gongshi.R
import androidx.test.core.app.ApplicationProvider
import cn.hgz.gongshi.engine.Backup
import cn.hgz.gongshi.engine.WorkState
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExprWidgetStoreTest {
    private lateinit var ctx: Context

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun fixtureState(): WorkState {
        val text = javaClass.getResourceAsStream("/fixtures/v3-main.json")!!.use {
            it.readBytes().toString(Charsets.UTF_8)
        }
        return Backup.parseBackup(text)
    }

    @Test
    fun exprEvaluatesLeftToRightAndValidatesRange() {
        assertEquals(8.5, Expr.eval("7+1.5"), 1e-9)
        assertEquals(6.0, Expr.eval("10-4"), 1e-9)
        assertEquals(24.0, Expr.eval("-1+25"), 1e-9)
        assertTrue(Expr.valid(8.0))
        assertTrue(Expr.valid(24.0))
        assertFalse(Expr.valid(0.0))
        assertFalse(Expr.valid(24.1))
        assertEquals("8", Expr.trim(7.96))
        assertEquals("7.5", Expr.trim(7.5))
        var threw = false
        try { Expr.eval("8+") } catch (_: Exception) { threw = true }
        assertTrue(threw)
    }

    @Test
    fun snapshotMatches525ShapeAndOptimisticQueueWorks() {
        val state = fixtureState()
        val json = WidgetStore.buildSnapshotJson(state, "teal", true)
        val o = JSONObject(json)
        assertEquals(1, o.getInt("v"))
        assertEquals("teal", o.getString("accent"))
        assertTrue(o.getBoolean("dark"))
        assertEquals(12, o.getJSONArray("months").length())
        assertEquals(7, o.getJSONArray("last7").length())
        assertTrue(o.getJSONObject("remind").getBoolean("enabled"))

        WidgetStore.putSnapshot(ctx, json)
        assertTrue(WidgetStore.snapshot(ctx) != null)
        assertEquals(0, WidgetStore.pendingCount(ctx))

        // Set today's hours to 8, then queue a -1.5 adjustment for today.
        val today = o.getString("today")
        WidgetStore.optimistic(ctx, "set", today, 8.0)
        val afterSet = WidgetStore.snapshot(ctx)!!
        assertEquals(8.0, afterSet.getDouble("todayH"), 1e-9)
        WidgetStore.addPending(ctx, "add", today, -1.5)
        WidgetStore.optimistic(ctx, "add", today, -1.5)
        val afterAdd = WidgetStore.snapshot(ctx)!!
        assertEquals(6.5, afterAdd.getDouble("todayH"), 1e-9)

        assertEquals(1, WidgetStore.pendingCount(ctx))
        val taken = WidgetStore.takePending(ctx)
        val arr = org.json.JSONArray(taken)
        assertEquals(1, arr.length())
        assertEquals("add", arr.getJSONObject(0).getString("op"))
        assertEquals(-1.5, arr.getJSONObject(0).getDouble("h"), 1e-9)
        assertEquals(0, WidgetStore.pendingCount(ctx))
        assertEquals("[]", WidgetStore.takePending(ctx))
    }

    @Test
    fun ringRendererDrawsRequestedSize() {
        val state = fixtureState()
        WidgetStore.putSnapshot(ctx, WidgetStore.buildSnapshotJson(state, "amber", false))
        val snap = WidgetStore.snapshot(ctx)
        val bmp = RingRenderer.render(snap, 140, false)
        assertEquals(140, bmp.width)
        assertEquals(140, bmp.height)
        bmp.recycle()
        val empty = RingRenderer.render(null, 60, true)
        assertEquals(60, empty.width)
        empty.recycle()
    }
    @Test
    fun inflatesAllWidgetAndQuickInputLayouts() {
        val inflater = LayoutInflater.from(ctx)
        val layouts = listOf(
            R.layout.widget_min to intArrayOf(R.id.today, R.id.unit),
            R.layout.widget_small to intArrayOf(R.id.today, R.id.unit, R.id.set8, R.id.set11),
            R.layout.widget_medium to intArrayOf(R.id.today, R.id.unit, R.id.sub, R.id.prog, R.id.chip0, R.id.chip5),
            R.layout.widget_medium_tall to intArrayOf(R.id.today, R.id.unit, R.id.sub, R.id.ring, R.id.prog, R.id.pill_input, R.id.chip0, R.id.chip5),
            R.layout.widget_large to intArrayOf(R.id.today, R.id.unit, R.id.sub, R.id.ring, R.id.pill_input, R.id.chip0, R.id.chip5),
            R.layout.quick_input to intArrayOf(R.id.qi_display, R.id.qi_save, R.id.qi_kplus, R.id.qi_c0),
        )
        for ((layout, ids) in layouts) {
            val root = inflater.inflate(layout, null)
            assertNotNull(root)
            for (id in ids) assertNotNull(root.findViewById(id))
        }
    }

    @Test
    fun ensureTodayRollsSnapshotWithoutOpeningApp() {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val months = JSONArray()
        for (i in 0 until 12) months.put(if (i == today.monthValue - 1) 160.0 else 10.0)
        val snap = JSONObject()
            .put("today", yesterday.toString())
            .put("todayH", 8.0)
            .put("year", today.year)
            .put("month", JSONObject().put("m", yesterday.monthValue).put("h", 160.0).put("days", 20).put("cents", 3000.0))
            .put("yearAgg", JSONObject().put("h", 1000.0).put("days", 100).put("pay", 50000.0).put("paid", 10000.0).put("pending", 40000.0))
            .put("months", months)
            .put("lastRec", today.minusDays(5).toString())
            .put("remind", JSONObject().put("enabled", true).put("gap", 3))
        val last7 = JSONArray()
        for (i in 0 until 7) last7.put(JSONObject().put("d", i + 1).put("h", if (i == 6) 8.0 else 4.0))
        snap.put("last7", last7)
        WidgetStore.putSnapshot(ctx, snap.toString())

        val rolled = WidgetStore.snapshotForToday(ctx)!!
        assertEquals(today.toString(), rolled.getString("today"))
        assertEquals(0.0, rolled.getDouble("todayH"), 1e-9)
        assertEquals(yesterday.toString(), rolled.getString("lastRec"))
        assertEquals(today.dayOfMonth.toString(), rolled.getJSONArray("last7").getJSONObject(6).getString("d"))
        assertEquals(0.0, rolled.getJSONArray("last7").getJSONObject(6).getDouble("h"), 1e-9)
        if (yesterday.monthValue == today.monthValue) {
            // Same-month rollover keeps month/year aggregates.
            assertEquals(160.0, rolled.getJSONObject("month").getDouble("h"), 1e-9)
            assertEquals(1000.0, rolled.getJSONObject("yearAgg").getDouble("h"), 1e-9)
        } else {
            // Cross-month rollover resets only the current month block.
            assertEquals(0.0, rolled.getJSONObject("month").getDouble("h"), 1e-9)
            assertEquals(today.monthValue, rolled.getJSONObject("month").getInt("m"))
            assertEquals(1000.0, rolled.getJSONObject("yearAgg").getDouble("h"), 1e-9)
        }
        // Second call is idempotent.
        val again = WidgetStore.snapshotForToday(ctx)!!
        assertEquals(0.0, again.getDouble("todayH"), 1e-9)
        assertEquals(yesterday.toString(), again.getString("lastRec"))
    }

    @Test
    fun ensureTodayResetsMonthAndYearOnBoundaries() {
        val today = LocalDate.now()
        val oldMonthDate = today.minusMonths(1)
        val snap = JSONObject()
            .put("today", oldMonthDate.toString())
            .put("todayH", 5.0)
            .put("year", oldMonthDate.year)
            .put("month", JSONObject().put("m", oldMonthDate.monthValue).put("h", 50.0).put("days", 5).put("cents", 1000.0))
            .put("yearAgg", JSONObject().put("h", 100.0).put("days", 10).put("pay", 5000.0).put("paid", 1000.0).put("pending", 4000.0))
            .put("months", JSONArray().put(10.0).put(20.0).put(30.0).put(40.0))
        WidgetStore.putSnapshot(ctx, snap.toString())
        val rolled = WidgetStore.snapshotForToday(ctx)!!
        assertEquals(0.0, rolled.getJSONObject("month").getDouble("h"), 1e-9)
        assertEquals(today.monthValue, rolled.getJSONObject("month").getInt("m"))
        assertEquals(0, rolled.getJSONObject("month").getInt("days"))
        assertEquals(12, rolled.getJSONArray("months").length())
        if (oldMonthDate.year == today.year) {
            assertEquals(100.0, rolled.getJSONObject("yearAgg").getDouble("h"), 1e-9)
        } else {
            assertEquals(today.year, rolled.getInt("year"))
            assertEquals(0.0, rolled.getJSONObject("yearAgg").getDouble("h"), 1e-9)
        }
    }

}
