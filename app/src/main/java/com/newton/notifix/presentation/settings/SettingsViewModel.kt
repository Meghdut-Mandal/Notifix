package com.newton.notifix.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isServiceEnabled: Boolean = false,
    val isFilteringEnabled: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesManager.isServiceEnabled,
        preferencesManager.filteringEnabled
    ) { isServiceEnabled, isFilteringEnabled ->
        SettingsUiState(
            isServiceEnabled = isServiceEnabled,
            isFilteringEnabled = isFilteringEnabled
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setServiceEnabled(isEnabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setIsServiceEnabled(isEnabled)
        }
    }

    fun setFilteringEnabled(isEnabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setFilteringEnabled(isEnabled)
        }
    }
}
