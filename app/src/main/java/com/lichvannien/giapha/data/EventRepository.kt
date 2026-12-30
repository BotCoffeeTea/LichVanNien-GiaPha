package com.lichvannien.giapha.data

import android.content.Context
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

class EventRepository(
    context: Context,
    private val scope: CoroutineScope,
) {
    private val store = JsonStore(context, "events.json")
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

    private suspend fun persist(events: List<Event>) {
        _events.value = events
        store.writeArray(JSONArray().apply { events.forEach { put(it.toJson()) } })
    }

    private fun JSONArray.toEvents(): List<Event> = buildList {
        for (i in 0 until length()) {
            optJSONObject(i)?.toEvent()?.let(::add)
        }
    }

    private fun Event.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("note", note)
        put("kind", kind.name)
        put("calendarType", calendarType.name)
        put("solarDate", solarDate?.toString() ?: JSONObject.NULL)
        put("lunarDay", lunarDate?.day ?: 0)
        put("lunarMonth", lunarDate?.month ?: 0)
        put("lunarYear", lunarDate?.year ?: 0)
        put("lunarLeap", lunarDate?.isLeapMonth ?: false)
        put("repeatRule", repeatRule.name)
        put("leadDays", leadDays)
        put("reminderHour", reminderHour)
        put("reminderMinute", reminderMinute)
        put("enabled", enabled)
    }

    private fun JSONObject.toEvent(): Event? {
        val id = nullableString("id") ?: return null
        val title = nullableString("title") ?: return null
        val lunarDay = optInt("lunarDay", 0)
        val lunarMonth = optInt("lunarMonth", 0)
        val lunarYear = optInt("lunarYear", 0)
        return Event(
            id = id,
            title = title,
            note = optString("note"),
            kind = runCatching { EventKind.valueOf(optString("kind")) }.getOrDefault(EventKind.PERSONAL),
            calendarType = runCatching { CalendarType.valueOf(optString("calendarType")) }
                .getOrDefault(CalendarType.SOLAR),
            solarDate = nullableString("solarDate")?.let {
                runCatching { LocalDate.parse(it) }.getOrNull()
            },
            lunarDate = if (lunarDay > 0 && lunarMonth > 0 && lunarYear > 0) {
                LunarDate(lunarYear, lunarMonth, lunarDay, optBoolean("lunarLeap", false))
            } else {
                null
            },
            repeatRule = runCatching { RepeatRule.valueOf(optString("repeatRule")) }
                .getOrDefault(RepeatRule.ANNUAL),
            leadDays = optInt("leadDays", 0).coerceIn(0, 365),
            reminderHour = optInt("reminderHour", 8).coerceIn(0, 23),
            reminderMinute = optInt("reminderMinute", 0).coerceIn(0, 59),
            enabled = optBoolean("enabled", true),
        )
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
}
