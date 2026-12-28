package cn.hgz.gongshi.widget

import android.app.Activity
import android.content.Context
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import cn.hgz.gongshi.R
import cn.hgz.gongshi.engine.Backup
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QuickInputActivityTest {
    private lateinit var ctx: Context

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
        val text = javaClass.getResourceAsStream("/fixtures/v3-main.json")!!.use {
            it.readBytes().toString(Charsets.UTF_8)
        }
        val state = Backup.parseBackup(text)
        WidgetStore.putSnapshot(ctx, WidgetStore.buildSnapshotJson(state, "amber", false))
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun quickInputEvaluatesExpressionAndQueuesSet() {
        val controller = Robolectric.buildActivity(QuickInputActivity::class.java).setup()
        val activity: Activity = controller.get()
        val display = activity.findViewById<TextView>(R.id.qi_display)
        val save = activity.findViewById<TextView>(R.id.qi_save)
        assertEquals("0", display.text.toString())
        assertFalse(save.isEnabled)

        activity.findViewById<TextView>(R.id.qi_k8).performClick()
        activity.findViewById<TextView>(R.id.qi_kplus).performClick()
        activity.findViewById<TextView>(R.id.qi_k1).performClick()
        activity.findViewById<TextView>(R.id.qi_kdot).performClick()
        activity.findViewById<TextView>(R.id.qi_k5).performClick()
        assertEquals("8+1.5", display.text.toString())
        assertTrue(save.isEnabled)
        assertEquals("保存 · 9.5 h", save.text.toString())

        save.performClick()
        assertTrue(activity.isFinishing)
        assertEquals(1, WidgetStore.pendingCount(ctx))
        val arr = org.json.JSONArray(WidgetStore.takePending(ctx))
        assertEquals("set", arr.getJSONObject(0).getString("op"))
        assertEquals(9.5, arr.getJSONObject(0).getDouble("h"), 1e-9)
        // Optimistic snapshot was updated to 9.5h.
        assertEquals(9.5, WidgetStore.snapshot(ctx)!!.getDouble("todayH"), 1e-9)
    }

    @Test
    fun quickChipReplacesInputAndClearWorks() {
        val controller = Robolectric.buildActivity(QuickInputActivity::class.java).setup()
        val activity = controller.get()
        val display = activity.findViewById<TextView>(R.id.qi_display)
        activity.findViewById<TextView>(R.id.qi_c0).performClick()
        assertEquals("7", display.text.toString())
        activity.findViewById<TextView>(R.id.qi_kdel).performClick()
        assertEquals("0", display.text.toString())
        activity.findViewById<TextView>(R.id.qi_k2).performClick()
        activity.findViewById<TextView>(R.id.qi_k5).performClick()
        assertEquals("25", display.text.toString())
        val save = activity.findViewById<TextView>(R.id.qi_save)
        assertFalse(save.isEnabled)
        activity.findViewById<TextView>(R.id.qi_kclear).performClick()
        assertEquals("0", display.text.toString())
    }
}
