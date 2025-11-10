package com.newton.notifix.presentation.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onAddFilter: () -> Unit = {},
    onViewBlocks: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { StatsCards(uiState) }
        item { QuickActions(onAddFilter = onAddFilter, onViewBlocks = onViewBlocks) }
        item { TopBlockedApps(uiState) }
        item { RecentActivity(uiState) }
    }
}

@Composable
fun StatsCards(uiState: HomeUiState) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatCard(title = "Total Blocked", value = uiState.totalBlocked.toString(), modifier = Modifier.weight(1f))
        StatCard(title = "Today's Blocks", value = uiState.todayBlocked.toString(), modifier = Modifier.weight(1f))
    }
    Spacer(modifier = Modifier.height(8.dp))
    WeeklyTrend(uiState)
    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatCard(title = "Saved Interruptions", value = uiState.savedInterruptions.toString(), modifier = Modifier.weight(1f))
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier
        .animateContentSize()
        .semantics { contentDescription = "$title: $value" }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            AnimatedContent(
                targetState = value,
                transitionSpec = { fadeIn(animationSpec = tween(durationMillis = 200)) togetherWith fadeOut(animationSpec = tween(durationMillis = 200)) },
                label = "stat-change"
            ) { v ->
                Text(text = v, style = MaterialTheme.typography.headlineLarge)
            }
        }
    }
}

@Composable
fun WeeklyTrend(uiState: HomeUiState) {
    if (uiState.weeklyCounts.isNotEmpty()) {
        val labels = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
        val counts = uiState.weeklyCounts
        val text = counts.joinToString(prefix = "[ ", postfix = " ]", separator = ", ")
        Column {
            Text("Weekly Trend", style = MaterialTheme.typography.titleMedium)
            Text(text, modifier = Modifier.semantics { contentDescription = "Weekly trend of blocked notifications: $text" })
        }
    }
}

@Composable
fun QuickActions(onAddFilter: () -> Unit, onViewBlocks: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Button(onClick = onAddFilter, modifier = Modifier.weight(1f)) { Text("Add Filter") }
        Button(onClick = onViewBlocks, modifier = Modifier.weight(1f)) { Text("View Blocks") }
    }
}

@Composable
fun TopBlockedApps(uiState: HomeUiState) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Top Blocked Apps" }) {
        Text("Top Blocked Apps", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        AnimatedContent(
            targetState = uiState.topBlockedApps,
            transitionSpec = { fadeIn(animationSpec = tween(durationMillis = 200)) togetherWith fadeOut(animationSpec = tween(durationMillis = 200)) },
            label = "top-apps-change"
        ) { list ->
            if (list.isEmpty()) {
                Text("No apps blocked yet.")
            } else {
                Column { list.forEach { app -> Text("${app.appName} (${app.blockCount} blocked)") } }
            }
        }
    }
}

@Composable
fun RecentActivity(uiState: HomeUiState) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Recent Activity" }) {
        Text("Recent Activity", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        AnimatedContent(
            targetState = uiState.recentBlocked,
            transitionSpec = { fadeIn(animationSpec = tween(durationMillis = 200)) togetherWith fadeOut(animationSpec = tween(durationMillis = 200)) },
            label = "recent-activity-change"
        ) { list ->
            if (list.isEmpty()) {
                Text("No recent activity.")
            } else {
                Column { list.forEach { notification -> Text("Blocked notification from ${notification.appName}") } }
            }
        }
    }
}
