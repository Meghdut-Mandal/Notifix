package com.newton.notifix.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { StatsCards(uiState) }
        item { TopBlockedApps(uiState) }
        item { RecentActivity(uiState) }
    }
}

@Composable
fun StatsCards(uiState: HomeUiState) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatCard(title = "Total Blocked", value = uiState.totalBlocked.toString(), modifier = Modifier.weight(1f))
        StatCard(title = "Today's Blocks", value = "0", modifier = Modifier.weight(1f)) // Placeholder
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = value, style = MaterialTheme.typography.headlineLarge)
        }
    }
}

@Composable
fun TopBlockedApps(uiState: HomeUiState) {
    Column {
        Text("Top Blocked Apps", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.topBlockedApps.isEmpty()) {
            Text("No apps blocked yet.")
        } else {
            uiState.topBlockedApps.forEach { app ->
                Text("${app.appName} (${app.blockCount} blocked)")
            }
        }
    }
}

@Composable
fun RecentActivity(uiState: HomeUiState) {
    Column {
        Text("Recent Activity", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.recentBlocked.isEmpty()) {
            Text("No recent activity.")
        } else {
            uiState.recentBlocked.forEach { notification ->
                Text("Blocked notification from ${notification.appName}")
            }
        }
    }
}
