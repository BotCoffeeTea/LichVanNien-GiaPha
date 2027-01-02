package com.lichvannien.giapha.data

import android.content.Context
import com.lichvannien.giapha.data.model.Event
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class EventRepository(
    context: Context,
    private val scope: CoroutineScope,
) {
    private val store = JsonStore(context, FILE_NAME)
    private val writeMutex = Mutex()
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()
    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    init {
        scope.launch { refresh() }
    }

    suspend fun refresh() = writeMutex.withLock {
        _events.value = store.readArray().toEvents()
        _loaded.value = true
    }

    fun find(id: String): Event? = _events.value.firstOrNull { it.id == id }

    suspend fun upsert(event: Event): Event = writeMutex.withLock {
        val id = event.id.ifBlank { UUID.randomUUID().toString() }
        val saved = event.copy(id = id)
        val updated = _events.value.toMutableList()
        val index = updated.indexOfFirst { it.id == id }
        if (index >= 0) updated[index] = saved else updated.add(saved)
        persist(updated)
        saved
    }

    suspend fun delete(id: String) = writeMutex.withLock {
        persist(_events.value.filterNot { it.id == id })
    }

    suspend fun setEnabled(id: String, enabled: Boolean) = writeMutex.withLock {
        persist(_events.value.map { if (it.id == id) it.copy(enabled = enabled) else it })
    }

    suspend fun backupPayload(): EventBackupPayload = writeMutex.withLock {
        ensureLoadedLocked()
        EventBackupPayload(_events.value.size, EventBackup.encode(_events.value))
    }

    suspend fun importBackup(events: List<Event>, skippedInvalid: Int): EventBackupMergeResult = writeMutex.withLock {
        ensureLoadedLocked()
        val result = EventBackup.merge(_events.value, events, skippedInvalid)
        if (result.added > 0 || result.updated > 0) persist(result.events)
        result
    }

    private suspend fun ensureLoadedLocked() {
        if (!_loaded.value) {
            _events.value = store.readArray().toEvents()
            _loaded.value = true
        }
    }

    private suspend fun persist(events: List<Event>) {
        _events.value = events
        store.writeArray(JSONArray().apply { events.forEach { put(it.toJson()) } })
    }

    private fun JSONArray.toEvents(): List<Event> = buildList {
        for (i in 0 until length()) {
            optJSONObject(i)?.toEvent()?.let(::add)
        }
    }

    private fun Event.toJson(): JSONObject = EventBackup.eventToJson(this)

    private fun JSONObject.toEvent(): Event? = EventBackup.eventFromJson(this, strict = false)

    companion object {
        const val FILE_NAME = "events.json"

        /** Shared local reader for background components such as home-screen widgets. */
        fun readStored(context: Context): List<Event> {
            val raw = JsonFileStore(context.applicationContext.filesDir).read(FILE_NAME) ?: return emptyList()
            return runCatching {
                val array = JSONArray(raw)
                buildList {
                    for (index in 0 until array.length()) {
                        array.optJSONObject(index)?.let { json ->
                            EventBackup.eventFromJson(json, strict = false)?.let(::add)
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
