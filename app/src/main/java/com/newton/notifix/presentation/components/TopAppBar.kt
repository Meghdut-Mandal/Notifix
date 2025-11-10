package com.newton.notifix.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.newton.notifix.ui.theme.IconSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotifixTopAppBar(
    title: String,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    serviceStatus: ServiceStatus? = null,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = { navigationIcon?.invoke() },
        actions = {
            serviceStatus?.let { status ->
                ServiceStatusIndicator(status = status)
            }
            actions()
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
    )
}

data class ServiceStatus(
    val isServiceEnabled: Boolean,
    val isFilteringEnabled: Boolean
)

@Composable
private fun ServiceStatusIndicator(status: ServiceStatus) {
    val (icon, color, contentDesc) = when {
        !status.isServiceEnabled -> Triple(
            Icons.Default.Warning,
            MaterialTheme.colorScheme.error,
            "Service inactive"
        )
        !status.isFilteringEnabled -> Triple(
            Icons.Default.Warning,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Service active but filtering disabled"
        )
        else -> Triple(
            Icons.Default.CheckCircle,
            MaterialTheme.colorScheme.primary,
            "Service active and filtering enabled"
        )
    }
    
    Icon(
        imageVector = icon,
        contentDescription = contentDesc,
        tint = color,
        modifier = Modifier
            .size(IconSize.md)
            .padding(end = 8.dp)
    )
}
