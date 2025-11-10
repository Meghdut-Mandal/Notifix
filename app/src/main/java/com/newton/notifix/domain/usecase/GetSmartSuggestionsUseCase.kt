package com.newton.notifix.domain.usecase

import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.FilterRepository
import com.newton.notifix.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class SmartSuggestion(
    val type: SuggestionType,
    val title: String,
    val description: String,
    val action: SuggestionAction
)

enum class SuggestionType {
    BLOCK_APP,
    CREATE_FILTER
}

data class SuggestionAction(
    val appPackage: String? = null,
    val appName: String? = null,
    val filterKeyword: String? = null
)

class GetSmartSuggestionsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val blockedAppRepository: BlockedAppRepository,
    private val filterRepository: FilterRepository
) {
    suspend operator fun invoke(): List<SmartSuggestion> {
        val notifications = notificationRepository.getAll().first()
        val blockedApps = blockedAppRepository.getAll().first()
        val existingFilters = filterRepository.getAll().first()
        
        val suggestions = mutableListOf<SmartSuggestion>()
        
        // Find apps that send frequent spam but aren't blocked yet
        val appSpamCounts = notifications
            .filter { it.isBlocked }
            .groupBy { it.packageName }
            .mapValues { (_, notifs) -> notifs.size }
            .filter { (pkg, count) -> 
                count >= 3 && blockedApps.none { it.packageName == pkg }
            }
            .toList()
            .sortedByDescending { it.second }
            .take(3)
        
        appSpamCounts.forEach { (pkg, count) ->
            val appName = notifications.firstOrNull { it.packageName == pkg }?.appName
            suggestions.add(
                SmartSuggestion(
                    type = SuggestionType.BLOCK_APP,
                    title = "Block ${appName ?: pkg}?",
                    description = "This app has sent $count spam notifications recently",
                    action = SuggestionAction(appPackage = pkg, appName = appName)
                )
            )
        }
        
        // Find common keywords in blocked notifications that aren't filtered yet
        val blockedTexts = notifications
            .filter { it.isBlocked }
            .flatMap { notif ->
                listOfNotNull(notif.title, notif.text)
            }
            .filter { it.length >= 3 && it.length <= 50 }
        
        val keywordFrequency = mutableMapOf<String, Int>()
        blockedTexts.forEach { text ->
            val words = text.lowercase()
                .split(Regex("[\\s\\p{Punct}]+"))
                .filter { it.length >= 3 && it.length <= 20 }
            
            words.forEach { word ->
                if (!existingFilters.any { it.keyword.equals(word, ignoreCase = true) }) {
                    keywordFrequency[word] = keywordFrequency.getOrDefault(word, 0) + 1
                }
            }
        }
        
        val topKeywords = keywordFrequency
            .toList()
            .sortedByDescending { it.second }
            .filter { it.second >= 2 }
            .take(3)
        
        topKeywords.forEach { (keyword, count) ->
            suggestions.add(
                SmartSuggestion(
                    type = SuggestionType.CREATE_FILTER,
                    title = "Filter \"$keyword\"?",
                    description = "This keyword appears in $count blocked notifications",
                    action = SuggestionAction(filterKeyword = keyword)
                )
            )
        }
        
        return suggestions.take(5)
    }
}

