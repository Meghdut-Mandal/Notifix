package com.newton.notifix.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val PREFS_NAME = "notifix_prefs"

val Context.dataStore by preferencesDataStore(name = PREFS_NAME)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val IS_SERVICE_ENABLED = booleanPreferencesKey("isServiceEnabled")
        val NOTIFICATION_COUNT = intPreferencesKey("notificationCount")
        val FILTERING_ENABLED = booleanPreferencesKey("filteringEnabled")
    }

    val isServiceEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_SERVICE_ENABLED] ?: false }
    val notificationCount: Flow<Int> = context.dataStore.data.map { it[Keys.NOTIFICATION_COUNT] ?: 0 }
    val filteringEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.FILTERING_ENABLED] ?: true }

    suspend fun setIsServiceEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.IS_SERVICE_ENABLED] = value }
    }

    suspend fun setNotificationCount(value: Int) {
        context.dataStore.edit { it[Keys.NOTIFICATION_COUNT] = value }
    }

    suspend fun setFilteringEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.FILTERING_ENABLED] = value }
    }
}

