package com.lichvannien.giapha.data

import java.text.Normalizer
import java.util.Locale

/** Diacritic- and case-insensitive Vietnamese search normalization. */
object VietnameseSearch {
    private val COMBINING_MARKS = Regex("\\p{M}+")

    fun normalize(raw: String): String {
        val withAsciiD = raw.replace('đ', 'd').replace('Đ', 'D')
        val decomposed = Normalizer.normalize(withAsciiD, Normalizer.Form.NFD)
        return COMBINING_MARKS.replace(decomposed, "").lowercase(Locale.ROOT).trim()
    }

    fun matches(query: String, text: String): Boolean {
        val normalizedQuery = normalize(query).trim()
        return normalizedQuery.isEmpty() || normalize(text).contains(normalizedQuery)
    }

    fun matchesAny(query: String, vararg texts: String): Boolean {
        val normalizedQuery = normalize(query).trim()
        if (normalizedQuery.isEmpty()) return true
        return texts.any { normalize(it).contains(normalizedQuery) }
    }
}
