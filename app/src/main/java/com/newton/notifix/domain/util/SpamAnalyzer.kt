package com.newton.notifix.domain.util

import android.app.Notification
import android.service.notification.StatusBarNotification
import java.util.Locale

data class SpamAnalysisResult(
    val score: Int,
    val reasons: List<String>
)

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

    fun analyze(
        title: String?,
        text: String?,
        packageName: String,
        category: String?,
        priority: Int
    ): SpamAnalysisResult {
        val haystack = buildString {
            if (!title.isNullOrBlank()) append(title).append(' ')
            if (!text.isNullOrBlank()) append(text)
        }.lowercase(Locale.getDefault())

        var score = 0
        val reasons = mutableListOf<String>()

        fun matchAny(words: List<String>, label: String) {
            val matched = words.any { haystack.contains(it) }
            if (matched) {
                score += 1
                reasons += label
            }
        }

        if (haystack.isNotBlank()) {
            matchAny(promotional, "promotional")
            matchAny(urgency, "urgency")
            matchAny(financial, "financial")
            matchAny(ads, "ads")
        }

        // Very low priority notifications are often less important
        if (priority <= Notification.PRIORITY_MIN) {
            score += 1
            reasons += "low_priority"
        }

        // Basic categorical nudge (no heavy heuristics for MVP)
        if (!category.isNullOrBlank()) {
            val cat = category.lowercase(Locale.getDefault())
            if (cat.contains("promo") || cat.contains("recommend") || cat.contains("reminder")) {
                score += 1
                reasons += "category_hint"
            }
        }

        return SpamAnalysisResult(score, reasons)
    }
}

