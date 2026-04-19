package se.pensjo.keepringloud.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VolumeEnforcerTest {
    @Test
    fun enforce_restoresVolumeWhenCurrentVolumeIsBelowTarget() {
        val audioGateway = FakeAudioGateway(
            currentRingVolume = 2,
            maxRingVolume = 7
        )

        val result = VolumeEnforcer(audioGateway).enforce()

        assertEquals(
            GuardResult.VolumeRestored(
                oldValue = 2,
                newValue = 7
            ),
            result
        )
        assertEquals(7, audioGateway.lastSetRingVolume)
    }

    @Test
    fun enforce_returnsNoChangeWhenVolumeIsAlreadyAtTarget() {
        val audioGateway = FakeAudioGateway(
            currentRingVolume = 7,
            maxRingVolume = 7
        )

        val result = VolumeEnforcer(audioGateway).enforce()

        assertEquals(GuardResult.NoChange, result)
        assertNull(audioGateway.lastSetRingVolume)
    }

    @Test
    fun enforce_returnsErrorWhenGatewayThrows() {
        val audioGateway = FakeAudioGateway(
            currentRingVolume = 2,
            maxRingVolume = 7,
            exceptionToThrow = IllegalStateException("Audio service unavailable")
        )

        val result = VolumeEnforcer(audioGateway).enforce()

        assertEquals(
            GuardResult.Error("Audio service unavailable"),
            result
        )
        assertNull(audioGateway.lastSetRingVolume)
    }

    @Test
    fun enforce_returnsSilentModeMessageWhenGatewayThrowsSecurityException() {
        val audioGateway = FakeAudioGateway(
            currentRingVolume = 2,
            maxRingVolume = 7,
            exceptionToThrow = SecurityException("Notification policy access denied")
        )

        val result = VolumeEnforcer(audioGateway).enforce()

        assertEquals(
            GuardResult.Error("Phone is on silent or vibrate"),
            result
        )
        assertNull(audioGateway.lastSetRingVolume)
    }

    private class FakeAudioGateway(
        private val currentRingVolume: Int,
        private val maxRingVolume: Int,
        private val exceptionToThrow: Exception? = null
    ) : AudioGateway {
        var lastSetRingVolume: Int? = null
            private set

        override fun getRingVolume(): Int {
            throwIfConfigured()
            return currentRingVolume
        }

        override fun getMaxRingVolume(): Int {
            throwIfConfigured()
            return maxRingVolume
        }

        override fun setRingVolume(volume: Int) {
            throwIfConfigured()
            lastSetRingVolume = volume
        }

        private fun throwIfConfigured() {
            exceptionToThrow?.let { throw it }
        }
    }
}
