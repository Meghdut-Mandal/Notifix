package com.newton.notifix.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.presentation.blocklist.BlockListScreen
import com.newton.notifix.presentation.home.HomeScreen
import com.newton.notifix.presentation.main.MainScaffold
import com.newton.notifix.presentation.notifications.NotificationsScreen
import com.newton.notifix.presentation.onboarding.NotificationAccessScreen
import com.newton.notifix.presentation.onboarding.NotificationPermissionScreen
import com.newton.notifix.presentation.onboarding.WelcomeScreen
import com.newton.notifix.presentation.settings.SettingsScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
    preferencesManager: PreferencesManager,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        // Minimal splash that redirects based on provided start
        composable(Destinations.SPLASH) {
            // No UI; decide quickly — navigate to onboarding welcome by default
            navController.navigate(Destinations.ONBOARDING_WELCOME) {
                popUpTo(Destinations.SPLASH) { inclusive = true }
            }
        }

        // Onboarding
        composable(Destinations.ONBOARDING_WELCOME) {
            WelcomeScreen(
                onSkip = {
                    scope.launch { preferencesManager.setOnboardingCompleted(true) }
                    navController.navigate(Destinations.MAIN) {
                        popUpTo(Destinations.ONBOARDING_WELCOME) { inclusive = true }
                    }
                },
                onContinue = {
                    navController.navigate(Destinations.ONBOARDING_NOTIF_PERMISSION)
                }
            )
        }

        composable(Destinations.ONBOARDING_NOTIF_PERMISSION) {
            NotificationPermissionScreen(
                onContinue = { navController.navigate(Destinations.ONBOARDING_ACCESS) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Destinations.ONBOARDING_ACCESS) {
            NotificationAccessScreen(
                onContinue = {
                    scope.launch { preferencesManager.setOnboardingCompleted(true) }
                    navController.navigate(Destinations.MAIN) {
                        popUpTo(Destinations.ONBOARDING_WELCOME) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Main app scaffold with bottom navigation hosting its own graph
        composable(Destinations.MAIN) { MainScaffold() }
    }
}
