package com.lichviet.offline.data

data class PrayerParams(
    val ownerName: String = "",
    val ownerBirthYear: Int = 1991,
    val address: String = "",
    val mien: String = "bac",
    val lunarDay: Int,
    val lunarMonth: Int,
    val lunarYear: Int,
    val lunarLeap: Boolean = false,
    val solarDateStr: String = "",
    val worshipperRole: String = "auto",
    val spouseOrPartnerName: String = "",
    val spouseBirthYear: Int? = null,
    val borrowedPersonName: String = "",
    val borrowedPersonBirthYear: Int? = null,
    val isBorrowingAge: Boolean = false
)

object ModernPrayerRenderer {
    private val FILL = "................................"
    private val ADDRESS_FILL = "................................................................"

    val roles: List<HonorificRole> = listOf(
        HonorificRole(
            "auto",
            "Tín chủ con (Mặc định — Giữ nguyên danh hiệu đã ghi)",
            "Tín chủ con (Mặc định theo Sổ Giỗ)",
            "Xưng «Tín chủ con», giữ nguyên danh hiệu Hương linh đã nhập ở ô dưới",
            "Mặc định", "Tín chủ con", "", "", ""
        ),
        HonorificRole(
            "con-trai-gai",
            "Con đẻ đứng khấn (Cúng Cha đẻ / Mẹ đẻ)",
            "Con đẻ đứng khấn (Cúng Cha / Mẹ đẻ)",
            "Xưng «Hiếu tử / Con», kính thỉnh Hiển Khảo (Cha) • Hiển Tỷ (Mẹ)",
            "Đời Con", "Hiếu tử (con) đứng lễ", "Hiển Khảo", "Hiển Tỷ", "Hiển Khảo (Hiển Tỷ)"
        ),
        HonorificRole(
            "con-dau",
            "Con dâu đứng khấn (Cúng Bố chồng / Mẹ chồng)",
            "Con dâu đứng khấn (Cúng Bố / Mẹ chồng)",
            "Xưng «Hiếu tức (con dâu)», kính thỉnh Hiển Khảo • Hiển Tỷ bên Nội",
            "Bên Nội", "Hiếu tức (con dâu) đứng lễ", "Hiển Khảo", "Hiển Tỷ", "Hiển Khảo (Hiển Tỷ)"
        ),
        HonorificRole(
            "con-re",
            "Con rể đứng khấn (Cúng Bố vợ / Mẹ vợ)",
            "Con rể đứng khấn (Cúng Bố / Mẹ vợ)",
            "Xưng «Tử tế (con rể)», kính thỉnh Nhạc Phụ (Bố vợ) • Nhạc Mẫu (Mẹ vợ)",
            "Bên Ngoại", "Tử tế (con rể) đứng lễ", "Nhạc Phụ", "Nhạc Mẫu", "Nhạc Phụ (Nhạc Mẫu)", true
        ),
        HonorificRole(
            "chau-noi",
            "Cháu nội đứng khấn (Cúng Ông Nội / Bà Nội)",
            "Cháu nội đứng khấn (Cúng Ông / Bà Nội)",
            "Xưng «Nội tôn (cháu nội)», kính thỉnh Hiển Tổ Khảo (Ông Nội) • Hiển Tổ Tỷ (Bà Nội)",
            "Bên Nội", "Nội tôn (cháu nội) đứng lễ", "Hiển Tổ Khảo", "Hiển Tổ Tỷ", "Hiển Tổ Khảo (Hiển Tổ Tỷ)"
        ),
        HonorificRole(
            "chau-ngoai",
            "Cháu ngoại đứng khấn (Cúng Ông Ngoại / Bà Ngoại)",
            "Cháu ngoại đứng khấn (Cúng Ông / Bà Ngoại)",
            "Xưng «Ngoại tôn (cháu ngoại)», kính thỉnh Hiển Ngoại Tổ Khảo • Hiển Ngoại Tổ Tỷ",
            "Bên Ngoại", "Ngoại tôn (cháu ngoại) đứng lễ", "Hiển Ngoại Tổ Khảo", "Hiển Ngoại Tổ Tỷ",
            "Hiển Ngoại Tổ Khảo (Hiển Ngoại Tổ Tỷ)", true
        ),
        HonorificRole(
            "chat-noi",
            "Chắt nội đứng khấn (Cúng Cụ Ông Nội / Cụ Bà Nội)",
            "Chắt nội đứng khấn (Cúng Cụ Nội)",
            "Xưng «Tằng tôn (chắt nội)», kính thỉnh Hiển Tằng Tổ Khảo • Hiển Tằng Tổ Tỷ",
            "Bên Nội", "Tằng tôn (chắt nội) đứng lễ", "Hiển Tằng Tổ Khảo", "Hiển Tằng Tổ Tỷ",
            "Hiển Tằng Tổ Khảo (Hiển Tằng Tổ Tỷ)"
        ),
        HonorificRole(
            "chat-ngoai",
            "Chắt ngoại đứng khấn (Cúng Cụ Ông Ngoại / Cụ Bà Ngoại)",
            "Chắt ngoại đứng khấn (Cúng Cụ Ngoại)",
            "Xưng «Ngoại tằng tôn (chắt ngoại)», kính thỉnh Hiển Ngoại Tằng Tổ Khảo • Hiển Ngoại Tằng Tổ Tỷ",
            "Bên Ngoại", "Ngoại tằng tôn (chắt ngoại) đứng lễ", "Hiển Ngoại Tằng Tổ Khảo", "Hiển Ngoại Tằng Tổ Tỷ",
            "Hiển Ngoại Tằng Tổ Khảo (Hiển Ngoại Tằng Tổ Tỷ)", true
        ),
        HonorificRole(
            "vo-chong",
            "Vợ cúng Chồng / Chồng cúng Vợ",
            "Vợ / Chồng đứng khấn",
            "Xưng «Tín chủ (hiền thê / phu quân)», kính thỉnh Hương linh Phu quân / Hiền thê",
            "Phu Thê", "Tín chủ (vợ / chồng) đứng lễ", "Hiển Phu Quân", "Hiển Hiền Thê", "Hương linh Phối ngẫu"
        ),
        HonorificRole(
            "em-chau-ho",
            "Em / Cháu đứng khấn (Cúng Bác, Chú, Cô, Cậu, Dì, Anh, Chị)",
            "Em / Cháu trong họ đứng khấn",
            "Xưng «Tín chủ (em / cháu trong gia quyến)», kính thỉnh Hương linh Bậc trên",
            "Họ Hàng", "Tín chủ (em / cháu trong gia quyến) đứng lễ", "", "", ""
        ),
        HonorificRole(
            "truong-toc",
            "Trưởng họ / Đại diện con cháu (Cúng Thủy Tổ & Tiên Tổ)",
            "Trưởng họ / Đại diện con cháu đứng khấn",
            "Xưng «Trưởng tộc / Hậu duệ đại diện con cháu», kính thỉnh Thủy Tổ & Liệt vị Tiên tổ",
            "Gia Tộc", "Trưởng tộc / Hậu duệ đại diện con cháu đứng lễ",
            "Thủy Tổ Đại Tôn", "Tiên Tổ Tỷ", "Thủy Tổ & Liệt Vị Tiên Tổ"
        )
    )

