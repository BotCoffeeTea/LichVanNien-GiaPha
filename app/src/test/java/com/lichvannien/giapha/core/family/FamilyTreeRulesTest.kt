package com.lichvannien.giapha.core.family

import com.lichvannien.giapha.data.model.FamilyMember
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyTreeRulesTest {
    private val grandfather = FamilyMember(id = "g", fullName = "Nguyễn Văn Tổ", deathDate = java.time.LocalDate.of(2000, 1, 1))
    private val father = FamilyMember(id = "f", fullName = "Nguyễn Văn Cha", fatherId = "g")
    private val mother = FamilyMember(id = "m", fullName = "Trần Thị Mẹ", spouseId = "f")
    private val child = FamilyMember(id = "c", fullName = "Nguyễn Văn Con", fatherId = "f", motherId = "m")
    private val members = listOf(grandfather, father, mother, child)

    @Test
    fun roots_areMembersWithoutParents() {
        assertEquals(listOf("g", "m").toSet(), FamilyTreeRules.roots(members).map { it.id }.toSet())
    }

    @Test
    fun childrenOf_returnsBothParentsChildren() {
        assertEquals(listOf("c"), FamilyTreeRules.childrenOf(members, "f").map { it.id })
        assertEquals(listOf("c"), FamilyTreeRules.childrenOf(members, "m").map { it.id })
    }

    @Test
    fun isAncestorOrSelf_detectsCycles() {
        assertTrue(FamilyTreeRules.isAncestorOrSelf(members, "g", "c"))
        assertTrue(FamilyTreeRules.isAncestorOrSelf(members, "c", "c"))
        assertFalse(FamilyTreeRules.isAncestorOrSelf(members, "c", "g"))
    }

    @Test
    fun canBeParent_rejectsChildAsParentOfAncestor() {
        assertFalse(FamilyTreeRules.canBeParent(members, "g", "c"))
        assertTrue(FamilyTreeRules.canBeParent(members, "c", "g"))
        assertFalse(FamilyTreeRules.canBeParent(members, "c", "c"))
    }
}
