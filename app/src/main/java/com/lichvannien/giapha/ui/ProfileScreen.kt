package com.lichvannien.giapha.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.Profile

@Composable
fun ProfileScreen(vm: AppViewModel, onBack: () -> Unit) {
    var ownerName by remember { mutableStateOf(vm.profile.ownerName) }
    var spouseName by remember { mutableStateOf(vm.profile.spouseName) }
    var ancestorName by remember { mutableStateOf(vm.profile.ancestorName) }
    var address by remember { mutableStateOf(vm.profile.address) }
    var phone by remember { mutableStateOf(vm.profile.phone) }
    var birthYear by remember { mutableStateOf(vm.profile.birthYear?.toString() ?: "") }
    var mien by remember { mutableStateOf(vm.profile.mien) }

    Column(Modifier.fillMaxSize()) {
        AppHeader(title = "Hồ sơ Gia chủ", subtitle = "Dùng để tự điền vào Văn Khấn & Sổ Giỗ", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            SectionCard {
                Text("👤 Thông tin Gia chủ", fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 17.sp, color = LvColors.redDark)
                Spacer(Modifier.height(4.dp))
                Text("Thông tin chỉ lưu trên máy này, dùng để điền sẵn tên, địa chỉ, năm sinh vào văn khấn.", fontSize = 11.sp, color = LvColors.textSoft)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Họ tên gia chủ (Tín chủ)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = birthYear, onValueChange = { birthYear = it.filter { ch -> ch.isDigit() }.take(4) }, label = { Text("Năm sinh (Dương lịch)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = spouseName, onValueChange = { spouseName = it }, label = { Text("Họ tên Vợ/Chồng (nếu có)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = ancestorName, onValueChange = { ancestorName = it }, label = { Text("Hương linh thường cúng (nếu có)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ (Ngụ tại)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Số điện thoại") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(10.dp))
                FieldLabel("Vùng miền (áp dụng lễ vật & lời khấn)")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("bac", "trung", "nam").forEach { key ->
                        PillChip(
                            text = when (key) {
                                "bac" -> "Miền Bắc"
                                "trung" -> "Miền Trung"
                                else -> "Miền Nam"
                            },
                            selected = mien == key,
                            onClick = { mien = key }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton("💾 Lưu hồ sơ", modifier = Modifier.fillMaxWidth()) {
                vm.saveProfile(
                    Profile(
                        ownerName = ownerName.trim(),
                        spouseName = spouseName.trim(),
                        ancestorName = ancestorName.trim(),
                        address = address.trim(),
                        phone = phone.trim(),
                        birthYear = birthYear.toIntOrNull(),
                        mien = mien
                    )
                )
                vm.showToast("✅ Đã lưu Hồ sơ Gia chủ trên máy.")
                onBack()
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
