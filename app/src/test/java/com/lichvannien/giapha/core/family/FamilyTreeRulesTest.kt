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

    @Test
    fun isAncestorOrSelf_followsBothParentLines() {
        val root = FamilyMember(id = "r", fullName = "Cụ Tổ")
        val stepFather = FamilyMember(id = "s", fullName = "Cha Khác")
        val mother = FamilyMember(id = "mo", fullName = "Mẹ", fatherId = "r")
        val kid = FamilyMember(id = "k", fullName = "Con", fatherId = "s", motherId = "mo")
        val family = listOf(root, stepFather, mother, kid)

        assertTrue(FamilyTreeRules.isAncestorOrSelf(family, "r", "k"))
        // Adding k as a parent of r would loop through the mother line.
        assertFalse(FamilyTreeRules.canBeParent(family, childId = "r", candidateId = "k"))
    }

    @Test
    fun canBeSpouse_rejectsParentChildAndSelf() {
        assertTrue(FamilyTreeRules.canBeSpouse(members, "f", "m"))
        assertTrue(FamilyTreeRules.canBeSpouse(members, "g", "m"))
        assertFalse(FamilyTreeRules.canBeSpouse(members, "f", "f"))
        assertFalse(FamilyTreeRules.canBeSpouse(members, "f", "g"))
        assertFalse(FamilyTreeRules.canBeSpouse(members, "f", "c"))
        assertTrue(FamilyTreeRules.canBeSpouse(members, "", "f"))
    }

    @Test
    fun generationDepths_mapsEachMemberToTheirGeneration() {
        val depths = FamilyTreeRules.generationDepths(members)
        assertEquals(1, depths["g"])
        assertEquals(1, depths["m"])
        assertEquals(2, depths["f"])
        assertEquals(3, depths["c"])
        assertEquals(3, FamilyTreeRules.generationCount(members))
    }

    @Test
    fun generationCount_isZeroForEmptyFamily() {
        assertEquals(0, FamilyTreeRules.generationCount(emptyList()))
    }

    @Test
    fun generationDepths_handlesMalformedCycleSafely() {
        val a = FamilyMember(id = "a", fullName = "A", fatherId = "b")
        val b = FamilyMember(id = "b", fullName = "B", fatherId = "a")
        val depths = FamilyTreeRules.generationDepths(listOf(a, b))
        assertEquals(setOf("a", "b"), depths.keys)
        assertTrue(depths.values.all { it in 1..3 })
    }
}
