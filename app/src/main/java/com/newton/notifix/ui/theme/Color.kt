package com.newton.notifix.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val Primary = Color(0xFF6750A4)
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFEADDFF)
val OnPrimaryContainer = Color(0xFF21005D)
val Secondary = Color(0xFF625B71)
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = Color(0xFFE8DEF8)
val OnSecondaryContainer = Color(0xFF1D192B)
val Tertiary = Color(0xFF7D5260)
val OnTertiary = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFFFFD8E4)
val OnTertiaryContainer = Color(0xFF31111D)
val Error = Color(0xFFB3261E)
val OnError = Color(0xFFFFFFFF)
val ErrorContainer = Color(0xFFF9DEDC)
val OnErrorContainer = Color(0xFF410E0B)
val Background = Color(0xFFFFFBFE)
val OnBackground = Color(0xFF1C1B1F)
val Surface = Color(0xFFFFFBFE)
val OnSurface = Color(0xFF1C1B1F)
val SurfaceVariant = Color(0xFFE7E0EC)
val OnSurfaceVariant = Color(0xFF49454F)
val Outline = Color(0xFF79747E)
val SurfaceTint = Color(0xFF6750A4)

val DarkPrimary = Color(0xFFD0BCFF)
val DarkOnPrimary = Color(0xFF381E72)
val DarkPrimaryContainer = Color(0xFF4F378B)
val DarkOnPrimaryContainer = Color(0xFFEADDFF)
val DarkSecondary = Color(0xFFCCC2DC)
val DarkOnSecondary = Color(0xFF332D41)
val DarkSecondaryContainer = Color(0xFF4A4458)
val DarkOnSecondaryContainer = Color(0xFFE8DEF8)
val DarkTertiary = Color(0xFFEFB8C8)
val DarkOnTertiary = Color(0xFF492532)
val DarkTertiaryContainer = Color(0xFF633B48)
val DarkOnTertiaryContainer = Color(0xFFFFD8E4)
val DarkError = Color(0xFFF2B8B5)
val DarkOnError = Color(0xFF601410)
val DarkErrorContainer = Color(0xFF8C1D18)
val DarkOnErrorContainer = Color(0xFFF9DEDC)
val DarkBackground = Color(0xFF1C1B1F)
val DarkOnBackground = Color(0xFFE6E1E5)
val DarkSurface = Color(0xFF1C1B1F)
val DarkOnSurface = Color(0xFFE6E1E5)
val DarkSurfaceVariant = Color(0xFF49454F)
val DarkOnSurfaceVariant = Color(0xFFCAC4D0)
val DarkOutline = Color(0xFF938F99)
val DarkSurfaceTint = Color(0xFFD0BCFF)

// Semantic colors for success, warning, info states
val Success = Color(0xFF4CAF50)
val OnSuccess = Color(0xFFFFFFFF)
val SuccessContainer = Color(0xFFC8E6C9)
val OnSuccessContainer = Color(0xFF1B5E20)

val Warning = Color(0xFFFF9800)
val OnWarning = Color(0xFFFFFFFF)
val WarningContainer = Color(0xFFFFE0B2)
val OnWarningContainer = Color(0xFFE65100)

val Info = Color(0xFF2196F3)
val OnInfo = Color(0xFFFFFFFF)
val InfoContainer = Color(0xFFBBDEFB)
val OnInfoContainer = Color(0xFF0D47A1)

// Dark theme semantic colors
val DarkSuccess = Color(0xFF81C784)
val DarkOnSuccess = Color(0xFF1B5E20)
val DarkSuccessContainer = Color(0xFF388E3C)
val DarkOnSuccessContainer = Color(0xFFC8E6C9)

val DarkWarning = Color(0xFFFFB74D)
val DarkOnWarning = Color(0xFFE65100)
val DarkWarningContainer = Color(0xFFF57C00)
val DarkOnWarningContainer = Color(0xFFFFE0B2)

val DarkInfo = Color(0xFF64B5F6)
val DarkOnInfo = Color(0xFF0D47A1)
val DarkInfoContainer = Color(0xFF1976D2)
val DarkOnInfoContainer = Color(0xFFBBDEFB)

// Semantic action colors - consistent across the app
// Red for blocked/danger actions
val BlockedColor = Color(0xFFB3261E) // Material Error color for consistency
val BlockedContainer = Color(0xFFF9DEDC) // Error container
val OnBlocked = Color(0xFFFFFFFF) // White on blocked

// Green for allowed/safe actions  
val AllowedColor = Color(0xFF4CAF50) // Success green
val AllowedContainer = Color(0xFFC8E6C9) // Success container
val OnAllowed = Color(0xFFFFFFFF) // White on allowed

// Blue for informational actions
val InfoColor = Color(0xFF2196F3) // Info blue
val InfoActionContainer = Color(0xFFBBDEFB) // Info container
val OnInfoAction = Color(0xFFFFFFFF) // White on info

// Dark theme semantic action colors
val DarkBlockedColor = Color(0xFFF2B8B5) // Lighter red for dark theme
val DarkBlockedContainer = Color(0xFF8C1D18) // Darker container
val DarkOnBlocked = Color(0xFF601410) // Dark text on blocked

val DarkAllowedColor = Color(0xFF81C784) // Lighter green for dark theme
val DarkAllowedContainer = Color(0xFF388E3C) // Darker container
val DarkOnAllowed = Color(0xFF1B5E20) // Dark text on allowed

val DarkInfoColor = Color(0xFF64B5F6) // Lighter blue for dark theme
val DarkInfoActionContainer = Color(0xFF1976D2) // Darker container
val DarkOnInfoAction = Color(0xFF0D47A1) // Dark text on info

// Notification type colors - using semantic colors for consistency
val NotificationPromo = BlockedColor // Promotional = spam = blocked color
val NotificationUrgent = Warning // Urgent = warning color
val NotificationFinancial = AllowedColor // Financial = important = allowed color
val NotificationAds = BlockedColor // Ads = spam = blocked color
val NotificationBlocked = BlockedColor // Explicitly blocked
val NotificationAllowed = AllowedColor // Explicitly allowed

// Dark theme notification colors
val DarkNotificationPromo = DarkBlockedColor
val DarkNotificationUrgent = DarkWarning
val DarkNotificationFinancial = DarkAllowedColor
val DarkNotificationAds = DarkBlockedColor
val DarkNotificationBlocked = DarkBlockedColor
val DarkNotificationAllowed = DarkAllowedColor
