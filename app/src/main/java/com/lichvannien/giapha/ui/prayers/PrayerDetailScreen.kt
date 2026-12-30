package com.lichvannien.giapha.ui.prayers

import android.content.Intent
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.ErrorState
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.InkBrown
import kotlinx.coroutines.launch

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
                        IconButton(onClick = { share() }) {
                            Icon(Icons.Outlined.Share, contentDescription = "Chia sẻ")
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    SectionCard(color = MaterialTheme.colorScheme.surfaceVariant) {
                        Pill(prayer.occasion, InkBrown)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = prayer.title,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                        Text(
                            text = prayer.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
                item {
                    SectionCard {
                        SelectionContainer {
                            Text(
                                text = prayer.body,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 28.sp,
                            )
                        }
                    }
                }
                item {
                    SectionCard {
                        Text(
                            text = "Ghi chú",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Thay các phần trong dấu [ ] bằng tên, địa chỉ và vai vế của gia đình. Nội dung mang tính tham khảo văn hóa truyền thống.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(onClick = { copy() }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Sao chép")
                        }
                        OutlinedButton(onClick = { share() }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Share, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Chia sẻ")
                        }
                    }
                }
            }
        }
    }
}
