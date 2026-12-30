package com.lichvannien.giapha.core.family

import com.lichvannien.giapha.data.model.FamilyMember

object FamilyTreeRules {
    fun childrenOf(members: List<FamilyMember>, id: String): List<FamilyMember> =
        members.filter { it.fatherId == id || it.motherId == id }
            .sortedWith(compareBy({ it.birthDate?.year ?: Int.MAX_VALUE }, { it.fullName }))

    fun roots(members: List<FamilyMember>): List<FamilyMember> {
        val ids = members.mapTo(HashSet()) { it.id }
        return members.filter { member ->
            val fatherMissing = member.fatherId == null || member.fatherId !in ids
            val motherMissing = member.motherId == null || member.motherId !in ids
            fatherMissing && motherMissing
        }.sortedWith(compareBy({ it.birthDate?.year ?: Int.MAX_VALUE }, { it.fullName }))
    }

    /**
     * True when [possibleAncestorId] is [personId] or one of their parents,
     * grandparents, etc. Stops safely on malformed cycles.
     */
    fun isAncestorOrSelf(
        members: List<FamilyMember>,
        possibleAncestorId: String,
        personId: String,
    ): Boolean {
        val byId = members.associateBy { it.id }
        val seen = HashSet<String>()
        var current: String? = personId
        while (current != null && seen.add(current)) {
            if (current == possibleAncestorId) return true
            val member = byId[current] ?: break
            current = member.fatherId ?: member.motherId
        }
        return false
    }

    fun canBeParent(members: List<FamilyMember>, childId: String, candidateId: String): Boolean {
        if (childId == candidateId) return false
        return !isAncestorOrSelf(members, possibleAncestorId = childId, personId = candidateId)
    }
}
