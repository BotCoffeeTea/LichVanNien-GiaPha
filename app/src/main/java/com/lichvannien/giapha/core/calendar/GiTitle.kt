package com.lichvannien.giapha.core.calendar

/**
 * Names a giỗ the same way in Sổ Giỗ, the host Sự kiện entry and the calendar, so the calendar can
 * tell that a book entry and a reminder event observe the same giỗ.
 */
object GiTitle {
    private val WHITESPACE = Regex("\\s+")
    private val PREFIXES = listOf("lễ giỗ", "ngày giỗ", "giỗ", "lễ", "ngày")

    /** The name after "Giỗ": the honour name when recorded, else the title without its own giỗ words. */
    fun displayName(title: String, ancestorName: String? = null): String {
        val source = ancestorName?.trim()?.takeIf { it.isNotEmpty() } ?: title
        val flattened = source.trim().replace(WHITESPACE, " ")
        return stripPrefix(flattened).ifEmpty { flattened }
    }

    /** A comparable key: "Giỗ Ông Nội", "ngày giỗ  ông nội" and "Ông Nội" all name the same giỗ. */
    fun key(title: String, ancestorName: String? = null): String =
        displayName(title, ancestorName).lowercase()

    private fun stripPrefix(value: String): String {
        var name = value.trim()
        var stripped = true
        while (stripped && name.isNotEmpty()) {
            stripped = false
            for (prefix in PREFIXES) {
                if (!name.regionMatches(0, prefix, 0, prefix.length, ignoreCase = true)) continue
                val rest = name.substring(prefix.length)
                if (rest.isNotEmpty() && !rest.first().isWhitespace()) continue
                name = rest.trim()
                stripped = true
                break
            }
        }
        return name
    }
}
