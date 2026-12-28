package cn.hgz.gongshi.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class QuickAddReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val op = intent.getStringExtra(WidgetProvider.EXTRA_OP) ?: "add"
        val h = intent.getDoubleExtra(WidgetProvider.EXTRA_H, 0.0)
        if (h <= 0.0 && op != "set") return
        val date = WidgetProvider.today()
        WidgetStore.ensureToday(context)
        WidgetStore.addPending(context, op, date, h)
        WidgetStore.optimistic(context, op, date, h)
        WidgetProvider.refreshAll(context)
    }
}
