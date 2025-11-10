package com.newton.notifix.presentation.main

import androidx.annotation.DrawableRes
import com.newton.notifix.navigation.Destinations

data class BottomNavItem(
    val route: String,
    val label: String,
    @DrawableRes val icon: Int? = null
)

val bottomNavItems = listOf(
    BottomNavItem(Destinations.HOME, "Home"),
    BottomNavItem(Destinations.NOTIFICATIONS, "Notifications"),
    BottomNavItem(Destinations.BLOCKLIST, "Block List"),
    BottomNavItem(Destinations.SETTINGS, "Settings"),
)

