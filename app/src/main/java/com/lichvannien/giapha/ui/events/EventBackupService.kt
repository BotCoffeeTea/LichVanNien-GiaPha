package com.lichvannien.giapha.ui.events

import android.app.Application
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.data.EventBackup
import com.lichvannien.giapha.data.EventBackupMergeResult
import com.lichvannien.giapha.data.EventBackupParse
import com.lichvannien.giapha.data.EventBackupPayload
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.notification.LockscreenCalendar
import com.lichvannien.giapha.widget.LunarWidgetProvider

/** Shared backup/import logic used from both the Events screen and Settings. */
class EventBackupService(
    private val repository: EventRepository,
    private val app: Application,
) {
    suspend fun createBackup(): EventBackupPayload = repository.backupPayload()

    fun prepareBackup(raw: String): EventBackupParse = EventBackup.prepare(raw)

    suspend fun importBackup(events: List<Event>, skippedInvalid: Int): EventBackupMergeResult {
        val result = repository.importBackup(events, skippedInvalid)
        if (result.added > 0 || result.updated > 0) {
            val host = app as? LichGiaApp ?: return result
            host.container.reminderScheduler.rescheduleAll()
            LockscreenCalendar.refreshIfEnabled(app)
            LunarWidgetProvider.updateAll(app)
        }
        return result
    }
}
