package com.newton.notifix.presentation.settings

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(it).padding(16.dp)
        ) {
            ServiceControl(uiState, viewModel, context)
            Spacer(modifier = Modifier.height(16.dp))
            FilteringControl(uiState, viewModel)
            Spacer(modifier = Modifier.height(16.dp))
            ExportImport()
            Spacer(modifier = Modifier.height(16.dp))
            AboutSection()
        }
    }
}

@Composable
private fun ServiceControl(uiState: SettingsUiState, viewModel: SettingsViewModel, context: Context) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)

    PreferenceItem(
        title = "Notification Service",
        summary = if (uiState.isServiceEnabled) "Service is running" else "Service is disabled",
        control = { Switch(checked = uiState.isServiceEnabled, onCheckedChange = { viewModel.setServiceEnabled(it) }) },
        onClick = { context.startActivity(intent) }
    )
}

@Composable
private fun FilteringControl(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    PreferenceItem(
        title = "Auto-block Notifications",
        summary = "Block notifications based on spam filters",
        control = { Switch(checked = uiState.isFilteringEnabled, onCheckedChange = { viewModel.setFilteringEnabled(it) }) }
    )
}

@Composable
private fun ExportImport() {
    Column {
        Text("Backup & Restore", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { /* TODO */ }, modifier = Modifier.fillMaxWidth()) {
            Text("Export Filters")
        }
        Button(onClick = { /* TODO */ }, modifier = Modifier.fillMaxWidth()) {
            Text("Import Filters")
        }
    }
}

@Composable
private fun AboutSection() {
    Column {
        Text("About", style = MaterialTheme.typography.titleMedium)
        Text("Notifix v1.0.0", style = MaterialTheme.typography.bodyMedium)
        Text("An app to manage and filter notifications.", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun PreferenceItem(
    title: String,
    summary: String? = null,
    control: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            if (summary != null) {
                Text(text = summary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        control()
    }
}