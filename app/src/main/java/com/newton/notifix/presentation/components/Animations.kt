package com.newton.notifix.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newton.notifix.ui.theme.Spacing
import kotlinx.coroutines.delay

/**
 * Shimmer loading effect for skeleton screens
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    isLoading: Boolean = true
) {
    val shimmerAlpha by animateFloatAsState(
        targetValue = if (isLoading) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "shimmer"
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = shimmerAlpha * 0.3f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = shimmerAlpha * 0.5f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = shimmerAlpha * 0.3f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 0f)
                ),
                shape = RoundedCornerShape(Spacing.md)
            )
    )
}

/**
 * Success checkmark animation with scale and fade
 */
@Composable
fun SuccessAnimation(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    message: String? = null
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "success-alpha"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = 300f
        ),
        label = "success-scale"
    )
    
    Box(
        modifier = modifier
            .alpha(alpha)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Spacing.sm)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success",
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            if (message != null) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Progress indicator with optional message
 */
@Composable
fun ProgressIndicator(
    modifier: Modifier = Modifier,
    message: String? = null,
    progress: Float? = null
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Spacing.md)
    ) {
        if (progress != null) {
            CircularProgressIndicator(
                progress = progress,
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Celebratory animation for milestones (e.g., "100 notifications blocked!")
 */
@Composable
fun CelebrationAnimation(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    message: String,
    onAnimationComplete: () -> Unit = {}
) {
    var showAnimation by remember { mutableStateOf(visible) }
    val alpha by animateFloatAsState(
        targetValue = if (showAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "celebration-alpha"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (showAnimation) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 200f
        ),
        label = "celebration-scale"
    )
    
    LaunchedEffect(visible) {
        if (visible) {
            showAnimation = true
            delay(2000)
            showAnimation = false
            delay(500)
            onAnimationComplete()
        }
    }
    
    if (showAnimation || alpha > 0f) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .alpha(alpha)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.scale(scale),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Spacing.md)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Celebration",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 20.sp
                )
            }
        }
    }
}

/**
 * Block action success animation - shows when a notification is blocked
 */
@Composable
fun BlockSuccessAnimation(
    modifier: Modifier = Modifier,
    visible: Boolean = true
) {
    var showAnimation by remember { mutableStateOf(visible) }
    val alpha by animateFloatAsState(
        targetValue = if (showAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "block-success-alpha"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (showAnimation) 1f else 0.7f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = 400f
        ),
        label = "block-success-scale"
    )
    
    LaunchedEffect(visible) {
        if (visible) {
            showAnimation = true
            delay(800)
            showAnimation = false
        }
    }
    
    if (showAnimation || alpha > 0f) {
        Box(
            modifier = modifier
                .alpha(alpha)
                .scale(scale),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Blocked",
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

