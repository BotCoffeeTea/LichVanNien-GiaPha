package com.lichvannien.giapha.ui.wallpaper

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.ui.components.LichTopBar
import kotlinx.coroutines.delay

@Composable
fun WallpaperTemplatesScreen(
    viewModel: WallpaperViewModel,
    onBack: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var chosenName by rememberSaveable { mutableStateOf(settings.wallpaperTemplate.name) }
    val chosen = runCatching { WallpaperTemplate.valueOf(chosenName) }
        .getOrDefault(settings.wallpaperTemplate)
    val previews = remember {
        mutableStateMapOf<WallpaperTemplate, androidx.compose.ui.graphics.ImageBitmap?>()
    }

    val templates = WallpaperTemplate.entries.filter { it != WallpaperTemplate.CUSTOM || settings.wallpaperTemplate == it }
    LaunchedEffect(Unit) {
        templates.forEach { template ->
            viewModel.renderTemplatePreview(template) { bitmap ->
                if (bitmap != null) {
                    previews[template] = bitmap.asImageBitmap()
                } else {
                    previews[template] = null
                }
            }
            delay(40)
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Chọn mẫu ảnh lịch",
                subtitle = "${templates.size} mẫu ảnh lịch",
                onBack = onBack,
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Button(
                        onClick = {
                            viewModel.selectTemplate(chosen)
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Dùng mẫu này")
                    }
                    Text(
                        text = "Chỉ hiển thị các mẫu đã được WallpaperRenderer hỗ trợ thực tế.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(templates.chunked(2)) { rowTemplates ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowTemplates.forEach { template ->
                        val selected = template == chosen
                        Surface(
                            modifier = Modifier.weight(1f).clickable { chosenName = template.name },
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(9f / 20f)
                                        .clip(MaterialTheme.shapes.small),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val ready = previews.containsKey(template)
                                    val image = previews[template]
                                    if (!ready) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    } else if (image != null) {
                                        Image(
                                            bitmap = image,
                                            contentDescription = "Ảnh xem trước mẫu ${template.label}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Text(
                                            text = "Không tạo được ảnh xem trước",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(8.dp),
                                        )
                                    }
                                    if (selected) {
                                        Surface(
                                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                                            shape = MaterialTheme.shapes.small,
                                            color = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Đang chọn",
                                                modifier = Modifier.padding(4.dp).size(16.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = template.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                                Text(
                                    text = template.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    if (rowTemplates.size == 1) {
                        Box(Modifier.weight(1f).height(1.dp))
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
