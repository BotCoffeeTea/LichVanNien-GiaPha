package com.lichvannien.giapha.ui.family

import com.lichvannien.giapha.data.model.FamilyMember
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyTreeLayoutTest {
    @Test
    fun coupleWithChild_placesOneGenerationBelow() {
        val father = FamilyMember(id = "f", fullName = "Nguyễn Văn Cha", spouseId = "m")
        val mother = FamilyMember(id = "m", fullName = "Trần Thị Mẹ", spouseId = "f")
        val child = FamilyMember(id = "c", fullName = "Nguyễn Văn Con", fatherId = "f", motherId = "m")

        val geometry = FamilyTreeLayout.compute(listOf(father, mother, child))
        val fatherNode = geometry.placements.first { it.member.id == "f" }
        val childNode = geometry.placements.first { it.member.id == "c" }

        assertEquals(2, geometry.placements.size)
        assertTrue(childNode.y > fatherNode.y)
        assertTrue(geometry.lines.isNotEmpty())
        assertTrue(geometry.width > 0f)
        assertTrue(geometry.height > 0f)
    }

    @Test
    fun threeGenerations_areOrderedTopToBottom() {
        val grandfather = FamilyMember(id = "g", fullName = "Nguyễn Văn Ông")
        val father = FamilyMember(id = "f", fullName = "Nguyễn Văn Bố", fatherId = "g")
        val child = FamilyMember(id = "c", fullName = "Nguyễn Văn Cháu", fatherId = "f")

        val geometry = FamilyTreeLayout.compute(listOf(grandfather, father, child))
        val g = geometry.placements.first { it.member.id == "g" }
        val f = geometry.placements.first { it.member.id == "f" }
        val c = geometry.placements.first { it.member.id == "c" }

        assertTrue(f.y > g.y)
        assertTrue(c.y > f.y)
    }

    @Test
    fun malformedCycles_stillPlaceEveryMember() {
        val a = FamilyMember(id = "a", fullName = "A", fatherId = "b")
        val b = FamilyMember(id = "b", fullName = "B", fatherId = "a")
        val c = FamilyMember(id = "c", fullName = "C", fatherId = "missing")

        val geometry = FamilyTreeLayout.compute(listOf(a, b, c))
        assertEquals(setOf("a", "b", "c"), geometry.placements.map { it.member.id }.toSet())
        assertTrue(geometry.width > 0f)
        assertTrue(geometry.height > 0f)
    }

    @Test
    fun childWithBothParents_placesGrandchildOneGenerationLower() {
        val father = FamilyMember(id = "f", fullName = "Nguyễn Văn Cha", spouseId = "m")
        val mother = FamilyMember(id = "m", fullName = "Trần Thị Mẹ", spouseId = "f")
        val child = FamilyMember(id = "c", fullName = "Nguyễn Văn Con", fatherId = "f", motherId = "m")
        val grandchild = FamilyMember(id = "gc", fullName = "Nguyễn Văn Cháu", fatherId = "c")

        val geometry = FamilyTreeLayout.compute(listOf(father, mother, child, grandchild))
        assertEquals(setOf("f", "c", "gc"), geometry.placements.map { it.member.id }.toSet())
        val f = geometry.placements.first { it.member.id == "f" }
        val c = geometry.placements.first { it.member.id == "c" }
        val gc = geometry.placements.first { it.member.id == "gc" }
        assertTrue(c.y > f.y)
        assertTrue(gc.y > c.y)
    }

    @Test
    fun emptyFamily_returnsEmptyGeometry() {
        val geometry = FamilyTreeLayout.compute(emptyList())
        assertTrue(geometry.placements.isEmpty())
        assertTrue(geometry.lines.isEmpty())
    }
}
