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
     * True when [possibleAncestorId] is [personId] or one of their ancestors through any parent
     * line (father or mother). Stops safely on malformed cycles.
     */
    fun isAncestorOrSelf(
        members: List<FamilyMember>,
        possibleAncestorId: String,
        personId: String,
    ): Boolean {
        val byId = members.associateBy { it.id }
        val seen = HashSet<String>()
        val pending = ArrayDeque<String>()
        pending += personId
        while (pending.isNotEmpty()) {
            val current = pending.removeFirst()
            if (!seen.add(current)) continue
            if (current == possibleAncestorId) return true
            val member = byId[current] ?: continue
            listOfNotNull(member.fatherId, member.motherId).forEach { parent ->
                if (parent !in seen) pending += parent
            }
        }
        return false
    }

    fun canBeParent(members: List<FamilyMember>, childId: String, candidateId: String): Boolean {
        if (childId == candidateId) return false
        return !isAncestorOrSelf(members, possibleAncestorId = childId, personId = candidateId)
    }

    /**
     * Maps each member id to their generation (1-based). A member with no parents in the family
     * is generation 1; otherwise the generation is one more than the deepest parent. Safe on
     * malformed cycles.
     */
    fun generationDepths(members: List<FamilyMember>): Map<String, Int> {
        if (members.isEmpty()) return emptyMap()
        val byId = members.associateBy { it.id }
        val result = HashMap<String, Int>()
        val visiting = HashSet<String>()

        fun depth(id: String): Int {
            result[id]?.let { return it }
            if (!visiting.add(id)) return 1
            val member = byId[id] ?: return 1
            val parentIds = listOfNotNull(member.fatherId, member.motherId).filter { it in byId }
            val value = if (parentIds.isEmpty()) 1 else 1 + parentIds.maxOf { depth(it) }
            visiting.remove(id)
            result[id] = value
            return value
        }

        members.forEach { depth(it.id) }
        return result
    }

    /** Number of generations present in the family, 0 when there are no members. */
    fun generationCount(members: List<FamilyMember>): Int =
        generationDepths(members).values.maxOrNull() ?: 0
}
