package com.newton.notifix.presentation.filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.domain.repository.FilterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FiltersUiState(
    val filters: List<FilterEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class FiltersViewModel @Inject constructor(
    private val filterRepository: FilterRepository
) : ViewModel() {

    private val loading = MutableStateFlow(true)
    private val source = filterRepository.getAll()

    val uiState: StateFlow<FiltersUiState> = combine(loading, source) { l, list ->
        FiltersUiState(filters = list, isLoading = l)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FiltersUiState())

    init { viewModelScope.launch { loading.value = false } }

    fun addFilter(keyword: String, type: String, enabled: Boolean) {
        val validation = validate(keyword, type)
        if (validation != null) return
        viewModelScope.launch {
            filterRepository.insert(
                FilterEntity(
                    keyword = keyword.trim(),
                    filterType = type,
                    isEnabled = enabled,
                    createdDate = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateFilter(entity: FilterEntity) {
        val validation = validate(entity.keyword, entity.filterType)
        if (validation != null) return
        viewModelScope.launch { filterRepository.update(entity) }
    }

    fun deleteFilter(id: Int) { viewModelScope.launch { filterRepository.delete(id) } }

    fun toggleFilter(entity: FilterEntity, enabled: Boolean) {
        viewModelScope.launch { filterRepository.update(entity.copy(isEnabled = enabled)) }
    }

    private fun validate(keyword: String, type: String): String? {
        if (keyword.isBlank()) return "Keyword cannot be empty"
        return if (type.equals("regex", ignoreCase = true)) {
            runCatching { Regex(keyword) }.exceptionOrNull()?.message
        } else null
    }
}

