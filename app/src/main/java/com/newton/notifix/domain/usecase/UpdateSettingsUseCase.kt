package com.newton.notifix.domain.usecase

import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.domain.model.UserSettings

class UpdateSettingsUseCase(
    private val preferencesManager: PreferencesManager
) {
    suspend operator fun invoke(settings: UserSettings) {
        preferencesManager.setIsServiceEnabled(settings.isServiceEnabled)
        preferencesManager.setNotificationCount(settings.notificationCount)
        preferencesManager.setFilteringEnabled(settings.filteringEnabled)
    }
}

