package com.newton.notifix.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.newton.notifix.ui.theme.Elevation
import com.newton.notifix.ui.theme.IconSize
import com.newton.notifix.ui.theme.Spacing
import com.newton.notifix.util.isNotificationListenerEnabled
import com.newton.notifix.util.openNotificationListenerSettings

@Composable
fun NotificationAccessScreen(
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var enabled by remember { mutableStateOf(isNotificationListenerEnabled(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = null,
            modifier = Modifier.size(IconSize.xl * 2),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                "Enable notification access",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                "To block spam, Notifix needs Notification Access. Enable it for the app on the next screen.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Instructions card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level1)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text(
                    "How to enable:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "1. Tap 'Open settings' below",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "2. Find 'Notifix' in the list",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "3. Toggle the switch to enable",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "4. Return here and tap 'I've enabled it'",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Button(
            onClick = { openNotificationListenerSettings(context) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.md)
        ) {
            Text("Open settings")
        }

        FilledTonalButton(
            onClick = { enabled = isNotificationListenerEnabled(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("I've enabled it")
        }

        Button(
            onClick = onContinue,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.md)
        ) {
            Text("Finish setup")
        }
        FilledTonalButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}
