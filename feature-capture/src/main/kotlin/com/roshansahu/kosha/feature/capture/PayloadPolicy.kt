package com.roshansahu.kosha.feature.capture

/**
 * PH-05-02 (CL-13 / TC-CAP-04): large payload handling — the size bands.
 * 0 → ERR-CAP-EMPTY; 1 B–100 MB save direct; 100 MB–1 GB confirm naming
 * the size; > 1 GB refuse ERR-CAP-HUGE; text > 2 MB truncate with
 * ERR-CAP-LARGE.
 */
enum class PayloadDecision {
    REJECT_ERR_CAP_EMPTY,
    SAVE_DIRECT,
    CONFIRM_SIZE,
    REJECT_ERR_CAP_HUGE,
    TRUNCATE_ERR_CAP_LARGE,
}

object PayloadPolicy {
    private const val MB = 1024L * 1024
    private const val HUNDRED_MB = 100L * MB
    private const val ONE_GB = 1024L * MB
    private const val TWO_MB_TEXT = 2L * MB

    fun decide(bytes: Long): PayloadDecision =
        when {
            bytes == 0L -> PayloadDecision.REJECT_ERR_CAP_EMPTY
            bytes <= HUNDRED_MB -> PayloadDecision.SAVE_DIRECT
            bytes <= ONE_GB -> PayloadDecision.CONFIRM_SIZE
            else -> PayloadDecision.REJECT_ERR_CAP_HUGE
        }

    fun decideText(chars: Long): PayloadDecision =
        if (chars > TWO_MB_TEXT) PayloadDecision.TRUNCATE_ERR_CAP_LARGE else PayloadDecision.SAVE_DIRECT
}
