package com.lichvannien.giapha.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GiaPhaHelpersJsonTest {
    @Test
    fun archiveJson_roundTripsFamilyTree() {
        val store = GiaPhaStore(
            region = "nam",
            noiToc = FamilyTree(
                clanSide = "noi-toc",
                clanTitle = "Họ Nguyễn",
                members = mutableListOf(
                    Member(id = "gp-1", fullName = "Nguyễn Văn A", generation = 2, lunarDeathDay = 12, lunarDeathMonth = 8),
                ),
            ),
        )
        val parsed = GiaPhaHelpers.parseArchiveJson(GiaPhaHelpers.buildArchiveJson(store))
        assertEquals("nam", parsed?.region)
        assertEquals("Họ Nguyễn", parsed?.noiToc?.clanTitle)
        assertEquals("Nguyễn Văn A", parsed?.noiToc?.members?.single()?.fullName)
        assertEquals(12, parsed?.noiToc?.members?.single()?.lunarDeathDay)
        assertNull(GiaPhaHelpers.parseArchiveJson("{\"format\":\"OTHER\"}"))
    }

    @Test
    fun soGioBackupJson_roundTripsItemsAndLabels() {
        val items = listOf(
            AnniversaryItem(
                id = "gt-1",
                title = "Giỗ Ông Nội",
                bookLabel = "Bên Nội",
                lunarDay = 10,
                lunarMonth = 3,
                deathYear = 2010,
            ),
        )
        val raw = GiaPhaHelpers.buildSoGioBackupJson(items, listOf("Nhà thờ họ"), Profile(ownerName = "Nguyễn Văn A"))
        val parsed = GiaPhaHelpers.parseSoGioBackup(raw)
        assertEquals(1, parsed?.items?.size)
        assertEquals("Giỗ Ông Nội", parsed?.items?.single()?.title)
        assertEquals(10, parsed?.items?.single()?.lunarDay)
        assertEquals(3, parsed?.items?.single()?.lunarMonth)
        assertEquals(listOf("Nhà thờ họ"), parsed?.customLabels)
        assertNull(GiaPhaHelpers.parseSoGioBackup("not json"))
    }
}
