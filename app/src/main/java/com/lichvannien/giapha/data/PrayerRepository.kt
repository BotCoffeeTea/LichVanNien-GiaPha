package com.lichvannien.giapha.data

import android.content.Context
import com.lichvannien.giapha.data.model.Prayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class PrayerState(
    val isLoading: Boolean = true,
    val prayers: List<Prayer> = emptyList(),
    val error: String? = null,
)

class PrayerRepository(
    private val context: Context,
    scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(PrayerState())
    val state: StateFlow<PrayerState> = _state.asStateFlow()

    init {
        scope.launch(Dispatchers.IO) { load() }
    }

    suspend fun reload() = withContext(Dispatchers.IO) { load() }

    private fun load() {
        _state.value = runCatching {
            val text = context.assets.open("prayers.json").bufferedReader().use { it.readText() }
            val array = JSONArray(text)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        Prayer(
                            id = item.getString("id"),
                            title = item.getString("title"),
                            occasion = item.getString("occasion"),
                            summary = item.getString("summary"),
                            body = item.getString("body"),
                        )
                    )
                }
            }
        }.fold(
            onSuccess = { PrayerState(isLoading = false, prayers = it) },
            onFailure = { PrayerState(isLoading = false, error = "Không đọc được thư viện văn khấn.") },
        )
    }
}
