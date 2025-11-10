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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.view.HapticFeedbackConstants
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.newton.notifix.navigation.Destinations
import com.newton.notifix.presentation.components.SnackbarManager
import com.newton.notifix.presentation.common.TestTags
import com.newton.notifix.ui.theme.Elevation
import com.newton.notifix.ui.theme.IconSize
import com.newton.notifix.ui.theme.Spacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    navController: NavHostController? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }
    
    SettingsScreen(
        uiState = uiState,
        onSetServiceEnabled = { viewModel.setServiceEnabled(it) },
        onSetFilteringEnabled = { viewModel.setFilteringEnabled(it) },
        onSetMonitoredCategories = { viewModel.setMonitoredCategories(it) },
        onSetBlockAction = { viewModel.setBlockAction(it) },
        onSetThemeMode = { viewModel.setThemeMode(it) },
        onNavigateToHelp = { navController?.navigate(Destinations.HELP) },
        onExport = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            scope.launch {
                val data = viewModel.exportFilters()
                clipboard.setText(AnnotatedString(data))
                SnackbarManager.showMessage("Copied export to clipboard")
            }
        },
        onImportClick = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            showImportDialog = true
        },
        onClearAllClick = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            showClearConfirm = true
        },
        context = context,
        view = view
    )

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
            title = {
                Text(
                    "Clear all data?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("This will remove notifications, filters, and blocked apps.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData()
                        SnackbarManager.showMessage("All data cleared")
                        showClearConfirm = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onSetServiceEnabled: (Boolean) -> Unit,
    onSetFilteringEnabled: (Boolean) -> Unit,
    onSetMonitoredCategories: (Set<String>) -> Unit,
    onSetBlockAction: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onNavigateToHelp: () -> Unit,
    onExport: () -> Unit,
    onImportClick: () -> Unit,
    onClearAllClick: () -> Unit,
    context: Context,
    view: android.view.View
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg)
            .semantics(mergeDescendants = true) { contentDescription = "Settings Screen" },
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
            PreferenceCategoryCard(title = "Protection", icon = Icons.Default.Lock) {
                ServiceControl(uiState, onSetServiceEnabled, context, view)
                FilteringControl(uiState, onSetFilteringEnabled, view)
                CategoriesPreference(uiState, onSetMonitoredCategories, view)
                BlockActionPreference(uiState, onSetBlockAction, view)
            }

            PreferenceCategoryCard(title = "Appearance", icon = Icons.Default.Settings) {
                ThemePreference(uiState, onSetThemeMode, view)
            }

            PreferenceCategoryCard(title = "Data", icon = Icons.Default.Settings) {
                ExportImport(
                    onExport = onExport,
                    onImport = onImportClick
                )
                ClearAllData(
                    onConfirm = onClearAllClick
                )
            }

            PreferenceCategoryCard(title = "About", icon = Icons.Default.Info) {
                AboutSection(onNavigateToHelp = onNavigateToHelp, view = view)
            }
    }
}

@Composable
private fun PreferenceCategoryCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level1),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.md),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(Spacing.md))
            Divider()
            Spacer(modifier = Modifier.height(Spacing.md))
            content()
        }
    }
}

@Composable
private fun ServiceControl(
    uiState: SettingsUiState,
    onSetServiceEnabled: (Boolean) -> Unit,
    context: Context,
    view: android.view.View
) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    val statusText = when {
        !uiState.isServiceEnabled -> "Service is disabled. Tap to enable in system settings."
        !uiState.isFilteringEnabled -> "Service is active but filtering is disabled."
        else -> "Service is active and blocking spam notifications."
    }

    PreferenceItem(
        title = "Notification Service",
        summary = statusText,
        icon = Icons.Default.Lock,
        control = {
            Switch(
                checked = uiState.isServiceEnabled,
                onCheckedChange = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onSetServiceEnabled(it)
                },
                modifier = Modifier.testTag(TestTags.TAG_SETTINGS_SERVICE_SWITCH)
            )
        },
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            context.startActivity(intent)
        }
    )
}

@Composable
private fun FilteringControl(
    uiState: SettingsUiState,
    onSetFilteringEnabled: (Boolean) -> Unit,
    view: android.view.View
) {
    val summaryText = if (uiState.isServiceEnabled) {
        "Block notifications based on spam filters and keyword rules"
    } else {
        "Enable notification service first to use filtering"
    }
    
    SwitchPreference(
        title = "Auto-block Notifications",
        summary = summaryText,
        icon = Icons.Default.Close,
        checked = uiState.isFilteringEnabled,
        enabled = uiState.isServiceEnabled,
        onCheckedChange = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            onSetFilteringEnabled(it)
        },
        testTag = TestTags.TAG_SETTINGS_FILTERING_SWITCH
    )
}

@Composable
private fun ExportImport(onExport: () -> Unit, onImport: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        FilledTonalButton(
            onClick = onExport,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Export filters to clipboard" }
                .testTag(TestTags.TAG_SETTINGS_EXPORT_BUTTON)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(IconSize.sm))
            Spacer(modifier = Modifier.size(Spacing.xs))
            Text("Export Filters")
        }
        FilledTonalButton(
            onClick = onImport,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Import filters from clipboard" }
                .testTag(TestTags.TAG_SETTINGS_IMPORT_BUTTON)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(IconSize.sm))
            Spacer(modifier = Modifier.size(Spacing.xs))
            Text("Import Filters")
        }
    }
}

