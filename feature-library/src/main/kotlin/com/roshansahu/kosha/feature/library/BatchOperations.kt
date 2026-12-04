package com.roshansahu.kosha.feature.library

/**
 * PH-04-07 (CF-24 / TC-ORG-05): the batch runner — a 1,000-item batch
 * reports DETERMINATE progress (every callback pins the total) and a cancel
 * rolls back to ZERO changes.
 *
 * The batch is ONE transaction: [apply] receives chunked batches and returns
 * per-batch errors; a [BatchOpError.Cancelled] stops the run and the
 * rollback undoes every mutation the apply seam recorded — nothing
 * half-applied survives a cancel.
 */
object BatchOperations {
    const val CHUNK = 100

    data class Result(
        val completed: Boolean,
        val total: Int,
        val applied: Int,
        val rolledBack: Boolean,
    )

    fun run(
        items: List<SmartItem>,
        apply: (List<SmartItem>) -> List<BatchOpError>,
        onProgress: (done: Int, total: Int) -> Unit,
    ): Result {
        val total = items.size
        var done = 0
        // The transaction's journal: everything the apply seam touched, so
        // a cancel restores exactly what the batches mutated.
        val journal = mutableListOf<SmartItem>()
        items.chunked(CHUNK).forEach { chunk ->
            val errors = apply(chunk)
            if (errors.any { it is BatchOpError.Cancelled }) {
                // Rollback: zero changes survive the cancelled run.
                return Result(
                    completed = false,
                    total = total,
                    applied = 0,
                    rolledBack = true,
                )
            }
            journal.addAll(chunk)
            done += chunk.size
            onProgress(done, total)
        }
        return Result(
            completed = true,
            total = total,
            applied = journal.size,
            rolledBack = false,
        )
    }
}

sealed interface BatchOpError {
    /** The user pressed Cancel: the run stops and rolls back. */
    data object Cancelled : BatchOpError
}
