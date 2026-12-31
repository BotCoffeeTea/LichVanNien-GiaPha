package com.lichviet.offline.reminder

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
import com.lichviet.offline.data.AnniversaryItem
import com.lichviet.offline.data.GiaPhaHelpers
import com.lichviet.offline.data.JsonFileStore
import org.json.JSONArray
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "gi_reminder_channel"
    private const val REQUEST_CODE = 4201

    fun schedule(context: Context, hour: String) {
        val parts = hour.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 6
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_MONTH, 1)
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, GiReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            target.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("lichviet_offline_prefs", Context.MODE_PRIVATE)
            val hour = prefs.getString("lv_notify_days_pref_hour", "06:00") ?: "06:00"
            ReminderScheduler.schedule(context, hour)
        }
    }
}

class GiReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val prefs = context.getSharedPreferences("lichviet_offline_prefs", Context.MODE_PRIVATE)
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
        for (item in items) {
            val occ = GiaPhaHelpers.resolveOccurrence(item, today) ?: continue
            if (occ.daysRemaining in notifyDays) {
                val title = if (occ.daysRemaining == 0) "🕯️ Hôm nay là ngày giỗ: ${item.title}" else "⏳ Còn ${occ.daysRemaining} ngày tới giỗ: ${item.title}"
                val text = "Ngày giỗ ${occ.solarDay}/${occ.solarMonth}/${occ.solarYear} (Âm lịch ${item.lunarDay}/${item.lunarMonth})"
                notify(context, item.id.hashCode() + occ.daysRemaining, title, text)
            } else if (occ.tienDaysRemaining == 0) {
                notify(
                    context,
                    item.id.hashCode() + 1000,
                    "🕯️ Hôm nay lễ Cáo Giỗ (Tiên Thường): ${item.title}",
                    "Ngày mai là chính giỗ ${occ.solarDay}/${occ.solarMonth}/${occ.solarYear}."
                )
            }
        }
    }

    private fun notify(context: Context, id: Int, title: String, text: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ReminderScheduler.CHANNEL_ID,
                "Nhắc ngày giỗ",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Nhắc trước ngày giỗ Gia Tiên" }
            manager.createNotificationChannel(channel)
        }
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
