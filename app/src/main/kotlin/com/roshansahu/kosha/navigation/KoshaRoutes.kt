package com.roshansahu.kosha.navigation

/**
 * The 44 navigation destinations (PH-00-06; docs/SCREENS.md §2 registry,
 * SCR-01..SCR-44). No screen content yet: the NavHost wires these as
 * declared objects so TC-NAV-09 ("exactly 44, no premium/dev destination")
 * can be enforced before any UI exists.
 *
 * No premium or developer route exists in this product (explicit
 * non-feature, SPEC.md); a future route must extend this object, never
 * a hardcoded string in a composable.
 */
data class KoshaRoute(
    /** docs/SCREENS.md registry id, e.g. SCR-05. */
    val id: String,
    /** Navigation path; stable, lowercase, slash-prefixed. */
    val path: String,
    /** Human name for logs and diagnostics. */
    val label: String,
)

object KoshaRoutes {
    val SCR_01_SPLASH = KoshaRoute("SCR-01", "/splash", "Splash / gate")
    val SCR_02_ONBOARDING_VALUE = KoshaRoute("SCR-02", "/onboarding/value", "Onboarding — value")
    val SCR_03_ONBOARDING_PRIVACY = KoshaRoute("SCR-03", "/onboarding/privacy", "Onboarding — privacy & data-safety")
    val SCR_04_DRAWER = KoshaRoute("SCR-04", "/drawer", "Navigation drawer")
    val SCR_05_LIBRARY = KoshaRoute("SCR-05", "/library", "Library (home)")
    val SCR_06_FOLDER_CONTENTS = KoshaRoute("SCR-06", "/folder/{folderId}", "Folder contents")
    val SCR_07_SEARCH = KoshaRoute("SCR-07", "/search", "Search")
    val SCR_08_ITEM_DETAIL_LINK = KoshaRoute("SCR-08", "/item/link/{itemId}", "Item detail — link")
    val SCR_09_TRASH = KoshaRoute("SCR-09", "/trash", "Trash")
    val SCR_10_EDITOR = KoshaRoute("SCR-10", "/editor/{itemId}", "Editor")
    val SCR_11_PDF_VIEWER = KoshaRoute("SCR-11", "/viewer/pdf/{itemId}", "PDF viewer & annotator")
    val SCR_12_EPUB_READER = KoshaRoute("SCR-12", "/reader/epub/{itemId}", "EPUB reader")
    val SCR_13_VAULT_BROWSER = KoshaRoute("SCR-13", "/vault", "Vault browser")
    val SCR_14_IMPORT = KoshaRoute("SCR-14", "/import", "Import")
    val SCR_15_FILE_READER = KoshaRoute("SCR-15", "/reader/file/{itemId}", "File reader")
    val SCR_16_TAG_MANAGER = KoshaRoute("SCR-16", "/tags", "Tag manager")
    val SCR_17_SETTINGS_HUB = KoshaRoute("SCR-17", "/settings", "Settings hub")
    val SCR_18_SETTINGS_SECURITY = KoshaRoute("SCR-18", "/settings/security", "Settings — Security & lockers")
    val SCR_19_VERSION_HISTORY = KoshaRoute("SCR-19", "/item/{itemId}/history", "Version history")
    val SCR_20_REMINDER_PICKER = KoshaRoute("SCR-20", "/reminder", "Reminder picker")
    val SCR_21_CREDENTIAL_GATE = KoshaRoute("SCR-21", "/gate/credential", "Credential gate / setup")
    val SCR_22_ITEM_UNLOCK = KoshaRoute("SCR-22", "/item/unlock", "Item unlock prompt")
    val SCR_23_HIDDEN_VAULT = KoshaRoute("SCR-23", "/vault/hidden", "Hidden vault")
    val SCR_24_AUTO_RULES = KoshaRoute("SCR-24", "/settings/auto-rules", "Auto-organisation rules")
    val SCR_25_ABOUT = KoshaRoute("SCR-25", "/about", "About, licences, privacy")
    val SCR_26_TEMPLATES = KoshaRoute("SCR-26", "/templates", "Templates")
    val SCR_27_WIDGET_CONFIG = KoshaRoute("SCR-27", "/widget-config", "Widget configuration")
    val SCR_28_TOOLS_HUB = KoshaRoute("SCR-28", "/tools", "Tools hub")
    val SCR_29_CODEC_TOOL = KoshaRoute("SCR-29", "/tools/codec", "Codec tool")
    val SCR_30_SHARE_TARGET = KoshaRoute("SCR-30", "/share-target", "Share-target resolution")
    val SCR_31_QUICK_CAPTURE = KoshaRoute("SCR-31", "/quick-capture", "Quick capture")
    val SCR_32_EXPORT_SHEET = KoshaRoute("SCR-32", "/export", "Export sheet")
    val SCR_33_BACKUP_RESTORE = KoshaRoute("SCR-33", "/backup", "Backup & restore")
    val SCR_34_IMAGE_VIEWER = KoshaRoute("SCR-34", "/viewer/image/{itemId}", "Image viewer")
    val SCR_35_COLLECTION = KoshaRoute("SCR-35", "/collection/{type}", "Collection screen")
    val SCR_36_FILTER_SHEET = KoshaRoute("SCR-36", "/filter", "Filter sheet")
    val SCR_37_SORT_SHEET = KoshaRoute("SCR-37", "/sort", "Sort sheet")
    val SCR_38_MOVE_TO_FOLDER = KoshaRoute("SCR-38", "/move-to-folder", "Move-to-folder sheet")
    val SCR_39_NOTIFICATIONS_SETTINGS = KoshaRoute("SCR-39", "/settings/notifications", "Notifications settings")
    val SCR_40_STORAGE_PANEL = KoshaRoute("SCR-40", "/settings/storage", "Storage & data panel")
    val SCR_41_DIAGNOSTICS = KoshaRoute("SCR-41", "/diagnostics", "Diagnostics")
    val SCR_42_SEARCH_HELP = KoshaRoute("SCR-42", "/search/help", "Search help sheet")
    val SCR_43_BIOMETRIC_PROMPT = KoshaRoute("SCR-43", "/biometric", "Biometric prompt host")
    val SCR_44_GLOBAL_ERROR = KoshaRoute("SCR-44", "/error", "Global error / not-found recovery")

