package com.roshansahu.kosha.feature.library

/**
 * PH-04-10 (CF-36 / TC-DATA-03): the app-level undo repository.
 *
 * A destructive action registers its COMPENSATING write with a label the
 * Snackbar shows. The repository holds ONE live action (the single 5 s
 * Snackbar slot): undo runs the compensating write and clears the slot; a
 * newer action replaces the older one (the older's undo is gone for good —
 * one Snackbar, one undo). The window is exactly [UNDO_WINDOW_MS]; expiry
 * clears the slot so a later undo does nothing.
 */
enum class DestructiveKind { TRASH, DELETE, BATCH, RULE_APPLICATION, TAG_MERGE }

data class UndoRecord(
    val label: String,
    val kind: DestructiveKind,
    val registeredAt: Long,
)

data class UndoOutcome(
    val label: String,
    val kind: DestructiveKind,
)

class UndoRepository(
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private var slot: Pair<UndoRecord, () -> Unit>? = null

    var undoWindowMs: Long = UNDO_WINDOW_MS

    fun hasLiveAction(): Boolean = slot != null && !expired()

    fun register(
        label: String,
        compensating: () -> Unit,
        kind: DestructiveKind = DestructiveKind.TRASH,
    ) {
        slot = UndoRecord(label, kind, clock()) to compensating
    }

    fun undo(): UndoOutcome? {
        // Expired or absent slot: clear it and undo nothing.
        if (slot == null || expired()) {
            slot = null
            return null
        }
        val current = slot!!
        slot = null
        current.second()
        return UndoOutcome(label = current.first.label, kind = current.first.kind)
    }

    private fun expired(): Boolean = clock() - (slot?.first?.registeredAt ?: 0L) >= undoWindowMs

    companion object {
        /** CF-36 AC: undo available for 5 s. */
        const val UNDO_WINDOW_MS = 5_000L
    }
}
