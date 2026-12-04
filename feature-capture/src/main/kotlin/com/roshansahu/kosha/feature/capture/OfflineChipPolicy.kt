package com.roshansahu.kosha.feature.capture

/**
 * PH-05-08 (CL-40 / O-01 / TC-CAP-08): the offline chip's visibility.
 * Shown (and dismissible) only when there is no network AND a metadata
 * fetch was attempted and failed; not shown when nothing is broken;
 * never shown while fetch is disabled in settings.
 */
data class OfflineChip(
    val visible: Boolean,
    val dismissible: Boolean = true,
    val message: String = "",
) {
    /** The user's swipe/tap on the chip clears it for the session. */
    fun dismissed(): OfflineChip = OfflineChip(visible = false, dismissible = false, message = message)
}

object OfflineChipPolicy {
    private const val MESSAGE = "Offline — showing your saved items"

    fun evaluate(
        networkAvailable: Boolean,
        fetchAttempted: Boolean,
        fetchFailed: Boolean,
        fetchDisabled: Boolean = false,
    ): OfflineChip =
        when {
            fetchDisabled || networkAvailable || !fetchAttempted || !fetchFailed -> OfflineChip(visible = false)
            else -> OfflineChip(visible = true, dismissible = true, message = MESSAGE)
        }

    /** TC-CAP-08's UI leg: the fetch engine's UNAVAILABLE maps to the chip. */
    fun fromEngineResult(
        result: FetchOutcome,
        networkAvailable: Boolean,
        fetchAttempted: Boolean,
    ): OfflineChip =
        evaluate(
            networkAvailable = networkAvailable,
            fetchAttempted = fetchAttempted,
            fetchFailed = result == FetchOutcome.UNAVAILABLE,
        )
}
