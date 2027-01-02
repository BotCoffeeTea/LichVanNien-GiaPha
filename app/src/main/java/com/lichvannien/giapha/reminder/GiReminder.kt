package com.lichvannien.giapha.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.lichvannien.giapha.MainActivity
import com.lichvannien.giapha.R
import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.JsonFileStore
import org.json.JSONArray
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "gi_reminder_channel"
    private const val REQUEST_CODE = 4201

    fun schedule(context: Context, hour: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, GiReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // One-shot alarm rescheduled after every firing (and on boot/time changes), so the
        // reminder keeps its local hour across DST and timezone changes.
        alarmManager.cancel(pending)
        val triggerAt = GiReminderSchedule.nextTrigger(hour, java.time.Instant.now()).toEpochMilli()
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action in TRIGGER_ACTIONS) {
            val prefs = context.getSharedPreferences("lichviet_offline_prefs", Context.MODE_PRIVATE)
            val hour = prefs.getString("lv_notify_days_pref_hour", "06:00") ?: "06:00"
            ReminderScheduler.schedule(context, hour)
        }
    }

    companion object {
        val TRIGGER_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}

class GiReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("lichviet_offline_prefs", Context.MODE_PRIVATE)
        // Reschedule before any early return so the one-shot alarm always continues.
        val hour = prefs.getString("lv_notify_days_pref_hour", "06:00") ?: "06:00"
        ReminderScheduler.schedule(context, hour)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val raw = JsonFileStore(context.filesDir).read("lv_anniversary_book_v1.json")
            ?: prefs.getString("lv_anniversary_book_v1", null) ?: return
        val notifyDays = prefs.getString("lv_notify_days_pref", "[7,3,1,0]")?.let { s ->
            runCatching {
                val arr = JSONArray(s)
                (0 until arr.length()).map { arr.optInt(it) }
            }.getOrDefault(listOf(7, 3, 1, 0))
        } ?: listOf(7, 3, 1, 0)
        val items = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let { AnniversaryItem.fromJson(it) } }
        }.getOrDefault(emptyList())

        val today = Calendar.getInstance()
        for (message in GiReminderPlanner.plan(items, today, notifyDays)) {
            notify(context, message.notificationId, message.title, message.text)
        }
    }

    private fun notify(context: Context, id: Int, title: String, text: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            ReminderScheduler.CHANNEL_ID,
            "Nhắc ngày giỗ",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Nhắc trước ngày giỗ Gia Tiên" }
        manager.createNotificationChannel(channel)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_FAMILY, true)
        }
        val pending = PendingIntent.getActivity(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        manager.notify(id, notification)
    }
}
