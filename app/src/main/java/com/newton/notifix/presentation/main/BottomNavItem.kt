package com.newton.notifix.presentation.main

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.newton.notifix.navigation.Destinations

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Destinations.HOME, "Home", Icons.Default.Home),
    BottomNavItem(Destinations.NOTIFICATIONS, "Notifications", Icons.Default.Notifications),
    BottomNavItem(Destinations.FILTERS, "Filters", Icons.Default.Search),
    BottomNavItem(Destinations.BLOCKLIST, "Apps", Icons.Default.Close),
    BottomNavItem(Destinations.SETTINGS, "Settings", Icons.Default.Settings),
)
