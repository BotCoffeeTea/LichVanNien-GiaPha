package com.lichvannien.giapha.ui.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import com.lichvannien.giapha.ui.components.HeritageTextField
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.components.TimeField
import java.time.LocalDate

private data class LunarEditState(
    val day: String,
    val month: String,
    val year: String,
    val leap: Boolean,
    val leapMonth: Int?,
    val preview: LocalDate?,
)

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
        MissingEventScaffold(loaded = loaded, onBack = onBack)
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
    var lunarLeap by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.lunarDate?.isLeapMonth ?: false)
    }
    var repeatRule by rememberSaveable(existing?.id) { mutableStateOf(existing?.repeatRule ?: RepeatRule.ANNUAL) }
    var leadDays by rememberSaveable(existing?.id) { mutableStateOf((existing?.leadDays ?: 0).toString()) }
    var reminderHour by rememberSaveable(existing?.id) { mutableStateOf(existing?.reminderHour ?: 8) }
    var reminderMinute by rememberSaveable(existing?.id) { mutableStateOf(existing?.reminderMinute ?: 0) }
    var enabled by rememberSaveable(existing?.id) { mutableStateOf(existing?.enabled ?: true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    val solarDate = LocalDate.ofEpochDay(solarEpochDay)
    val leapMonth = remember(lunarYear) {
        lunarYear.toIntOrNull()?.let { LunarCalendar.leapMonthOf(it) }
    }
    val effectiveLunarLeap = lunarLeap && leapMonth != null &&
        lunarMonth.toIntOrNull() == leapMonth
    val lunarPreview = remember(lunarDay, lunarMonth, lunarYear, lunarLeap) {
        val d = lunarDay.toIntOrNull()
        val m = lunarMonth.toIntOrNull()
        val y = lunarYear.toIntOrNull()
        if (d != null && m != null && y != null) {
            val useLeap = lunarLeap && LunarCalendar.leapMonthOf(y) == m
            if (LunarCalendar.isValidLunarDate(d, m, y, useLeap)) {
                runCatching { LunarCalendar.lunarToSolar(LunarDate(y, m, d, useLeap)) }.getOrNull()
            } else {
                null
            }
        } else {
            null
        }
    }
    val lunarEdit = LunarEditState(
        day = lunarDay,
        month = lunarMonth,
        year = lunarYear,
        leap = effectiveLunarLeap,
        leapMonth = leapMonth,
        preview = lunarPreview,
    )

    fun switchCalendar(type: CalendarType) {
        if (type == calendarType) return
        if (type == CalendarType.LUNAR) {
            val lunar = LunarCalendar.solarToLunar(solarDate)
            lunarDay = lunar.day.toString()
            lunarMonth = lunar.month.toString()
            lunarYear = lunar.year.toString()
            lunarLeap = lunar.isLeapMonth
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
        val saved = when (calendarType) {
            CalendarType.SOLAR -> Event(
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
            CalendarType.LUNAR -> {
                val d = lunarDay.toIntOrNull()
                val m = lunarMonth.toIntOrNull()
                val y = lunarYear.toIntOrNull()
                if (d == null || m == null || y == null) {
                    errorMessage = "Nhập đầy đủ ngày, tháng, năm âm lịch."
                    return
                }
                if (!LunarCalendar.isValidLunarDate(d, m, y, lunarLeap && leapMonth == m)) {
                    errorMessage = "Ngày âm lịch không hợp lệ. Kiểm tra lại ngày/tháng/năm."
                    return
                }
                Event(
                    id = existing?.id.orEmpty(),
                    title = cleanTitle,
                    note = note.trim(),
                    kind = kind,
                    calendarType = CalendarType.LUNAR,
                    lunarDate = LunarDate(y, m, d, lunarLeap && leapMonth == m),
                    repeatRule = repeatRule,
                    leadDays = lead,
                    reminderHour = reminderHour,
                    reminderMinute = reminderMinute,
                    enabled = enabled,
                )
            }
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
                    TextButton(
                        onClick = { submit() },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = LocalContentColor.current,
                        ),
                    ) { Text("Lưu") }
                },
            )
        },
        bottomBar = {
            EventEditorBottomBar(
                errorMessage = errorMessage,
                saveLabel = if (existing == null) "Lưu sự kiện" else "Lưu thay đổi",
                onCancel = onBack,
                onSave = { submit() },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                EventDetailsSection(
                    title = title,
                    onTitleChange = { title = it; errorMessage = null },
                    titleError = errorMessage?.contains("tên") == true,
                    kind = kind,
                    onKindChange = { kind = it },
                )
            }
            item {
                EventTimeSection(
                    calendarType = calendarType,
                    onCalendarType = ::switchCalendar,
                    solarDate = solarDate,
                    onSolarDate = { solarEpochDay = it.toEpochDay() },
                    lunar = lunarEdit,
                    onLunarDay = { lunarDay = it.filter(Char::isDigit); errorMessage = null },
                    onLunarMonth = { lunarMonth = it.filter(Char::isDigit); lunarLeap = false; errorMessage = null },
                    onLunarYear = { lunarYear = it.filter(Char::isDigit); lunarLeap = false; errorMessage = null },
                    onLunarLeap = { lunarLeap = it; errorMessage = null },
                    repeatRule = repeatRule,
                    onRepeatRule = { repeatRule = it },
                )
            }
            item {
                EventReminderSection(
                    leadDays = leadDays,
                    onLeadDays = { leadDays = it.filter(Char::isDigit); errorMessage = null },
                    hour = reminderHour,
                    minute = reminderMinute,
                    onTime = { hour, minute -> reminderHour = hour; reminderMinute = minute },
                    enabled = enabled,
                    onEnabled = { enabled = it },
                )
            }
            item {
                EventNoteSection(note = note, onNote = { note = it })
            }
            if (existing != null) {
                item {
                    TextButton(
                        onClick = { showDelete = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Xóa sự kiện", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                Text(
                    text = "Thông báo sẽ bật nếu bạn đã cấp quyền trên thiết bị.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showDelete && existing != null) {
        DeleteEventDialog(
            title = existing.title,
            onConfirm = {
                showDelete = false
                viewModel.delete(existing.id, onBack)
            },
            onDismiss = { showDelete = false },
        )
    }
}

@Composable
private fun MissingEventScaffold(loaded: Boolean, onBack: () -> Unit) {
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = { LichTopBar("Sự kiện", onBack = onBack) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (loaded) {
                Text(
                    text = "Không tìm thấy sự kiện này.",
                    modifier = Modifier.padding(24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LoadingState(label = "Đang tải sự kiện…")
            }
        }
    }
}

@Composable
private fun EventEditorBottomBar(
    errorMessage: String?,
    saveLabel: String,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            FormError(errorMessage)
            if (!errorMessage.isNullOrBlank()) Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Hủy")
                }
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(2f),
                ) {
                    Text(saveLabel)
                }
            }
        }
    }
}

@Composable
private fun EventDetailsSection(
    title: String,
    onTitleChange: (String) -> Unit,
    titleError: Boolean,
    kind: EventKind,
    onKindChange: (EventKind) -> Unit,
) {
    SectionCard {
        Text("Sự kiện", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))
        FormLabel("Tên sự kiện")
        HeritageTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.semantics { contentDescription = "Tên sự kiện" },
            placeholder = "Ví dụ: Giỗ bà nội",
            isError = titleError,
        )
        Spacer(Modifier.height(12.dp))
        FormLabel("Loại sự kiện")
        ChoiceChipRow(
            options = EventKind.entries.toList(),
            selected = kind,
            label = { it.label },
            onSelect = onKindChange,
        )
    }
}

