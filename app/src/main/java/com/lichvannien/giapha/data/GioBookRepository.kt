package com.lichvannien.giapha.data

import android.content.Context
import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.JsonFileStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class GioBookData(
    val items: List<AnniversaryItem> = emptyList(),
    val reminderHour: String = GiaPhaHelpers.DEFAULT_NOTIFY_HOUR,
)

/** Reads the imported Gia Tiên anniversary book without loading the Văn Khấn assets. */
class GioBookRepository(context: Context) {
    private val appContext = context.applicationContext
    private val _data = MutableStateFlow(GioBookData())
    val data: StateFlow<GioBookData> = _data.asStateFlow()

    suspend fun refresh() {
        _data.value = withContext(Dispatchers.IO) { read(appContext) }
    }

    companion object {
        private const val ITEMS_FILE = "lv_anniversary_book_v1.json"
        private const val PREFS_NAME = "lichviet_offline_prefs"
        private const val KEY_REMINDER_HOUR = "lv_notify_days_pref_hour"

        /** Reads Sổ Giỗ locally for the widget; never modifies the stored data. */
        fun read(context: Context): GioBookData {
            val appContext = context.applicationContext
            val store = JsonFileStore(appContext.filesDir)
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = runCatching {
                store.read(ITEMS_FILE) ?: prefs.getString(ITEMS_FILE, null)
            }.getOrNull()
            val parsed = if (raw.isNullOrBlank()) {
                emptyList()
            } else {
                runCatching {
                    val array = JSONArray(raw)
                    (0 until array.length()).mapNotNull { index ->
                        array.optJSONObject(index)?.let { AnniversaryItem.fromJson(it) }
                    }
                }.getOrDefault(emptyList())
            }
            val hour = prefs.getString(KEY_REMINDER_HOUR, null)
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: GiaPhaHelpers.DEFAULT_NOTIFY_HOUR
            return GioBookData(
                items = GiaPhaHelpers.sanitizeAnniversaryList(parsed),
                reminderHour = hour,
            )
        }
    }
}
