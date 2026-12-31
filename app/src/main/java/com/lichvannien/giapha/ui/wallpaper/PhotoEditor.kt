package com.lichvannien.giapha.ui.wallpaper

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.wallpaper.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
internal fun PhotoEditor(viewModel: WallpaperViewModel, close: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var positions by remember { mutableStateOf(initialPositions()) }
    var blocks by remember { mutableStateOf(emptyMap<CalendarBlock, Bitmap>()) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    BackHandler { if (!busy) close() }
    LaunchedEffect(Unit) {
        try {
            blocks = withContext(Dispatchers.Default) { viewModel.editorBlocks() }
            withContext(Dispatchers.IO) { PhotoStore.load(context) }?.let {
                photo = it.photo
                positions = it.positions
            }
        } catch (_: Exception) {
            error = "Không mở được bố cục. Hãy chọn lại ảnh."
        } finally { busy = false }
    }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            error = null
            try {
                photo = withContext(Dispatchers.IO) { PhotoStore.importPhoto(context, uri) }
            } catch (_: Exception) {
                error = "Không đọc được ảnh này. Hãy chọn ảnh khác."
            } finally { busy = false }
        }
    }
    Scaffold(topBar = {
        LichTopBar(title = "Thiết kế ảnh lịch", subtitle = "Kéo từng khối lịch đến vị trí bạn muốn", onBack = { if (!busy) close() })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val background = photo
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (background != null) {
                    val paint = remember { android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG) }
                    Canvas(Modifier.aspectRatio(9f / 20f).pointerInput(busy, blocks) {
                        if (busy) return@pointerInput
                        var active: CalendarBlock? = null
                        var x = 0f
                        var y = 0f
                        var sx = 1f
                        var sy = 1f
                        detectDragGestures(onDragStart = { point ->
                            sx = 1080f / size.width
                            sy = 2400f / size.height
                            active = CalendarBlock.entries.lastOrNull { b ->
                                val p = positions.getValue(b)
                                point.x * sx - p.x in 0f..b.w.toFloat() && point.y * sy - p.y in 0f..b.h.toFloat()
                            }
                            active?.let { b ->
                                val p = positions.getValue(b)
                                x = p.x.toFloat()
                                y = p.y.toFloat()
                            }
                        }) { change, delta ->
                            active?.let { b ->
                                change.consume()
                                x += delta.x * sx
                                y += delta.y * sy
                                positions = positions + (b to b.position(x.roundToInt(), y.roundToInt()))
                            }
                        }
                    }) {
                        val canvas = drawContext.canvas.nativeCanvas
                        canvas.save()
                        canvas.scale(size.width / 1080f, size.height / 2400f)
                        canvas.drawBitmap(background, null, android.graphics.Rect(0, 0, 1080, 2400), paint)
                        blocks.forEach { (b, image) ->
                            val p = positions.getValue(b)
                            canvas.drawBitmap(image, null, android.graphics.Rect(p.x, p.y, p.x + b.w, p.y + b.h), paint)
                        }
                        canvas.restore()
                    }
                } else if (!busy) Text("Chọn ảnh dọc để làm nền cho lịch.")
                if (busy) CircularProgressIndicator()
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(enabled = !busy, onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) {
                    Text(if (photo == null) "Chọn ảnh" else "Đổi ảnh")
                }
                TextButton(enabled = !busy && photo != null, onClick = { positions = initialPositions() }) { Text("Đặt lại vị trí") }
            }
            Button(modifier = Modifier.fillMaxWidth(), enabled = !busy && background != null && blocks.isNotEmpty(), onClick = {
                val layout = PhotoLayout(requireNotNull(background), positions)
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { PhotoStore.save(context, layout) }
                        viewModel.usePhoto()
                        close()
                    } catch (_: Exception) {
                        error = "Không lưu được bố cục. Hãy kiểm tra dung lượng máy."
                    } finally { busy = false }
                }
            }) { Text("Lưu bố cục") }
        }
    }
}
