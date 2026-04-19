package se.pensjo.keepringloud.domain

import se.pensjo.keepringloud.data.AppSettings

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

fun GuardResult.toActionCode(): String {
    return when (this) {
        is GuardResult.NoChange -> AppSettings.ACTION_NO_CHANGE
        is GuardResult.VolumeRestored -> AppSettings.ACTION_RESTORED
        is GuardResult.Error -> AppSettings.ACTION_ERROR
    }
}