    private data class BirthInfo(val full: String, val napAm: String, val element: String)

    private fun s(year: Int?): BirthInfo {
        val y = year ?: 1991
        val full = LunarCalendar.ageCanChi(y)
        return BirthInfo(full, LunarCalendar.napAm(y), LunarCalendar.napAmElement(y))
    }

    private fun x(role: String): HonorificRole {
        return roles.firstOrNull { it.value == role } ?: roles[0]
    }

    private val HONORIFIC_PREFIX = Regex(
        "^(Hiển\\s+Ngoại\\s+Tằng\\s+Tổ\\s+(Khảo|Tỷ)(\\s*\\([^)]*\\))?|Hiển\\s+Tằng\\s+Tổ\\s+(Khảo|Tỷ)(\\s*\\([^)]*\\))?|" +
            "Hiển\\s+Ngoại\\s+Tổ\\s+(Khảo|Tỷ)(\\s*\\([^)]*\\))?|Hiển\\s+Tổ\\s+(Khảo|Tỷ)(\\s*\\([^)]*\\))?|" +
            "Hiển\\s+(Khảo|Tỷ)(\\s*\\([^)]*\\))?|Nhạc\\s+(Phụ|Mẫu)(\\s*\\([^)]*\\))?|Hiển\\s+(Phu\\s+Quân|Hiền\\s+Thê)|" +
            "Hương\\s+linh\\s+Phối\\s+ngẫu|Thủy\\s+Tổ\\s+&\\s+Liệt\\s+Vị\\s+Tiên\\s+Tổ|Thủy\\s+Tổ\\s+Đại\\s+Tôn|Tiên\\s+Tổ\\s+Tỷ)\\s*",
        RegexOption.IGNORE_CASE
    )
    private val FEMALE_RE = Regex("(\\bCụ\\s*Bà\\b|\\bBà\\b|\\bThị\\b|\\bTỷ\\b|\\bMẫu\\b|\\bNữ\\b|\\bCô\\b|\\bDì\\b|\\bHiền\\s*Thê\\b)", RegexOption.IGNORE_CASE)
    private val MALE_RE = Regex("(\\bCụ\\s*Ông\\b|\\bÔng\\b|\\bKhảo\\b|\\bPhụ\\b|\\bNam\\b|\\bChú\\b|\\bCậu\\b|\\bPhu\\s*Quân\\b)", RegexOption.IGNORE_CASE)

    fun honorificName(name: String, role: String): String {
        val raw = name.trim()
        val r = x(role)
        if (role == "auto" || (r.maleHonorific.isEmpty() && r.femaleHonorific.isEmpty())) return name
        val isFemale = FEMALE_RE.containsMatchIn(raw)
        val isMale = !isFemale && MALE_RE.containsMatchIn(raw)
        val cleaned = raw.replace(HONORIFIC_PREFIX, "").trim()
        val prefix = when {
            isFemale -> r.femaleHonorific
            isMale -> r.maleHonorific
            else -> r.neutralHonorific
        }
        return if (cleaned.isNotEmpty()) "$prefix $cleaned" else "$prefix "
    }

    private fun k(mien: String): String = when (mien) {
        "trung" -> "- Kính lạy Ngài Bản xứ Thần linh Thổ địa, Táo Quân, Long Mạch cùng chư vị Tiền Chủ – Hậu Chủ nội ngoại cai quản tại khu đất này."
        "nam" -> "- Kính lạy Ngài Bản cảnh Thành Hoàng, Thổ Địa Phước Đức Chính Thần, Ngũ Phương Năm Ông, Tiền Chủ – Hậu Chủ cai quản trong xứ này."
        else -> "- Kính lạy Ngài Bản cảnh Thành Hoàng Chư vị Đại Vương, Ngài Bản xứ Thần linh Thổ địa, Ngài Định phúc Táo quân, các Ngài Thần linh cai quản trong khu vực này."
    }

    private fun lunarLabel(n: PrayerParams): String {
        val leap = if (n.lunarLeap) " (Nhuận)" else ""
        return "ngày ${n.lunarDay} tháng ${n.lunarMonth}$leap năm ${LunarCalendar.canChiYear(n.lunarYear)}"
    }

