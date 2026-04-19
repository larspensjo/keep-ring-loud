package se.pensjo.keepringloud.data

data class AppSettings(
    val enabled: Boolean = false,
    val lastRunAtEpochMillis: Long? = null,
    val lastActionCode: String? = null
) {
    companion object {
        const val ACTION_RESTORED = "restored"
        const val ACTION_NO_CHANGE = "no_change"
        const val ACTION_ERROR = "error"
    }
}
