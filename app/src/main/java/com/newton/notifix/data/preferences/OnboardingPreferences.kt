package com.newton.notifix.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "settings")

class OnboardingPreferences(private val context: Context) {
    private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val onboardingCompleted: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        if (prefs.contains(KEY_ONBOARDING_DONE)) prefs[KEY_ONBOARDING_DONE] else null
    }

    suspend fun setOnboardingCompletedSuspend(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_DONE] = completed
        }
    }

    fun setOnboardingCompleted(completed: Boolean) {
        // Fire-and-forget update using background scope
        scope.launch { setOnboardingCompletedSuspend(completed) }
    }
}
