package com.newton.notifix.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.newton.notifix.R
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.FilterRepository
import com.newton.notifix.domain.repository.NotificationRepository
import com.newton.notifix.domain.util.SpamAnalyzer
import com.newton.notifix.domain.util.AppCategoryClassifier
import com.newton.notifix.service.ServiceBroadcastReceiver.Companion.ACTION_NOTIFICATION_BLOCKED
import com.newton.notifix.service.ServiceBroadcastReceiver.Companion.ACTION_SERVICE_STATUS
import com.newton.notifix.service.ServiceBroadcastReceiver.Companion.EXTRA_PACKAGE
import com.newton.notifix.service.ServiceBroadcastReceiver.Companion.EXTRA_TITLE
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationMonitorService : NotificationListenerService() {

    @Inject lateinit var notificationRepository: NotificationRepository
    @Inject lateinit var filterRepository: FilterRepository
    @Inject lateinit var blockedAppRepository: BlockedAppRepository
    @Inject lateinit var preferencesManager: PreferencesManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createServiceChannel()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        showForegroundNotification()
        // Announce status to interested listeners
        sendBroadcast(Intent(ACTION_SERVICE_STATUS))
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        // Attempt to rebind on supported versions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            requestRebind(ComponentName(this.packageName, javaClass.name))
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        serviceScope.launch {
            handleNotification(sbn)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)
        // No-op for MVP
    }

    override fun onBind(intent: Intent?): IBinder? {
        return super.onBind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Scope job will be cancelled with process; nothing special here.
    }

    private suspend fun handleNotification(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        val extras = sbn.notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val category = sbn.notification.category
        val priority = sbn.notification.priority

        val now = System.currentTimeMillis()

        // Check blocked apps
        val blockedApps = blockedAppRepository.getBlockedApps().first()
        val isPackageBlocked = blockedApps.any { it.packageName == pkg }

        // Check active keyword filters
        val activeFilters = filterRepository.getActive().first()
        val matchesFilter = if (!title.isNullOrBlank() || !text.isNullOrBlank()) {
            val haystack = ((title ?: "") + " " + (text ?: "")).lowercase()
            activeFilters.any { filter ->
                when (filter.filterType.lowercase()) {
                    "exact" -> haystack.split(" ").contains(filter.keyword.lowercase())
                    "regex" -> runCatching { Regex(filter.keyword, RegexOption.IGNORE_CASE).containsMatchIn(haystack) }.getOrDefault(false)
                    else -> haystack.contains(filter.keyword.lowercase())
                }
            }
        } else false

        // Spam analysis scoring with app category filtering (Week 2)
        val appCategory = AppCategoryClassifier.classify(this, pkg)
        val analysis = SpamAnalyzer.analyze(title, text, pkg, category, priority, appCategory)

        val shouldBlock = isPackageBlocked || matchesFilter || analysis.score >= 2

        if (shouldBlock) {
            cancelNotification(sbn.key)
        }

        // Persist notification record
        val entity = NotificationEntity(
            packageName = pkg,
            title = title,
            text = text,
            timestamp = now,
            isBlocked = shouldBlock,
            appName = safeAppName(this, pkg),
            icon = null
        )
        notificationRepository.insert(entity)

        // Update blocked app statistics if blocked
        if (shouldBlock) {
            val existing = blockedApps.find { it.packageName == pkg }
            val updated = if (existing != null) {
                existing.copy(
                    blockCount = existing.blockCount + 1,
                    lastBlockedTime = now
                )
            } else {
                BlockedAppEntity(
                    packageName = pkg,
                    appName = safeAppName(this, pkg),
                    blockCount = 1,
                    lastBlockedTime = now
                )
            }
            blockedAppRepository.insert(updated)

            // Broadcast blocked event
            sendBroadcast(Intent(ACTION_NOTIFICATION_BLOCKED).apply {
                putExtra(EXTRA_PACKAGE, pkg)
                putExtra(EXTRA_TITLE, title)
            })
        }

        // Increment simple counter
        val currentCount = preferencesManager.notificationCount.first()
        preferencesManager.setNotificationCount(currentCount + 1)
    }

    private fun showForegroundNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Monitoring notifications for spam")
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setOngoing(true)
            .setColor(Color.GRAY)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(SERVICE_NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(SERVICE_NOTIFICATION_ID, notification)
        }
        manager.notify(SERVICE_NOTIFICATION_ID, notification)
    }

    private fun createServiceChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                SERVICE_CHANNEL_ID,
                "Notifix Service",
                NotificationManager.IMPORTANCE_MIN
            )
            channel.setShowBadge(false)
            channel.lockscreenVisibility = Notification.VISIBILITY_SECRET
            manager.createNotificationChannel(channel)
        }
    }

    private fun safeAppName(context: Context, packageName: String): String? =
        runCatching {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo)?.toString()
        }.getOrNull()

    companion object {
        private const val SERVICE_CHANNEL_ID = "notifix_service_channel"
        private const val SERVICE_NOTIFICATION_ID = 1001
    }
}
