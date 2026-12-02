package com.roshansahu.kosha.core.database

/**
 * PH-03-06 (ARCHITECTURE.md §6.3): the locker interceptor at the
 * repository boundary. No repository method may return the body of a
 * locked item without an open locker session — the check lives here,
 * not in the UI (FR-SEC-06, CL-21). `sessionOpen` is supplied by the
 * caller from `LockerManager`'s session state; the interceptor never
 * touches credentials.
 *
 * The reflective coverage of repository methods (TC-SEC-22) is pinned
 * by [LockerInterceptorReflectiveTest].
 */
open class LockerInterceptor {
    /**
     * Intercept one entity: unlocked items and open sessions pass
     * through; a locked item under a closed session yields a
     * [LockedItemReference] — masked title, body withheld. Open for the
     * TC-SEC-22 recording double.
     */
    open fun intercept(
        entity: NoteEntity,
        sessionOpen: Boolean,
    ): InterceptionResult {
        if (!entity.isLocked || sessionOpen) return InterceptionResult.Passthrough(entity)
        return InterceptionResult.Locked(entity.toLockedReference())
    }

    /** Intercept a whole list, preserving order. */
    open fun interceptAll(
        entities: List<NoteEntity>,
        sessionOpen: Boolean,
    ): List<InterceptionResult> = entities.map { intercept(it, sessionOpen) }
}

/** The two outcomes of interception. */
sealed interface InterceptionResult {
    /** Unlocked, or the locker session is open — the entity itself. */
    data class Passthrough(
        val entity: NoteEntity,
    ) : InterceptionResult

    /** Locked with a closed session — masked title, body withheld. */
    data class Locked(
        val reference: LockedItemReference,
    ) : InterceptionResult
}

/**
 * What the UI receives for a locked item with no open session
 * (ARCHITECTURE.md diagram A-5): the masked title and the id for the
 * SCR-22 unlock prompt; the body is never included.
 */
data class LockedItemReference(
    val id: Long,
    val maskedTitle: String,
    val body: String = "",
)

private fun NoteEntity.toLockedReference() =
    LockedItemReference(
        id = id,
        maskedTitle = MASKED_TITLE,
    )

/** The masked title shown for locked items (SECURITY.md §4 Item Lock row). */
private const val MASKED_TITLE = "Locked note"
