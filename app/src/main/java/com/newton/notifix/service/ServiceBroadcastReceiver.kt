package com.newton.notifix.service

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService

class ServiceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REQUEST_REBIND -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    NotificationListenerService.requestRebind(
                        ComponentName(context, NotificationMonitorService::class.java)
                    )
                }
            }
            ACTION_QUERY_STATUS -> {
                val enabled = ServiceUtils.isNotificationListenerEnabled(context)
                val reply = Intent(ACTION_SERVICE_STATUS)
                    .putExtra(EXTRA_SERVICE_ENABLED, enabled)
                context.sendBroadcast(reply)
            }
        }
    }

    companion object {
        const val ACTION_REQUEST_REBIND = "com.newton.notifix.ACTION_REQUEST_REBIND"
        const val ACTION_QUERY_STATUS = "com.newton.notifix.ACTION_QUERY_STATUS"
        const val ACTION_SERVICE_STATUS = "com.newton.notifix.ACTION_SERVICE_STATUS"
        const val ACTION_NOTIFICATION_BLOCKED = "com.newton.notifix.ACTION_NOTIFICATION_BLOCKED"
        const val EXTRA_SERVICE_ENABLED = "extra_service_enabled"
        const val EXTRA_PACKAGE = "extra_package"
        const val EXTRA_TITLE = "extra_title"
    }
}