@Composable
private fun EventTimeSection(
    calendarType: CalendarType,
    onCalendarType: (CalendarType) -> Unit,
    solarDate: LocalDate,
    onSolarDate: (LocalDate) -> Unit,
    lunar: LunarEditState,
    onLunarDay: (String) -> Unit,
    onLunarMonth: (String) -> Unit,
    onLunarYear: (String) -> Unit,
    onLunarLeap: (Boolean) -> Unit,
    repeatRule: RepeatRule,
    onRepeatRule: (RepeatRule) -> Unit,
) {
    SectionCard {
        Text("Thời gian", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))
        FormLabel("Loại lịch")
        ChoiceChipRow(
            options = CalendarType.entries.toList(),
            selected = calendarType,
            label = { it.label },
            onSelect = onCalendarType,
        )
        Spacer(Modifier.height(12.dp))
        FormLabel("Ngày")
        if (calendarType == CalendarType.SOLAR) {
            DateField("Chọn ngày", solarDate, onChange = onSolarDate)
        } else {
            LunarDateInputs(
                lunar = lunar,
                onLunarDay = onLunarDay,
                onLunarMonth = onLunarMonth,
                onLunarYear = onLunarYear,
                onLunarLeap = onLunarLeap,
            )
            LunarSolarPreview(lunar.preview)
        }
        Spacer(Modifier.height(12.dp))
        FormLabel("Lặp lại")
        ChoiceChipRow(
            options = listOf(RepeatRule.ANNUAL, RepeatRule.NONE),
            selected = repeatRule,
            label = { it.label },
            onSelect = onRepeatRule,
        )
    }
}

