package com.newton.notifix.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.FilterRepository
import com.newton.notifix.domain.repository.NotificationRepository
import com.newton.notifix.domain.usecase.GetSmartSuggestionsUseCase
import com.newton.notifix.domain.usecase.SmartSuggestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val totalBlocked: Int = 0,
    val topBlockedApps: List<BlockedAppEntity> = emptyList(),
    val recentBlocked: List<NotificationEntity> = emptyList(),
    val todayBlocked: Int = 0,
    val weeklyCounts: List<Int> = emptyList(),
    val savedInterruptions: Int = 0,
    val isServiceEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val smartSuggestions: List<SmartSuggestion> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val blockedAppRepository: BlockedAppRepository,
    private val filterRepository: FilterRepository,
    private val preferencesManager: PreferencesManager,
    private val getSmartSuggestionsUseCase: GetSmartSuggestionsUseCase
) : ViewModel() {

    private val _suggestions = MutableStateFlow<List<SmartSuggestion>>(emptyList())

    init {
        refreshSuggestions()
    }

    private fun refreshSuggestions() {
        viewModelScope.launch {
            _suggestions.value = getSmartSuggestionsUseCase()
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        notificationRepository.getAll(),
        blockedAppRepository.getAll(),
        preferencesManager.isServiceEnabled,
        _suggestions.asStateFlow()
    ) { notifications, blockedApps, isServiceEnabled, suggestions ->
        val totalBlocked = notifications.count { it.isBlocked }
        val blocked = notifications.filter { it.isBlocked }.sortedByDescending { it.timestamp }
        val recent = blocked.take(5)
        val topApps = blockedApps.sortedByDescending { it.blockCount }.take(3)
        val now = System.currentTimeMillis()
        val startOfToday = now.startOfDay()
        val todayCount = blocked.count { it.timestamp >= startOfToday }
        val weekly = (0..6).map { offset ->
            val dayStart = startOfToday - offset.days()
            val dayEnd = dayStart + 24.hours()
            blocked.count { it.timestamp in dayStart until dayEnd }
        }.reversed()
        HomeUiState(
            totalBlocked = totalBlocked,
            topBlockedApps = topApps,
            recentBlocked = recent,
            todayBlocked = todayCount,
            weeklyCounts = weekly,
            savedInterruptions = totalBlocked,
            isServiceEnabled = isServiceEnabled,
            isLoading = false,
            smartSuggestions = suggestions
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState(isLoading = true))

    fun refresh() {
        refreshSuggestions()
    }

    fun setServiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setIsServiceEnabled(enabled)
        }
    }

    fun blockApp(packageName: String, appName: String?) {
        viewModelScope.launch {
            val entity = BlockedAppEntity(
                packageName = packageName,
                appName = appName,
                blockCount = 0,
                lastBlockedTime = System.currentTimeMillis()
            )
            blockedAppRepository.insert(entity)
            refreshSuggestions()
        }
    }

    fun addFilter(keyword: String) {
        viewModelScope.launch {
            val filter = FilterEntity(
                keyword = keyword,
                filterType = "contains",
                isEnabled = true,
                createdDate = System.currentTimeMillis()
            )
            filterRepository.insert(filter)
            refreshSuggestions()
        }
    }

}

private fun Long.startOfDay(): Long {
    val millisInDay = 24L * 60 * 60 * 1000
    val tz = java.util.TimeZone.getDefault()
    val offset = tz.getOffset(this)
    return (this + offset) / millisInDay * millisInDay - offset
}

private fun Int.days(): Long = this * 24L * 60 * 60 * 1000
private fun Int.hours(): Long = this * 60L * 60L * 1000L
