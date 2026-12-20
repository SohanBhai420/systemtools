package com.sohan.systemtools

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

data class NotifRecord(val packageName: String, val title: String, val text: String, val time: Long)

class NotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        recent.add(0, NotifRecord(sbn.packageName, title, text, sbn.postTime))
        if (recent.size > 100) recent = recent.take(100).toMutableList()
    }

    companion object {
        var recent: MutableList<NotifRecord> = mutableListOf()
        fun clearAll() { recent.clear() }
    }
}