    /** All 44 destinations, registry order. TC-NAV-09 asserts the size. */
    val ALL: List<KoshaRoute> =
        listOf(
            SCR_01_SPLASH,
            SCR_02_ONBOARDING_VALUE,
            SCR_03_ONBOARDING_PRIVACY,
            SCR_04_DRAWER,
            SCR_05_LIBRARY,
            SCR_06_FOLDER_CONTENTS,
            SCR_07_SEARCH,
            SCR_08_ITEM_DETAIL_LINK,
            SCR_09_TRASH,
            SCR_10_EDITOR,
            SCR_11_PDF_VIEWER,
            SCR_12_EPUB_READER,
            SCR_13_VAULT_BROWSER,
            SCR_14_IMPORT,
            SCR_15_FILE_READER,
            SCR_16_TAG_MANAGER,
            SCR_17_SETTINGS_HUB,
            SCR_18_SETTINGS_SECURITY,
            SCR_19_VERSION_HISTORY,
            SCR_20_REMINDER_PICKER,
            SCR_21_CREDENTIAL_GATE,
            SCR_22_ITEM_UNLOCK,
            SCR_23_HIDDEN_VAULT,
            SCR_24_AUTO_RULES,
            SCR_25_ABOUT,
            SCR_26_TEMPLATES,
            SCR_27_WIDGET_CONFIG,
            SCR_28_TOOLS_HUB,
            SCR_29_CODEC_TOOL,
            SCR_30_SHARE_TARGET,
            SCR_31_QUICK_CAPTURE,
            SCR_32_EXPORT_SHEET,
            SCR_33_BACKUP_RESTORE,
            SCR_34_IMAGE_VIEWER,
            SCR_35_COLLECTION,
            SCR_36_FILTER_SHEET,
            SCR_37_SORT_SHEET,
            SCR_38_MOVE_TO_FOLDER,
            SCR_39_NOTIFICATIONS_SETTINGS,
            SCR_40_STORAGE_PANEL,
            SCR_41_DIAGNOSTICS,
            SCR_42_SEARCH_HELP,
            SCR_43_BIOMETRIC_PROMPT,
            SCR_44_GLOBAL_ERROR,
        )
}
