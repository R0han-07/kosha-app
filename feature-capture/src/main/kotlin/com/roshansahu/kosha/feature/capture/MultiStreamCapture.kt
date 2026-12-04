package com.roshansahu.kosha.feature.capture

/**
 * PH-05-02 (CF-08 / TC-CAP-05): a multi-file share is ATOMIC — one
 * failing stream creates ZERO items (and names the failing item).
 */
data class StreamOp(
    val mime: String,
    val bytes: Long,
    val fail: Boolean = false,
)

data class MultiStreamResult(
    val items: List<ClassifiedItem>,
    val failureName: String = "",
)

object MultiStreamCapture {
    fun persist(streams: List<StreamOp>): MultiStreamResult {
        // Validate EVERY stream before persisting any (all-or-nothing).
        val failing = streams.withIndex().firstOrNull { it.value.fail }
        if (failing != null) {
            val name = "stream #" + (failing.index + 1) + " (" + failing.value.mime + ")"
            return MultiStreamResult(items = emptyList(), failureName = name)
        }
        val items =
            streams.map {
                IntentClassifier.classify(ShareInput(streamMime = it.mime)).items.single()
            }
        return MultiStreamResult(items = items)
    }
}
