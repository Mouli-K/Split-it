package com.mouli.splitit.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mouli.splitit.R
import com.mouli.splitit.core.ActivityItem

class ActivityNotifier(
    private val context: Context,
) {

    private val preferences = context.getSharedPreferences("split_it_notifications", Context.MODE_PRIVATE)

    fun notifyNewActivities(userId: String, activities: List<ActivityItem>) {
        if (activities.isEmpty()) return
        ensureChannel()

        val key = "seen_$userId"
        val seen = preferences.getStringSet(key, emptySet()).orEmpty().toMutableSet()
        val orderedIds = activities.map { it.id }

        if (seen.isEmpty()) {
            preferences.edit().putStringSet(key, orderedIds.take(60).toSet()).apply()
            return
        }

        val newItems = activities
            .asReversed()
            .filter { it.id !in seen }
            .takeLast(5)

        if (newItems.isEmpty()) return

        newItems.forEach { item ->
            NotificationManagerCompat.from(context).notify(
                item.id.hashCode(),
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_split_it_logo)
                    .setContentTitle(item.title)
                    .setContentText(item.subtitle)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .build(),
            )
            seen += item.id
        }

        preferences.edit().putStringSet(key, seen.toList().takeLast(100).toSet()).apply()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Split.it activity",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Notifications for shared expenses, settlements, groups, and member activity."
            },
        )
    }

    private companion object {
        const val CHANNEL_ID = "split_it_activity_channel"
    }
}
