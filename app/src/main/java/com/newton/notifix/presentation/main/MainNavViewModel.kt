package com.newton.notifix.presentation.main

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainNavViewModel : ViewModel() {
    private val _currentRoute = MutableStateFlow("")
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    fun setCurrentRoute(route: String?) {
        route?.let { _currentRoute.value = it }
    }

    fun onTabSelected(route: String) {
        _currentRoute.value = route
    }
}

