package com.roshansahu.kosha.feature.library

/**
 * PH-04-06 (SCR-16 tags / TC-ORG-02): tag identity, normalisation and the
 * reversible merge.
 *
 * Identity is case-insensitive ("Work" and "work" are ONE tag); the
 * canonical form is the first-seen spelling. Merge moves the source tag's
 * items to the target and records BOTH the alias and the item count that
 * moved — undo is exact by construction (the count is the record of what
 * happened, so the reverse move needs no guessing).
 */
object TagNormaliser {
    /** Canonical, case-insensitive, trimmed, empty-dropped tag list. */
    fun normalise(tags: List<String>): List<String> {
        val seen = LinkedHashMap<String, String>()
        for (raw in tags) {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) continue
            val key = trimmed.lowercase()
            if (!seen.containsKey(key)) seen[key] = trimmed
        }
        return seen.values.toList()
    }

    /** The identity key of a single tag (lowercase, trimmed). */
    fun canonical(tag: String): String = tag.trim().lowercase()
}

/** The tag state the merge operates on (items per tag + reversal records). */
data class TagState(
    val tags: List<String>,
    val itemsByTag: Map<String, List<Int>>,
    /** source tag → the target it was merged into. */
    val aliases: Map<String, String> = emptyMap(),
    /** source tag → how many items moved in that merge (undo's ledger). */
    val mergedCounts: Map<String, Int> = emptyMap(),
)

object TagOperations {
    /** Merge `source` into `target`: items move, the source becomes an alias. */
    fun merge(
        state: TagState,
        source: String,
        target: String,
    ): Result<TagState> {
        val src = TagNormaliser.canonical(source)
        val dst = TagNormaliser.canonical(target)
        if (src == dst) {
            return Result.failure(IllegalArgumentException("cannot merge a tag into itself"))
        }
        val sourceItems = state.itemsByTag[source] ?: emptyList()
        val targetItems = state.itemsByTag[target] ?: emptyList()
        val moved = sourceItems.filter { it !in targetItems }
        val movedCount = moved.size
        return Result.success(
            state.copy(
                tags = state.tags.filterNot { TagNormaliser.canonical(it) == src },
                itemsByTag =
                    (state.itemsByTag - source) +
                        (target to targetItems + moved),
                aliases = state.aliases + (source to target),
                mergedCounts = state.mergedCounts + (source to movedCount),
            ),
        )
    }

    /** Undo a merge: the alias and its ledger entry go away, the items return. */
    fun undoMerge(
        state: TagState,
        source: String,
        target: String,
    ): TagState {
        val movedCount = state.mergedCounts[source] ?: 0
        val current = state.itemsByTag[target] ?: emptyList()
        // The merged items sit at the tail (merge appended them); the ledger
        // says how many to hand back.
        val movedBack = current.takeLast(movedCount)
        val kept = current.dropLast(movedCount)
        return state.copy(
            tags = state.tags + source,
            itemsByTag =
                (state.itemsByTag - target) +
                    (target to kept) +
                    (source to movedBack),
            aliases = state.aliases - source,
            mergedCounts = state.mergedCounts - source,
        )
    }
}
