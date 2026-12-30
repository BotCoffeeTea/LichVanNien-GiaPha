package com.lichvannien.giapha.ui.family

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.data.model.FamilyMember
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.InfoRow
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.MemberAvatar
import com.lichvannien.giapha.ui.components.Pill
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
) {
    val members by viewModel.members.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val member = remember(memberId, members) { members.firstOrNull { it.id == memberId } }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Thành viên",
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
                    Text("Thông tin", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.size(6.dp))
                    InfoRow("Giới tính", member.gender.label)
                    member.birthDate?.let { InfoRow("Ngày sinh", CalendarFormat.solar(it)) }
                    member.deathDate?.let { InfoRow("Ngày mất", CalendarFormat.solar(it)) }
                    lifeLabel(member)?.let { InfoRow(if (member.isDeceased) "Hưởng thọ" else "Tuổi", it) }
                    if (member.hometown.isNotBlank()) InfoRow("Quê quán", member.hometown)
                    if (member.notes.isNotBlank()) InfoRow("Ghi chú", member.notes)
                }
            }
            item {
                SectionCard {
                    Text("Quan hệ", style = MaterialTheme.typography.titleMedium)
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
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        )
                        children.forEach { child ->
                            PersonLinkRow(child, onOpenMember)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberHero(member: FamilyMember) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MemberAvatar(member.initials, member.gender, size = 68)
            Text(
                text = member.fullName,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(member.gender.label, MaterialTheme.colorScheme.primary)
                if (member.isDeceased) {
                    Pill("Đã mất", MaterialTheme.colorScheme.secondary)
                }
            }
            val dates = listOfNotNull(
                member.birthDate?.let { "Sinh ${CalendarFormat.solar(it)}" },
                member.deathDate?.let { "Mất ${CalendarFormat.solar(it)}" },
            ).joinToString(" · ")
            if (dates.isNotBlank()) {
                Text(
                    text = dates,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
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
        MemberAvatar(person.initials, person.gender, size = 32)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = person.fullName,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            person.birthDate?.let {
                Text(
                    text = "Sinh ${it.year}",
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
    val years = Period.between(birth, end).years
    return if (member.isDeceased) "$years tuổi" else "$years tuổi"
}
