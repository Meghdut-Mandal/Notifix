package com.newton.notifix.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val blockedAppRepository: BlockedAppRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        notificationRepository.getAll(),
        blockedAppRepository.getAll(),
        preferencesManager.isServiceEnabled
    ) { notifications, blockedApps, isServiceEnabled ->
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
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState(isLoading = true))

    fun refresh() {
        // Trigger refresh by accessing flows
    }

    fun setServiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setIsServiceEnabled(enabled)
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
