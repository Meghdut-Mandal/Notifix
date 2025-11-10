package com.newton.notifix.presentation.notifications

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import android.text.format.DateUtils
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.animateItemPlacement
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.presentation.components.AppIcon
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class, ExperimentalFoundationApi::class)
@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    val refreshState = rememberPullRefreshState(state.isLoading, { viewModel.refresh() })
    var selected: NotificationEntity? by remember { mutableStateOf(null) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .pullRefresh(refreshState)
            .semantics(mergeDescendants = true) { contentDescription = "Notifications Screen" }
    ) {
        // Filter chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.filter == NotificationsFilter.ALL,
                onClick = { viewModel.setFilter(NotificationsFilter.ALL) },
                label = { Text("All") }
            )
            FilterChip(
                selected = state.filter == NotificationsFilter.BLOCKED,
                onClick = { viewModel.setFilter(NotificationsFilter.BLOCKED) },
                label = { Text("Blocked") }
            )
            FilterChip(
                selected = state.filter == NotificationsFilter.ALLOWED,
                onClick = { viewModel.setFilter(NotificationsFilter.ALLOWED) },
                label = { Text("Allowed") }
            )
        }

        Spacer(Modifier.height(12.dp))

        Crossfade(targetState = state.notifications.isEmpty() && !state.isLoading) { isEmpty ->
            if (isEmpty) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No notifications yet")
                    Text("They’ll show up here when available.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.notifications, key = { it.id }) { item ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                when (value) {
                                    SwipeToDismissBoxValue.EndToStart -> {
                                        viewModel.deleteNotification(item.id)
                                        true
                                    }

                                    SwipeToDismissBoxValue.StartToEnd -> {
                                        viewModel.blockApp(item.packageName, item.appName)
                                        true
                                    }

                                    else -> false
                                }
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = true,
                            enableDismissFromEndToStart = true,
                            backgroundContent = {},
                            modifier = Modifier.animateItemPlacement(),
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
}

@Composable
private fun NotificationCard(entity: NotificationEntity, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick, 
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .semantics(mergeDescendants = true) {
                val status = if (entity.isBlocked) "Blocked" else "Allowed"
                contentDescription = "Notification from ${entity.appName}. Title: ${entity.title}. Status: $status. Tap to view details."
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIcon(packageName = entity.packageName, iconBytes = entity.icon, size = 36.dp)
                    Text(
                        text = entity.appName ?: entity.packageName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = DateUtils.getRelativeTimeSpanString(entity.timestamp).toString(),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            if (!entity.title.isNullOrBlank()) {
                Text(
                    text = entity.title ?: "",
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!entity.text.isNullOrBlank()) {
                Text(
                    text = entity.text ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(if (entity.isBlocked) "Blocked" else "Allowed") })
            }
        }
    }
}

@Composable
private fun NotificationDetail(entity: NotificationEntity, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .semantics(mergeDescendants = true) { contentDescription = "Notification Details" },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(entity.appName ?: entity.packageName, style = MaterialTheme.typography.titleLarge)
        Divider()
        if (!entity.title.isNullOrBlank()) {
            Text("Title", style = MaterialTheme.typography.labelLarge)
            Text(entity.title!!)
        }
        if (!entity.text.isNullOrBlank()) {
            Text("Text", style = MaterialTheme.typography.labelLarge)
            Text(entity.text!!)
        }
        Text("When", style = MaterialTheme.typography.labelLarge)
        Text(DateUtils.getRelativeTimeSpanString(entity.timestamp).toString())
        Text("Status", style = MaterialTheme.typography.labelLarge)
        Text(if (entity.isBlocked) "Blocked" else "Allowed")
        Spacer(Modifier.height(8.dp))
    }
}
