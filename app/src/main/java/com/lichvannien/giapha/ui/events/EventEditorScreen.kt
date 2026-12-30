package com.lichvannien.giapha.ui.events

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.DateField
import com.lichvannien.giapha.ui.components.FormError
import com.lichvannien.giapha.ui.components.FormLabel
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.components.SectionTitle
import com.lichvannien.giapha.ui.components.TimeField
import java.time.LocalDate

@Composable
fun EventEditorScreen(
    eventId: String?,
    presetDate: LocalDate?,
    viewModel: EventsViewModel,
    onBack: () -> Unit,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val existing = remember(eventId, events) { eventId?.let { id -> events.firstOrNull { it.id == id } } }

    if (eventId != null && existing == null) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = { LichTopBar("Sự kiện", onBack = onBack) },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (loaded) {
                    androidx.compose.material3.Text(
                        text = "Không tìm thấy sự kiện này.",
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LoadingState("Đang tải sự kiện…")
                }
            }
        }
        return
    }

    val startDate = existing?.solarDate ?: presetDate ?: LocalDate.now()
    var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var note by rememberSaveable(existing?.id) { mutableStateOf(existing?.note.orEmpty()) }
    var kind by rememberSaveable(existing?.id) { mutableStateOf(existing?.kind ?: EventKind.PERSONAL) }
    var calendarType by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.calendarType ?: CalendarType.SOLAR)
    }
    var solarEpochDay by rememberSaveable(existing?.id) { mutableStateOf(startDate.toEpochDay()) }
    var lunarDay by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.lunarDate?.day ?: LunarCalendar.solarToLunar(startDate).day).toString())
    }
    var lunarMonth by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.lunarDate?.month ?: LunarCalendar.solarToLunar(startDate).month).toString())
    }
    var lunarYear by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.lunarDate?.year ?: LunarCalendar.solarToLunar(startDate).year).toString())
    }
    var repeatRule by rememberSaveable(existing?.id) { mutableStateOf(existing?.repeatRule ?: RepeatRule.ANNUAL) }
    var leadDays by rememberSaveable(existing?.id) { mutableStateOf((existing?.leadDays ?: 0).toString()) }
    var reminderHour by rememberSaveable(existing?.id) { mutableStateOf(existing?.reminderHour ?: 8) }
    var reminderMinute by rememberSaveable(existing?.id) { mutableStateOf(existing?.reminderMinute ?: 0) }
    var enabled by rememberSaveable(existing?.id) { mutableStateOf(existing?.enabled ?: true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    val solarDate = LocalDate.ofEpochDay(solarEpochDay)
    val lunarPreview = remember(lunarDay, lunarMonth, lunarYear) {
        val d = lunarDay.toIntOrNull()
        val m = lunarMonth.toIntOrNull()
        val y = lunarYear.toIntOrNull()
        if (d != null && m != null && y != null && LunarCalendar.isValidLunarDate(d, m, y)) {
            runCatching { LunarCalendar.lunarToSolar(LunarDate(y, m, d)) }.getOrNull()
        } else {
            null
        }
    }

    fun switchCalendar(type: CalendarType) {
        if (type == calendarType) return
        if (type == CalendarType.LUNAR) {
            val lunar = LunarCalendar.solarToLunar(solarDate)
            lunarDay = lunar.day.toString()
            lunarMonth = lunar.month.toString()
            lunarYear = lunar.year.toString()
        } else {
            lunarPreview?.let { solarEpochDay = it.toEpochDay() }
        }
        calendarType = type
        errorMessage = null
    }

    fun submit() {
        errorMessage = null
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            errorMessage = "Nhập tên sự kiện."
            return
        }
        val lead = leadDays.toIntOrNull()
        if (lead == null || lead !in 0..365) {
            errorMessage = "Số ngày nhắc phải từ 0 đến 365."
            return
        }
        val saved = if (calendarType == CalendarType.SOLAR) {
            Event(
                id = existing?.id.orEmpty(),
                title = cleanTitle,
                note = note.trim(),
                kind = kind,
                calendarType = CalendarType.SOLAR,
                solarDate = solarDate,
                repeatRule = repeatRule,
                leadDays = lead,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                enabled = enabled,
            )
        } else {
            val d = lunarDay.toIntOrNull()
            val m = lunarMonth.toIntOrNull()
            val y = lunarYear.toIntOrNull()
            if (d == null || m == null || y == null) {
                errorMessage = "Nhập đầy đủ ngày, tháng, năm âm lịch."
                return
            }
            if (!LunarCalendar.isValidLunarDate(d, m, y)) {
                errorMessage = "Ngày âm lịch không hợp lệ. Kiểm tra lại ngày/tháng/năm."
                return
            }
            Event(
                id = existing?.id.orEmpty(),
                title = cleanTitle,
                note = note.trim(),
                kind = kind,
                calendarType = CalendarType.LUNAR,
                lunarDate = LunarDate(y, m, d),
                repeatRule = repeatRule,
                leadDays = lead,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                enabled = enabled,
            )
        }
        viewModel.save(saved, onBack)
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = if (existing == null) "Thêm sự kiện" else "Sửa sự kiện",
                subtitle = if (existing == null) "Tạo nhắc hẹn mới" else existing.title,
                onBack = onBack,
                actions = {
                    TextButton(onClick = { submit() }) { Text("Lưu") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SectionCard {
                    FormLabel("Tên sự kiện")
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMessage = null },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ví dụ: Giỗ bà nội") },
                        singleLine = true,
                        isError = errorMessage?.contains("tên") == true,
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Loại sự kiện")
                    ChoiceChipRow(
                        options = EventKind.entries.toList(),
                        selected = kind,
                        label = { it.label },
                        onSelect = { kind = it },
                    )
                }
            }

            item {
                SectionCard {
                    SectionTitle("Thời gian")
                    Spacer(Modifier.height(8.dp))
                    ChoiceChipRow(
                        options = CalendarType.entries.toList(),
                        selected = calendarType,
                        label = { it.label },
                        onSelect = ::switchCalendar,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (calendarType == CalendarType.SOLAR) {
                        FormLabel("Ngày dương lịch")
                        DateField("Chọn ngày", solarDate) { solarEpochDay = it.toEpochDay() }
                    } else {
                        FormLabel("Ngày âm lịch")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = lunarDay,
                                onValueChange = { lunarDay = it.filter(Char::isDigit); errorMessage = null },
                                label = { Text("Ngày") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = lunarMonth,
                                onValueChange = { lunarMonth = it.filter(Char::isDigit); errorMessage = null },
                                label = { Text("Tháng") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = lunarYear,
                                onValueChange = { lunarYear = it.filter(Char::isDigit); errorMessage = null },
                                label = { Text("Năm") },
                                modifier = Modifier.weight(1.25f),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done,
                                ),
                                singleLine = true,
                            )
                        }
                        if (lunarPreview != null) {
                            Text(
                                text = "Dương lịch: ${CalendarFormat.solar(lunarPreview)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        } else {
                            Text(
                                text = "Chưa xác định được ngày dương lịch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Lặp lại")
                    ChoiceChipRow(
                        options = listOf(RepeatRule.ANNUAL, RepeatRule.NONE),
                        selected = repeatRule,
                        label = { it.label },
                        onSelect = { repeatRule = it },
                    )
                }
            }

            item {
                SectionCard {
                    SectionTitle("Nhắc nhở")
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = leadDays,
                        onValueChange = { leadDays = it.filter(Char::isDigit); errorMessage = null },
                        label = { Text("Nhắc trước (ngày)") },
                        supportingText = { Text("0 là nhắc đúng ngày. Tối đa 365 ngày.") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    TimeField("Giờ nhắc", reminderHour, reminderMinute) { hour, minute ->
                        reminderHour = hour
                        reminderMinute = minute
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { enabled = !enabled },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Bật nhắc nhở", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Thông báo sẽ bật nếu bạn đã cấp quyền.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = enabled, onCheckedChange = { enabled = it })
                    }
                }
            }

            item {
                SectionCard {
                    FormLabel("Ghi chú")
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Địa điểm, người được nhắc, việc cần chuẩn bị…") },
                        minLines = 3,
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormError(errorMessage)
                    Button(onClick = { submit() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Lưu sự kiện")
                    }
                    if (existing != null) {
                        OutlinedButton(
                            onClick = { showDelete = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Xóa sự kiện", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showDelete && existing != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Xóa sự kiện?") },
            text = { Text("Sự kiện \"${existing.title}\" và nhắc hẹn của nó sẽ bị xóa.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDelete = false
                        viewModel.delete(existing.id, onBack)
                    },
                ) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Giữ lại") }
            },
        )
    }
}
