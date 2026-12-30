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

    /**
     * Maps each member id to their generation (1-based from the roots). Safe on cycles:
     * a member already visited keeps its first (shallowest) generation.
     */
    fun generationDepths(members: List<FamilyMember>): Map<String, Int> {
        if (members.isEmpty()) return emptyMap()
        val childrenByParent = HashMap<String, MutableList<FamilyMember>>()
        members.forEach { member ->
            listOfNotNull(member.fatherId, member.motherId).forEach { parentId ->
                childrenByParent.getOrPut(parentId) { mutableListOf() }.add(member)
            }
        }
        val depths = HashMap<String, Int>()
        var currentLevel: List<FamilyMember> = roots(members).ifEmpty { members.take(1) }
        var depth = 1
        while (currentLevel.isNotEmpty() && depth <= members.size) {
            val next = mutableListOf<FamilyMember>()
            currentLevel.forEach { member ->
                if (member.id in depths) return@forEach
                depths[member.id] = depth
                childrenByParent[member.id]?.forEach { child ->
                    if (child.id !in depths && next.none { it.id == child.id }) next.add(child)
                }
            }
            currentLevel = next
            depth += 1
        }
        return depths
    }

    /** Number of generations present in the family, 0 when there are no members. */
    fun generationCount(members: List<FamilyMember>): Int =
        generationDepths(members).values.maxOrNull() ?: 0
}
