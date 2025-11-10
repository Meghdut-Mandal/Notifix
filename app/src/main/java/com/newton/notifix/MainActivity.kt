package com.newton.notifix

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.compose.runtime.collectAsState
import androidx.navigation.compose.rememberNavController
import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.navigation.AppNavHost
import com.newton.notifix.navigation.Destinations
import com.newton.notifix.ui.theme.MyApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val prefsManager = PreferencesManager(this)
                val completed by prefsManager.onboardingCompleted.collectAsState(initial = null)

                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                    val start = when (completed) {
                        null -> Destinations.SPLASH
                        true -> Destinations.MAIN
                        false -> Destinations.ONBOARDING_WELCOME
                    }
                    AppNavHost(
                        navController = navController,
                        startDestination = start,
                        preferencesManager = prefsManager,
                        modifier = Modifier.padding(paddingValues)
                    )
                }
            }
        }
    }
}
