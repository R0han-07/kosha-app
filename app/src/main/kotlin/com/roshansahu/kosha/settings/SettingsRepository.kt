package com.roshansahu.kosha.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * CF-42 (SCR-17 / TC-SET-01): every setting round-trips through
 * DataStore — the hub's toggle model, persisted across process death by
 * construction (the store is the only source of truth). CF-41
 * (TC-SET-03): the theme choice is a setting like any other; the app
 * reads it as a Flow so a change repaints the mounted screens without
 * restarting the activity.
 */
private val Context.koshaSettings: DataStore<Preferences> by preferencesDataStore(name = "kosha_settings")

/** CF-41 (TC-SET-03): the three documented theme modes. */
enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM,
}

/**
 * The settings engine. [inMemory] is the JVM-test double with the same
 * semantics (persist = the map's only write path); the production
 * constructor binds the app's DataStore.
 */
interface SettingsRepository {
    /** CF-41: the theme mode as a hot flow (repaint without restart). */
    val themeMode: Flow<ThemeMode>

    /** CF-42: the hub's toggles as a hot flow. */
    val settings: Flow<Map<String, Boolean>>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setToggle(
        key: String,
        value: Boolean,
    )

    companion object {
        fun production(context: Context): SettingsRepository = DataStoreSettings(context.koshaSettings)

        /** JVM double: same contract, a plain map. */
        fun inMemory(): SettingsRepository = InMemory()
    }
}

private val THEME_KEY = stringPreferencesKey("theme_mode")
private const val TOGGLE_PREFIX = "toggle_"

internal class DataStoreSettings(
    private val store: DataStore<Preferences>,
) : SettingsRepository {
    override val themeMode: Flow<ThemeMode> =
        store.data.map { prefs ->
            when (prefs[THEME_KEY]) {
                "LIGHT" -> ThemeMode.LIGHT
                "DARK" -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
        }

    override val settings: Flow<Map<String, Boolean>> =
        store.data.map { prefs ->
            prefs
                .asMap()
                .keys
                .filter { it.name.startsWith(TOGGLE_PREFIX) }
                .associate { it.name.removePrefix(TOGGLE_PREFIX) to (prefs[it] as? Boolean ?: false) }
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[THEME_KEY] = mode.name }
    }

    override suspend fun setToggle(
        key: String,
        value: Boolean,
    ) {
        store.edit { it[booleanPreferencesKey(TOGGLE_PREFIX + key)] = value }
    }
}

internal class InMemory : SettingsRepository {
    private val map = mutableMapOf<String, Any>("theme_mode" to ThemeMode.SYSTEM)
    private val flows = mutableListOf<kotlinx.coroutines.flow.MutableStateFlow<Unit>>()

    private fun changed() = flows.forEach { it.value = Unit }

    @Suppress("UNCHECKED_CAST")
    override val themeMode: Flow<ThemeMode> =
        kotlinx.coroutines.flow.MutableStateFlow(map["theme_mode"] as ThemeMode)

    override val settings: Flow<Map<String, Boolean>> =
        kotlinx.coroutines.flow.MutableStateFlow(
            map.filterKeys { it != "theme_mode" }.entries.associate {
                it.key.removePrefix(TOGGLE_PREFIX) to (it.value as Boolean)
            },
        )

    override suspend fun setThemeMode(mode: ThemeMode) {
        map["theme_mode"] = mode
        changed()
        (themeMode as kotlinx.coroutines.flow.MutableStateFlow<ThemeMode>).value = mode
    }

    override suspend fun setToggle(
        key: String,
        value: Boolean,
    ) {
        map[TOGGLE_PREFIX + key] = value
        changed()
        (settings as kotlinx.coroutines.flow.MutableStateFlow<Map<String, Boolean>>).value =
            map
                .filterKeys { it != "theme_mode" && it.startsWith(TOGGLE_PREFIX) }
                .entries
                .associate { it.key.removePrefix(TOGGLE_PREFIX) to (it.value as Boolean) }
    }
}

/** Read-once helper for the app's theme bootstrap. */
suspend fun SettingsRepository.currentThemeMode(): ThemeMode = themeMode.first()