    fun render(prayer: ModernPrayer, n: PrayerParams): String {
        val h = s(n.ownerBirthYear)
        val owner = n.ownerName.ifBlank { FILL }
        val address = n.address.ifBlank { ADDRESS_FILL }
        val yearCanChi = LunarCalendar.canChiYear(n.lunarYear)
        val dayCanChi = LunarCalendar.dayCanChi(n.lunarDay, n.lunarMonth, n.lunarYear, n.lunarLeap).ifBlank { "ngày lành tháng tốt" }
        val monthCanChi = LunarCalendar.monthCanChi(n.lunarMonth, n.lunarYear)
        val tietKhi = LunarCalendar.tietKhiForDate(dayOf(n), monthOf(n), yearOf(n))
        val borrower = if (n.borrowedPersonBirthYear != null) s(n.borrowedPersonBirthYear) else null
        val role = x(n.worshipperRole)
        val spouseName = n.spouseOrPartnerName.trim()
        return mainPrayerText(prayer, n, h, owner, address, yearCanChi, dayCanChi, monthCanChi, tietKhi, borrower, role, spouseName)
            ?: familyOccasionText(prayer, n, h, owner, address, yearCanChi, dayCanChi, monthCanChi, tietKhi, borrower, role, spouseName)
            ?: prayer.subtitle
    }

    private fun mainPrayerText(
        prayer: ModernPrayer,
        n: PrayerParams,
        h: BirthInfo,
        owner: String,
        address: String,
        yearCanChi: String,
        dayCanChi: String,
        monthCanChi: String,
        tietKhi: String,
        borrower: BirthInfo?,
        role: HonorificRole,
        spouseName: String,
    ): String? = when (prayer.id) {
            "khan-dong-tho" -> {
                val e = if (n.isBorrowingAge && n.borrowedPersonName.isNotBlank()) {
                    "Tín chủ đứng lễ đại diện (Mượn tuổi) là: ${n.borrowedPersonName}, sinh năm ${n.borrowedPersonBirthYear ?: ""} (${borrower?.full ?: ""} – mệnh ${borrower?.napAm ?: ""}), thay mặt làm lễ khởi công cho gia chủ là ${n.ownerName} (sinh năm ${n.ownerBirthYear} – ${h.full})."
                } else {
                    "Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full} – mệnh ${h.napAm})."
                }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ chư vị Tôn thần.
- Con kính lạy Quan Đương niên Hành khiển, Thái Tuế chí đức Tôn thần năm $yearCanChi.
${k(n.mien)}

Hôm nay là ${lunarLabel(n)} (tức ngày ${n.solarDateStr} Dương lịch), nhằm ngày $dayCanChi, tháng $monthCanChi, tiết $tietKhi.

$e
Hiện ngụ tại địa chỉ: $address

Hôm nay ngày lành tháng tốt, tín chủ con thành tâm sắm sửa hương hoa lễ vật, kim ngân trà quả, thắp nén tâm hương dâng lên trước án. Tín chủ con khởi tạo xây dựng ngôi nhà tại địa chỉ trên để làm nơi cư ngụ cho gia đình con cháu.

Cúi xin các Ngài giáng lâm trước án, chứng giám lòng thành, thụ hưởng lễ vật, độ cho chúng con được vạn sự tốt lành, công việc xây dựng hanh thông, thợ thuyền bình an vô sự, nhật nhật cát tường, âm phù dương trợ, sở cầu tất ứng, sở nguyện tòng tâm.

Tín chủ con lại xin phổ cáo với các vị Tiền chủ, Hậu chủ và các vị Hương linh phảng phất quanh khu đất này, xin mời các vị tới thụ hưởng lễ vật, phù trì cho tín chủ cùng toàn gia an khang thịnh vượng.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            }
            "khan-cat-noc" -> {
                val e = if (n.isBorrowingAge && n.borrowedPersonName.isNotBlank()) {
                    "Tín chủ đứng lễ Thượng lương (Mượn tuổi) là: ${n.borrowedPersonName}, sinh năm ${n.borrowedPersonBirthYear ?: ""} (${borrower?.full ?: ""}), đại diện cho gia chủ ${n.ownerName} (tuổi ${h.full})."
                } else {
                    "Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full} – mệnh ${h.napAm})."
                }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ chư vị Tôn thần.
- Con kính lạy Quan Đương niên Hành khiển năm $yearCanChi.
${k(n.mien)}

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), ngày $dayCanChi, tiết $tietKhi.

$e
Tiến hành thi công ngôi nhà tại địa chỉ: $address

Nay công trình đã xây dựng đến phần tường vách, nhân ngày Hoàng đạo cát nhật, tín chủ con thành tâm sắm sửa lễ vật dâng lên trước án, xin phép cử hành nghi lễ Thượng Lương (Cất nóc / Đổ mái) cho ngôi nhà.

Cúi xin chư vị Tôn thần giáng lâm chứng giám, gia hộ cho phần mái nhà kiên cố vững bền, che mưa chắn nắng, tụ khí tàng phong; độ trì cho gia đình chúng con sau này vào ở được bình an khang thái, tài lộc dồi dào, con cháu hiếu thảo hiển vinh.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            }
            "khan-nhap-trach" -> """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ chư vị Tôn thần.
${k(n.mien)}
- Con kính lạy Tổ tiên nội ngoại, Hiển khảo, Hiển tỷ, chư vị Hương linh gia tộc.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày $dayCanChi.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full} – mệnh ${h.napAm}).
Cùng toàn thể gia quyến dọn về ngôi nhà mới tại địa chỉ: $address

Nay ngôi nhà mới đã hoàn thiện viên mãn, chọn được ngày lành tháng tốt, giờ Hoàng đạo đại cát, chúng con thành tâm sắm sửa hương hoa trà quả, thắp nén tâm hương kính cẩn trình cáo Chư vị Tôn thần cùng Gia tiên nội ngoại.

Cúi xin Chư vị Tôn thần cho phép gia đình chúng con được nhập trạch, an vị bát hương thờ phụng Thần linh và Tổ tiên tại ngôi nhà mới này. Cầu xin các Ngài cùng Gia tiên rủ lòng thương xót, phù hộ độ trì cho toàn gia chúng con sức khỏe dồi dào, gia đạo thuận hòa, làm ăn phát đạt, bốn mùa không hạn ách, tám tiết đón bình an.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            "khan-cuoi-hoi" -> {
                val spouseYear = n.spouseBirthYear ?: (n.ownerBirthYear + 2)
                val i = s(spouseYear)
                val bride = n.spouseOrPartnerName.ifBlank { FILL }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ chư vị Tôn thần, Ngài Bản gia Đông Trù Tư Mệnh Táo Phủ Thần Quân.
- Con kính lạy Nguyệt Lão Tiên Ông (Ông Tơ Bà Nguyệt) chư vị Tôn thần se duyên kết tóc.
- Con kính lạy liệt vị Tổ khảo, Tổ tỷ, Bá thúc huynh đệ, Cô di tỷ muội, chư vị Hương linh Gia tiên nội ngoại.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày lành tháng tốt ($dayCanChi).

Tại gia đình chúng con ở địa chỉ: $address
Chúng con thành tâm sửa biện hương hoa lễ phẩm, trầu cau trà quả, thắp sáng đôi đăng dâng lên trước bàn thờ Gia tiên, kính cẩn trình bạch:

Nay nhân duyên hội đủ, hai bên gia đình thuận tình tác hợp cho hai cháu:
- Chú rể: $owner, sinh năm ${n.ownerBirthYear} (${h.full})
- Cô dâu: $bride, sinh năm $spouseYear (${i.full})

Cúi xin Chư vị Tôn thần, Ông Tơ Bà Nguyệt cùng Liệt vị Gia tiên nội ngoại chứng giám lòng thành, thụ hưởng lễ vật, chúc phúc và che chở cho hai cháu kết duyên trăm năm hạnh phúc, sắc cầm hòa hợp, tương kính như tân, sớm sinh quý tử, con cháu thảo hiền, làm rạng rỡ tông đường hai họ.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            }
            "khan-khai-truong" -> """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Quan Đương niên Hành khiển Thái Tuế chí đức Tôn thần năm $yearCanChi.
- Con kính lạy Ngài Bản cảnh Thành Hoàng, Ngài Bản xứ Thổ Địa, Ngài Thần Tài vị tiền, Ngũ Phương Ngũ Thổ Long Mạch Tài Thần.
${k(n.mien)}

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), ngày $dayCanChi.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full} – mệnh ${h.napAm}).
Hiện kinh doanh / mở cửa hàng tại địa chỉ: $address

