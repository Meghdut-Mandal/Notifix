package com.newton.notifix.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.newton.notifix.util.isNotificationListenerEnabled
import com.newton.notifix.util.openNotificationListenerSettings

@Composable
fun NotificationAccessScreen(
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(isNotificationListenerEnabled(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Enable notification access", style = MaterialTheme.typography.headlineMedium)
        Text(
            "To block spam, Notifix needs Notification Access. Enable it for the app on the next screen.",
            style = MaterialTheme.typography.bodyLarge
        )

        Button(onClick = { openNotificationListenerSettings(context) }) {
            Text("Open settings")
        }

        Button(onClick = { enabled = isNotificationListenerEnabled(context) }) {
            Text("I've enabled it")
        }

        Button(onClick = onContinue, enabled = enabled) { Text("Finish setup") }
        Button(onClick = onBack) { Text("Back") }
    }
}

