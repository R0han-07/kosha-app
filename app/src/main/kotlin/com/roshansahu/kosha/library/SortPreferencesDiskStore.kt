package com.roshansahu.kosha.library

import android.content.Context
import androidx.core.content.edit
import com.roshansahu.kosha.feature.library.SortChoice
import com.roshansahu.kosha.feature.library.SortCollection
import com.roshansahu.kosha.feature.library.SortPreferencesStore

/**
 * V5 (CF-25 AC): the production sort store — SharedPreferences-backed
 * (the repo's established idiom; see OnboardingStateStore), keyed per
 * [SortCollection] so each collection keeps its own sort across
 * restarts. Values are plain strings/booleans; a missing key = null =
 * the default sort.
 */
class SortPreferencesDiskStore(
    private val context: Context,
) : SortPreferencesStore {
    private val prefs by lazy { context.getSharedPreferences("kosha_sort", Context.MODE_PRIVATE) }

    override fun save(
        collection: SortCollection,
        choice: SortChoice,
    ) {
        prefs.edit {
            putString(fieldKey(collection), choice.field)
            putBoolean(ascKey(collection), choice.ascending)
            putBoolean(pinnedKey(collection), choice.pinnedFirst)
        }
    }

    override fun load(collection: SortCollection): SortChoice? {
        val field = prefs.getString(fieldKey(collection), null) ?: return null
        return SortChoice(
            field = field,
            ascending = prefs.getBoolean(ascKey(collection), true),
            pinnedFirst = prefs.getBoolean(pinnedKey(collection), false),
        )
    }

    private fun fieldKey(c: SortCollection) = "field_${c.name}"

    private fun ascKey(c: SortCollection) = "asc_${c.name}"

    private fun pinnedKey(c: SortCollection) = "pinned_${c.name}"
}
