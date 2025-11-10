package com.newton.notifix.presentation.help

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import com.newton.notifix.presentation.components.NotifixTopAppBar
import com.newton.notifix.ui.theme.Elevation
import com.newton.notifix.ui.theme.IconSize
import com.newton.notifix.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .semantics(mergeDescendants = true) { contentDescription = "Help Screen" }
    ) {
        NotifixTopAppBar(
            title = "Help & Support",
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.semantics { contentDescription = "Navigate back" }
                    )
                }
            }
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            HelpSection(
                title = "Getting Started",
                items = listOf(
                    HelpItem(
                        question = "How do I set up filters?",
                        answer = "Go to the Filters tab and tap the + button. Enter a keyword you want to block. Notifications containing this keyword will be automatically blocked."
                    ),
                    HelpItem(
                        question = "What's the difference between Filters and Apps?",
                        answer = "Filters block notifications containing specific keywords across all apps. Apps blocking completely silences all notifications from specific apps. Use filters for content-based blocking and apps for complete app silencing."
                    ),
                    HelpItem(
                        question = "How do I enable the notification service?",
                        answer = "Go to Settings > Protection > Notification Service and enable it. You'll be taken to Android settings to grant notification access permission."
                    )
                )
            )
            
            HelpSection(
                title = "Using Filters",
                items = listOf(
                    HelpItem(
                        question = "What types of filters can I create?",
                        answer = "You can create filters that match keywords using 'contains', 'starts with', 'ends with', or 'equals' matching. This gives you flexibility in blocking spam patterns."
                    ),
                    HelpItem(
                        question = "Can I temporarily disable a filter?",
                        answer = "Yes, you can toggle any filter on or off from the Filters screen. Disabled filters won't block notifications until you re-enable them."
                    ),
                    HelpItem(
                        question = "How do I know if a notification was blocked?",
                        answer = "Go to the Notifications tab and filter by 'Blocked' to see all blocked notifications. You can see which filter matched each notification."
                    )
                )
            )
            
            HelpSection(
                title = "Troubleshooting",
                items = listOf(
                    HelpItem(
                        question = "Notifications aren't being blocked",
                        answer = "Make sure: 1) Notification Service is enabled in Settings, 2) Auto-block Notifications is enabled, 3) You have active filters created, 4) The notification categories you want are selected."
                    ),
                    HelpItem(
                        question = "The service keeps turning off",
                        answer = "Android may disable notification access if the app is force-stopped or battery optimization is too aggressive. Go to Settings > Apps > Notifix > Battery and set it to 'Unrestricted'."
                    ),
                    HelpItem(
                        question = "Can I export my filters?",
                        answer = "Yes! Go to Settings > Data > Export Filters to copy your filters to clipboard. You can share them or import them on another device using Import Filters."
                    )
                )
            )
            
            HelpSection(
                title = "Tips & Best Practices",
                items = listOf(
                    HelpItem(
                        question = "What keywords work best?",
                        answer = "Common spam keywords include: 'promo', 'sale', 'limited time', 'act now', 'click here'. Start with broad terms and refine based on what gets blocked."
                    ),
                    HelpItem(
                        question = "Should I block entire apps or use filters?",
                        answer = "Use filters when you want to block specific content but keep important notifications. Block entire apps when you want to completely silence an app."
                    ),
                    HelpItem(
                        question = "How do I manage blocked notifications?",
                        answer = "Use the Notifications tab to review what's been blocked. You can see patterns and adjust your filters accordingly. If something shouldn't be blocked, you can disable the matching filter."
                    )
                )
            )
            
            ContactSection()
        }
    }
}

@Composable
private fun HelpSection(
    title: String,
    items: List<HelpItem>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        items.forEach { item ->
            ExpandableHelpCard(item)
        }
    }
}

@Composable
private fun ExpandableHelpCard(
    item: HelpItem
) {
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level1),
        shape = RoundedCornerShape(Spacing.md)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(Spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(IconSize.sm),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        item.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.CheckCircle else Icons.Default.Info,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier.size(IconSize.sm),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            if (expanded) {
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text(
                    item.answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ContactSection() {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.level2),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(Spacing.md)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.md),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Need More Help?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            Text(
                "If you couldn't find what you're looking for, feel free to reach out to our support team.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:")
                            putExtra(Intent.EXTRA_EMAIL, arrayOf("support@notifix.app"))
                            putExtra(Intent.EXTRA_SUBJECT, "Notifix Support Request")
                        }
                        if (intent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(intent)
                        }
                    }
                    .padding(Spacing.md)
                    .semantics { contentDescription = "Contact support via email" },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.md),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Contact Support",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

private data class HelpItem(
    val question: String,
    val answer: String
)