@Composable
private fun ThemePreference(
    uiState: SettingsUiState,
    onSetThemeMode: (String) -> Unit,
    view: android.view.View
) {
    var show by remember { mutableStateOf(false) }
    val options = listOf(
        "SYSTEM" to "System Default",
        "LIGHT" to "Light",
        "DARK" to "Dark"
    )
    
    PreferenceItem(
        modifier = Modifier.testTag(TestTags.TAG_SETTINGS_THEME_ITEM),
        title = "Theme",
        summary = options.firstOrNull { it.first == uiState.themeMode }?.second ?: "System Default",
        icon = Icons.Default.Settings,
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            show = true
        }
    )
    
    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = {
                Text(
                    "Choose Theme",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Choose theme mode"
                    },
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    options.forEach { (value, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    onSetThemeMode(value)
                                    show = false
                                }
                                .padding(vertical = Spacing.md)
                                .semantics(mergeDescendants = true) { contentDescription = label },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                            if (uiState.themeMode == value) {
                                Text(
                                    "Selected",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun AboutSection(
    onNavigateToHelp: () -> Unit,
    view: android.view.View
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Text(
            "Notifix v1.0.0",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            "An app to manage and filter notifications.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(Spacing.sm))
        
        PreferenceItem(
            title = "Help & Support",
            summary = "FAQ, tutorials, and contact support",
            icon = Icons.Default.Info,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onNavigateToHelp()
            }
        )
        
        PreferenceItem(
            title = "Privacy Policy",
            summary = "View our privacy policy",
            icon = Icons.Default.Lock,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                // Privacy policy link can be added here
            }
        )
    }
}

@Composable
fun PreferenceItem(
    modifier: Modifier = Modifier,
    title: String,
    summary: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    enabled: Boolean = true,
    control: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null
) {
    val description = "$title. ${summary ?: ""}"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null && enabled) { onClick?.invoke() }
            .padding(vertical = Spacing.md)
            .animateContentSize()
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.md),
                    tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
                if (summary != null) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    )
                }
            }
        }
        control()
    }
}

@Composable
fun SwitchPreference(
    title: String,
    summary: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    PreferenceItem(
        title = title,
        summary = summary,
        icon = icon,
        enabled = enabled,
        control = {
            Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = onCheckedChange,
                modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
            )
        }
    )
}

@Composable
private fun CategoriesPreference(
    uiState: SettingsUiState,
    onSetMonitoredCategories: (Set<String>) -> Unit,
    view: android.view.View
) {
    val all = listOf(
        "promotional" to "Promotional",
        "urgency" to "Urgency",
        "financial" to "Financial",
        "ads" to "Ads"
    )
    var show by remember { mutableStateOf(false) }

    PreferenceItem(
        modifier = Modifier.testTag(TestTags.TAG_SETTINGS_CATEGORIES_ITEM),
        title = "Categories to Monitor",
        summary = if (uiState.monitoredCategories.isEmpty()) "None selected" else uiState.monitoredCategories.joinToString(),
        icon = Icons.Default.Settings,
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            show = true
        }
    )

    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = {
                Text(
                    "Select Categories",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Select categories to monitor"
                    },
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    all.forEach { (key, label) ->
                        val checked = uiState.monitoredCategories.contains(key)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    val next = uiState.monitoredCategories.toMutableSet()
                                    if (!checked) next.add(key) else next.remove(key)
                                    onSetMonitoredCategories(next)
                                }
                                .padding(vertical = Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                            Switch(
                                checked = checked,
                                onCheckedChange = { newChecked ->
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    val next = uiState.monitoredCategories.toMutableSet()
                                    if (newChecked) next.add(key) else next.remove(key)
                                    onSetMonitoredCategories(next)
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { show = false }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun BlockActionPreference(
    uiState: SettingsUiState,
    onSetBlockAction: (String) -> Unit,
    view: android.view.View
) {
    var show by remember { mutableStateOf(false) }
    val options = listOf("silent" to "Silent", "cancel" to "Cancel")
    PreferenceItem(
        modifier = Modifier.testTag(TestTags.TAG_SETTINGS_BLOCK_ACTION_ITEM),
        title = "Blocked Notification Action",
        summary = options.firstOrNull { it.first == uiState.blockAction }?.second ?: "Cancel",
        icon = Icons.Default.Settings,
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            show = true
        }
    )
    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = {
                Text(
                    "Choose Action",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Choose notification block action"
                    },
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    options.forEach { (value, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    onSetBlockAction(value)
                                    show = false
                                }
                                .padding(vertical = Spacing.md)
                                .semantics(mergeDescendants = true) { contentDescription = label },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                            if (uiState.blockAction == value) {
                                Text(
                                    "Selected",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun ClearAllData(onConfirm: () -> Unit) {
    FilledTonalButton(
        onClick = onConfirm,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Clear all app data" }
            .testTag(TestTags.TAG_SETTINGS_CLEAR_DATA_BUTTON),
        colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(IconSize.sm))
        Spacer(modifier = Modifier.size(Spacing.xs))
        Text("Clear All Data")
    }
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
        title = {
            Text(
                "Import Filters",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "Import filters dialog"
                },
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text("Paste exported filters JSON below:")
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it; onTextChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("[ {\"keyword\":...}, ... ]") }
                )
            }
        },
        confirmButton = {
            Button(onClick = onImport) {
                Text("Import")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
