package com.newton.notifix.presentation.main

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.newton.notifix.navigation.Destinations
import com.newton.notifix.presentation.blocklist.BlockListScreen
import com.newton.notifix.presentation.home.HomeScreen
import com.newton.notifix.presentation.notifications.NotificationsScreen
import com.newton.notifix.presentation.settings.SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold() {
    val tabs = bottomNavItems
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Notifix", style = MaterialTheme.typography.titleLarge) }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) { launchSingleTop = true }
                            }
                        },
                        icon = { },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { inner ->
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME
        ) {
            composable(Destinations.HOME) { HomeScreen() }
            composable(Destinations.NOTIFICATIONS) { NotificationsScreen() }
            composable(Destinations.BLOCKLIST) { BlockListScreen() }
            composable(Destinations.SETTINGS) { SettingsScreen() }
        }
    }
}
