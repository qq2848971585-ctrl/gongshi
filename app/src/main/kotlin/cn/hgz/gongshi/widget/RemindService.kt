package cn.hgz.gongshi.widget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import cn.hgz.gongshi.MainActivity
import cn.hgz.gongshi.R
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** Local missing-record reminder (same rules/channel/notification wording as 5.25). */
object RemindService {
    private const val CH = "gongshi_remind_v2"
    private const val OLD_CH = "gongshi_remind"
    private const val NID = 0x1e1f
    private const val PREF = "gongshi_remind"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        try { nm.deleteNotificationChannel(OLD_CH) } catch (_: Exception) {}
        val ch = NotificationChannel(CH, "断记提醒", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "连续几天没记工时提醒记录，每天最多提醒一次"
            enableVibration(true)
            setShowBadge(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(ch)
    }

    private fun daysBetween(a: String, b: String): Int {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val diff = fmt.parse(b)!!.time - fmt.parse(a)!!.time
            Math.round(diff / 86_400_000.0).toInt()
        } catch (_: Exception) { 0 }
    }

    fun maybeNotify(context: Context) {
        val snap = WidgetStore.snapshotForToday(context) ?: return
        val remind = snap.optJSONObject("remind") ?: JSONObject()
        if (!remind.optBoolean("enabled", true)) return
        val gap = remind.optDouble("gap", 3.0).toInt()
        if (gap <= 0) return
        val lastRec = snap.optString("lastRec", "")
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val todayH = snap.optDouble("todayH", 0.0)
        if (todayH > 0.0) return
        val days = if (lastRec.length == 10) daysBetween(lastRec, today) else gap
        if (days < gap) return
        var msg = "上次记录是 $days 天前"
        try {
            val parts = lastRec.split("-")
            val cal = Calendar.getInstance()
            cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            val fmt = SimpleDateFormat("M 月 d 日", Locale.CHINA)
            msg = "上次记录 " + fmt.format(cal.time)
        } catch (_: Exception) {}
        notify(context, days, msg)
    }

    private fun notify(context: Context, days: Int, msg: String) {
        ensureChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (prefs.getString("lastDay", "") == today) return
        if (Build.VERSION.SDK_INT >= 24 && !nm.areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        var piFlags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= 23) piFlags = piFlags or PendingIntent.FLAG_IMMUTABLE
        val pi = PendingIntent.getActivity(context, 91, intent, piFlags)

        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, CH)
        else @Suppress("DEPRECATION") Notification.Builder(context)

        val title = "$days 天没记工时了"
        val text = "$msg，今天干了几个小时？"
        builder.setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setColor(0xFFF97316.toInt())
            .setCategory(Notification.CATEGORY_REMINDER)
            .setPriority(Notification.PRIORITY_HIGH)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setDefaults(Notification.DEFAULT_ALL)
            .setShowWhen(true)
            .setStyle(Notification.BigTextStyle().bigText(text))
        try {
            @Suppress("DEPRECATION")
            nm.notify(NID, builder.build())
            prefs.edit().putString("lastDay", today).apply()
        } catch (_: Exception) {}
    }

    /** Request POST_NOTIFICATIONS once on Android 13+, otherwise prompt system settings if off. */
    fun askNotifyPermission(activity: android.app.Activity, launcher: ((String) -> Unit)?) {
        ensureChannel(activity)
        if (Build.VERSION.SDK_INT >= 33) {
            if (activity.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == android.content.pm.PackageManager.PERMISSION_GRANTED) return
            val prefs = activity.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            if (prefs.getBoolean("askedNotifyPerm", false)) {
                openNotifySettings(activity)
                return
            }
            prefs.edit().putBoolean("askedNotifyPerm", true).apply()
            if (launcher != null) launcher("android.permission.POST_NOTIFICATIONS")
        } else if (Build.VERSION.SDK_INT >= 24) {
            val nm = activity.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (!nm.areNotificationsEnabled()) openNotifySettings(activity)
        }
    }

    fun openNotifySettings(context: Context) {
        try {
            val intent = if (Build.VERSION.SDK_INT >= 26) {
                Intent("android.settings.APP_NOTIFICATION_SETTINGS").apply {
                    putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
                }
            } else {
                Intent("android.settings.APPLICATION_DETAILS_SETTINGS").apply {
                    data = android.net.Uri.parse("package:${context.packageName}")
                }
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent("android.settings.APPLICATION_DETAILS_SETTINGS").apply {
                    data = android.net.Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }
}
