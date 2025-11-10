package com.newton.notifix.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val totalBlocked: Int = 0,
    val topBlockedApps: List<BlockedAppEntity> = emptyList(),
    val recentBlocked: List<NotificationEntity> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val blockedAppRepository: BlockedAppRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        notificationRepository.getAll(),
        blockedAppRepository.getAll()
    ) { notifications, blockedApps ->
        val totalBlocked = notifications.count { it.isBlocked }
        val recent = notifications.filter { it.isBlocked }.take(5)
        val topApps = blockedApps.sortedByDescending { it.blockCount }.take(3)
        HomeUiState(
            totalBlocked = totalBlocked,
            topBlockedApps = topApps,
            recentBlocked = recent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
