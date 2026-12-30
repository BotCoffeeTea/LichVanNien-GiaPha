package com.lichvannien.giapha.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.notification.ReminderScheduler
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class EventsViewModel(
    private val eventRepository: EventRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {
    val events: StateFlow<List<Event>> = eventRepository.events
    val loaded: StateFlow<Boolean> = eventRepository.loaded

    fun event(id: String): Event? = eventRepository.find(id)

    fun nextOccurrence(event: Event, from: LocalDate = LocalDate.now()): LocalDate? =
        EventSchedule.nextOccurrence(event, from)

    fun save(event: Event, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val saved = eventRepository.upsert(event)
            reminderScheduler.schedule(saved)
            onDone()
        }
    }

    fun delete(id: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            eventRepository.delete(id)
            reminderScheduler.cancel(id)
            onDone()
        }
    }

    fun setEnabled(event: Event, enabled: Boolean) {
        viewModelScope.launch {
            eventRepository.setEnabled(event.id, enabled)
            if (enabled) reminderScheduler.schedule(event.copy(enabled = true))
            else reminderScheduler.cancel(event.id)
        }
    }

    fun refresh() {
        viewModelScope.launch { eventRepository.refresh() }
    }
}