Hôm nay chọn được ngày Hoàng đạo đại cát, tín chủ con thành tâm sắm sửa lễ vật hương hoa, kim ngân trà quả dâng lên trước án, kính xin làm lễ Khai Trương mở hàng.

Cúi xin Chư vị Tôn thần, Ngài Thần Tài – Thổ Địa giáng lâm chứng giám, phù hộ cho công việc kinh doanh của chúng con được thuận buồm xuôi gió, khách xa tìm đến, khách gần mến thương, tài lộc hanh thông, buôn may bán đắt, nhân sự đồng lòng, bốn mùa thịnh vượng.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            "khan-ram-mung-1" -> {
                val dayLabel = when (n.lunarDay) {
                    15 -> "Ngày Rằm (15) tháng ${n.lunarMonth}"
                    1 -> "Ngày Mùng Một đầu tháng ${n.lunarMonth}"
                    else -> "Ngày ${n.lunarDay} tháng ${n.lunarMonth}"
                }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Ngài Bản gia Thổ Địa Long Mạch Tôn Thần, Ngũ Phương Ngũ Thổ Phúc Đức Chính Thần.
- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Bá Thúc Huynh Đệ, Cô Di Tỷ Muội, chư vị Hương linh Gia tiên nội ngoại.

Hôm nay là $dayLabel năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày $dayCanChi.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn gia quyến ngụ tại: $address

Nhân ngày cát nhật Sóc Vọng, tín chủ con thành tâm sửa biện hương hoa, trà quả, phẩm vật thanh khiết dâng lên trước án.

Cúi xin Chư vị Tôn thần cùng Liệt vị Gia tiên nội ngoại thương xót con cháu, giáng lâm linh sàng, chứng giám lòng thành, thụ hưởng lễ vật; phù hộ độ trì cho toàn gia chúng con thân tâm an lạc, sức khỏe dồi dào, công việc hanh thông, gia đạo hòa thuận, vạn sự cát tường.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            }
            "khan-giao-thua-tet" -> """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Bản Gia Thổ Địa Long Mạch Tôn Thần.
- Con kính lạy Liệt vị Gia tiên tiền tổ nội ngoại hai bên.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}).

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể gia quyến ngụ tại: $address

Nhân dịp Xuân sang Tết đến, khép lại năm cũ đón mừng vận mới, gia đình chúng con thành tâm sắm sửa hương hoa phẩm vật, bánh chưng trà quả dâng lên trước án.

Cúi xin Chư vị Tôn thần cùng Tổ tiên nội ngoại chứng giám lòng thành, phù hộ cho gia đình chúng con bước sang năm mới Phúc – Lộc – Thọ vẹn toàn, người người khỏe mạnh, trẻ nhỏ chăm ngoan, người lớn tuổi trường thọ an khang, vạn sự như ý.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            "khan-cung-gio" -> {
                val e = if (spouseName.isNotEmpty()) {
                    if (n.worshipperRole != "auto") honorificName(spouseName, n.worshipperRole).trim() else spouseName
                } else role.neutralHonorific
                val t = if (e.isNotEmpty()) "Chính ngày Cát Kỵ của Hương linh: $e" else "Chính ngày Cát Kỵ (Ngày Giỗ thường niên) của Tiên linh Gia tộc"
                val ancestors = if (role.isMaternal) {
                    "- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Ngoại Tổ Khảo, Ngoại Tổ Tỷ, Hiển Khảo, Hiển Tỷ cùng chư vị Hương linh Gia tiên nội ngoại hai bên."
                } else {
                    "- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Hiển Khảo, Hiển Tỷ, Bá Thúc Huynh Đệ, Cô Di Tỷ Muội cùng chư vị Hương linh Gia tiên nội ngoại."
                }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Ngài Bản gia Thổ Địa Long Mạch Tôn Thần.
$ancestors

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (tức ngày ${n.solarDateStr} Dương lịch), nhằm ngày $dayCanChi.
$t.

${role.petitionerTitle} là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể con cháu nội ngoại quy tụ tại địa chỉ: $address

Nhân ngày Chánh Kỵ năm nay, con cháu chúng con nhớ ơn đức cù lao sinh thành dưỡng dục, cây có cội nước có nguồn, thành tâm sắm sửa hương hoa lễ vật, mâm cỗ trà quả, thắp nén tâm hương kính dâng trước linh sàng.

Chúng con kính mời Hương linh ${e.ifEmpty { "Tiên tổ chính kỵ hôm nay" }}, cùng liệt vị Tổ tiên Cửu Huyền Thất Tổ nội ngoại đồng lai hiến hưởng. Cúi xin Tổ tiên chứng giám lòng hiếu thảo của con cháu, phù hộ độ trì cho toàn gia quyến luôn được bình an mạnh khỏe, gia đạo hòa thuận, con cháu hiếu thảo hiển vinh, vạn sự cát tường.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            }
            "khan-tien-thuong" -> {
                val e = if (spouseName.isNotEmpty()) {
                    if (n.worshipperRole != "auto") honorificName(spouseName, n.worshipperRole).trim() else spouseName
                } else role.neutralHonorific
                val t = if (e.isNotEmpty()) "Ngày mai là Chánh Kỵ của Hương linh: $e" else "Ngày mai là ngày Chánh Kỵ (Giỗ thường niên) của Tiên linh Gia tộc"
                val ancestors = if (role.isMaternal) {
                    "- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Ngoại Tổ Khảo, Ngoại Tổ Tỷ, Hiển Khảo, Hiển Tỷ cùng chư vị Hương linh Gia tiên nội ngoại hai bên."
                } else {
                    "- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Hiển Khảo, Hiển Tỷ cùng chư vị Hương linh Gia tiên nội ngoại."
                }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Ngài Bản gia Thổ Địa Long Mạch Tôn Thần, Ngũ Phương Ngũ Thổ Phúc Đức Chính Thần.
$ancestors

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (tức ngày ${n.solarDateStr} Dương lịch), nhằm ngày $dayCanChi – Ngày Tiên Thường.
$t.

${role.petitionerTitle} là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể con cháu nội ngoại ngụ tại: $address

Theo nghi lễ cổ truyền Thọ Mai Gia Lễ, trước ngày Chánh Kỵ chúng con thiết lập lễ Tiên Thường, thành tâm sửa biện hương hoa trà quả, trầu rượu phẩm vật kính dâng trước án.

Trước hết, chúng con kính cáo Chư vị Tôn Thần Bản Gia, cúi xin các Ngài mở lượng hải hà, cho phép các cụ Tổ tiên và Hương linh ${e.ifEmpty { "Tiên tổ chính kỵ" }} được về tại gia đường hưởng lễ.

Sau đó, chúng con thành tâm kính thỉnh Hương linh ${e.ifEmpty { "Tiên tổ chính kỵ" }}, cùng liệt vị Tổ tiên Cửu Huyền Thất Tổ nội ngoại quang lâm linh sàng, chứng giám lòng hiếu thảo của con cháu, thụ hưởng lễ Tiên Thường và ngự tại gia đường để ngày mai chứng dự lễ Chánh Kỵ, phù hộ độ trì cho toàn gia quyến an khang thịnh vượng, vạn sự cát tường.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được chứng giám và phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            }
            "khan-mua-xe" -> """Nam mô A Di Đà Phật! (3 lần, 3 vái)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ Chư Vị Tôn Thần.
