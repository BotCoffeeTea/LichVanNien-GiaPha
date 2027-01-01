package com.lichvannien.giapha.ui.events

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.BirthdayReminderEventBuilder
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.GiReminderBuildResult
import com.lichvannien.giapha.data.GiReminderEventBuilder
import com.lichvannien.giapha.data.GioBookRepository
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.notification.LockscreenCalendar
import com.lichvannien.giapha.notification.ReminderScheduler
import com.lichvannien.giapha.widget.LunarWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class EventsViewModel(
    private val eventRepository: EventRepository,
    private val reminderScheduler: ReminderScheduler,
    private val app: Application,
    private val gioBookRepository: GioBookRepository,
) : ViewModel() {
    val events: StateFlow<List<Event>> = eventRepository.events
    val loaded: StateFlow<Boolean> = eventRepository.loaded
    val backupService: EventBackupService = EventBackupService(eventRepository, app)

    fun event(id: String): Event? = eventRepository.find(id)

    fun nextOccurrence(event: Event, from: LocalDate = LocalDate.now()): LocalDate? =
        EventSchedule.nextOccurrence(event, from)

    fun save(event: Event, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val saved = eventRepository.upsert(event)
            reminderScheduler.schedule(saved)
            withContext(Dispatchers.IO) {
                LockscreenCalendar.refreshIfEnabled(app)
                LunarWidgetProvider.updateAll(app)
            }
            onDone()
        }
    }

    fun delete(id: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            eventRepository.delete(id)
            reminderScheduler.cancel(id)
            withContext(Dispatchers.IO) {
                LockscreenCalendar.refreshIfEnabled(app)
                LunarWidgetProvider.updateAll(app)
            }
            onDone()
        }
    }

    fun setEnabled(event: Event, enabled: Boolean) {
        viewModelScope.launch {
            eventRepository.setEnabled(event.id, enabled)
            if (enabled) reminderScheduler.schedule(event.copy(enabled = true))
            else reminderScheduler.cancel(event.id)
            withContext(Dispatchers.IO) {
                LockscreenCalendar.refreshIfEnabled(app)
                LunarWidgetProvider.updateAll(app)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch { eventRepository.refresh() }
    }

    /** Creates or updates the annual lunar giỗ event for a family member and schedules it. */
    fun saveGiReminder(
        memberId: String,
        memberName: String,
        lunarDay: Int,
        lunarMonth: Int,
        leadDays: Int,
        onResult: (String) -> Unit,
    ) {
        viewModelScope.launch {
            eventRepository.refresh()
            gioBookRepository.refresh()
            val result = GiReminderEventBuilder.build(
                memberId = memberId,
                memberName = memberName,
                lunarDay = lunarDay,
                lunarMonth = lunarMonth,
                reminderHour = gioBookRepository.data.value.reminderHour,
                existingEvents = eventRepository.events.value,
                preferredLunarYear = LunarCalendar.solarToLunar(LocalDate.now()).year,
                leadDays = leadDays,
            )
            if (result == null) {
                onResult("Không tạo được nhắc giỗ: thiếu tên thành viên hoặc ngày/tháng giỗ không hợp lệ.")
                return@launch
            }
            persistGiReminder(result, onResult)
        }
    }

    /** Creates or updates the annual lunar giỗ event of a Sổ Giỗ entry and schedules it. */
    fun saveBookGiReminder(
        entryId: String,
        entryTitle: String,
        ancestorName: String?,
        lunarDay: Int,
        lunarMonth: Int,
        onResult: (String) -> Unit,
    ) {
        viewModelScope.launch {
            eventRepository.refresh()
            gioBookRepository.refresh()
            val result = GiReminderEventBuilder.buildForBook(
                entryId = entryId,
                entryTitle = entryTitle,
                ancestorName = ancestorName,
                lunarDay = lunarDay,
                lunarMonth = lunarMonth,
                reminderHour = gioBookRepository.data.value.reminderHour,
                existingEvents = eventRepository.events.value,
                preferredLunarYear = LunarCalendar.solarToLunar(LocalDate.now()).year,
            )
            if (result == null) {
                onResult("Không tạo được nhắc giỗ: thiếu tên ngày giỗ hoặc ngày/tháng giỗ không hợp lệ.")
                return@launch
            }
            persistGiReminder(result, onResult)
        }
    }

    private suspend fun persistGiReminder(
        result: GiReminderBuildResult,
        onResult: (String) -> Unit,
    ) {
        val saved = eventRepository.upsert(result.event)
        reminderScheduler.schedule(saved)
        withContext(Dispatchers.IO) {
            LockscreenCalendar.refreshIfEnabled(app)
            LunarWidgetProvider.updateAll(app)
        }
        onResult(GiReminderEventBuilder.message(result))
    }

    /** Creates or updates the annual solar birthday event for a family member and schedules it. */
    fun saveBirthdayReminder(
        memberId: String,
        memberName: String,
        birthDay: Int,
        birthMonth: Int,
        birthYear: Int?,
        onResult: (String) -> Unit,
    ) {
        viewModelScope.launch {
            eventRepository.refresh()
            val result = BirthdayReminderEventBuilder.build(
                memberId = memberId,
                memberName = memberName,
                birthDay = birthDay,
                birthMonth = birthMonth,
                preferredYear = birthYear ?: LocalDate.now().year,
                existingEvents = eventRepository.events.value,
            )
            if (result == null) {
                onResult("Không tạo được nhắc sinh nhật: thiếu tên thành viên hoặc ngày/tháng sinh không hợp lệ.")
                return@launch
            }
            val saved = eventRepository.upsert(result.event)
            reminderScheduler.schedule(saved)
            withContext(Dispatchers.IO) {
                LockscreenCalendar.refreshIfEnabled(app)
                LunarWidgetProvider.updateAll(app)
            }
            onResult(BirthdayReminderEventBuilder.message(result))
        }
    }
}
