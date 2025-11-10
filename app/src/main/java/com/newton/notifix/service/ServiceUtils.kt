package com.newton.notifix.service

import android.content.ComponentName
import android.content.Context
import android.provider.Settings

object ServiceUtils {
    fun isNotificationListenerEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val myComponent = ComponentName(context, NotificationMonitorService::class.java).flattenToString()
        return flat.split(":").any { it.equals(myComponent, ignoreCase = true) }
    }
}

