package com.lichvannien.giapha.ui.family

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.data.model.FamilyMember
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.InfoRow
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.MemberAvatar
import com.lichvannien.giapha.ui.components.SectionCard
import java.time.LocalDate
import java.time.Period

@Composable
fun MemberDetailScreen(
    memberId: String,
    viewModel: FamilyViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onOpenMember: (String) -> Unit,
    onViewInTree: () -> Unit,
) {
    val members by viewModel.members.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val member = remember(memberId, members) { members.firstOrNull { it.id == memberId } }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Hồ sơ thành viên",
                subtitle = member?.fullName,
                onBack = onBack,
                actions = {
                    if (member != null) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Sửa thành viên")
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (member == null) {
            if (loaded) {
                EmptyState(
                    title = "Không tìm thấy thành viên",
                    body = "Thành viên này có thể đã bị xóa.",
                    actionLabel = "Quay lại",
                    onAction = onBack,
                    modifier = Modifier.padding(padding),
                )
            } else {
                LoadingState(modifier = Modifier.padding(padding))
            }
            return@Scaffold
        }

        val byId = remember(members) { members.associateBy { it.id } }
        val father = member.fatherId?.let(byId::get)
        val mother = member.motherId?.let(byId::get)
        val spouse = member.spouseId?.let(byId::get)
        val children = remember(member.id, members) { viewModel.childrenOf(member.id) }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { MemberHero(member) }
            item {
                SectionCard {
                    Text("Thông tin cá nhân", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.size(6.dp))
                    member.birthDate?.let { InfoRow("Ngày sinh", CalendarFormat.solar(it)) }
                    member.deathDate?.let { InfoRow("Ngày mất", CalendarFormat.solar(it)) }
                    lifeLabel(member)?.let { InfoRow(if (member.isDeceased) "Hưởng thọ" else "Tuổi", it) }
                    if (member.hometown.isNotBlank()) InfoRow("Quê quán", member.hometown)
                    InfoRow("Giới tính", member.gender.label)
                    if (member.notes.isNotBlank()) InfoRow("Ghi chú", member.notes)
                }
            }
            item {
                SectionCard {
                    Text("Quan hệ gia đình", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.size(8.dp))
                    RelationPersonRow("Cha", father, onOpenMember)
                    RelationPersonRow("Mẹ", mother, onOpenMember)
                    RelationPersonRow("Vợ/chồng", spouse, onOpenMember)
                    if (children.isEmpty()) {
                        RelationPersonRow("Con cái", null, onOpenMember)
                    } else {
                        Text(
                            text = "Con cái (${children.size})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                        )
                        children.forEach { child ->
                            PersonLinkRow(child, onOpenMember)
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onViewInTree,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Xem vị trí trong cây gia phả")
                    }
                    Button(
                        onClick = onEdit,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Chỉnh sửa hồ sơ")
                    }
                }
            }
            item {
                Text(
                    text = "Thông tin chưa có sẽ được ẩn, không tự bổ sung.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MemberHero(member: FamilyMember) {
    val avatarBg = when (member.gender) {
        com.lichvannien.giapha.data.model.Gender.MALE -> MaterialTheme.colorScheme.secondary
        com.lichvannien.giapha.data.model.Gender.FEMALE -> MaterialTheme.colorScheme.primary
        com.lichvannien.giapha.data.model.Gender.OTHER -> MaterialTheme.colorScheme.tertiary
    }
    val avatarFg = when (member.gender) {
        com.lichvannien.giapha.data.model.Gender.MALE -> MaterialTheme.colorScheme.onSecondary
        com.lichvannien.giapha.data.model.Gender.FEMALE -> MaterialTheme.colorScheme.onPrimary
        com.lichvannien.giapha.data.model.Gender.OTHER -> MaterialTheme.colorScheme.onTertiary
    }
    val ringColor = MaterialTheme.colorScheme.outline
    val meta = listOfNotNull(
        member.gender.label,
        member.birthDate?.let { "Sinh ${it.year}" },
        member.hometown.takeIf { it.isNotBlank() },
        if (member.isDeceased) "Đã mất" else null,
    ).joinToString(" · ")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(color = avatarBg)
                    drawCircle(
                        color = ringColor.copy(alpha = 0.75f),
                        radius = size.minDimension * 0.44f,
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f),
                        ),
                    )
                }
                Text(
                    text = member.initials,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = avatarFg,
                )
            }
            Text(
                text = member.fullName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RelationPersonRow(
    label: String,
    person: FamilyMember?,
    onOpenMember: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(76.dp),
        )
        if (person == null) {
            Text(
                text = "Chưa có",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            PersonLinkRow(person, onOpenMember, Modifier.weight(1f))
        }
    }
}

@Composable
private fun PersonLinkRow(
    person: FamilyMember,
    onOpenMember: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().clickable { onOpenMember(person.id) }.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MemberAvatar(person.initials, person.gender, size = 30)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = person.fullName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            person.birthDate?.let {
                Text(
                    text = "${it.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun lifeLabel(member: FamilyMember): String? {
    val birth = member.birthDate ?: return null
    val end = member.deathDate ?: LocalDate.now()
    if (end.isBefore(birth)) return null
    return "${Period.between(birth, end).years} tuổi"
}
