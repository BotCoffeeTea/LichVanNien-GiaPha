package com.lichvannien.giapha.ui.wallpaper

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.wallpaper.LineColor
import com.lichvannien.giapha.wallpaper.LineStyle
import com.lichvannien.giapha.wallpaper.PhotoLayout
import com.lichvannien.giapha.wallpaper.PhotoStore
import com.lichvannien.giapha.wallpaper.WallpaperLine
import com.lichvannien.giapha.wallpaper.WallpaperRenderer
import com.lichvannien.giapha.wallpaper.defaultLineStyles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private fun lineText(texts: Map<WallpaperLine, String?>, line: WallpaperLine): String =
    texts[line] ?: "(${line.label})"

private fun hitLine(
    paint: android.graphics.Paint,
    texts: Map<WallpaperLine, String?>,
    styles: Map<WallpaperLine, LineStyle>,
    x: Float,
    y: Float,
): WallpaperLine? = WallpaperLine.entries.lastOrNull { line ->
    val style = styles[line] ?: return@lastOrNull false
    if (!style.enabled) return@lastOrNull false
    val bounds = WallpaperRenderer.lineBounds(paint, lineText(texts, line), line, style)
    x in (bounds.left - 16f)..(bounds.right + 16f) && y in (bounds.top - 16f)..(bounds.bottom + 16f)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PhotoEditor(viewModel: WallpaperViewModel, close: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val texts = remember { viewModel.editorTexts() }
    val paint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)
    }
    val outline = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.STROKE
        }
    }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var styles by remember { mutableStateOf(defaultLineStyles()) }
    var selected by remember { mutableStateOf<WallpaperLine?>(null) }
    var busy by remember { mutableStateOf(true) }
    var dirty by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showList by remember { mutableStateOf(false) }
    var showLeave by remember { mutableStateOf(false) }

    fun update(line: WallpaperLine, transform: (LineStyle) -> LineStyle) {
        val current = styles[line] ?: line.defaultStyle
        styles = styles + (line to transform(current).clamped())
        dirty = true
    }

    fun save() {
        val image = photo ?: return
        val layout = PhotoLayout(image, styles)
        scope.launch {
            busy = true
            error = null
            try {
                withContext(Dispatchers.IO) { PhotoStore.save(context, layout) }
                viewModel.usePhoto()
                close()
            } catch (_: Exception) {
                error = "Không lưu được bố cục. Hãy kiểm tra dung lượng máy."
            } finally {
                busy = false
            }
        }
    }

    BackHandler { if (!busy) { if (dirty) showLeave = true else close() } }

    LaunchedEffect(Unit) {
        try {
            withContext(Dispatchers.IO) { PhotoStore.load(context) }?.let { saved ->
                photo = saved.photo
                styles = saved.styles
            }
        } catch (_: Exception) {
            error = "Không mở được bố cục đã lưu."
        } finally {
            busy = false
        }
    }

    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            error = null
            try {
                photo = withContext(Dispatchers.IO) { PhotoStore.importPhoto(context, uri) }
                dirty = true
            } catch (_: Exception) {
                error = "Không đọc được ảnh này. Hãy chọn ảnh khác."
            } finally {
                busy = false
            }
        }
    }

    Scaffold(topBar = {
        LichTopBar(
            title = "Thiết kế ảnh lịch",
            subtitle = "Kéo từng dòng · bật/tắt, màu và cỡ chữ",
            onBack = { if (!busy) { if (dirty) showLeave = true else close() } },
        )
    }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val background = photo
                if (background != null) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(9f / 20f, matchHeightConstraintsFirst = true)
                            .pointerInput(busy, background) {
                                if (busy) return@pointerInput
                                detectTapGestures { point ->
                                    val x = point.x * 1080f / size.width
                                    val y = point.y * 2400f / size.height
                                    hitLine(paint, texts, styles, x, y)?.let { selected = it }
                                }
                            }
                            .pointerInput(busy, background) {
                                if (busy) return@pointerInput
                                var active: WallpaperLine? = null
                                var startX = 0f
                                var startY = 0f
                                var sx = 1f
                                var sy = 1f
                                detectDragGestures(
                                    onDragStart = { point ->
                                        sx = 1080f / size.width
                                        sy = 2400f / size.height
                                        val hit = hitLine(paint, texts, styles, point.x * sx, point.y * sy)
                                        active = hit
                                        if (hit != null) {
                                            selected = hit
                                            val style = styles.getValue(hit)
                                            startX = style.x.toFloat()
                                            startY = style.y.toFloat()
                                        }
                                    },
                                    onDragEnd = { active = null },
                                    onDragCancel = { active = null },
                                ) { change, delta ->
                                    val line = active ?: return@detectDragGestures
                                    change.consume()
                                    startX += delta.x * sx
                                    startY += delta.y * sy
                                    update(line) {
                                        it.copy(
                                            x = startX.roundToInt().coerceIn(0, 1080),
                                            y = startY.roundToInt().coerceIn(0, 2400),
                                        )
                                    }
                                }
                            },
                    ) {
                        val canvas = drawContext.canvas.nativeCanvas
                        canvas.save()
                        canvas.scale(size.width / 1080f, size.height / 2400f)
                        canvas.drawBitmap(background, null, android.graphics.Rect(0, 0, 1080, 2400), paint)
                        WallpaperRenderer.drawLines(canvas, paint, texts, styles, placeholders = true)
                        selected?.let { line ->
                            val style = styles[line]
                            if (style != null && style.enabled) {
                                val b = WallpaperRenderer.lineBounds(paint, lineText(texts, line), line, style)
                                outline.color = 0xFFFFFFFF.toInt()
                                outline.strokeWidth = 12f
                                canvas.drawRoundRect(b.left - 14f, b.top - 14f, b.right + 14f, b.bottom + 14f, 18f, 18f, outline)
                                outline.color = 0xFF172D49.toInt()
                                outline.strokeWidth = 5f
                                canvas.drawRoundRect(b.left - 14f, b.top - 14f, b.right + 14f, b.bottom + 14f, 18f, 18f, outline)
                            }
                        }
                        canvas.restore()
                    }
                } else if (!busy) {
                    Text(
                        text = "Chọn một ảnh dọc để làm nền cho lịch.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                if (busy) CircularProgressIndicator()
            }

            error?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
            }

            val currentLine = selected
            val currentStyle = currentLine?.let { styles[it] }
            if (currentLine != null && currentStyle != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = currentLine.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = texts[currentLine] ?: "Chưa có dữ liệu hôm nay",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = if (currentStyle.enabled) "Hiện" else "Ẩn",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(4.dp))
                            Switch(
                                checked = currentStyle.enabled,
                                onCheckedChange = { on -> update(currentLine) { it.copy(enabled = on) } },
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Màu",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(6.dp))
                            LineColor.entries.forEach { swatch ->
                                val chosen = currentStyle.color == swatch.argb
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .clickable { update(currentLine) { it.copy(color = swatch.argb) } }
                                        .semantics { contentDescription = "Màu ${swatch.label}" },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(swatch.argb))
                                            .border(
                                                width = if (chosen) 2.dp else 1.dp,
                                                color = if (chosen) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline,
                                                shape = CircleShape,
                                            ),
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Cỡ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = currentStyle.scale,
                                onValueChange = { value -> update(currentLine) { it.copy(scale = value) } },
                                valueRange = 0.5f..1.8f,
                                modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                            )
                            Text(
                                text = "${(currentStyle.scale * 100).roundToInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(40.dp),
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Chạm một dòng trên ảnh để chọn, hoặc mở Danh sách dòng để bật/tắt từng dòng.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showList = true },
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                ) { Text("Danh sách dòng") }
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                ) { Text(if (photo == null) "Chọn ảnh" else "Đổi ảnh") }
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { save() },
                enabled = !busy && photo != null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Lưu bố cục") }
        }
    }

    if (showList) {
        ModalBottomSheet(onDismissRequest = { showList = false }) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            ) {
                item {
                    Text(
                        text = "Bật/tắt từng dòng",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }
                items(WallpaperLine.entries, key = { it.name }) { line ->
                    val style = styles[line] ?: line.defaultStyle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = line
                                showList = false
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = line.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (line == selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                            Text(
                                text = texts[line] ?: "Chưa có dữ liệu hôm nay",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Switch(
                            checked = style.enabled,
                            onCheckedChange = { on -> update(line) { it.copy(enabled = on) } },
                        )
                    }
                }
                item {
                    TextButton(
                        onClick = {
                            styles = defaultLineStyles()
                            dirty = true
                        },
                        modifier = Modifier.padding(top = 4.dp),
                    ) { Text("Đặt lại tất cả về mặc định") }
                }
            }
        }
    }

    if (showLeave) {
        AlertDialog(
            onDismissRequest = { showLeave = false },
            title = { Text("Thay đổi chưa lưu") },
            text = { Text("Bạn có muốn lưu bố cục trước khi thoát không?") },
            confirmButton = {
                TextButton(onClick = {
                    showLeave = false
                    save()
                }) { Text("Lưu bố cục") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showLeave = false
                        close()
                    }) { Text("Thoát") }
                    TextButton(onClick = { showLeave = false }) { Text("Ở lại") }
                }
            },
        )
    }
}
