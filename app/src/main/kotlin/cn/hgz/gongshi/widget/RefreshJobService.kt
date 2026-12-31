package cn.hgz.gongshi.widget

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import cn.hgz.gongshi.FolderStore
import cn.hgz.gongshi.data.GongshiDatabase
import cn.hgz.gongshi.data.LedgerRepository
import kotlinx.coroutines.*

class RefreshJobService : JobService() {
    private var task: Job? = null
    override fun onStartJob(params: JobParameters?): Boolean {
        WidgetStore.ensureToday(this)
        WidgetProvider.refreshAll(this)
        try { RemindService.maybeNotify(this) } catch (_: Throwable) {}
        val store = FolderStore(this)
        if (!store.needsBackup()) return false
        task = CoroutineScope(Dispatchers.Main).launch {
            val failed = withContext(Dispatchers.IO) {
                runCatching {
                    val repo = LedgerRepository(GongshiDatabase.get(application))
                    store.sync({ runBlocking { repo.exportJson() } }, backupOnly = true)
                }.isFailure
            }
            jobFinished(params, failed)
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean { task?.cancel(); return true }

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
