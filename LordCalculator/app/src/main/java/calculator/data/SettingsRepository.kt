package calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import calculator.calculator.AngleMode
import calculator.domain.AppSettings
import calculator.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "lord_calculator_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val ANGLE = stringPreferencesKey("angle_mode")
        val HAPTICS = booleanPreferencesKey("haptics")
        val SOUND = booleanPreferencesKey("button_sound")
        val PRECISION = intPreferencesKey("precision")
        val SCI_NOTATION = booleanPreferencesKey("scientific_notation")
        val GROUPING = booleanPreferencesKey("group_thousands")
        val SCI_PANEL = booleanPreferencesKey("scientific_panel")
        val HISTORY = booleanPreferencesKey("history_enabled")
    }

    val settings: Flow<AppSettings> = context.settingsStore.data.map { p ->
        val d = AppSettings()
        AppSettings(
            themeMode = enumOrDefault(p[Keys.THEME], d.themeMode),
            angleMode = enumOrDefault(p[Keys.ANGLE], d.angleMode),
            hapticsEnabled = p[Keys.HAPTICS] ?: d.hapticsEnabled,
            soundEnabled = p[Keys.SOUND] ?: d.soundEnabled,
            precision = (p[Keys.PRECISION] ?: d.precision).coerceIn(6, 15),
            scientificNotation = p[Keys.SCI_NOTATION] ?: d.scientificNotation,
            groupThousands = p[Keys.GROUPING] ?: d.groupThousands,
            scientificPanel = p[Keys.SCI_PANEL] ?: d.scientificPanel,
            historyEnabled = p[Keys.HISTORY] ?: d.historyEnabled
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) = write { it[Keys.THEME] = mode.name }
    suspend fun setAngleMode(mode: AngleMode) = write { it[Keys.ANGLE] = mode.name }
    suspend fun setHaptics(enabled: Boolean) = write { it[Keys.HAPTICS] = enabled }
    suspend fun setSound(enabled: Boolean) = write { it[Keys.SOUND] = enabled }
    suspend fun setPrecision(digits: Int) = write { it[Keys.PRECISION] = digits.coerceIn(6, 15) }
    suspend fun setScientificNotation(enabled: Boolean) = write { it[Keys.SCI_NOTATION] = enabled }
    suspend fun setGrouping(enabled: Boolean) = write { it[Keys.GROUPING] = enabled }
    suspend fun setScientificPanel(enabled: Boolean) = write { it[Keys.SCI_PANEL] = enabled }
    suspend fun setHistoryEnabled(enabled: Boolean) = write { it[Keys.HISTORY] = enabled }

    private suspend fun write(block: (MutablePreferences) -> Unit) {
        context.settingsStore.edit { block(it) }
    }
}

private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
    raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
