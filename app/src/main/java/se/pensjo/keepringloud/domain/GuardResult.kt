package se.pensjo.keepringloud.domain

sealed class GuardResult {
    data object NoChange : GuardResult()

    data class VolumeRestored(
        val oldValue: Int,
        val newValue: Int
    ) : GuardResult()

    data class Error(
        val message: String
    ) : GuardResult()
}
