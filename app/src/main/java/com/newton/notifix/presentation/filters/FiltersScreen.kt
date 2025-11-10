package com.newton.notifix.presentation.filters

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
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
import com.newton.notifix.data.local.entity.FilterEntity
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
fun FiltersScreen(viewModel: FiltersViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    FiltersScreen(
        uiState = state,
        onAddFilter = { keyword, type, enabled -> viewModel.addFilter(keyword, type, enabled) },
        onUpdateFilter = { viewModel.updateFilter(it) },
        onDeleteFilter = { viewModel.deleteFilter(it) },
        onToggleFilter = { filter, enabled -> viewModel.toggleFilter(filter, enabled) }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FiltersScreen(
    uiState: FiltersUiState,
    onAddFilter: (String, String, Boolean) -> Unit,
    onUpdateFilter: (FilterEntity) -> Unit,
    onDeleteFilter: (Int) -> Unit,
    onToggleFilter: (FilterEntity, Boolean) -> Unit
) {
    val view = LocalView.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var editing: FilterEntity? by remember { mutableStateOf(null) }
    var deleteConfirmFilter: FilterEntity? by remember { mutableStateOf(null) }
    var showAddAnimation by remember { mutableStateOf(false) }
    var showDeleteAnimation by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filters") },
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
                    editing = null
                    showDialog = true
                },
                modifier = Modifier.testTag(com.newton.notifix.presentation.common.TestTags.TAG_FILTERS_ADD_BUTTON)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text("Add Filter")
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(Spacing.md)
                .semantics(mergeDescendants = true) { contentDescription = "Filters Screen" }
        ) {
            // Active filters count
            val activeCount = uiState.filters.count { it.isEnabled }
            if (uiState.filters.isNotEmpty()) {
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "$activeCount of ${uiState.filters.size} filters active",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.md))
            }
            
            Crossfade(targetState = uiState.filters.isEmpty()) { isEmpty ->
                if (isEmpty) {
                    EmptyState(
                        icon = Icons.Default.Settings,
                        title = "No filters added yet",
                        description = "Add filters to automatically block notifications containing specific keywords.",
                        actionLabel = "Add Filter",
                        onAction = {
                            editing = null
                            showDialog = true
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        items(uiState.filters, key = { it.id }) { item ->
                            FilterCard(
                                item = item,
                                onToggle = { enabled ->
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    onToggleFilter(item, enabled)
                                },
                                onEdit = {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    editing = item
                                    showDialog = true
                                },
                                onDelete = {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    deleteConfirmFilter = item
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddEditFilterDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { keyword, type, enabled ->
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                if (editing == null) {
                    onAddFilter(keyword, type, enabled)
                    showAddAnimation = true
                    scope.launch {
                        delay(1000)
                        showAddAnimation = false
                    }
                    SnackbarManager.showMessage("Filter added")
                } else {
                    onUpdateFilter(editing!!.copy(keyword = keyword, filterType = type, isEnabled = enabled))
                    SnackbarManager.showMessage("Filter updated")
                }
                showDialog = false
                editing = null
            }
        )
    }

    // Delete confirmation dialog
    if (deleteConfirmFilter != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmFilter = null },
            title = {
                Text(
                    "Delete filter?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("The filter \"${deleteConfirmFilter!!.keyword}\" will be permanently removed.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onDeleteFilter(deleteConfirmFilter!!.id)
                        showDeleteAnimation = true
                        scope.launch {
                            delay(1000)
                            showDeleteAnimation = false
                        }
                        SnackbarManager.showMessage("Filter deleted")
                        deleteConfirmFilter = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deleteConfirmFilter = null }) {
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
                    stringResource(R.string.filters_help_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(stringResource(R.string.filters_help_description))
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }
    
    // Add filter success animation
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        BlockSuccessAnimation(visible = showAddAnimation)
    }
    
    // Delete filter animation
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (showDeleteAnimation) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Deleted",
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun FilterCard(
    item: FilterEntity,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val filterTypeIcon = when (item.filterType.lowercase()) {
        "contains" -> Icons.Default.Search
        "exact" -> Icons.Default.CheckCircle
        "regex" -> Icons.Default.Star
        else -> Icons.Default.Settings
    }
    
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .semantics(mergeDescendants = true) {
                contentDescription = "Filter for ${item.keyword}, type ${item.filterType}. Currently ${if (item.isEnabled) "enabled" else "disabled"}."
            },
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level1)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(Spacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = filterTypeIcon,
                        contentDescription = null,
                        modifier = Modifier.size(IconSize.md),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.keyword,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            AssistChip(
                                onClick = {},
                                label = { Text(item.filterType.lowercase().replaceFirstChar { it.uppercase() }) },
                                colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = item.isEnabled,
                        onCheckedChange = onToggle
                    )
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit filter",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete filter",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddEditFilterDialog(
    initial: FilterEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean) -> Unit
) {
    var keyword by remember { mutableStateOf(TextFieldValue(initial?.keyword ?: "")) }
    var type by remember { mutableStateOf(initial?.filterType?.lowercase() ?: "contains") }
    var enabled by remember { mutableStateOf(initial?.isEnabled ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Add Filter" else "Edit Filter",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = if (initial == null) "Add filter dialog" else "Edit filter dialog"
                }
            ) {
                OutlinedTextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    label = { Text("Keyword") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(com.newton.notifix.presentation.common.TestTags.TAG_FILTERS_DIALOG_KEYWORD_FIELD),
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    }
                )
                
                Text(
                    "Filter Type",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
                
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SegmentedButton(
                        selected = type == "contains",
                        onClick = { type = "contains" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(IconSize.sm))
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text("Contains")
                    }
                    SegmentedButton(
                        selected = type == "exact",
                        onClick = { type = "exact" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(IconSize.sm))
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text("Exact")
                    }
                    SegmentedButton(
                        selected = type == "regex",
                        onClick = { type = "regex" },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(IconSize.sm))
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text("Regex")
                    }
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                    Text("Enabled", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(keyword.text, type, enabled) },
                enabled = keyword.text.isNotBlank(),
                modifier = Modifier.testTag(com.newton.notifix.presentation.common.TestTags.TAG_FILTERS_DIALOG_SAVE_BUTTON)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
