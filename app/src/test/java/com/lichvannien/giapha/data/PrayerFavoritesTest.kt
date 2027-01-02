package com.lichvannien.giapha.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerFavoritesTest {
    private fun modern(id: String, title: String, subtitle: String = "", badge: String = "") = ModernPrayer(
        id = id,
        daiSuMatch = "",
        title = title,
        subtitle = subtitle,
        categoryBadge = badge,
        bowRule = "",
        incenseCount = "",
        offeringsBac = emptyList(),
        offeringsTrung = emptyList(),
        offeringsNam = emptyList(),
    )

    private fun classical(id: Int, category: String, title: String, fullText: String = "") = ClassicalPrayer(
        id = id,
        category = category,
        title = title,
        file = "",
        intro = "",
        sections = emptyList(),
        fullText = fullText,
    )

    @Test
    fun toggle_addsAndRemovesFavoriteKeys() {
        val start = emptySet<String>()
        val added = PrayerFavorites.toggle(start, PrayerFavorites.modernKey("khan-cung-gio"))
        assertEquals(setOf("modern:khan-cung-gio"), added)
        val withClassical = PrayerFavorites.toggle(added, PrayerFavorites.classicalKey(12))
        assertEquals(setOf("modern:khan-cung-gio", "classical:12"), withClassical)
        val removed = PrayerFavorites.toggle(withClassical, PrayerFavorites.modernKey("khan-cung-gio"))
        assertEquals(setOf("classical:12"), removed)
    }

    @Test
    fun encodeAndParse_roundTripPersistedFavorites() {
        val favorites = setOf(
            PrayerFavorites.classicalKey(7),
            PrayerFavorites.modernKey("khan-cung-gio"),
        )
        val raw = PrayerFavorites.encode(favorites)
        assertEquals(favorites, PrayerFavorites.parse(raw))
        assertTrue(PrayerFavorites.parse(null).isEmpty())
        assertTrue(PrayerFavorites.parse("").isEmpty())
        assertTrue(PrayerFavorites.parse("\n  \n").isEmpty())
        assertEquals(favorites, PrayerFavorites.parse("${raw}\n\n"))
    }

    @Test
    fun filterModern_favoritesChipCombinesWithDiacriticSearch() {
        val prayers = listOf(
            modern("khan-cung-gio", "Văn khấn cúng giỗ", "Cáo giỗ ông bà", "Giỗ"),
            modern("khan-ram", "Văn khấn Rằm", "Ngày 15 âm lịch", "Rằm"),
            modern("khan-tet", "Văn khấn Tết", "Cúng giao thừa", "Tết"),
        )
        val favorites = setOf(PrayerFavorites.modernKey("khan-cung-gio"))

        assertEquals(3, PrayerFavorites.filterModern(prayers, "", false, favorites).size)

        val favOnly = PrayerFavorites.filterModern(prayers, "", true, favorites)
        assertEquals(listOf("khan-cung-gio"), favOnly.map { it.id })

        val favAndSearch = PrayerFavorites.filterModern(prayers, "cung gio", true, favorites)
        assertEquals(listOf("khan-cung-gio"), favAndSearch.map { it.id })

        assertTrue(PrayerFavorites.filterModern(prayers, "ram", true, favorites).isEmpty())
        assertEquals(
            listOf("khan-cung-gio", "khan-ram", "khan-tet"),
            PrayerFavorites.filterModern(prayers, "van khan", false, favorites).map { it.id },
        )
    }

    @Test
    fun filterClassical_favoritesChipCombinesWithSearchAndCategory() {
        val prayers = listOf(
            classical(1, "Cúng Gia Tiên", "Văn khấn gia tiên", "Hôm nay ngày rằm con xin kính lễ"),
            classical(2, "Cúng Gia Tiên", "Văn khấn tổ tiên ngày giỗ", "Ngày giỗ kỵ nhật"),
            classical(3, "Cúng Thần Tài", "Văn khấn Thần Tài", "Thần Tài Thổ Địa"),
        )
        val favorites = setOf(
            PrayerFavorites.classicalKey(1),
            PrayerFavorites.classicalKey(3),
        )

        assertEquals(3, PrayerFavorites.filterClassical(prayers, "", "all", false, favorites).size)

        val favOnly = PrayerFavorites.filterClassical(prayers, "", "all", true, favorites)
        assertEquals(listOf(1, 3), favOnly.map { it.id })

        val favCategory = PrayerFavorites.filterClassical(prayers, "", "Cúng Gia Tiên", true, favorites)
        assertEquals(listOf(1), favCategory.map { it.id })

        val favSearch = PrayerFavorites.filterClassical(prayers, "than tai", "all", true, favorites)
        assertEquals(listOf(3), favSearch.map { it.id })

        val categoryOnly = PrayerFavorites.filterClassical(prayers, "", "Cúng Gia Tiên", false, favorites)
        assertEquals(listOf(1, 2), categoryOnly.map { it.id })

        val unfavorited = PrayerFavorites.toggle(favorites, PrayerFavorites.classicalKey(3))
        assertFalse(PrayerFavorites.classicalKey(3) in unfavorited)
        assertEquals(
            listOf(1),
            PrayerFavorites.filterClassical(prayers, "", "all", true, unfavorited).map { it.id },
        )
    }
}
