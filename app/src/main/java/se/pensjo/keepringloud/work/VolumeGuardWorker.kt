package se.pensjo.keepringloud.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import se.pensjo.keepringloud.data.AppSettings
import se.pensjo.keepringloud.data.SettingsRepository
import se.pensjo.keepringloud.domain.AndroidAudioGateway
import se.pensjo.keepringloud.domain.VolumeEnforcer
import se.pensjo.keepringloud.domain.toActionCode

class VolumeGuardWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    private val settingsRepository = SettingsRepository(appContext)
    private val volumeEnforcer = VolumeEnforcer(AndroidAudioGateway(appContext))

    override suspend fun doWork(): Result {
        val runAtMillis = System.currentTimeMillis()

        return try {
            val settings = settingsRepository.settings.first()
            if (!settings.enabled) {
                Log.i(TAG, "Skipping periodic check because monitoring is disabled")
                return Result.success()
            }

            Log.i(TAG, "Starting periodic ring volume check")
            val result = volumeEnforcer.enforce()
            Log.i(TAG, "Periodic ring volume check result: $result")
            settingsRepository.updateRunStatus(
                lastRunAtEpochMillis = runAtMillis,
                lastActionCode = result.toActionCode()
            )
            Result.success()
        } catch (exception: Exception) {
            Log.e(TAG, "Periodic ring volume check failed", exception)
            runCatching {
                settingsRepository.updateRunStatus(
                    lastRunAtEpochMillis = runAtMillis,
                    lastActionCode = AppSettings.ACTION_ERROR
                )
            }.onFailure {
                Log.w(TAG, "Failed to persist periodic check error state", it)
            }
            // Periodic work should wait for the next scheduled interval, not trigger extra retries.
            Result.failure()
        }
    }

    companion object {
        private const val TAG = "VolumeGuardWorker"
    }
}
