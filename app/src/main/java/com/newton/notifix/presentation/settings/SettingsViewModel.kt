package com.newton.notifix.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.data.preferences.PreferencesManager.Companion.DEFAULT_BLOCK_ACTION
import com.newton.notifix.data.preferences.PreferencesManager.Companion.defaultCategories
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.FilterRepository
import com.newton.notifix.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isServiceEnabled: Boolean = false,
    val isFilteringEnabled: Boolean = true,
    val monitoredCategories: Set<String> = defaultCategories,
    val blockAction: String = DEFAULT_BLOCK_ACTION,
    val themeMode: String = "SYSTEM"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val filterRepository: FilterRepository,
    private val notificationRepository: NotificationRepository,
    private val blockedAppRepository: BlockedAppRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesManager.isServiceEnabled,
        preferencesManager.filteringEnabled,
        preferencesManager.monitoredCategories,
        preferencesManager.blockAction,
        preferencesManager.themeMode
    ) { isServiceEnabled, isFilteringEnabled, categories, action, themeMode ->
        SettingsUiState(
            isServiceEnabled = isServiceEnabled,
            isFilteringEnabled = isFilteringEnabled,
            monitoredCategories = categories,
            blockAction = action,
            themeMode = themeMode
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

    fun setMonitoredCategories(categories: Set<String>) {
        viewModelScope.launch { preferencesManager.setMonitoredCategories(categories) }
    }

    fun setBlockAction(action: String) {
        viewModelScope.launch { preferencesManager.setBlockAction(action) }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    suspend fun exportFilters(): String {
        val list = filterRepository.getAll().first()
        return buildString {
            append("[\n")
            list.forEachIndexed { index, f ->
                append("  {\"keyword\":\"")
                append(f.keyword.replace("\"", "\\\""))
                append("\",\"filterType\":\"")
                append(f.filterType)
                append("\",\"isEnabled\":")
                append(if (f.isEnabled) "true" else "false")
                append("}")
                if (index != list.lastIndex) append(",")
                append("\n")
            }
            append("]")
        }
    }

    fun importFilters(jsonText: String) {
        // Very lightweight parser for the JSON generated above
        viewModelScope.launch {
            val items = jsonText
                .trim()
                .removePrefix("[")
                .removeSuffix("]")
                .split("},")
                .mapNotNull { raw ->
                    val obj = raw.trim().trimStart(',').trim()
                        .removePrefix("{")
                        .removeSuffix("}")
                    if (obj.isBlank()) return@mapNotNull null
                    val map = obj.split(",")
                        .mapNotNull { pair ->
                            val idx = pair.indexOf(":")
                            if (idx <= 0) null else pair.substring(0, idx).trim().trim('"') to pair.substring(idx + 1).trim()
                        }.toMap()
                    val keyword = map["\"keyword\""]?.trim('"') ?: map["keyword"]?.trim('"') ?: return@mapNotNull null
                    val type = map["\"filterType\""]?.trim('"') ?: map["filterType"]?.trim('"') ?: "contains"
                    val enabled = (map["\"isEnabled\""] ?: map["isEnabled"])?.let { it == "true" } ?: true
                    com.newton.notifix.data.local.entity.FilterEntity(
                        keyword = keyword,
                        filterType = type,
                        isEnabled = enabled,
                        createdDate = System.currentTimeMillis()
                    )
                }
            items.forEach { filterRepository.insert(it) }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            // Clear notifications
            notificationRepository.deleteAll()
            // Clear filters
            val filters = filterRepository.getAll().first()
            filters.forEach { filterRepository.delete(it.id) }
            // Clear blocked apps by iterating
            val blocked = blockedAppRepository.getAll().first()
            blocked.forEach { blockedAppRepository.delete(it.packageName) }
        }
    }
}
