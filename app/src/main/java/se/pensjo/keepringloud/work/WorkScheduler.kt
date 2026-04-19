package se.pensjo.keepringloud.work

import android.content.Context
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class WorkScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context)

    fun scheduleMonitoring() {
        Log.i(TAG, "Ensuring periodic monitoring is scheduled")
        // WorkManager periodic work cannot run more frequently than every 15 minutes.
        // No constraints is intentional: volume enforcement should run regardless of network or charging.
        val request = PeriodicWorkRequestBuilder<VolumeGuardWorker>(
            REPEAT_INTERVAL_MINUTES,
            TimeUnit.MINUTES
        ).build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelMonitoring() {
        Log.i(TAG, "Cancelling periodic monitoring")
        workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    companion object {
        private const val TAG = "WorkScheduler"
        private const val REPEAT_INTERVAL_MINUTES = 15L
        private const val UNIQUE_WORK_NAME = "ring_volume_guard"
    }
}
