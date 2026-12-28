package cn.hgz.gongshi.widget

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RemindServiceTest {
    private lateinit var ctx: Context
    private lateinit var nm: NotificationManager

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("gongshi_remind", Context.MODE_PRIVATE).edit().clear().commit()
        Shadows.shadowOf(nm).setNotificationsEnabled(true)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("gongshi_remind", Context.MODE_PRIVATE).edit().clear().commit()
        nm.cancelAll()
    }

    private fun seed(enabled: Boolean, gap: Int, lastRec: String, todayH: Double = 0.0) {
        val today = LocalDate.now().toString()
        val snap = JSONObject()
            .put("today", today)
            .put("todayH", todayH)
            .put("lastRec", lastRec)
            .put("remind", JSONObject().put("enabled", enabled).put("gap", gap))
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit()
            .putString("snapshot", snap.toString()).commit()
    }

    @Test
    fun sendsOncePerDayWhenGapReached() {
        RemindService.ensureChannel(ctx)
        val ch = Shadows.shadowOf(nm).getNotificationChannels().firstOrNull { it.id == "gongshi_remind_v2" }
        assertNotNull(ch)
        assertEquals("断记提醒", ch!!.name.toString())

        val last = LocalDate.now().minusDays(3).toString()
        seed(enabled = true, gap = 3, lastRec = last)
        RemindService.maybeNotify(ctx)
        val n = Shadows.shadowOf(nm).getNotification(0x1e1f)
        assertNotNull(n)
        assertEquals("3 天没记工时了", n!!.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
        val text = n.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        assertTrue(text.startsWith("上次记录 "))
        assertTrue(text.endsWith("今天干了几个小时？"))
        assertEquals(LocalDate.now().toString(), ctx.getSharedPreferences("gongshi_remind", Context.MODE_PRIVATE).getString("lastDay", ""))
    }

    @Test
    fun skipsWhenDisabledRecordedTodayOrNotEnoughDays() {
        seed(enabled = true, gap = 3, lastRec = LocalDate.now().minusDays(3).toString(), todayH = 8.0)
        RemindService.maybeNotify(ctx)
        assertNull(Shadows.shadowOf(nm).getNotification(0x1e1f))

        seed(enabled = true, gap = 5, lastRec = LocalDate.now().minusDays(3).toString())
        RemindService.maybeNotify(ctx)
        assertNull(Shadows.shadowOf(nm).getNotification(0x1e1f))

        seed(enabled = false, gap = 3, lastRec = LocalDate.now().minusDays(10).toString())
        RemindService.maybeNotify(ctx)
        assertNull(Shadows.shadowOf(nm).getNotification(0x1e1f))

        // No lastRec at all counts as gap reached.
        val snap = JSONObject().put("today", LocalDate.now().toString()).put("todayH", 0.0)
            .put("lastRec", "").put("remind", JSONObject().put("enabled", true).put("gap", 3))
        ctx.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE).edit().putString("snapshot", snap.toString()).commit()
        RemindService.maybeNotify(ctx)
        assertNotNull(Shadows.shadowOf(nm).getNotification(0x1e1f))
    }
}
