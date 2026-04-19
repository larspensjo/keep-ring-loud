package se.pensjo.keepringloud.domain

import android.content.Context
import android.media.AudioManager

class AndroidAudioGateway(context: Context) : AudioGateway {
    private val audioManager: AudioManager =
        requireNotNull(context.getSystemService(AudioManager::class.java)) {
            "AudioManager is unavailable"
        }

    override fun getRingVolume(): Int {
        return audioManager.getStreamVolume(AudioManager.STREAM_RING)
    }

    override fun getMaxRingVolume(): Int {
        return audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
    }

    override fun setRingVolume(volume: Int) {
        audioManager.setStreamVolume(AudioManager.STREAM_RING, volume, 0)
    }
}
