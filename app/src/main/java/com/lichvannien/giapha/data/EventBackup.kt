package com.lichvannien.giapha.data

import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import org.json.JSONArray
import org.json.JSONObject
import java.io.Reader
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

data class EventBackupPayload(val count: Int, val json: String)

sealed interface EventBackupParse {
    data class Valid(val events: List<Event>, val skipped: Int) : EventBackupParse
    data class Invalid(val reason: String) : EventBackupParse
}

data class EventBackupMergeResult(
    val events: List<Event>,
    val added: Int,
    val updated: Int,
    val skipped: Int,
)

/** JSON backup format for the host app's events, plus the id-based merge used when importing. */
object EventBackup {
    const val FORMAT = "LICH_GIA_EVENT_BACKUP_V1"
    const val MIME = "application/json"
    const val MAX_IMPORT_CHARS = 2_000_000

    /**
     * Reads a backup document from [reader], stopping with null once it grows past
     * [MAX_IMPORT_CHARS] characters so an arbitrarily large file cannot exhaust memory before
     * validation.
     */
    fun readLimited(reader: Reader): String? {
        val buffer = CharArray(8192)
        val out = StringBuilder()
        while (true) {
            val read = reader.read(buffer)
            if (read < 0) break
            out.append(buffer, 0, read)
            if (out.length > MAX_IMPORT_CHARS) return null
        }
        return out.toString()
    }

    fun encode(events: List<Event>): String {
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put(
            "exportedAt",
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date()),
        )
        val array = JSONArray()
        events.forEach { array.put(eventToJson(it)) }
        root.put("events", array)
        return root.toString(2)
    }

    fun prepare(raw: String): EventBackupParse {
        if (raw.isBlank()) return EventBackupParse.Invalid("Tệp rỗng.")
        val root = runCatching { JSONObject(raw) }.getOrElse {
            return EventBackupParse.Invalid("Tệp JSON không hợp lệ.")
        }
        if (root.optString("format") != FORMAT) {
            return EventBackupParse.Invalid("Tệp không phải bản sao lưu Sự kiện của ứng dụng.")
        }
        val array = root.optJSONArray("events")
            ?: return EventBackupParse.Invalid("Tệp thiếu danh sách sự kiện.")
        val events = ArrayList<Event>()
        var skipped = 0
        for (index in 0 until array.length()) {
            val parsed = array.optJSONObject(index)?.let { eventFromJson(it, strict = true) }
            if (parsed == null) skipped++ else events.add(parsed)
        }
        return EventBackupParse.Valid(events, skipped)
    }

    /**
     * Merges [incoming] into [existing] by event id. Existing events keep their order; updated
     * events replace the stored copy in place and new ids are appended. Duplicate ids inside
     * [incoming] after the first are skipped and counted, as are [skippedInvalid] rows that could
     * not be parsed.
     */
    fun merge(
        existing: List<Event>,
        incoming: List<Event>,
        skippedInvalid: Int = 0,
    ): EventBackupMergeResult {
        val byId = LinkedHashMap<String, Event>()
        existing.forEach { byId[it.id] = it }
        var added = 0
        var updated = 0
        var skipped = skippedInvalid
        val seenIncoming = HashSet<String>()
        for (event in incoming) {
            if (!seenIncoming.add(event.id)) {
                skipped++
                continue
            }
            if (byId.containsKey(event.id)) {
                updated++
                byId[event.id] = event
            } else {
                added++
                byId[event.id] = event
            }
        }
        return EventBackupMergeResult(byId.values.toList(), added, updated, skipped)
    }

    fun eventToJson(event: Event): JSONObject = JSONObject().apply {
        put("id", event.id)
        put("title", event.title)
        put("note", event.note)
        put("kind", event.kind.name)
        put("calendarType", event.calendarType.name)
        put("solarDate", event.solarDate?.toString() ?: JSONObject.NULL)
        put("lunarDay", event.lunarDate?.day ?: 0)
        put("lunarMonth", event.lunarDate?.month ?: 0)
        put("lunarYear", event.lunarDate?.year ?: 0)
        put("lunarLeap", event.lunarDate?.isLeapMonth ?: false)
        put("repeatRule", event.repeatRule.name)
        put("leadDays", event.leadDays)
        put("reminderHour", event.reminderHour)
        put("reminderMinute", event.reminderMinute)
        put("enabled", event.enabled)
    }

    /**
     * Reads one event. When [strict] is true (backup import), the calendar type and its date must
     * be present and valid; otherwise the stored-data defaults are kept for existing files.
     */
    fun eventFromJson(json: JSONObject, strict: Boolean): Event? {
        val id = json.nullableString("id") ?: return null
        val title = json.nullableString("title") ?: return null
        val calendarType = runCatching { CalendarType.valueOf(json.optString("calendarType")) }.getOrNull()
        if (strict && calendarType == null) return null
        val resolvedType = calendarType ?: CalendarType.SOLAR
        val solarDate = json.nullableString("solarDate")?.let { raw ->
            runCatching { LocalDate.parse(raw) }.getOrNull()
        }
        if (strict && resolvedType == CalendarType.SOLAR && solarDate == null) return null

        val lunarDay = json.optInt("lunarDay", 0)
        val lunarMonth = json.optInt("lunarMonth", 0)
        val lunarYear = json.optInt("lunarYear", 0)
        val lunarLeap = json.optBoolean("lunarLeap", false)
        val lunarDate = if (lunarDay > 0 && lunarMonth > 0 && lunarYear > 0) {
            LunarDate(lunarYear, lunarMonth, lunarDay, lunarLeap)
        } else {
            null
        }
        if (strict && resolvedType == CalendarType.LUNAR) {
            if (lunarDate == null) return null
            if (!LunarCalendar.isValidLunarDate(lunarDay, lunarMonth, lunarYear, lunarLeap)) return null
        }

        return Event(
            id = id,
            title = title,
            note = json.optString("note"),
            kind = runCatching { EventKind.valueOf(json.optString("kind")) }.getOrDefault(EventKind.PERSONAL),
            calendarType = resolvedType,
            solarDate = solarDate,
            lunarDate = lunarDate,
            repeatRule = runCatching { RepeatRule.valueOf(json.optString("repeatRule")) }
                .getOrDefault(RepeatRule.ANNUAL),
            leadDays = json.optInt("leadDays", 0).coerceIn(0, 365),
            reminderHour = json.optInt("reminderHour", 8).coerceIn(0, 23),
            reminderMinute = json.optInt("reminderMinute", 0).coerceIn(0, 59),
            enabled = json.optBoolean("enabled", true),
        )
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
}