- Con kính lạy Ngài Bản Cảnh Thành Hoàng, Ngài Bản Xứ Thổ Địa, Ngài Bản Gia Táo Quân, Ngũ Phương Ngũ Lộ Long Mạch Tài Thần cùng Chư vị Tôn thần cai quản khu vực và các cung đường.
- Con kính lạy Cửu Huyền Thất Tổ, Liệt vị Gia tiên nội ngoại hai bên.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày $dayCanChi.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Hiện ngụ tại: $address

Hôm nay ngày lành tháng tốt, gia đình tín chủ con vừa sắm sửa được chiếc xe mới để phục vụ việc đi lại và công việc làm ăn sinh nhai. Chúng con thành tâm sửa biện hương hoa trà quả, lễ vật thanh tịnh bày trước đầu xe, kính dâng lên Chư vị Tôn thần cùng Gia tiên tiền tổ.

Cúi xin Chư vị Tôn thần và Gia tiên chứng giám lòng thành, gia ân che chở cho tín chủ con cùng mọi người ngồi trên chiếc xe này luôn được thượng lộ bình an, tay lái vững vàng, đi đến nơi về đến chốn; xuất hành gặp quý nhân, công việc hanh thông, tài lộc hanh vượng, tránh xa mọi điều rủi ro va chạm trên vạn dặm hành trình.

Tín chủ con lễ bạc tâm thành, cúi xin được chứng giám và phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 vái)"""
            "khan-ta-dat-mua-nha" -> """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ Chư Vị Tôn Thần.
