package com.newton.notifix.presentation.blocklist

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import android.view.HapticFeedbackConstants
import com.newton.notifix.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.newton.notifix.presentation.components.AppIcon
import com.newton.notifix.presentation.components.EmptyState
import com.newton.notifix.presentation.components.BlockSuccessAnimation
import com.newton.notifix.presentation.components.SnackbarManager
import com.newton.notifix.ui.theme.Elevation
import com.newton.notifix.ui.theme.IconSize
import com.newton.notifix.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BlockListScreen(viewModel: BlockListViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    BlockListScreen(
        uiState = state,
        onSetQuery = { viewModel.setQuery(it) },
        onAdd = { pkg, name -> viewModel.add(pkg, name) },
        onUnblock = { viewModel.unblock(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BlockListScreen(
    uiState: BlockListUiState,
    onSetQuery: (String) -> Unit,
    onAdd: (String, String?) -> Unit,
    onUnblock: (String) -> Unit
) {
    val view = LocalView.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    var showPicker by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(uiState.query) }
    var unblockConfirmApp: com.newton.notifix.data.local.entity.BlockedAppEntity? by remember { mutableStateOf(null) }
    var showBlockAnimation by remember { mutableStateOf(false) }
    var showUnblockAnimation by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Apps") },
                actions = {
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Help",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    showPicker = true
                },
                modifier = Modifier.testTag(com.newton.notifix.presentation.common.TestTags.TAG_BLOCKLIST_ADD_BUTTON)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text("Add App")
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(Spacing.md)
                .semantics(mergeDescendants = true) { contentDescription = "Blocked Apps Screen" }
        ) {
            // Statistics card
            if (uiState.apps.isNotEmpty()) {
                val totalBlocks = uiState.apps.sumOf { it.blockCount }
                val mostActive = uiState.apps.maxByOrNull { it.blockCount }
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level1)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "${uiState.apps.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Blocked Apps",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "$totalBlocks",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Total Blocks",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.md))
            }
            
            // Search bar
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it; onSetQuery(it) },
                onSearch = { searchActive = false },
                active = searchActive,
                onActiveChange = { searchActive = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search apps...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = ""; onSetQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                }
            ) {
                // Search suggestions could go here
            }
            
            Spacer(modifier = Modifier.height(Spacing.md))
            
            if (uiState.apps.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Close,
                    title = "No blocked apps",
                    description = "Add apps to block their notifications.",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    items(uiState.apps, key = { it.packageName }) { app ->
                        BlockedAppCard(
                            app = app,
                            onUnblock = {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                unblockConfirmApp = app
                            }
                        )
                    }
                }
            }
        }
    }

    if (showPicker) {
        AppPickerDialog(
            onDismiss = { showPicker = false },
            onSelect = { pkg, name ->
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onAdd(pkg, name)
                showBlockAnimation = true
                scope.launch {
                    delay(1000)
                    showBlockAnimation = false
                }
                SnackbarManager.showMessage("App blocked")
                showPicker = false
            }
        )
    }

    // Unblock confirmation dialog
    if (unblockConfirmApp != null) {
        AlertDialog(
            onDismissRequest = { unblockConfirmApp = null },
            title = {
                Text(
                    "Unblock app?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("${unblockConfirmApp!!.appName ?: unblockConfirmApp!!.packageName} will no longer be automatically blocked.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onUnblock(unblockConfirmApp!!.packageName)
                        showUnblockAnimation = true
                        scope.launch {
                            delay(1000)
                            showUnblockAnimation = false
                        }
                        SnackbarManager.showMessage("App unblocked")
                        unblockConfirmApp = null
                    }
                ) {
                    Text("Unblock")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { unblockConfirmApp = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            icon = {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(IconSize.lg)
                )
            },
            title = {
                Text(
                    stringResource(R.string.apps_help_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(stringResource(R.string.apps_help_description))
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }
    
    // Block success animation
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        BlockSuccessAnimation(visible = showBlockAnimation)
    }
    
    // Unblock success animation (using success color instead of error)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (showUnblockAnimation) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Unblocked",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun BlockedAppCard(
    app: com.newton.notifix.data.local.entity.BlockedAppEntity,
    onUnblock: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .semantics(mergeDescendants = true) {
                contentDescription = "${app.appName} with ${app.blockCount} blocks. Tap to unblock."
            }
            .clickable { onUnblock() },
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level1)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                modifier = Modifier.weight(1f)
            ) {
                AppIcon(packageName = app.packageName, iconBytes = null, size = IconSize.lg)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        app.appName ?: app.packageName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(IconSize.sm),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            "${app.blockCount} blocks",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            OutlinedButton(onClick = onUnblock) {
                Text("Unblock")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (String, String?) -> Unit
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val apps = remember {
        pm.getInstalledApplications(0)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }
    }
    var query by remember { mutableStateOf(TextFieldValue("")) }
    val filtered = remember(query, apps) {
        val q = query.text.trim().lowercase()
        if (q.isBlank()) apps else apps.filter {
            val name = pm.getApplicationLabel(it).toString()
            name.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Pick an app to block",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search apps") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Search for an app to block" },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (query.text.isNotEmpty()) {
                            IconButton(onClick = { query = TextFieldValue("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    }
                )
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(filtered, key = { it.packageName }) { info ->
                        val name = pm.getApplicationLabel(info).toString()
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = Spacing.xs)
                                .semantics(mergeDescendants = true) { contentDescription = "Block $name" },
                            onClick = { onSelect(info.packageName, name) },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level1)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(Spacing.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        info.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Block",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
