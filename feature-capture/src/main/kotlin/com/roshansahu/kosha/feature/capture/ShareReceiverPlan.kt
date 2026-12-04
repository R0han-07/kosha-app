package com.roshansahu.kosha.feature.capture

/**
 * PH-05-01 (TC-CAP-01/03): the receiver's save plan — ShareReceiver is
 * a transparent silent-save host (API.md 4.1): classification decides
 * the items, files are copied with a digest while the source is left
 * untouched, and nothing opens the main-activity UI.
 */
enum class SaveMode { SILENT, CONFIRM, REJECT }

data class FileLeg(
    val copy: String,
    val digest: String,
    val source: String,
)

data class ShareReceiverPlan(
    val mode: SaveMode,
    val items: List<ClassifiedItem> = emptyList(),
    val fileLeg: FileLeg? = null,
    val fetchUrls: List<String>? = null,
    val reject: RejectReason? = null,
)

object ShareReceiverPlanner {
    fun forText(text: String?): ShareReceiverPlan {
        val cls = IntentClassifier.classify(ShareInput(text = text))
        val reject = cls.reject
        if (reject != null) return ShareReceiverPlan(mode = SaveMode.REJECT, reject = reject)
        return ShareReceiverPlan(mode = SaveMode.SILENT, items = cls.items)
    }

    fun forStream(
        mime: String,
        bytes: Long,
    ): ShareReceiverPlan {
        val size = PayloadPolicy.decide(bytes)
        return when (size) {
            PayloadDecision.REJECT_ERR_CAP_EMPTY ->
                ShareReceiverPlan(mode = SaveMode.REJECT, reject = RejectReason.ERR_CAP_EMPTY)
            PayloadDecision.REJECT_ERR_CAP_HUGE ->
                ShareReceiverPlan(mode = SaveMode.REJECT, reject = RejectReason.ERR_CAP_HUGE)
            PayloadDecision.CONFIRM_SIZE ->
                ShareReceiverPlan(
                    mode = SaveMode.CONFIRM,
                    items = IntentClassifier.classify(ShareInput(streamMime = mime)).items,
                    fileLeg = FileLeg("copy", "sha-256", "untouched"),
                )
            else ->
                ShareReceiverPlan(
                    mode = SaveMode.SILENT,
                    items = IntentClassifier.classify(ShareInput(streamMime = mime)).items,
                    fileLeg = FileLeg("copy", "sha-256", "untouched"),
                )
        }
    }
}
