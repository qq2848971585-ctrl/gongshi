package cn.hgz.gongshi.widget

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context

class RefreshJobService : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        WidgetStore.ensureToday(this)
        WidgetProvider.refreshAll(this)
        try { RemindService.maybeNotify(this) } catch (_: Throwable) {}
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean = false

    companion object {
        private const val JOB_ID = 0x1e1e

        fun ensureScheduled(context: Context) {
            val js = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            if (js.getPendingJob(JOB_ID) != null) return
            val job = JobInfo.Builder(JOB_ID, ComponentName(context, RefreshJobService::class.java))
                .setPeriodic(3_600_000L)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_NONE)
                .setPersisted(true)
                .build()
            try { js.schedule(job) } catch (_: Exception) {}
        }
    }
}
