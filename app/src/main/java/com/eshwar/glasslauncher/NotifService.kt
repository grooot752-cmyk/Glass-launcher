package com.eshwar.glasslauncher

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject

class NotifService : NotificationListenerService() {
    companion object {
        @Volatile var items: List<JSONObject> = emptyList()
        @Volatile var inst: NotifService? = null
    }

    override fun onListenerConnected() { inst = this; refresh() }
    override fun onListenerDisconnected() { inst = null }
    override fun onNotificationPosted(sbn: StatusBarNotification) = refresh()
    override fun onNotificationRemoved(sbn: StatusBarNotification) = refresh()

    private fun refresh() {
        items = try {
            activeNotifications.filter { !it.isOngoing }.map {
                val e = it.notification.extras
                JSONObject()
                    .put("key", it.key)
                    .put("pkg", it.packageName)
                    .put("title", e.getCharSequence("android.title")?.toString() ?: "")
                    .put("text", e.getCharSequence("android.text")?.toString() ?: "")
                    .put("t", it.postTime)
            }
        } catch (e: Exception) { emptyList() }
    }
}
