package com.newton.notifix.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.FilterRepository
import com.newton.notifix.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class NotificationsFilter { ALL, BLOCKED, ALLOWED }

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val filter: NotificationsFilter = NotificationsFilter.ALL,
    val notifications: List<NotificationEntity> = emptyList()
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val blockedAppRepository: BlockedAppRepository,
    private val filterRepository: FilterRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(NotificationsFilter.ALL)
    private val loadingState = MutableStateFlow(true)

    private val sourceFlow = notificationRepository.getAll()
        .map { list -> list.sortedByDescending { it.timestamp } }

    val uiState: StateFlow<NotificationsUiState> = combine(
        loadingState,
        filterState,
        sourceFlow
    ) { loading, filter, list ->
        val filtered = when (filter) {
            NotificationsFilter.ALL -> list
            NotificationsFilter.BLOCKED -> list.filter { it.isBlocked }
            NotificationsFilter.ALLOWED -> list.filter { !it.isBlocked }
        }
        NotificationsUiState(
            isLoading = loading,
            filter = filter,
            notifications = filtered
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationsUiState())

    init {
        viewModelScope.launch {
            // Initial small delay to show loading indicator
            delay(200)
            loadingState.value = false
        }
    }

    fun setFilter(filter: NotificationsFilter) {
        filterState.value = filter
    }

    fun refresh() {
        viewModelScope.launch {
            loadingState.value = true
            delay(400) // simulate pull-to-refresh work; data is reactive
            loadingState.value = false
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch { notificationRepository.deleteById(id) }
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
        }
    }

    fun addFilterFromNotification(keyword: String) {
        viewModelScope.launch {
            val filter = FilterEntity(
                keyword = keyword,
                filterType = "contains",
                isEnabled = true,
                createdDate = System.currentTimeMillis()
            )
            filterRepository.insert(filter)
        }
    }
}

