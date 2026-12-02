package io.appfactory.reefgauge.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.reefgauge.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore by preferencesDataStore(name = "reefgauge_prefs")

data class UserPreferences(
    val activeTankId: String = "",
    val useFahrenheit: Boolean = false,
    val useGallons: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val onboardingDismissed: Boolean = false,
    val hapticsEnabled: Boolean = true,
)

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.userPrefsDataStore)

    private val activeTankIdKey = stringPreferencesKey("active_tank_id")
    private val useFahrenheitKey = booleanPreferencesKey("use_fahrenheit")
    private val useGallonsKey = booleanPreferencesKey("use_gallons")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val dynamicColorKey = booleanPreferencesKey("dynamic_color")
    private val onboardingDismissedKey = booleanPreferencesKey("onboarding_dismissed")
    private val hapticsEnabledKey = booleanPreferencesKey("haptics_enabled")

    val preferences: Flow<UserPreferences> =
        dataStore.data.map { prefs ->
            UserPreferences(
                activeTankId = prefs[activeTankIdKey] ?: "",
                useFahrenheit = prefs[useFahrenheitKey] ?: false,
                useGallons = prefs[useGallonsKey] ?: false,
                themeMode =
                runCatching {
                    ThemeMode.valueOf(prefs[themeModeKey] ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM),
                dynamicColor = prefs[dynamicColorKey] ?: false,
                onboardingDismissed = prefs[onboardingDismissedKey] ?: false,
                hapticsEnabled = prefs[hapticsEnabledKey] ?: true,
            )
        }

    suspend fun current(): UserPreferences = preferences.first()

    suspend fun setActiveTankId(tankId: String) {
        dataStore.edit { it[activeTankIdKey] = tankId }
    }

    suspend fun setUseFahrenheit(enabled: Boolean) {
        dataStore.edit { it[useFahrenheitKey] = enabled }
    }

    suspend fun setUseGallons(enabled: Boolean) {
        dataStore.edit { it[useGallonsKey] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[themeModeKey] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[dynamicColorKey] = enabled }
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        dataStore.edit { it[onboardingDismissedKey] = dismissed }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[hapticsEnabledKey] = enabled }
    }
}