@Composable
private fun LunarDateInputs(
    lunar: LunarEditState,
    onLunarDay: (String) -> Unit,
    onLunarMonth: (String) -> Unit,
    onLunarYear: (String) -> Unit,
    onLunarLeap: (Boolean) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HeritageTextField(
            value = lunar.day,
            onValueChange = onLunarDay,
            modifier = Modifier.weight(1f).semantics { contentDescription = "Ngày âm lịch" },
            placeholder = "Ngày",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
            ),
        )
        HeritageTextField(
            value = lunar.month,
            onValueChange = onLunarMonth,
            modifier = Modifier.weight(1f).semantics { contentDescription = "Tháng âm lịch" },
            placeholder = "Tháng",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
            ),
        )
        HeritageTextField(
            value = lunar.year,
            onValueChange = onLunarYear,
            modifier = Modifier.weight(1.25f).semantics { contentDescription = "Năm âm lịch" },
            placeholder = "Năm",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
        )
    }
    val leapMonth = lunar.leapMonth
    if (leapMonth != null) {
        val matchesLeapMonth = lunar.month.toIntOrNull() == leapMonth
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp),
        ) {
            Switch(
                checked = lunar.leap && matchesLeapMonth,
                onCheckedChange = onLunarLeap,
                enabled = matchesLeapMonth,
                modifier = Modifier.semantics { contentDescription = "Chọn tháng nhuận" },
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (matchesLeapMonth) {
                    "Tháng nhuận"
                } else {
                    "Tháng nhuận (nhập tháng $leapMonth để bật)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LunarSolarPreview(lunarPreview: LocalDate?) {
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

@Composable
private fun EventReminderSection(
    leadDays: String,
    onLeadDays: (String) -> Unit,
    hour: Int,
    minute: Int,
    onTime: (Int, Int) -> Unit,
    enabled: Boolean,
    onEnabled: (Boolean) -> Unit,
) {
    SectionCard {
        Text("Nhắc nhở", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))
        FormLabel("Nhắc trước (ngày)")
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeritageTextField(
                value = leadDays,
                onValueChange = onLeadDays,
                modifier = Modifier.weight(1f),
                placeholder = "0",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "ngày",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "0 = nhắc đúng ngày",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Tối đa 365 ngày",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        FormLabel("Giờ nhắc")
        Row(verticalAlignment = Alignment.CenterVertically) {
            TimeField(
                label = "",
                hour = hour,
                minute = minute,
                modifier = Modifier.weight(1f),
            ) { h, m -> onTime(h, m) }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Bật nhắc",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Switch(checked = enabled, onCheckedChange = onEnabled)
        }
    }
}

@Composable
private fun EventNoteSection(note: String, onNote: (String) -> Unit) {
    SectionCard {
        Text("Ghi chú", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))
        HeritageTextField(
            value = note,
            onValueChange = onNote,
            placeholder = "Địa điểm, người được nhắc, việc cần chuẩn bị…",
            singleLine = false,
            minLines = 3,
        )
    }
}

@Composable
private fun DeleteEventDialog(
    title: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Xóa sự kiện?", style = MaterialTheme.typography.headlineSmall) },
        text = { Text("Sự kiện \"$title\" và nhắc hẹn của nó sẽ bị xóa.") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Giữ lại") }
        },
    )
}
