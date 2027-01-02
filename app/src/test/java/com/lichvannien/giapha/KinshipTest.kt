package com.lichvannien.giapha

import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.Member
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KinshipTest {
    private fun member(
        id: String,
        gender: String = "nam",
        generation: Int = 1,
        parentId: String? = null,
        motherId: String? = null,
        spouseOfId: String? = null,
        birthYear: Int? = null,
        birthOrder: Int = 1,
    ) = Member(
        id = id,
        fullName = id,
        gender = gender,
        generation = generation,
        parentId = parentId,
        motherId = motherId,
        spouseOfId = spouseOfId,
        birthYear = birthYear,
        birthOrder = birthOrder,
    )

    @Test
    fun samePersonAndMissingMembers() {
        val self = member("a")
        assertNull(GiaPhaHelpers.kinship(null, self, listOf(self), "bac"))
        assertNull(GiaPhaHelpers.kinship(self, null, listOf(self), "bac"))
        val result = GiaPhaHelpers.kinship(self, self, listOf(self), "bac")
        assertEquals("Chính bạn", result?.callOther)
        assertEquals("Bạn", result?.selfCall)
    }

    @Test
    fun spousesUseHusbandAndWifeTerms() {
        val husband = member("h")
        val wife = member("w", gender = "nu", spouseOfId = "h")
        val tree = listOf(husband, wife)

        val fromHusband = GiaPhaHelpers.kinship(husband, wife, tree, "bac")
        assertEquals("Vợ", fromHusband?.callOther)
        assertEquals("Chồng", fromHusband?.selfCall)

        val fromWife = GiaPhaHelpers.kinship(wife, husband, tree, "bac")
        assertEquals("Chồng", fromWife?.callOther)
        assertEquals("Vợ", fromWife?.selfCall)
    }

    @Test
    fun directParentAndChildTermsFollowRegion() {
        val father = member("f", gender = "nam", generation = 1)
        val mother = member("m", gender = "nu", generation = 1, spouseOfId = "f")
        val son = member("s", gender = "nam", generation = 2, parentId = "f", motherId = "m")
        val daughter = member("d", gender = "nu", generation = 2, parentId = "f", motherId = "m")
        val tree = listOf(father, mother, son, daughter)

        val toFatherNorth = GiaPhaHelpers.kinship(son, father, tree, "bac")
        assertEquals("Bố", toFatherNorth?.callOther)
        assertEquals("Con", toFatherNorth?.selfCall)

        val toMotherNorth = GiaPhaHelpers.kinship(son, mother, tree, "bac")
        assertEquals("Mẹ", toMotherNorth?.callOther)
        assertEquals("Con", toMotherNorth?.selfCall)

        val toFatherSouth = GiaPhaHelpers.kinship(son, father, tree, "nam")
        assertEquals("Ba", toFatherSouth?.callOther)
        assertEquals("Con", toFatherSouth?.selfCall)

        val toMotherSouth = GiaPhaHelpers.kinship(son, mother, tree, "nam")
        assertEquals("Má", toMotherSouth?.callOther)
        assertEquals("Con", toMotherSouth?.selfCall)

        val toSon = GiaPhaHelpers.kinship(father, son, tree, "bac")
        assertEquals("Con trai", toSon?.callOther)
        assertEquals("Bố", toSon?.selfCall)

        val toDaughter = GiaPhaHelpers.kinship(mother, daughter, tree, "bac")
        assertEquals("Con gái", toDaughter?.callOther)
        assertEquals("Mẹ", toDaughter?.selfCall)
    }

    @Test
    fun spouseParentsAreCalledParentsAndTheirChildIsDaughterInLaw() {
        val father = member("f", generation = 1)
        val mother = member("m", gender = "nu", generation = 1, spouseOfId = "f")
        val husband = member("h", generation = 2, parentId = "f", motherId = "m")
        val wife = member("w", gender = "nu", generation = 2, spouseOfId = "h")
        val tree = listOf(father, mother, husband, wife)

        val toFatherInLaw = GiaPhaHelpers.kinship(wife, father, tree, "bac")
        assertEquals("Bố", toFatherInLaw?.callOther)
        assertEquals("Con", toFatherInLaw?.selfCall)

        val toMotherInLaw = GiaPhaHelpers.kinship(wife, mother, tree, "bac")
        assertEquals("Mẹ", toMotherInLaw?.callOther)
        assertEquals("Con", toMotherInLaw?.selfCall)

        val toWife = GiaPhaHelpers.kinship(father, wife, tree, "bac")
        assertEquals("Con dâu", toWife?.callOther)
        assertEquals("Bố", toWife?.selfCall)
    }

    @Test
    fun spouseSiblingsStayAtTheSameGenerationInsteadOfBecomingUncles() {
        val grandfather = member("g", generation = 1, birthYear = 1940)
        val father = member("f", generation = 2, parentId = "g", birthYear = 1965)
        val husband = member("h", generation = 3, parentId = "f", birthYear = 1995)
        val brother = member("b", generation = 3, parentId = "f", birthYear = 1997)
        val wife = member("w", gender = "nu", generation = 3, spouseOfId = "h", birthYear = 1996)
        val tree = listOf(grandfather, father, husband, brother, wife)

        val toBrotherInLaw = GiaPhaHelpers.kinship(wife, brother, tree, "bac")
        assertEquals("Anh/Em trai", toBrotherInLaw?.callOther)
        assertEquals("Em/Anh trai", toBrotherInLaw?.selfCall)
    }

    @Test
    fun stepParentIsCalledParent() {
        val father = member("f", generation = 1)
        val child = member("c", generation = 2, parentId = "f")
        val stepmother = member("sm", gender = "nu", generation = 1, spouseOfId = "f")
        val tree = listOf(father, child, stepmother)

        val result = GiaPhaHelpers.kinship(child, stepmother, tree, "bac")
        assertEquals("Mẹ", result?.callOther)
        assertEquals("Con", result?.selfCall)
    }

    @Test
    fun childrenInLawAreNamedSonInLawAndDaughterInLaw() {
        val father = member("f", generation = 1)
        val mother = member("m", gender = "nu", generation = 1, spouseOfId = "f")
        val son = member("s", generation = 2, parentId = "f", motherId = "m")
        val daughter = member("d", gender = "nu", generation = 2, parentId = "f", motherId = "m")
        val daughterInLaw = member("dil", gender = "nu", generation = 2, spouseOfId = "s")
        val sonInLaw = member("sil", generation = 2, spouseOfId = "d")
        val tree = listOf(father, mother, son, daughter, daughterInLaw, sonInLaw)

        val toDaughterInLaw = GiaPhaHelpers.kinship(father, daughterInLaw, tree, "bac")
        assertEquals("Con dâu", toDaughterInLaw?.callOther)
        assertEquals("Bố", toDaughterInLaw?.selfCall)

        val toSonInLaw = GiaPhaHelpers.kinship(father, sonInLaw, tree, "bac")
        assertEquals("Con rể", toSonInLaw?.callOther)
        assertEquals("Bố", toSonInLaw?.selfCall)

        val motherToDaughterInLaw = GiaPhaHelpers.kinship(mother, daughterInLaw, tree, "bac")
        assertEquals("Con dâu", motherToDaughterInLaw?.callOther)
        assertEquals("Mẹ", motherToDaughterInLaw?.selfCall)
    }

    @Test
    fun auntsAndUnclesDistinguishPaternalSideAndSeniority() {
        val grandparent = member("g", generation = 1, birthYear = 1935)
        val father = member("f", generation = 2, parentId = "g", birthYear = 1965)
        val mother = member("m", gender = "nu", generation = 2, spouseOfId = "f", birthYear = 1967)
        val child = member("v", generation = 3, parentId = "f", motherId = "m")
        val olderAunt = member("aunt_old", gender = "nu", generation = 2, parentId = "g", birthYear = 1960)
        val youngerAunt = member("aunt_young", gender = "nu", generation = 2, parentId = "g", birthYear = 1970)
        val olderUncle = member("uncle_old", generation = 2, parentId = "g", birthYear = 1958)
        val youngerUncle = member("uncle_young", generation = 2, parentId = "g", birthYear = 1972)
        val maternalGrandparent = member("mg", generation = 1, birthYear = 1938)
        val maternalUncle = member("cau", generation = 2, parentId = "mg", birthYear = 1966)
        val maternalAunt = member("di", gender = "nu", generation = 2, parentId = "mg", birthYear = 1968)
        mother.parentId = "mg"
        val tree = listOf(
            grandparent, father, mother, child, olderAunt, youngerAunt, olderUncle, youngerUncle,
            maternalGrandparent, maternalUncle, maternalAunt,
        )

        assertEquals("Bác gái", GiaPhaHelpers.kinship(child, olderAunt, tree, "bac")?.callOther)
        assertEquals("Cô", GiaPhaHelpers.kinship(child, youngerAunt, tree, "bac")?.callOther)
        assertEquals("Bác", GiaPhaHelpers.kinship(child, olderUncle, tree, "bac")?.callOther)
        assertEquals("Chú", GiaPhaHelpers.kinship(child, youngerUncle, tree, "bac")?.callOther)
        assertEquals("Cậu", GiaPhaHelpers.kinship(child, maternalUncle, tree, "bac")?.callOther)
        assertEquals("Dì", GiaPhaHelpers.kinship(child, maternalAunt, tree, "bac")?.callOther)
        assertEquals("Cháu", GiaPhaHelpers.kinship(child, olderAunt, tree, "bac")?.selfCall)
    }

    @Test
    fun auntSelfTermUsesSeniorityForNephews() {
        val grandparent = member("g", generation = 1, birthYear = 1950)
        val olderSister = member("v1", gender = "nu", generation = 2, parentId = "g", birthYear = 1990)
        val youngerSister = member("v2", gender = "nu", generation = 2, parentId = "g", birthYear = 1998)
        val olderBrother = member("v3", generation = 2, parentId = "g", birthYear = 1988)
        val brother = member("b", generation = 2, parentId = "g", birthYear = 1995)
        val nephew = member("n", generation = 3, parentId = "b", birthYear = 2020)
        val tree = listOf(grandparent, olderSister, youngerSister, olderBrother, brother, nephew)

        val olderAuntTerm = GiaPhaHelpers.kinship(olderSister, nephew, tree, "bac")
        assertEquals("Cháu trai", olderAuntTerm?.callOther)
        assertEquals("Bác gái", olderAuntTerm?.selfCall)

        val youngerAuntTerm = GiaPhaHelpers.kinship(youngerSister, nephew, tree, "bac")
        assertEquals("Cháu trai", youngerAuntTerm?.callOther)
        assertEquals("Cô", youngerAuntTerm?.selfCall)

        val olderUncleTerm = GiaPhaHelpers.kinship(olderBrother, nephew, tree, "bac")
        assertEquals("Cháu trai", olderUncleTerm?.callOther)
        assertEquals("Bác", olderUncleTerm?.selfCall)
    }
}
