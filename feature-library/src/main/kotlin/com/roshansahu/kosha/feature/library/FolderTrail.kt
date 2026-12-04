package com.roshansahu.kosha.feature.library

/**
 * PH-04-05 (SCR-06's breadcrumb, TC-ORG-01's navigation leg): the folder
 * path as the navigation primitive. Push appends (deeper), pop drops the
 * last segment (back). Moving is refused exactly when the destination is
 * the source itself or a descendant of it (a cycle would orphan the
 * subtree).
 */
object FolderTrail {
    fun segments(path: List<String>): List<String> = path

    fun push(
        path: List<String>,
        name: String,
    ): List<String> = path + name

    fun pop(path: List<String>): List<String> = if (path.size <= 1) path else path.dropLast(1)

    /** Move validation: refuse self/descendant destinations (cycle). */
    fun validateMove(
        source: List<String>,
        destination: List<String>,
    ): Result<Unit> =
        if (destination.size >= source.size && destination.subList(0, source.size) == source) {
            Result.failure(IllegalArgumentException("cannot move a folder into itself or its descendant"))
        } else {
            Result.success(Unit)
        }
}
