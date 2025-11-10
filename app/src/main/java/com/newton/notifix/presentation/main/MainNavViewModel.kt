package com.newton.notifix.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainNavViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {
    private val _currentRoute = MutableStateFlow("")
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    val serviceStatus = combine(
        preferencesManager.isServiceEnabled,
        preferencesManager.filteringEnabled
    ) { isServiceEnabled, isFilteringEnabled ->
        com.newton.notifix.presentation.components.ServiceStatus(
            isServiceEnabled = isServiceEnabled,
            isFilteringEnabled = isFilteringEnabled
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        com.newton.notifix.presentation.components.ServiceStatus(
            isServiceEnabled = false,
            isFilteringEnabled = false
        )
    )

    fun setCurrentRoute(route: String?) {
        route?.let { _currentRoute.value = it }
    }

    fun onTabSelected(route: String) {
        _currentRoute.value = route
    }
}

