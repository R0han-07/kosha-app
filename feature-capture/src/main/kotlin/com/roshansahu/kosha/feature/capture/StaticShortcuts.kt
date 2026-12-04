package com.roshansahu.kosha.feature.capture

/**
 * PH-05-03 (CF-47 / TC-CAP-12): the 4 static shortcuts — new note, new
 * link, search, hidden vault. The vault shortcut routes through the App
 * Lock gate FIRST; the other three go straight to their destinations.
 */
enum class ShortcutDestination { QUICK_CAPTURE_NOTE, QUICK_CAPTURE_LINK, SEARCH, HIDDEN_VAULT }

data class StaticShortcut(
    val id: String,
    val destination: ShortcutDestination,
    val requiresLockFirst: Boolean = false,
)

object StaticShortcuts {
    val all: List<StaticShortcut> =
        listOf(
            StaticShortcut(id = "new_note", destination = ShortcutDestination.QUICK_CAPTURE_NOTE),
            StaticShortcut(id = "new_link", destination = ShortcutDestination.QUICK_CAPTURE_LINK),
            StaticShortcut(id = "search", destination = ShortcutDestination.SEARCH),
            StaticShortcut(
                id = "hidden_vault",
                destination = ShortcutDestination.HIDDEN_VAULT,
                requiresLockFirst = true,
            ),
        )
}