- Con kính lạy Ngài Bản Cảnh Thành Hoàng, Ngài Bản Xứ Thổ Địa Phúc Đức Chính Thần, Ngài Ngũ Phương Long Mạch Tiếp Dẫn Tài Thần, cùng chư vị Tiền Chủ – Hậu Chủ cai quản khu đất này.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày $dayCanChi.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Địa chỉ khu đất / gia trạch hành lễ: $address

Nhờ hồng phúc Tổ tiên và ân đức Chư vị Tôn thần, nay gia đình chúng con đủ duyên lành tiếp nhận và làm chủ phần đất / cơ ngơi tại địa chỉ trên (hoặc cử hành lễ Tạ Đất kính tạ ân đức Thổ Thần Long Mạch). Chúng con thành tâm sắm sửa hương hoa phẩm vật, trầu rượu trà quả kính dâng trước án.

Cúi xin Chư vị Tôn thần, Thổ Địa Long Mạch chứng giám lòng thành, hoan hỷ tiếp nhận gia đình tín chủ con, trấn trạch an gia, giữ gìn long mạch bền vững, cho đất lành sinh vượng khí, gia đạo bình an, công việc thuận buồm xuôi gió, tài lộc ngày một hưng long.

Tín chủ con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            "khan-xuat-hanh-nham-chuc" -> """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Ngài Bản Gia Thổ Địa Long Mạch Tôn Thần, Ngũ Phương Ngũ Lộ Hành Khiển Tôn Thần.
- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Liệt vị Gia tiên tiền tổ nội ngoại hai bên.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày $dayCanChi.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Hiện ngụ tại: $address

Hôm nay nhân ngày lành giờ tốt Hoàng đạo, tín chủ con chuẩn bị khởi sự xuất hành đi xa / bước vào đảm nhận công việc, chức trách mới. Trước lúc lên đường khởi sự, con thành tâm sửa biện hương hoa trà quả kính dâng trước án, dốc lòng kính cáo Chư vị Tôn thần cùng Gia tiên nội ngoại.

Cúi xin Chư vị Tôn thần và Liệt vị Tổ tiên thương xót con cháu, chứng giám tâm thành, dẫn lối soi đường cho con chuyến này xuất hành vạn dặm bình an, chân cứng đá mềm; công việc, nhiệm sở mới được trí sáng tâm minh, trên thuận dưới hòa, gặp nhiều quý nhân tương trợ, sự nghiệp công danh hanh thông vững bền.

Con lễ bạc tâm thành, trước án kính lễ, cúi xin được chứng giám và phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            "khan-tao-mo-ta-mo" -> {
                val e = if (spouseName.isNotEmpty()) {
                    if (n.worshipperRole != "auto") honorificName(spouseName, n.worshipperRole).trim() else spouseName
                } else "Chư vị Tiên linh Tổ tiên Gia tộc"
                """Nam mô A Di Đà Phật! (3 lần, 3 vái)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Hoàng Thiên Hậu Thổ, Ngài Sơn Thần, Thổ Địa, Long Mạch Tôn Thần cùng Chư vị Tôn thần cai quản khu vực nghĩa trang này.
- Con kính lạy Hương linh: $e.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày $dayCanChi.

${role.petitionerTitle} là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể gia quyến ngụ tại: $address

Hôm nay nhân ngày lành tháng tốt, con cháu chúng con nhớ ơn đức sinh thành dưỡng dục của Tổ tiên, thành tâm sắm sửa hương hoa lễ vật, trầu rượu trà quả đến trước phần mộ kính dâng lên Chư vị Tôn thần Thổ Địa Long Mạch và Hương linh $e.

Trước hết, chúng con cảm tạ Chư vị Tôn thần Sơn Thần, Thổ Địa, Long Mạch đã che chở giữ gìn cho ngôi mộ phần của Tiên linh gia tộc luôn được yên ổn, phong thủy hiền hòa; đồng thời xin phép các Ngài cho con cháu được dọn dẹp, chăm sóc, vun đắp (hoặc tu sửa) phần mộ được khang trang sạch sẽ.

Chúng con cũng thành tâm kính mời Hương linh $e hiển linh chứng giám lòng hiếu thảo, thụ hưởng lễ vật và phù hộ độ trì cho toàn thể con cháu nội ngoại luôn mạnh khỏe bình an, gia đạo hưng long, vạn sự tốt lành.

