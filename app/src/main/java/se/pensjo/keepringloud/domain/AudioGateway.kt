package se.pensjo.keepringloud.domain

interface AudioGateway {
    fun getRingVolume(): Int

    fun getMaxRingVolume(): Int

    fun setRingVolume(volume: Int)
}
