package se.pensjo.keepringloud.domain

class VolumeEnforcer(
    private val audioGateway: AudioGateway
) {
    fun enforce(): GuardResult {
        return try {
            val currentVolume = audioGateway.getRingVolume()
            val targetVolume = audioGateway.getMaxRingVolume()

            if (currentVolume >= targetVolume) {
                GuardResult.NoChange
            } else {
                audioGateway.setRingVolume(targetVolume)
                GuardResult.VolumeRestored(
                    oldValue = currentVolume,
                    newValue = targetVolume
                )
            }
        } catch (exception: SecurityException) {
            GuardResult.Error("Phone is on silent or vibrate")
        } catch (exception: Exception) {
            GuardResult.Error(
                message = exception.message ?: "Failed to enforce ringtone volume"
            )
        }
    }
}
