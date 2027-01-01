package com.lichvannien.giapha.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lichvannien.giapha.MainActivity
import com.lichvannien.giapha.R
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.data.model.Event
import java.time.LocalDate

object NotificationChannels {
    const val CHANNEL_EVENTS = "event_reminders"
    const val CHANNEL_WALLPAPER = "wallpaper_updates"
    private const val WALLPAPER_NOTIFICATION_ID = 9001

    fun create(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val events = NotificationChannel(
            CHANNEL_EVENTS,
            context.getString(R.string.channel_events_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.channel_events_description)
            enableVibration(true)
        }
        val wallpaper = NotificationChannel(
            CHANNEL_WALLPAPER,
            context.getString(R.string.channel_wallpaper_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.channel_wallpaper_description)
        }
        manager.createNotificationChannels(listOf(events, wallpaper))
        LockscreenCalendar.ensureChannel(context)
    }

    fun notifyEvent(
        context: Context,
        eventId: String,
        title: String,
        note: String,
        leadDays: Int,
        occurrence: LocalDate,
    ) {
        if (!canNotify(context)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) return
        val content = when {
            leadDays > 0 -> "Còn $leadDays ngày · ${CalendarFormat.solar(occurrence)}"
            else -> "Hôm nay · ${CalendarFormat.solar(occurrence)}"
        } + if (note.isNotBlank()) " · $note" else ""
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_EVENT_ID, eventId)
        }
        val pending = PendingIntent.getActivity(
            context,
            eventId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_EVENTS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (leadDays > 0) "Sắp đến: $title" else "Hôm nay: $title")
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(eventId.hashCode() and 0x7fffffff, notification)
    }

    fun notifyWallpaper(context: Context, message: String) {
        if (!canNotify(context)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_WALLPAPER, true)
        }
        val pending = PendingIntent.getActivity(
            context,
            WALLPAPER_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_WALLPAPER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Ảnh lịch màn hình khóa")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(WALLPAPER_NOTIFICATION_ID, notification)
    }

    private fun canNotify(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }
}
