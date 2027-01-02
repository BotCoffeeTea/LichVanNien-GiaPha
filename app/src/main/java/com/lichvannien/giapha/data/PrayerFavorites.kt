package com.lichvannien.giapha.data

/** Local favorites for modern and classical prayers, stored as a newline-separated key list. */
object PrayerFavorites {
    const val PREFS_KEY = "lv_favorite_prayers_v1"

    fun modernKey(id: String): String = "modern:$id"

    fun classicalKey(id: Int): String = "classical:$id"

    fun parse(raw: String?): Set<String> = raw.orEmpty()
        .split('\n')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

    fun encode(favorites: Set<String>): String = favorites
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .sorted()
        .joinToString("\n")

    fun toggle(current: Set<String>, key: String): Set<String> =
        if (key in current) current - key else current + key

    fun filterModern(
        prayers: List<ModernPrayer>,
        query: String,
        favoritesOnly: Boolean,
        favorites: Set<String>,
    ): List<ModernPrayer> = prayers.filter { prayer ->
        (!favoritesOnly || modernKey(prayer.id) in favorites) &&
            (VietnameseSearch.matches(query, prayer.title) ||
                VietnameseSearch.matches(query, prayer.subtitle) ||
                VietnameseSearch.matches(query, prayer.categoryBadge))
    }

    fun filterClassical(
        prayers: List<ClassicalPrayer>,
        query: String,
        category: String,
        favoritesOnly: Boolean,
        favorites: Set<String>,
    ): List<ClassicalPrayer> = prayers.filter { prayer ->
        (category == "all" || prayer.category == category) &&
            (!favoritesOnly || classicalKey(prayer.id) in favorites) &&
            (VietnameseSearch.matches(query, prayer.title) ||
                VietnameseSearch.matches(query, prayer.fullText))
    }
}
