package com.lichvannien.giapha.ui.events

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lichvannien.giapha.data.EventBackup
import com.lichvannien.giapha.data.EventBackupParse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Export/import buttons for the events list: export writes every event (disabled included) to a
 * JSON document, import validates the document, asks for confirmation and then merges by event id.
 */
@Composable
fun EventBackupButtons(
    service: EventBackupService,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<EventBackupParse.Valid?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(EventBackup.MIME),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            try {
                val payload = withContext(Dispatchers.IO) { service.createBackup() }
                val written = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(payload.json.toByteArray(Charsets.UTF_8))
                            true
                        } ?: false
                    }.getOrDefault(false)
                }
                onMessage(
                    if (written) "Đã xuất ${payload.count} sự kiện." else "Không ghi được tệp sao lưu.",
                )
            } finally {
                busy = false
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            val parsed = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = context.contentResolver.openInputStream(uri)
                    if (stream == null) {
                        EventBackupParse.Invalid("Không đọc được tệp đã chọn.")
                    } else {
                        val raw = stream.bufferedReader(Charsets.UTF_8).use { EventBackup.readLimited(it) }
                        if (raw == null) {
                            EventBackupParse.Invalid(
                                "Tệp quá lớn để nhập (giới hạn ${EventBackup.MAX_IMPORT_CHARS} ký tự).",
                            )
                        } else {
                            service.prepareBackup(raw)
                        }
                    }
                }.getOrElse { EventBackupParse.Invalid("Không đọc được tệp đã chọn.") }
            }
            busy = false
            when (parsed) {
                is EventBackupParse.Invalid -> onMessage(parsed.reason)
                is EventBackupParse.Valid -> pending = parsed
            }
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = {
                val stamp = LocalDate.now().toString()
                exportLauncher.launch("lich-gia-su-kien-$stamp.json")
            },
            enabled = !busy,
            modifier = Modifier.weight(1f),
        ) { Text("Xuất sự kiện") }
        OutlinedButton(
            onClick = { importLauncher.launch(arrayOf("*/*")) },
            enabled = !busy,
            modifier = Modifier.weight(1f),
        ) { Text("Nhập sự kiện") }
    }

    val toImport = pending
    if (toImport != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) pending = null },
            title = { Text("Nhập sự kiện từ tệp?") },
            text = {
                val skippedNote = if (toImport.skipped > 0) {
                    "\nBỏ qua ${toImport.skipped} mục không hợp lệ trong tệp."
                } else {
                    ""
                }
                Text(
                    "Tệp có ${toImport.events.size} sự kiện hợp lệ.$skippedNote\n" +
                        "Sự kiện trùng mã sẽ được cập nhật, mã mới sẽ được thêm vào; dữ liệu hiện có khác vẫn giữ nguyên.",
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        scope.launch {
                            busy = true
                            val result = withContext(Dispatchers.IO) {
                                service.importBackup(toImport.events, toImport.skipped)
                            }
                            busy = false
                            pending = null
                            onMessage(
                                "Đã nhập sự kiện: thêm mới ${result.added}, cập nhật ${result.updated}, bỏ qua ${result.skipped}.",
                            )
                        }
                    },
                ) { Text("Nhập") }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = { pending = null }) { Text("Hủy") }
            },
        )
    }
}
