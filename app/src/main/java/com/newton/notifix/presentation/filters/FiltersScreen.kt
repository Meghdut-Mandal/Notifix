package com.newton.notifix.presentation.filters

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.animateItemPlacement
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.newton.notifix.data.local.entity.FilterEntity

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FiltersScreen(viewModel: FiltersViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editing: FilterEntity? by remember { mutableStateOf(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Filters") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { editing = null; showDialog = true }) { Text("Add Filter") }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(12.dp)
                .semantics(mergeDescendants = true) { contentDescription = "Filters Screen" }
        ) {
            Crossfade(targetState = state.filters.isEmpty()) { isEmpty ->
                if (isEmpty) {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No filters added yet")
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.filters, key = { it.id }) { item ->
                            ElevatedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItemPlacement()
                                    .animateContentSize()
                                    .semantics(mergeDescendants = true) { 
                                        contentDescription = "Filter for ${item.keyword}, type ${item.filterType}. Currently ${if (item.isEnabled) "enabled" else "disabled"}."
                                    }
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.keyword, style = MaterialTheme.typography.titleMedium)
                                            Text("Type: ${item.filterType}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Enabled")
                                            Checkbox(checked = item.isEnabled, onCheckedChange = { viewModel.toggleFilter(item, it) })
                                            IconButton(onClick = { editing = item; showDialog = true }) { Text("Edit") }
                                            IconButton(onClick = { viewModel.deleteFilter(item.id) }) { Text("Del") }
                                        }
                                    }
                                }
                            }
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
                if (editing == null) {
                    viewModel.addFilter(keyword, type, enabled)
                } else {
                    viewModel.updateFilter(editing!!.copy(keyword = keyword, filterType = type, isEnabled = enabled))
                }
                showDialog = false
            }
        )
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
        title = { Text(if (initial == null) "Add Filter" else "Edit Filter") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = if (initial == null) "Add filter dialog" else "Edit filter dialog" }
            ) {
                OutlinedTextField(value = keyword, onValueChange = { keyword = it }, label = { Text("Keyword") }, modifier = Modifier.fillMaxWidth())
                Text("Type")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == "contains", onClick = { type = "contains" })
                    Text("Contains")
                    Spacer(Modifier.height(0.dp).weight(1f))
                    RadioButton(selected = type == "exact", onClick = { type = "exact" })
                    Text("Exact")
                    Spacer(Modifier.height(0.dp).weight(1f))
                    RadioButton(selected = type == "regex", onClick = { type = "regex" })
                    Text("Regex")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = enabled, onCheckedChange = { enabled = it })
                    Text("Enabled")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(keyword.text, type, enabled) }) { Text("Save") }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}
