package com.newton.notifix.presentation.notifications

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import android.text.format.DateUtils
import androidx.compose.foundation.background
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import android.view.HapticFeedbackConstants
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.presentation.components.AppIcon
import com.newton.notifix.presentation.components.EmptyState
import com.newton.notifix.ui.theme.Elevation
import com.newton.notifix.ui.theme.IconSize
import com.newton.notifix.ui.theme.NotificationAllowed
import com.newton.notifix.ui.theme.NotificationBlocked
import com.newton.notifix.ui.theme.Spacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class, ExperimentalFoundationApi::class)
@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    NotificationsScreen(
        uiState = state,
        onSetFilter = { viewModel.setFilter(it) },
        onRefresh = { viewModel.refresh() },
        onDeleteNotification = { viewModel.deleteNotification(it) },
        onBlockApp = { pkg, name -> viewModel.blockApp(pkg, name) }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class, ExperimentalFoundationApi::class)
@Composable
fun NotificationsScreen(
    uiState: NotificationsUiState,
    onSetFilter: (NotificationsFilter) -> Unit,
    onRefresh: () -> Unit = {},
    onDeleteNotification: (Int) -> Unit = {},
    onBlockApp: (String, String?) -> Unit = { _, _ -> }
) {
    val view = LocalView.current
    val refreshState = rememberPullRefreshState(uiState.isLoading, onRefresh)
    var selected: NotificationEntity? by remember { mutableStateOf(null) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var deleteConfirmId: Int? by remember { mutableStateOf(null) }
    var blockConfirmApp: Pair<String, String?>? by remember { mutableStateOf(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.md)
            .pullRefresh(refreshState)
            .semantics(mergeDescendants = true) { contentDescription = "Notifications Screen" }
    ) {
        // Filter chips with icons
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            FilterChip(
                selected = uiState.filter == NotificationsFilter.ALL,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onSetFilter(NotificationsFilter.ALL)
                },
                label = { Text("All") },
                modifier = Modifier.testTag(com.newton.notifix.presentation.common.TestTags.TAG_NOTIFICATIONS_FILTER_ALL),
                leadingIcon = if (uiState.filter == NotificationsFilter.ALL) {
                    { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(IconSize.sm)) }
                } else null
            )
            FilterChip(
                selected = uiState.filter == NotificationsFilter.BLOCKED,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onSetFilter(NotificationsFilter.BLOCKED)
                },
                label = { Text("Blocked") },
                modifier = Modifier.testTag(com.newton.notifix.presentation.common.TestTags.TAG_NOTIFICATIONS_FILTER_BLOCKED),
                leadingIcon = if (uiState.filter == NotificationsFilter.BLOCKED) {
                    { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(IconSize.sm)) }
                } else null
            )
            FilterChip(
                selected = uiState.filter == NotificationsFilter.ALLOWED,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onSetFilter(NotificationsFilter.ALLOWED)
                },
                label = { Text("Allowed") },
                modifier = Modifier.testTag(com.newton.notifix.presentation.common.TestTags.TAG_NOTIFICATIONS_FILTER_ALLOWED),
                leadingIcon = if (uiState.filter == NotificationsFilter.ALLOWED) {
                    { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(IconSize.sm)) }
                } else null
            )
        }

        Spacer(Modifier.height(Spacing.md))

        Crossfade(targetState = uiState.notifications.isEmpty() && !uiState.isLoading) { isEmpty ->
            if (isEmpty) {
                EmptyState(
                    icon = Icons.Default.Settings,
                    title = "No notifications yet",
                    description = "They'll show up here when available.",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    items(uiState.notifications, key = { it.id }) { item ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                when (value) {
                                    SwipeToDismissBoxValue.EndToStart -> {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        deleteConfirmId = item.id
                                        false // Don't dismiss yet, wait for confirmation
                                    }
                                    SwipeToDismissBoxValue.StartToEnd -> {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        blockConfirmApp = item.packageName to item.appName
                                        false // Don't dismiss yet, wait for confirmation
                                    }
                                    else -> false
                                }
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = !item.isBlocked,
                            enableDismissFromEndToStart = true,
                            backgroundContent = {
                                SwipeBackground(
                                    dismissState = dismissState,
                                    isBlocked = item.isBlocked
                                )
                            },
                            modifier = Modifier,
                            content = {
                                NotificationCard(
                                    entity = item,
                                    onClick = { selected = item }
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (selected != null) {
        ModalBottomSheet(
            onDismissRequest = { selected = null },
            sheetState = bottomSheetState
        ) {
            NotificationDetail(entity = selected!!, onClose = {
                scope.launch { bottomSheetState.hide() }.invokeOnCompletion { selected = null }
            })
        }
    }

    // Delete confirmation dialog
    if (deleteConfirmId != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmId = null },
            title = {
                Text(
                    "Delete notification?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("This notification will be permanently removed from your history.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNotification(deleteConfirmId!!)
                        deleteConfirmId = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deleteConfirmId = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Block app confirmation dialog
    if (blockConfirmApp != null) {
        AlertDialog(
            onDismissRequest = { blockConfirmApp = null },
            title = {
                Text(
                    "Block app?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("All future notifications from ${blockConfirmApp!!.second ?: blockConfirmApp!!.first} will be blocked.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBlockApp(blockConfirmApp!!.first, blockConfirmApp!!.second)
                        blockConfirmApp = null
                    }
                ) {
                    Text("Block")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { blockConfirmApp = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SwipeBackground(
    dismissState: androidx.compose.material3.SwipeToDismissBoxState,
    isBlocked: Boolean
) {
    val alignment = when (dismissState.dismissDirection) {
        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
        SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    
    val (backgroundColor, icon, text) = when {
        dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd -> {
            Triple(
                MaterialTheme.colorScheme.primaryContainer,
                Icons.Default.Close,
                "Block"
            )
        }
        dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart -> {
            Triple(
                MaterialTheme.colorScheme.errorContainer,
                Icons.Default.Delete,
                "Delete"
            )
        }
        else -> {
            Triple(Color.Transparent, null, "")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = alignment
    ) {
        if (icon != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.padding(Spacing.lg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
                    modifier = Modifier.size(IconSize.lg)
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            }
        }
    }
}

@Composable
private fun NotificationCard(entity: NotificationEntity, onClick: () -> Unit) {
    val cardColor = if (entity.isBlocked) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .semantics(mergeDescendants = true) {
                val status = if (entity.isBlocked) "Blocked" else "Allowed"
                contentDescription = "Notification from ${entity.appName}. Title: ${entity.title}. Status: $status. Tap to view details."
            },
        colors = CardDefaults.cardColors(containerColor = cardColor),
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
                    AppIcon(packageName = entity.packageName, iconBytes = entity.icon, size = IconSize.lg)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entity.appName ?: entity.packageName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!entity.title.isNullOrBlank()) {
                            Text(
                                text = entity.title ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(Spacing.sm))
                Text(
                    text = DateUtils.getRelativeTimeSpanString(entity.timestamp).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            if (!entity.text.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = entity.text ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(Spacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                AssistChip(
                    onClick = {},
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = if (entity.isBlocked) Icons.Default.Close else Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(IconSize.xs),
                                tint = if (entity.isBlocked) {
                                    NotificationBlocked
                                } else {
                                    NotificationAllowed
                                }
                            )
                            Text(if (entity.isBlocked) "Blocked" else "Allowed")
                        }
                    },
                    colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                        containerColor = if (entity.isBlocked) {
                            NotificationBlocked.copy(alpha = 0.1f)
                        } else {
                            NotificationAllowed.copy(alpha = 0.1f)
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun NotificationDetail(entity: NotificationEntity, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.lg)
            .semantics(mergeDescendants = true) { contentDescription = "Notification Details" },
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            AppIcon(packageName = entity.packageName, iconBytes = entity.icon, size = IconSize.xl)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    entity.appName ?: entity.packageName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(
                    onClick = {},
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = if (entity.isBlocked) Icons.Default.Close else Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(IconSize.xs),
                                tint = if (entity.isBlocked) NotificationBlocked else NotificationAllowed
                            )
                            Text(if (entity.isBlocked) "Blocked" else "Allowed")
                        }
                    },
                    colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                        containerColor = if (entity.isBlocked) {
                            NotificationBlocked.copy(alpha = 0.1f)
                        } else {
                            NotificationAllowed.copy(alpha = 0.1f)
                        }
                    )
                )
            }
        }
        
        Divider()
        
        if (!entity.title.isNullOrBlank()) {
            Column {
                Text("Title", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(entity.title!!, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (!entity.text.isNullOrBlank()) {
            Column {
                Text("Text", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(entity.text!!, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Column {
            Text("When", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(DateUtils.getRelativeTimeSpanString(entity.timestamp).toString(), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
