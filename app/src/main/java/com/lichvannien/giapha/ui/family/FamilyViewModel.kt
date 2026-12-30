package com.lichvannien.giapha.ui.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.core.family.FamilyTreeRules
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.FamilyRepository
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.FamilyMember
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class FamilyViewModel(
    private val repository: FamilyRepository,
    eventRepository: EventRepository,
) : ViewModel() {
    val members: StateFlow<List<FamilyMember>> = repository.members
    val loaded: StateFlow<Boolean> = repository.loaded
    val events: StateFlow<List<Event>> = eventRepository.events

    fun member(id: String): FamilyMember? = repository.find(id)

    fun childrenOf(id: String): List<FamilyMember> = repository.childrenOf(id)

    fun refresh() {
        viewModelScope.launch { repository.refresh() }
    }

    fun upcomingEvents(limit: Int, from: LocalDate = LocalDate.now()): List<Pair<Event, LocalDate>> =
        events.value.mapNotNull { event ->
            if (!event.enabled) return@mapNotNull null
            EventSchedule.nextOccurrence(event, from)?.let { event to it }
        }.sortedBy { it.second }.take(limit)

    fun save(member: FamilyMember, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsert(member)
            onDone()
        }
    }

    fun delete(id: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.delete(id)
            onDone()
        }
    }

    fun canBeParent(members: List<FamilyMember>, childId: String, candidateId: String): Boolean =
        FamilyTreeRules.canBeParent(members, childId, candidateId)

    fun canBeSpouse(members: List<FamilyMember>, personId: String, candidateId: String): Boolean =
        FamilyTreeRules.canBeSpouse(members, personId, candidateId)
}
