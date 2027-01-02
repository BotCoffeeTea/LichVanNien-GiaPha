package com.lichvannien.giapha.data

import java.io.Reader

/**
 * Bounded character read shared by user-picked backup/import documents, so an arbitrarily large
 * file cannot exhaust memory before its format is validated.
 */
object TextInputLimit {
    const val EVENT_BACKUP = 2_000_000
    const val GIA_PHA_ARCHIVE = 10_000_000
    const val GIA_PHA_CSV = 2_000_000
    const val SO_GIO_BACKUP = 2_000_000

    /** Reads all characters from [reader], or returns null once the document exceeds [maxChars]. */
    fun readLimited(reader: Reader, maxChars: Int): String? {
        if (maxChars < 0) return null
        val buffer = CharArray(8192)
        val out = StringBuilder()
        while (true) {
            val read = reader.read(buffer)
            if (read < 0) break
            if (out.length > maxChars - read) return null
            out.append(buffer, 0, read)
        }
        return out.toString()
    }
}
