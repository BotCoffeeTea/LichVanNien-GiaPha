package com.lichvannien.giapha.ui.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.core.family.FamilyTreeRules
import com.lichvannien.giapha.data.FamilyRepository
import com.lichvannien.giapha.data.model.FamilyMember
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FamilyViewModel(
    private val repository: FamilyRepository,
) : ViewModel() {
    val members: StateFlow<List<FamilyMember>> = repository.members
    val loaded: StateFlow<Boolean> = repository.loaded

    fun member(id: String): FamilyMember? = repository.find(id)

    fun childrenOf(id: String): List<FamilyMember> = repository.childrenOf(id)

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
}
