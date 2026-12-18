package com.example.system

import android.app.Notification
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

@Immutable
data class IphoneNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTimeMillis: Long,
    val isClearable: Boolean,
    val contentIntent: PendingIntent? = null
)

object AeroNotificationStore {
    private val _notifications = MutableStateFlow<List<IphoneNotificationItem>>(emptyList())
    val notifications: StateFlow<List<IphoneNotificationItem>> = _notifications.asStateFlow()

    private val _latestBanner = MutableStateFlow<IphoneNotificationItem?>(null)
    val latestBanner: StateFlow<IphoneNotificationItem?> = _latestBanner.asStateFlow()

    internal fun updateList(items: List<IphoneNotificationItem>, newestBanner: IphoneNotificationItem? = null) {
        _notifications.value = items
        if (newestBanner != null) {
            _latestBanner.value = newestBanner
        }
    }

    fun clearBanner() {
        _latestBanner.value = null
    }
}

class AeroNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instanceRef = WeakReference(this)
        syncAllNotifications(null)
    }

    override fun onListenerDisconnected() {
        instanceRef = null
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val posted = sbn?.let { toIphoneNotification(it) }
        syncAllNotifications(posted)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        syncAllNotifications(null)
    }

    private fun syncAllNotifications(newest: IphoneNotificationItem?) {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val mapped = active
            .asSequence()
            .filter { (it.notification.flags and Notification.FLAG_GROUP_SUMMARY) == 0 }
            .filter { it.packageName != packageName }
            .mapNotNull { toIphoneNotification(it) }
            .sortedByDescending { it.postTimeMillis }
            .distinctBy { it.key }
            .take(15)
            .toList()
        AeroNotificationStore.updateList(mapped, newest)
    }

    private fun toIphoneNotification(sbn: StatusBarNotification): IphoneNotificationItem? {
        if (sbn.packageName == packageName) return null
        val extras = sbn.notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))
            ?.toString()?.trim().orEmpty()
        if (title.isEmpty() && text.isEmpty()) return null

        val pm = applicationContext.packageManager
        val appLabel = runCatching {
            val info = pm.getApplicationInfo(sbn.packageName, 0)
            pm.getApplicationLabel(info).toString()
        }.getOrDefault(sbn.packageName)

        return IphoneNotificationItem(
            key = sbn.key,
            packageName = sbn.packageName,
            appName = appLabel,
            title = title.ifEmpty { appLabel },
            text = text,
            postTimeMillis = sbn.postTime,
            isClearable = sbn.isClearable,
            contentIntent = sbn.notification.contentIntent
        )
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<AeroNotificationListenerService>? = null

        fun isEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val expected = ComponentName(context, AeroNotificationListenerService::class.java).flattenToString()
            return flat.split(':').any { it.equals(expected, ignoreCase = true) }
        }

        fun openSettings(context: Context) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        }

        fun dismissNotification(key: String) {
            runCatching { instanceRef?.get()?.cancelNotification(key) }
            val current = AeroNotificationStore.notifications.value.filterNot { it.key == key }
            AeroNotificationStore.updateList(current)
        }

        fun clearAllClearable() {
            val svc = instanceRef?.get()
            AeroNotificationStore.notifications.value.filter { it.isClearable }.forEach { item ->
                runCatching { svc?.cancelNotification(item.key) }
            }
            AeroNotificationStore.updateList(
                AeroNotificationStore.notifications.value.filterNot { it.isClearable }
            )
        }

        @Suppress("DEPRECATION")
        fun openNotification(context: Context, item: IphoneNotificationItem): Boolean {
            val appCtx = context.applicationContext ?: context
            val pending = item.contentIntent
            if (pending != null) {
                val sent = runCatching {
                    val fillIn = Intent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        val options = android.app.ActivityOptions.makeBasic()
                            .setPendingIntentBackgroundActivityStartMode(
                                android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                            )
                        pending.send(appCtx, 0, fillIn, null, null, null, options.toBundle())
                    } else {
                        pending.send(appCtx, 0, fillIn)
                    }
                    true
                }.getOrDefault(false)
                if (sent) {
                    if (item.isClearable) {
                        dismissNotification(item.key)
                    }
                    return true
                }
            }

            // Fallback: open the sending app's launcher activity directly
            val pm = appCtx.packageManager
            val fallbackLaunch = pm.getLaunchIntentForPackage(item.packageName) ?: run {
                val query = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setPackage(item.packageName)
                }
                val resolved = pm.queryIntentActivities(query, 0).firstOrNull()?.activityInfo
                if (resolved != null) {
                    Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        setClassName(resolved.packageName, resolved.name)
                    }
                } else null
            }

            return if (fallbackLaunch != null) {
                runCatching {
                    fallbackLaunch.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                    )
                    appCtx.startActivity(fallbackLaunch)
                    if (item.isClearable) {
                        dismissNotification(item.key)
                    }
                    true
                }.getOrDefault(false)
            } else {
                false
            }
        }
    }
}
