package com.newton.notifix.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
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
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val MONITORED_CATEGORIES = stringSetPreferencesKey("monitored_categories")
        val BLOCK_ACTION = stringPreferencesKey("block_action") // "silent" or "cancel"
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val isServiceEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_SERVICE_ENABLED] ?: false }
    val notificationCount: Flow<Int> = context.dataStore.data.map { it[Keys.NOTIFICATION_COUNT] ?: 0 }
    val filteringEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.FILTERING_ENABLED] ?: true }
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDING_COMPLETED] ?: false }
    val monitoredCategories: Flow<Set<String>> = context.dataStore.data.map { it[Keys.MONITORED_CATEGORIES] ?: defaultCategories }
    val blockAction: Flow<String> = context.dataStore.data.map { it[Keys.BLOCK_ACTION] ?: DEFAULT_BLOCK_ACTION }
    val themeMode: Flow<String> = context.dataStore.data.map { it[Keys.THEME_MODE] ?: "SYSTEM" }

    suspend fun setIsServiceEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.IS_SERVICE_ENABLED] = value }
    }

    suspend fun setNotificationCount(value: Int) {
        context.dataStore.edit { it[Keys.NOTIFICATION_COUNT] = value }
    }

    suspend fun setFilteringEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.FILTERING_ENABLED] = value }
    }

    suspend fun setOnboardingCompleted(value: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = value }
    }

    suspend fun setMonitoredCategories(value: Set<String>) {
        context.dataStore.edit { it[Keys.MONITORED_CATEGORIES] = value }
    }

    suspend fun setBlockAction(value: String) {
        context.dataStore.edit { it[Keys.BLOCK_ACTION] = value }
    }

    suspend fun setThemeMode(value: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = value }
    }

    companion object {
        val defaultCategories: Set<String> = setOf("promotional", "urgency", "financial", "ads")
        const val DEFAULT_BLOCK_ACTION = "cancel"
    }
}
