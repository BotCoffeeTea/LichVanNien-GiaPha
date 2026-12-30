package com.lichvannien.giapha.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.model.Event
import java.time.Instant
import java.time.ZoneId

class ReminderScheduler(
    private val context: Context,
    private val eventRepository: EventRepository,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun scheduleAll(events: List<Event>) {
        events.forEach(::schedule)
    }

    fun schedule(event: Event) {
        cancel(event.id)
        if (!event.enabled) return
        val now = Instant.now()
        val zone = ZoneId.systemDefault()
        val triggerAt = EventSchedule.nextReminderInstant(event, now, zone) ?: return
        val occurrence = triggerAt.atZone(zone).toLocalDate().plusDays(event.leadDays.toLong())
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMINDER
            putExtra(ReminderReceiver.EXTRA_EVENT_ID, event.id)
            putExtra(ReminderReceiver.EXTRA_TITLE, event.title)
            putExtra(ReminderReceiver.EXTRA_NOTE, event.note)
            putExtra(ReminderReceiver.EXTRA_LEAD_DAYS, event.leadDays)
            putExtra(ReminderReceiver.EXTRA_OCCURRENCE, occurrence.toEpochDay())
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(event.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerMillis = triggerAt.toEpochMilli()
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
            }.onFailure {
                // Permission can be revoked between the check and the call; fall back to an inexact alarm.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
            }
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
        }
    }

    fun cancel(eventId: String) {
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(eventId),
            Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_REMINDER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pending)
    }

    suspend fun rescheduleAll() {
        eventRepository.refresh()
        scheduleAll(eventRepository.events.value)
    }

    private fun requestCode(eventId: String): Int = eventId.hashCode() and 0x7fffffff
}
