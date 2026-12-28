package cn.hgz.gongshi

import android.app.Application
import cn.hgz.gongshi.widget.RefreshJobService
import cn.hgz.gongshi.widget.RefreshReceiver
import cn.hgz.gongshi.widget.RemindService

class GongshiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Only a cold process start reaches here: clean legacy data marked in the previous session.
        LegacyMigration.cleanupIfPending(this)
        try {
            RefreshReceiver.scheduleMidnight(this)
            RefreshJobService.ensureScheduled(this)
            RemindService.ensureChannel(this)
        } catch (_: Throwable) {}
    }
}
