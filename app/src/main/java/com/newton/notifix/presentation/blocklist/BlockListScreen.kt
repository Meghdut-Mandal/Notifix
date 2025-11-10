package com.newton.notifix.presentation.blocklist

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.animateItemPlacement
import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.newton.notifix.presentation.components.AppIcon

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BlockListScreen(viewModel: BlockListViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    var showPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Blocked Apps") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showPicker = true }) { Text("Add App") }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(12.dp)
                .semantics(mergeDescendants = true) { contentDescription = "Blocked Apps Screen" }
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.setQuery(it) },
                label = { Text("Search") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            if (state.apps.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No blocked apps")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.apps, key = { it.packageName }) { app ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItemPlacement()
                                .animateContentSize()
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "${app.appName} with ${app.blockCount} blocks. Tap to unblock."
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AppIcon(packageName = app.packageName, iconBytes = null, size = 36.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(app.appName ?: app.packageName)
                                        Text("Blocks: ${app.blockCount}")
                                    }
                                }
                                Button(onClick = { viewModel.unblock(app.packageName) }) { Text("Unblock") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPicker) {
        AppPickerDialog(onDismiss = { showPicker = false }, onSelect = { pkg, name ->
            viewModel.add(pkg, name)
            showPicker = false
        })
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
        title = { Text("Pick an app to block") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query, 
                    onValueChange = { query = it }, 
                    label = { Text("Search apps") }, 
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Search for an app to block" }
                )
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(filtered, key = { it.packageName }) { info ->
                        val name = pm.getApplicationLabel(info).toString()
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .semantics(mergeDescendants = true) { contentDescription = "Block $name" },
                            onClick = { onSelect(info.packageName, name) }
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(name)
                                    Text(info.packageName, style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Block")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Close") } }
    )
}
