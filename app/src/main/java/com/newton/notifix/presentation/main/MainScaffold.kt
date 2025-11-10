package com.newton.notifix.presentation.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.newton.notifix.navigation.Destinations
import com.newton.notifix.presentation.blocklist.BlockListScreen
import com.newton.notifix.presentation.components.NotifixTopAppBar
import com.newton.notifix.presentation.components.SnackbarManager
import com.newton.notifix.presentation.home.HomeScreen
import com.newton.notifix.presentation.filters.FiltersScreen
import com.newton.notifix.presentation.notifications.NotificationsScreen
import com.newton.notifix.presentation.settings.SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold() {
    val tabs = bottomNavItems
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val navCurrentRoute = backStack?.destination?.route
    val owner = LocalViewModelStoreOwner.current
    val navViewModel: MainNavViewModel = remember(owner) {
        ViewModelProvider(requireNotNull(owner))[MainNavViewModel::class.java]
    }
    val currentRoute by navViewModel.currentRoute.collectAsState(initial = Destinations.HOME)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(navCurrentRoute) {
        navViewModel.setCurrentRoute(navCurrentRoute)
    }

    SnackbarManager.messages.collectAsState().value?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message)
            SnackbarManager.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            NotifixTopAppBar(title = getTitleForRoute(currentRoute ?: Destinations.HOME))
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { item ->
                    val isSelected = currentRoute == item.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != item.route) {
                                navViewModel.onTabSelected(item.route)
                                navController.navigate(item.route) {
                                    launchSingleTop = true
                                    popUpTo(Destinations.HOME) {
                                        saveState = true
                                    }
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (item.route == Destinations.NOTIFICATIONS) {
                                        // Badge could show notification count here if needed
                                    }
                                }
                            ) {
                                Icon(
                                    item.icon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME,
            modifier = Modifier.padding(inner)
        ) {
            composable(Destinations.HOME) {
                HomeScreen(
                    onAddFilter = { navController.navigate(Destinations.FILTERS) },
                    onViewBlocks = { navController.navigate(Destinations.BLOCKLIST) }
                )
            }
            composable(Destinations.NOTIFICATIONS) { NotificationsScreen() }
            composable(Destinations.BLOCKLIST) { BlockListScreen() }
            composable(Destinations.FILTERS) { FiltersScreen() }
            composable(Destinations.SETTINGS) { SettingsScreen() }
        }
    }
}

private fun getTitleForRoute(route: String): String {
    return when (route) {
        Destinations.HOME -> "Home"
        Destinations.NOTIFICATIONS -> "Notifications"
        Destinations.BLOCKLIST -> "Block List"
        Destinations.FILTERS -> "Filters"
        Destinations.SETTINGS -> "Settings"
        else -> "Notifix"
    }
}
