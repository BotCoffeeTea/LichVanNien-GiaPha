package com.lichvannien.giapha.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lichvannien.giapha.LichGiaApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMINDER) return
        val eventId = intent.getStringExtra(EXTRA_EVENT_ID) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val note = intent.getStringExtra(EXTRA_NOTE).orEmpty()
        val leadDays = intent.getIntExtra(EXTRA_LEAD_DAYS, 0)
        val occurrence = LocalDate.ofEpochDay(intent.getLongExtra(EXTRA_OCCURRENCE, 0L))

        NotificationChannels.notifyEvent(context, eventId, title, note, leadDays, occurrence)

        val pendingResult = goAsync()
        val app = context.applicationContext as LichGiaApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.eventRepository.refresh()
                app.container.eventRepository.find(eventId)?.let(app.container.reminderScheduler::schedule)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMINDER = "com.lichvannien.giapha.action.REMINDER"
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_TITLE = "event_title"
        const val EXTRA_NOTE = "event_note"
        const val EXTRA_LEAD_DAYS = "event_lead_days"
        const val EXTRA_OCCURRENCE = "event_occurrence_epoch_day"
    }
}
