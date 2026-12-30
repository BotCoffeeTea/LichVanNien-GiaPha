package com.lichvannien.giapha.ui.prayers

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.ErrorState
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.SectionCard
import kotlinx.coroutines.launch

private const val MIN_FONT = 13
private const val MAX_FONT = 24

@Composable
fun PrayerDetailScreen(
    prayerId: String,
    viewModel: PrayerViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val prayer = remember(state.prayers, prayerId) { state.prayers.firstOrNull { it.id == prayerId } }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var fontSize by rememberSaveable { mutableStateOf(16) }

    fun share() {
        if (prayer == null) return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, prayer.title)
            putExtra(Intent.EXTRA_TEXT, "${prayer.title}\n\n${prayer.body}")
        }
        context.startActivity(Intent.createChooser(intent, "Chia sẻ văn khấn"))
    }

    fun copy() {
        if (prayer == null) return
        clipboard.setText(AnnotatedString(prayer.body))
        scope.launch { snackbarHostState.showSnackbar("Đã sao chép văn khấn.") }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Văn khấn",
                subtitle = prayer?.occasion,
                onBack = onBack,
                style = HeritageTopBarStyle.Paper,
                actions = {
                    if (prayer != null) {
                        IconButton(onClick = { copy() }) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Sao chép văn khấn")
                        }
                        IconButton(onClick = { share() }) {
                            Icon(Icons.Outlined.Share, contentDescription = "Chia sẻ văn khấn")
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingState(modifier = Modifier.padding(padding))
            state.error != null -> ErrorState(state.error!!, onRetry = viewModel::reload)
            prayer == null -> EmptyState(
                title = "Không tìm thấy bài văn khấn",
                body = "Bài này có thể chưa có trong thư viện.",
                actionLabel = "Quay lại",
                onAction = onBack,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ) {
                                Text(
                                    text = prayer.occasion,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${prayer.occasion} · Đọc ngắn",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.padding(top = 10.dp))
                        Text(
                            text = prayer.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = prayer.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = { fontSize = (fontSize - 1).coerceAtLeast(MIN_FONT) },
                                ) { Text("A−") }
                                TextButton(
                                    onClick = { fontSize = (fontSize + 1).coerceAtMost(MAX_FONT) },
                                ) { Text("A+") }
                                Text(
                                    text = "Cỡ chữ $fontSize · Dễ đọc",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.End,
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            SelectionContainer {
                                Text(
                                    text = prayer.body,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = fontSize.sp,
                                    lineHeight = (fontSize + 12).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                )
                            }
                            Text(
                                text = "Cuộn để đọc toàn bộ nội dung gốc",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            )
                        }
                    }
                }
                item {
                    SectionCard {
                        Text(
                            text = "GHI CHÚ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Thay các phần trong dấu [ ] bằng tên, địa chỉ và vai vế.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        Text(
                            text = "Nội dung mang tính tham khảo văn hóa truyền thống.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { copy() },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Sao chép")
                        }
                        Button(
                            onClick = { share() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                        ) {
                            Text("Chia sẻ")
                        }
                    }
                }
                item {
                    Text(
                        text = "Chưa có tính năng yêu thích trong mã nguồn hiện tại",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
