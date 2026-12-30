package com.lichvannien.giapha.ui.wallpaper

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.SectionCard

@Composable
fun WallpaperScreen(
    viewModel: WallpaperViewModel,
    onBack: () -> Unit,
    onOpenTemplates: () -> Unit = {},
    onOpenAutoSettings: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var shownTemplate by remember { mutableStateOf(settings.wallpaperTemplate) }

    LaunchedEffect(settings.wallpaperTemplate) {
        if (settings.wallpaperTemplate != shownTemplate) {
            shownTemplate = settings.wallpaperTemplate
            viewModel.refreshPreview()
        }
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Ảnh lịch màn hình khóa",
                subtitle = settings.wallpaperTemplate.label,
                onBack = onBack,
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
                    if (state.isLoading && state.bitmap == null) {
                        LoadingState("Đang tạo ảnh lịch…")
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            state.bitmap?.let { bitmap ->
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Xem trước ảnh lịch hôm nay",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .height(430.dp)
                                        .aspectRatio(1080f / 2400f)
                                        .clip(RoundedCornerShape(24.dp)),
                                )
                            }
                        }
                    }
                    if (state.isLoading) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = viewModel::applyNow,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Đặt làm màn hình khóa")
                    }
                    OutlinedButton(
                        onClick = viewModel::saveImage,
                        enabled = state.bitmap != null && !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Lưu ảnh vào thư viện")
                    }
                }
            }

            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Mẫu ảnh", style = MaterialTheme.typography.titleMedium)
                            Text(
                                settings.wallpaperTemplate.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = onOpenTemplates) { Text("Đổi mẫu →") }
                    }
                    TextButton(onClick = onOpenAutoSettings) {
                        Text("Cài đặt tự động thay ảnh →")
                    }
                }
            }

            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Tự động đổi ảnh mỗi ngày", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Ảnh mới được tạo và đặt khi sang ngày mới.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.autoWallpaper,
                            onCheckedChange = viewModel::setAutoWallpaper,
                        )
                    }
                }
            }

            item {
                SectionCard {
                    Text("Lưu ý khi đặt màn hình khóa", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Android cho phép ứng dụng đặt ảnh màn hình khóa, nhưng một số hãng (Samsung, Xiaomi, OPPO…) có thể yêu cầu xác nhận hoặc chặn thao tác này. Khi đó ứng dụng vẫn lưu ảnh vào thư viện và báo cho bạn. Ảnh có kích thước 1080 × 2400, tỉ lệ phù hợp với đa số điện thoại.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}
