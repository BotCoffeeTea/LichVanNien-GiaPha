package com.lichvannien.giapha.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

/**
 * Small versioned-friendly JSON store for on-device user data.
 * Writes are atomic enough for a single process and serialized with a mutex.
 */
class JsonStore(context: Context, fileName: String) {
    private val file = File(context.filesDir, fileName)
    private val mutex = Mutex()

    suspend fun readArray(): JSONArray = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!file.exists()) return@withLock JSONArray()
            runCatching { JSONArray(file.readText()) }
                .getOrElse {
                    file.renameTo(File(file.parentFile, "${file.name}.corrupt"))
                    JSONArray()
                }
        }
    }

    suspend fun writeArray(array: JSONArray) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(array.toString())
            if (!temp.renameTo(file)) {
                file.writeText(array.toString())
                temp.delete()
            }
        }
    }
}
