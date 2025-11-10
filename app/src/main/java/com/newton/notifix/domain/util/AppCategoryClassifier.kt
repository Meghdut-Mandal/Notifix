package com.newton.notifix.domain.util

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build

object AppCategoryClassifier {

    fun classify(context: Context, packageName: String): AppCategory {
        val pm = context.packageManager
        val appInfo = runCatching { pm.getApplicationInfo(packageName, 0) }.getOrNull()
        val label = runCatching { appInfo?.loadLabel(pm)?.toString() ?: "" }.getOrNull().orEmpty()
        val pkg = packageName
        val haystack = (label + " " + pkg).lowercase()

        // Use platform category when available
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo?.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAME
            }
        }

        // Heuristics for shopping
        val shoppingHints = listOf(
            "shop", "shopping", "store", "cart", "deal", "deals", "sale",
            "flipkart", "amazon", "myntra", "ajio", "meesho", "nykaa"
        )
        if (shoppingHints.any { haystack.contains(it) }) return AppCategory.SHOPPING

        // Heuristics for games
        val gameHints = listOf(
            "game", "games", "puzzle", "casino", "rummy", "ludo", "battle", "runner"
        )
        if (gameHints.any { haystack.contains(it) }) return AppCategory.GAME

        return AppCategory.OTHER
    }
}

