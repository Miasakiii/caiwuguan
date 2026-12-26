package com.caiwuguan.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "app_prefs")

@Singleton
class UserPrefs @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATION_LISTENER_ENABLED = booleanPreferencesKey("notification_listener_enabled")
        val AUTO_RECORD_ENABLED = booleanPreferencesKey("auto_record_enabled")
        val AUTO_AI_INSIGHT_ENABLED = booleanPreferencesKey("auto_ai_insight_enabled")
        val KEEP_ALIVE_ENABLED = booleanPreferencesKey("keep_alive_enabled")
        val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }

    private val safeData = context.dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    val themeMode: Flow<String> = safeData.map { preferences ->
        preferences[THEME_MODE] ?: "system"
    }

    val notificationListenerEnabled: Flow<Boolean> = safeData.map { preferences ->
        preferences[NOTIFICATION_LISTENER_ENABLED] ?: false
    }

    val autoRecordEnabled: Flow<Boolean> = context.dataStore.data
        .mapAutoRecordEnabled()

    val autoAiInsightEnabled: Flow<Boolean> = context.dataStore.data
        .mapAutoAiInsightEnabled()

    val keepAliveEnabled: Flow<Boolean> = safeData.map { preferences ->
        preferences[KEEP_ALIVE_ENABLED] ?: true
    }

    val isFirstLaunch: Flow<Boolean> = safeData.map { preferences ->
        preferences[FIRST_LAUNCH] ?: true
    }

    suspend fun setFirstLaunchCompleted() {
        context.dataStore.edit { preferences ->
            preferences[FIRST_LAUNCH] = false
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode
        }
    }

    suspend fun setAutoRecordEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_RECORD_ENABLED] = enabled
        }
    }

    suspend fun setAutoAiInsightEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_AI_INSIGHT_ENABLED] = enabled
        }
    }

    suspend fun setKeepAliveEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEEP_ALIVE_ENABLED] = enabled
        }
    }
}

private const val DEFAULT_AUTO_RECORD_ENABLED = true

internal fun Flow<Preferences>.mapAutoRecordEnabled(): Flow<Boolean> =
    map { preferences -> preferences[UserPrefs.AUTO_RECORD_ENABLED] ?: DEFAULT_AUTO_RECORD_ENABLED }
        .catch { exception ->
            if (exception is IOException) {
                // 隐私敏感开关读取失败时必须 fail-closed，不能回退为开启。
                emit(false)
            } else {
                throw exception
            }
        }

internal fun Flow<Preferences>.mapAutoAiInsightEnabled(): Flow<Boolean> =
    map { preferences -> preferences[UserPrefs.AUTO_AI_INSIGHT_ENABLED] ?: false }
        .catch { exception ->
            if (exception is IOException) {
                emit(false)
            } else {
                throw exception
            }
        }
