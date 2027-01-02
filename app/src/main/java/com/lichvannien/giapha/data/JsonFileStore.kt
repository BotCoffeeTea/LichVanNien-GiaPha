package com.lichvannien.giapha.data

import java.io.File

/**
 * Lưu JSON lớn (Sổ Giỗ, Cây Gia Phả kèm ảnh base64) thành tệp riêng trong filesDir
 * thay vì SharedPreferences, ghi qua tệp tạm để tránh hỏng dữ liệu khi bị dừng giữa chừng.
 * Hỗ trợ đọc/ghi nguyên tử tương đối và di trú dữ liệu cũ từ SharedPreferences.
 */
class JsonFileStore(private val directory: File) {
    private fun fileOf(name: String): File = File(directory, name)

    fun read(name: String): String? {
        val file = fileOf(name)
        if (!file.isFile) return null
        return runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
    }

    fun write(name: String, content: String): Boolean {
        return runCatching {
            if (!directory.exists()) directory.mkdirs()
            val target = fileOf(name)
            val tmp = File(directory, "$name.tmp")
            tmp.writeText(content, Charsets.UTF_8)
            // Trên Linux/Android, rename(2) thay thế tệp đích một cách nguyên tử.
            var renamed = tmp.renameTo(target)
            if (!renamed) {
                target.delete()
                renamed = tmp.renameTo(target)
            }
            if (!renamed) {
                target.writeText(content, Charsets.UTF_8)
                tmp.delete()
            }
            true
        }.getOrDefault(false)
    }

    /** Đọc tệp mới; nếu chưa có thì di trú từ bản lưu SharedPreferences cũ. */
    fun readOrMigrate(name: String, legacyContent: String?, onMigrated: () -> Unit): String? {
        val existing = read(name)
        if (existing != null) return existing
        if (legacyContent.isNullOrBlank()) return null
        if (write(name, legacyContent)) onMigrated()
        return legacyContent
    }
}
