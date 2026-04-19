package se.pensjo.keepringloud.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val SETTINGS_DATASTORE_NAME = "app_settings"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_DATASTORE_NAME,
    corruptionHandler = ReplaceFileCorruptionHandler(
        produceNewData = { emptyPreferences() }
    )
)

class SettingsRepository(private val context: Context) {
    val settings: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            AppSettings(
                enabled = preferences[Keys.ENABLED] ?: false,
                lastRunAtEpochMillis = preferences[Keys.LAST_RUN_AT_EPOCH_MILLIS],
                lastActionCode = preferences[Keys.LAST_ACTION_CODE]
            )
        }

    suspend fun setEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.ENABLED] = enabled
        }
    }

    suspend fun updateRunStatus(lastRunAtEpochMillis: Long, lastActionCode: String?) {
        context.dataStore.edit { preferences ->
            preferences[Keys.LAST_RUN_AT_EPOCH_MILLIS] = lastRunAtEpochMillis

            if (lastActionCode == null) {
                preferences.remove(Keys.LAST_ACTION_CODE)
            } else {
                preferences[Keys.LAST_ACTION_CODE] = lastActionCode
            }
        }
    }

    private object Keys {
        val ENABLED = booleanPreferencesKey("enabled")
        val LAST_RUN_AT_EPOCH_MILLIS = longPreferencesKey("last_run_at_epoch_millis")
        val LAST_ACTION_CODE = stringPreferencesKey("last_action_code")
    }
}
