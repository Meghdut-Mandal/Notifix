package com.newton.notifix.presentation.blocklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.domain.repository.BlockedAppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BlockListUiState(
    val apps: List<BlockedAppEntity> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class BlockListViewModel @Inject constructor(
    private val blockedAppRepository: BlockedAppRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val loading = MutableStateFlow(true)
    private val source = blockedAppRepository.getAll()

    val uiState: StateFlow<BlockListUiState> = combine(query, loading, source) { q, l, list ->
        val filtered = if (q.isBlank()) list else list.filter { it.appName?.contains(q, true) == true || it.packageName.contains(q, true) }
        BlockListUiState(apps = filtered, query = q, isLoading = l)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BlockListUiState())

    init { viewModelScope.launch { loading.value = false } }

    fun setQuery(value: String) { query.value = value }

    fun unblock(packageName: String) { viewModelScope.launch { blockedAppRepository.delete(packageName) } }

    fun add(packageName: String, appName: String?) {
        viewModelScope.launch {
            blockedAppRepository.insert(
                BlockedAppEntity(
                    packageName = packageName,
                    appName = appName,
                    blockCount = 0,
                    lastBlockedTime = System.currentTimeMillis()
                )
            )
        }
    }
}

