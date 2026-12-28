package cn.hgz.gongshi.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

class RefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // Always re-arm the next midnight alarm, including after a TICK.
        scheduleMidnight(context)
        WidgetStore.ensureToday(context)
        WidgetProvider.refreshAll(context)
        try { RemindService.maybeNotify(context) } catch (_: Throwable) {}
    }

    companion object {
        const val ACTION_TICK = "cn.hgz.gongshi.widget.TICK"

        fun scheduleMidnight(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 5)
            cal.set(Calendar.MILLISECOND, 0)
            val intent = Intent(context, RefreshReceiver::class.java).setAction(ACTION_TICK)
            var flags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= 23) flags = flags or PendingIntent.FLAG_IMMUTABLE
            val pi = PendingIntent.getBroadcast(context, 41, intent, flags)
            try {
                // API 24+: one-shot wakeup alarm allowed while idle (no exact-alarm permission needed);
                // each delivery re-arms the next midnight in onReceive().
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } catch (_: Exception) {
                try { am.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi) } catch (_: Exception) {}
            }
        }
    }
}
