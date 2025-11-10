package com.newton.notifix.domain.util

import android.app.Notification
import java.util.Locale

data class SpamAnalysisResult(
    val score: Int,
    val reasons: List<String>
)

enum class AppCategory { GAME, SHOPPING, OTHER }

object SpamAnalyzer {

    private val promotional = listOf(
        "discount", "offer", "sale", "deals", "cashback", "voucher", "coupon",
        "promo", "promo code", "deal", "limited offer", "exclusive deal", "special price"
    )

    private val urgency = listOf(
        "act now", "urgent", "limited time", "expires", "last chance", "hurry",
        "immediate", "today only", "don't miss", "final hours"
    )

    private val financial = listOf(
        "earn money", "free money", "win cash", "prize", "lottery", "gambling",
        "investment", "credit score", "debt relief", "reward"
    )

    private val ads = listOf(
        "sponsored", "advertisement", "promoted", "marketing", "campaign", "ad"
    )

    // Backwards-compatible entry point (no app category context)
    fun analyze(
        title: String?,
        text: String?,
        packageName: String,
        category: String?,
        priority: Int
    ): SpamAnalysisResult = analyze(
        title = title,
        text = text,
        packageName = packageName,
        category = category,
        priority = priority,
        appCategory = AppCategory.OTHER
    )

    // Week 2: App category-aware analysis (games, shopping)
    fun analyze(
        title: String?,
        text: String?,
        packageName: String,
        category: String?,
        priority: Int,
        appCategory: AppCategory
    ): SpamAnalysisResult = analyze(
        title = title,
        text = text,
        packageName = packageName,
        category = category,
        priority = priority,
        appCategory = appCategory,
        monitoredCategories = setOf("promotional", "urgency", "financial", "ads")
    )

    // Phase 3: Monitored categories-aware analysis
    fun analyze(
        title: String?,
        text: String?,
        packageName: String,
        category: String?,
        priority: Int,
        appCategory: AppCategory,
        monitoredCategories: Set<String>
    ): SpamAnalysisResult {
        val haystack = buildString {
            if (!title.isNullOrBlank()) append(title).append(' ')
            if (!text.isNullOrBlank()) append(text)
        }.lowercase(Locale.getDefault())

        var score = 0
        val reasons = mutableListOf<String>()

        val promotionalHit = promotional.any { haystack.contains(it) }
        val urgencyHit = urgency.any { haystack.contains(it) }
        val financialHit = financial.any { haystack.contains(it) }
        val adsHit = ads.any { haystack.contains(it) }

        if (haystack.isNotBlank()) {
            if (promotionalHit && monitoredCategories.contains("promotional")) {
                score += 1
                reasons += "promotional"
            }
            if (urgencyHit && monitoredCategories.contains("urgency")) {
                score += 1
                reasons += "urgency"
            }
            if (financialHit && monitoredCategories.contains("financial")) {
                score += 1
                reasons += "financial"
            }
            if (adsHit && monitoredCategories.contains("ads")) {
                score += 1
                reasons += "ads"
            }
        }

        // Very low priority notifications are often less important
        if (priority <= Notification.PRIORITY_MIN) {
            score += 1
            reasons += "low_priority"
        }

        // Basic notification category hint
        if (!category.isNullOrBlank()) {
            val cat = category.lowercase(Locale.getDefault())
            if (cat.contains("promo") || cat.contains("recommend") || cat.contains("reminder")) {
                score += 1
                reasons += "category_hint"
            }
        }

        // App-category filtering boosts (only if relevant categories are monitored)
        when (appCategory) {
            AppCategory.SHOPPING -> {
                if ((promotionalHit && monitoredCategories.contains("promotional")) ||
                    (adsHit && monitoredCategories.contains("ads"))) {
                    score += 1
                    reasons += "app_category_shopping"
                }
            }
            AppCategory.GAME -> {
                if ((adsHit && monitoredCategories.contains("ads")) ||
                    (financialHit && monitoredCategories.contains("financial"))) {
                    score += 1
                    reasons += "app_category_game"
                }
            }
            else -> { /* no-op */ }
        }

        return SpamAnalysisResult(score, reasons)
    }
}
