package com.newton.notifix.presentation.settings

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.newton.notifix.presentation.components.SnackbarManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp)
                .semantics(mergeDescendants = true) { contentDescription = "Settings Screen" }
        ) {
            PreferenceCategory(title = "Service")
            ServiceControl(uiState, viewModel, context)
            Spacer(modifier = Modifier.height(16.dp))
            PreferenceCategory(title = "Filtering")
            FilteringControl(uiState, viewModel)
            CategoriesPreference(uiState, viewModel)
            BlockActionPreference(uiState, viewModel)
            Spacer(modifier = Modifier.height(16.dp))
            PreferenceCategory(title = "Backup & Restore")
            ExportImport(
                onExport = {
                    scope.launch {
                        val data = viewModel.exportFilters()
                        clipboard.setText(AnnotatedString(data))
                        SnackbarManager.showMessage("Copied export to clipboard")
                    }
                },
                onImport = { showImportDialog = true }
            )
            Spacer(modifier = Modifier.height(16.dp))
            PreferenceCategory(title = "Data Management")
            ClearAllData(onConfirm = { showClearConfirm = true })

            Spacer(modifier = Modifier.height(16.dp))
            PreferenceCategory(title = "About")
            AboutSection()
        }
    }

    if (showImportDialog) {
        ImportDialog(
            text = importText,
            onTextChange = { importText = it },
            onDismiss = { showImportDialog = false },
            onImport = {
                viewModel.importFilters(importText)
                SnackbarManager.showMessage("Imported filters")
                showImportDialog = false
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear all data?") },
            text = { Text("This will remove notifications, filters, and blocked apps.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.clearAllData()
                    SnackbarManager.showMessage("All data cleared")
                    showClearConfirm = false
                }) { Text("Confirm") }
            },
            dismissButton = { Button(onClick = { showClearConfirm = false }) { Text("Cancel") } }
        )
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
    SwitchPreference(
        title = "Auto-block Notifications",
        summary = "Block notifications based on spam filters",
        checked = uiState.isFilteringEnabled,
        onCheckedChange = { viewModel.setFilteringEnabled(it) }
    )
}

@Composable
private fun ExportImport(onExport: () -> Unit, onImport: () -> Unit) {
    Column {
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Export filters to clipboard" }) { Text("Export Filters") }
        Button(onClick = onImport, modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Import filters from clipboard" }) { Text("Import Filters") }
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
    val description = "$title. ${summary ?: ""}"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 16.dp)
            .animateContentSize()
            .semantics(mergeDescendants = true) { contentDescription = description },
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

@Composable
fun SwitchPreference(
    title: String,
    summary: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    PreferenceItem(
        title = title,
        summary = summary,
        control = { Switch(checked = checked, onCheckedChange = onCheckedChange) }
    )
}

@Composable
fun PreferenceCategory(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { contentDescription = "$title category" })
}

@Composable
private fun CategoriesPreference(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    val all = listOf(
        "promotional" to "Promotional",
        "urgency" to "Urgency",
        "financial" to "Financial",
        "ads" to "Ads"
    )
    var show by remember { mutableStateOf(false) }

    PreferenceItem(
        title = "Categories to Monitor",
        summary = if (uiState.monitoredCategories.isEmpty()) "None selected" else uiState.monitoredCategories.joinToString(),
        onClick = { show = true }
    )

    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = { Text("Select Categories") },
            text = {
                Column(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Select categories to monitor" }) {
                    all.forEach { (key, label) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label)
                            Switch(
                                checked = uiState.monitoredCategories.contains(key),
                                onCheckedChange = { checked ->
                                    val next = uiState.monitoredCategories.toMutableSet()
                                    if (checked) next.add(key) else next.remove(key)
                                    viewModel.setMonitoredCategories(next)
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { show = false }) { Text("Done") } }
        )
    }
}

@Composable
private fun BlockActionPreference(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    var show by remember { mutableStateOf(false) }
    val options = listOf("silent" to "Silent", "cancel" to "Cancel")
    PreferenceItem(
        title = "Blocked Notification Action",
        summary = options.firstOrNull { it.first == uiState.blockAction }?.second ?: "Cancel",
        onClick = { show = true }
    )
    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = { Text("Choose Action") },
            text = {
                Column(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Choose notification block action" }) {
                    options.forEach { (value, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setBlockAction(value); show = false }
                                .padding(vertical = 12.dp)
                                .semantics(mergeDescendants = true) { contentDescription = label },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label)
                            if (uiState.blockAction == value) Text("Selected", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { }
        )
    }
}

@Composable
private fun ClearAllData(onConfirm: () -> Unit) {
    Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Clear all app data" }) { Text("Clear All Data") }
}

@Composable
private fun ImportDialog(
    text: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onImport: () -> Unit
) {
    var value by remember { mutableStateOf(text) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Filters") },
        text = {
            Column(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Import filters dialog" }) {
                Text("Paste exported filters JSON below:")
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = { value = it; onTextChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("[ {\"keyword\":...}, ... ]") }
                )
            }
        },
        confirmButton = { Button(onClick = onImport) { Text("Import") } },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}