Chúng con lễ bạc tâm thành, cúi xin được chứng giám và phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 vái)"""
            }
            "khan-gio-dau-dai-tuong" -> {
                val e = (if (spouseName.isNotEmpty()) {
                    if (n.worshipperRole != "auto") honorificName(spouseName, n.worshipperRole).trim() else spouseName
                } else role.neutralHonorific).ifEmpty { "Tiên linh chính kỵ" }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Ngài Bản Gia Thổ Địa Long Mạch Tôn Thần.
- Con kính lạy Liệt vị Gia tiên tiền tổ nội ngoại, và thành tâm kính lạy Hương linh: $e.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (tức ngày ${n.solarDateStr} Dương lịch), nhằm ngày $dayCanChi – Chính ngày lễ Tưởng Niệm Tiểu Tường (Giỗ Đầu tròn năm) / Đại Tường (Giỗ Hết hai năm).

${role.petitionerTitle} là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể gia quyến nội ngoại ngụ tại: $address

Thấm thoắt thời gian thoi đưa, ngày tháng qua mau, nay đến kỳ lễ Giỗ Đầu (Tiểu Tường) / Giỗ Hết (Đại Tường) của Hương linh $e. Con cháu chúng con tưởng nhớ công ơn sinh thành dưỡng dục sâu nặng khôn nguôi, tuân theo điển lễ cổ truyền Thọ Mai Gia Lễ, thành tâm sắm sửa hương hoa phẩm vật, mâm cỗ trầu rượu kính dâng trước linh tọa.

Cúi xin Chư vị Tôn thần Bản gia chứng giám và tác thành; thành tâm kính thỉnh Hương linh $e chứng giám tấm lòng hiếu kính của toàn thể gia quyến, thụ hưởng lễ vật, siêu sinh tịnh độ nơi miền cực lạc và anh linh phù hộ độ trì cho con cháu trong nhà bình an khỏe mạnh, hiếu hòa đoàn kết.

Chúng con lễ bạc tâm thành, trước linh sàng cúi đầu kính lễ.

Nam mô A Di Đà Phật! (3 lần, 4 lạy)"""
            }
            "khan-than-tai-tho-dia" -> {
                val via = if (n.lunarMonth == 1 && n.lunarDay == 10) " – Chính ngày Vía Thần Tài đầu xuân năm mới" else ""
                """Nam mô A Di Đà Phật! (3 lần, 3 vái)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ Chư Vị Tôn Thần.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân.
- Con kính lạy Ngài Gia Môn Thổ Phủ, Thổ Chủ Tài Thần, Ngài Bản Gia Thổ Địa Long Mạch Tôn Thần, các Ngài Thần Tài vị tiền, Tiền Hậu Địa Chủ Tài Thần.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr})$via.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Ngụ tại (hoặc kinh doanh tại): $address

Thành tâm sửa biện hương hoa, lễ vật, kim ngân, trà quả và các thứ cúng dâng, bày ra trước án kính mời Ngài Thần Tài tiền vị và Ngài Thổ Địa Tôn Thần chứng giám.

Cúi xin Thần Tài thương xót tín chủ, giáng lâm trước án, chứng giám lòng thành, thụ hưởng lễ vật, phù trì tín chủ chúng con an ninh khang thái, vạn sự tốt lành, gia đạo hưng long thịnh vượng, lộc tài tăng tiến, khách xa dẫn đến khách gần tìm về, buôn bán hanh thông, sở cầu tất ứng, sở nguyện tòng tâm.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 vái)"""
            }
            "khan-boc-bat-huong-bao-sai" -> """Nam mô A Di Đà Phật! (3 lần, 3 vái)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Ngài Bản Gia Thổ Địa Long Mạch Tôn Thần, Ngũ Phương Ngũ Thổ Phúc Đức Chính Thần.
- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Liệt vị Gia tiên tiền tổ nội ngoại hai bên.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhằm ngày lành giờ tốt.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể gia quyến ngụ tại: $address

Con thành tâm thắp nén tâm hương kính cáo Chư vị Tôn thần cùng Gia tiên nội ngoại: Vì muốn nơi thờ tự luôn được trang nghiêm, thanh tịnh, ấm áp hương khói, hôm nay tín chủ con xin phép được tỉa chân nhang, bao sái lau dọn bàn thờ sạch sẽ (hoặc an vị tôn tượng, bát hương trang nghiêm).

Cúi xin Chư vị Tôn thần và Liệt vị Gia tiên hoan hỷ chứng giám, tạm lánh sang một bên trong lúc con cháu bao sái dọn dẹp; nếu trong lúc thực hiện có điều gì sơ suất vụng về cúi xin lượng thứ đại xá. Sau khi hoàn tất, kính thỉnh Chư vị Tôn thần và Gia tiên an tọa như cũ, tiếp tục hộ trì cho gia đình chúng con bình an khang thái, gia đạo hưng vượng.

Con lễ bạc tâm thành, trước án kính lễ.

Nam mô A Di Đà Phật! (3 lần, 3 vái)"""
            else -> null
        }

    private fun familyOccasionText(
        prayer: ModernPrayer,
        n: PrayerParams,
        h: BirthInfo,
        owner: String,
        address: String,
        yearCanChi: String,
        dayCanChi: String,
        monthCanChi: String,
        tietKhi: String,
        borrower: BirthInfo?,
        role: HonorificRole,
        spouseName: String,
    ): String? = when (prayer.id) {
            "khan-cung-mu-day-thang" -> {
                val spouse = if (spouseName.isNotEmpty()) " cùng phối ngẫu là $spouseName" else ""
                """Nam mô A Di Đà Phật! (3 lần, 3 vái)

- Con kính lạy Đệ nhất Thiên tỷ đại tiên chúa, Đệ nhị Thiên đế đại tiên chúa, Đệ tam Thiên Mụ đại tiên chúa.
- Con kính lạy Tam thập lục cung Chư vị Tiên Nương (12 Bà Mụ và 3 Đức Ông Thánh Sư, Tổ Sư, Tiên Sư chuyên lo việc thai sản dưỡng dục).
- Con kính lạy Ngài Bản Gia Thổ Công Táo Quân cùng Liệt vị Gia tiên nội ngoại hai bên.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}).

Vợ chồng tín chủ con là: $owner (sinh năm ${n.ownerBirthYear} – ${h.full})$spouse.
Hiện ngụ tại: $address

Nhờ ơn Trời Phật, Chư vị Tiên Nương 12 Bà Mụ nặn ra hình hài, dạy bảo nâng niu và hồng phúc Tổ tiên che chở, gia đình chúng con sinh hạ được cháu bé mạnh khỏe vuông tròn, nay nhân ngày lành cử hành lễ Đầy Tháng / Thôi Nôi cho cháu.

Chúng con thành tâm sửa biện hương hoa lễ vật, xôi chè phẩm quả bày trước án kính dâng Chư vị Tiên Nương, Ba Đức Ông cùng Thần linh Gia tiên. Cúi xin các Ngài chứng giám lòng thành, ban phước lành cho cháu bé hay ăn chóng lớn, ngủ yên không giật mình, thân thể khỏe mạnh, trí tuệ sáng láng, lớn lên hiếu thảo thành tài, suốt đời hưởng nhiều phúc lộc bình an.

Gia đình chúng con lễ bạc tâm thành, cúi xin được chứng giám và phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 vái)"""
            }
            "khan-tat-nien-hoa-vang" -> {
                val tet = n.lunarMonth == 1 && n.lunarDay in 2..10
                val occasion = if (tet) "Ngày lành đầu Xuân cử hành lễ Tạ Năm Mới (Hóa Vàng)" else "Buổi chiều cuối năm cử hành lễ Tất Niên đoàn viên"
                val body = if (tet) {
                    "Tiệc xuân đã mãn, lễ Tết đã thành, hôm nay con cháu thành tâm sửa biện hương hoa trà quả, mâm cỗ lễ tạ Tân niên, hóa kim ngân lễ vật cung tiễn Liệt vị Gia tiên trở về âm cảnh, cúi xin Tổ tiên lưu phúc lưu ân cho toàn gia năm mới an khang thịnh vượng, vạn sự cát tường."
                } else {
                    "Năm cũ sắp qua, năm mới sắp đến, con cháu chúng con nhớ ơn đức Tổ tiên dày công gây dựng, thành tâm sắm sửa mâm cỗ Tất Niên, hương hoa phẩm vật dâng lên trước án; kính cáo Chư vị Tôn thần và cung thỉnh Liệt vị Gia tiên nội ngoại về tại gia đường sum họp đón Xuân cùng con cháu, phù hộ cho đại gia đình năm mới bình an, sung túc, thuận hòa."
                }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Hoàng Thiên Hậu Thổ, Ngài Bản Cảnh Thành Hoàng, Ngài Bản Xứ Thổ Địa, Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân.
- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Bá Thúc Huynh Đệ, Cửu Huyền Thất Tổ nội ngoại chư vị Hương linh.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}) – $occasion.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể gia quyến ngụ tại: $address

$body

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được chứng giám và phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 4 lạy)"""
            }
            "khan-le-tiet-trong-nam" -> {
                val festival = when {
                    n.lunarMonth == 1 && n.lunarDay == 15 -> "Tết Nguyên Tiêu (Rằm Tháng Giêng – Lễ Thượng Nguyên)"
                    n.lunarMonth == 3 && n.lunarDay == 3 -> "Tết Hàn Thực (Mùng 3 Tháng 3 – Dâng Bánh Trôi Bánh Chay)"
                    n.lunarMonth == 3 && n.lunarDay == 10 -> "Ngày Giỗ Tổ Hùng Vương (Mùng 10 Tháng 3 – Hướng Về Nguồn Cội)"
                    n.lunarMonth == 5 && n.lunarDay == 5 -> "Tết Đoan Ngọ (Mùng 5 Tháng 5 – Cầu Bình An Mùa Hạ)"
                    n.lunarMonth == 7 && (n.lunarDay == 14 || n.lunarDay == 15) -> "Đại Lễ Vu Lan Báo Hiếu & Tiết Trung Nguyên (Rằm Tháng Bảy)"
                    n.lunarMonth == 8 && n.lunarDay in 14..16 -> "Tết Trung Thu Đoàn Viên (Rằm Tháng Tám)"
                    n.lunarMonth == 10 && (n.lunarDay == 10 || n.lunarDay == 15) -> "Tết Hạ Nguyên – Tết Cơm Mới (Tháng Mười Âm Lịch)"
                    else -> "ngày lễ tiết tháng ${n.lunarMonth} Âm lịch"
                }
                """Nam mô A Di Đà Phật! (3 lần, 3 lạy)

- Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.
- Con kính lạy Ngài Đông Trù Tư Mệnh Táo Phủ Thần Quân, Ngài Bản Gia Thổ Địa Long Mạch Tôn Thần.
- Con kính lạy Cao Tằng Tổ Khảo, Cao Tằng Tổ Tỷ, Cửu Huyền Thất Tổ nội ngoại hai bên.

Hôm nay là ngày ${n.lunarDay} tháng ${n.lunarMonth} năm $yearCanChi (Dương lịch: ${n.solarDateStr}), nhân dịp $festival.

Tín chủ con là: $owner, sinh năm ${n.ownerBirthYear} (${h.full}).
Cùng toàn thể gia quyến ngụ tại: $address

Nhân tiết lễ truyền thống trong năm, con cháu chúng con nhớ ơn Trời Phật, Thần linh che chở và công đức sinh thành của Tổ tiên, thành tâm sửa biện hương hoa trà quả, lễ vật theo mùa dâng lên trước án.

Cúi xin Chư vị Tôn thần cùng Gia tiên tiền tổ chứng giám lòng thành, thụ hưởng lễ vật, phù hộ độ trì cho toàn thể gia đình chúng con bốn mùa xuân hạ thu đông thân tâm an lạc, tật bệnh tiêu trừ, gia đạo sum vầy hòa thuận, công việc hanh thông tốt đẹp.

Chúng con lễ bạc tâm thành, trước án kính lễ, cúi xin được phù hộ độ trì.

Nam mô A Di Đà Phật! (3 lần, 3 lạy)"""
            }
            else -> null
        }
    }

    private fun dayOf(n: PrayerParams): Int {
        return LunarCalendar.lunarToSolar(n.lunarDay, n.lunarMonth, n.lunarYear, n.lunarLeap)?.day ?: 1
    }

    private fun monthOf(n: PrayerParams): Int {
        return LunarCalendar.lunarToSolar(n.lunarDay, n.lunarMonth, n.lunarYear, n.lunarLeap)?.month ?: 1
    }

    private fun yearOf(n: PrayerParams): Int {
        return LunarCalendar.lunarToSolar(n.lunarDay, n.lunarMonth, n.lunarYear, n.lunarLeap)?.year ?: 2024
    }
}
