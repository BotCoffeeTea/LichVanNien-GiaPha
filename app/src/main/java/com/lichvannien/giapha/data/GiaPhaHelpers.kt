package com.lichvannien.giapha.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

object GiaPhaHelpers {
    val defaultBookLabels = listOf("Bên Nội", "Bên Ngoại", "Sổ Cá Nhân")
    val categoryLabels = mapOf(
        "ngay-gio" to "Ngày Giỗ",
        "ky-niem" to "Kỷ niệm",
        "tao-mo" to "Tảo mộ",
        "ho-toc" to "Họ tộc"
    )
    val regionLabels = mapOf("bac" to "Miền Bắc", "trung" to "Miền Trung", "nam" to "Miền Nam")
    val regionShortLabels = mapOf("bac" to "Bắc", "trung" to "Trung", "nam" to "Nam")
    const val DEFAULT_NOTIFY_HOUR = "06:00"
    val defaultNotifyDays = listOf(7, 3, 1, 0)

    fun normalizeName(value: String?): String = (value ?: "").trim().replace(Regex("\\s+"), " ")

    fun titleCaseName(value: String?): String = normalizeName(value).split(" ").joinToString(" ") { word ->
        if (word.isEmpty()) word else word[0].uppercase() + word.substring(1)
    }

    fun guessGender(text: String): String {
        val t = text.lowercase()
        if (Regex("(bà|cụ bà|mẹ|thân mẫu|hiển tỷ|hiển tổ tỷ|hiền thê|nhạc mẫu|vợ|chị|em gái|cô|dì|tiên tỷ|tổ tỷ)").containsMatchIn(t)) return "nu"
        if (Regex("(ông|cụ ông|bố|cha|thân phụ|hiển khảo|hiển tổ khảo|phu quân|nhạc phụ|chồng|anh|em trai|chú|bác|cậu|thủy tổ)").containsMatchIn(t)) return "nam"
        return "chung"
    }

    fun getAllBookLabels(customLabels: List<String>): List<String> {
        val result = defaultBookLabels.toMutableList()
        for (raw in customLabels) {
            val label = raw.trim()
            if (label.isNotEmpty() && result.none { it.equals(label, ignoreCase = true) }) result.add(label)
        }
        return result
    }

    fun mergeKey(item: AnniversaryItem): String =
        "${item.title.trim().lowercase()}|${item.lunarDay}|${item.lunarMonth}|${item.resolveBookLabel().lowercase()}"

    fun mergeAnniversaryLists(existing: List<AnniversaryItem>, incoming: List<AnniversaryItem>): Pair<MutableList<AnniversaryItem>, Int> {
        val map = LinkedHashMap<String, AnniversaryItem>()
        existing.forEach { map[mergeKey(it)] = it }
        var added = 0
        incoming.forEach {
            val key = mergeKey(it)
            if (!map.containsKey(key)) {
                map[key] = it
                added++
            }
        }
        return map.values.toMutableList() to added
    }

    fun sanitizeAnniversaryList(input: List<AnniversaryItem>): MutableList<AnniversaryItem> {
        val excluded = setOf("gio-gia-tien-mau", "gio-to-hung-vuong", "le-vu-lan-bao-hieu")
        return input
            .filter { it.id !in excluded && it.category != "sinh-nhat-am" }
            .map { r ->
                val title = normalizeName(r.title).ifEmpty { r.title.trim() }
                val ancestor = normalizeName(r.ancestorName).ifEmpty { r.ancestorName?.trim() ?: "" }
                val gender = r.gender?.takeIf { it == "nam" || it == "nu" }
                    ?: guessGender("$ancestor $title")
                r.copy(
                    title = title,
                    ancestorName = ancestor,
                    gender = gender,
                    category = AnniversaryItem.normalizeCategory(r.category),
                    localOverrideLabel = if (r.readOnly) r.localOverrideLabel else null
                )
            }
            .toMutableList()
    }

    fun compareMemberOrder(a: Member, b: Member): Int {
        val am = a.manualOrderOverride
        val bm = b.manualOrderOverride
        if (am != null && bm != null) return am - bm
        if (am != null) return -1
        if (bm != null) return 1
        val ay = a.birthYear ?: 9999
        val by = b.birthYear ?: 9999
        if (ay != by) return ay - by
        return a.birthOrder - b.birthOrder
    }

    fun getSpouses(members: List<Member>, memberId: String): List<Member> =
        members.filter { it.spouseOfId == memberId }.sortedBy { it.spouseOrder ?: 999 }

    fun getChildren(members: List<Member>, parentId: String?): List<Member> =
        members.filter { it.spouseOfId == null && it.parentId == parentId }.sortedWith { a, b -> compareMemberOrder(a, b) }

    fun descendantCount(members: List<Member>, rootId: String): Int {
        var count = 0
        val queue = ArrayDeque<String>()
        val seen = HashSet<String>()
        queue.add(rootId)
        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            for (m in members) {
                if (m.parentId == id && m.spouseOfId == null && seen.add(m.id)) {
                    count++
                    queue.add(m.id)
                }
            }
        }
        return count
    }

    fun buildHonorificName(member: Member): String {
        val name = normalizeName(member.fullName)
        val huy = if (member.huyName.isNullOrBlank()) "" else " (Húy: ${member.huyName})"
        if (member.generation == 1) return "Thủy Tổ Đại Tôn Họ $name$huy"
        val prefix = when (member.generation) {
            2 -> if (member.gender == "nu") "Hiển Tỷ" else "Hiển Khảo"
            3 -> if (member.gender == "nu") "Hiển Tổ Tỷ" else "Hiển Tổ Khảo"
            4 -> if (member.gender == "nu") "Hiển Tằng Tổ Tỷ" else "Hiển Tằng Tổ Khảo"
            5 -> if (member.gender == "nu") "Hiển Cao Tổ Tỷ" else "Hiển Cao Tổ Khảo"
            else -> "Hương Linh"
        }
        return "$prefix $name$huy"
    }

    fun branchNames(members: List<Member>): List<String> {
        val set = LinkedHashSet<String>()
        members.forEach { m ->
            val b = m.branchName.trim()
            if (b.isNotEmpty() && b != "Thủy Tổ") set.add(b)
        }
        return set.toList()
    }

    fun countKinds(members: List<Member>): Pair<Int, Int> {
        var living = 0
        var deceased = 0
        members.forEach { if (it.isDeceased) deceased++ else living++ }
        return living to deceased
    }

    private val romanGenerations = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")

    fun generationRoman(generation: Int): String =
        romanGenerations.getOrNull(generation - 1) ?: generation.toString()

    /** Applies search, living/deceased, branch, generation and birth-year filters together. */
    fun filterMembers(
        members: List<Member>,
        query: String,
        kind: String,
        branchFilter: String,
        generations: Set<Int>,
        birthYearFrom: Int?,
        birthYearTo: Int?,
    ): List<Member> {
        val normalizedQuery = VietnameseSearch.normalize(query).trim()
        return members.filter { m ->
            val text = listOfNotNull(
                m.fullName, m.huyName, m.roleBadge, m.residence, m.phone, m.branchName,
            ).joinToString(" ")
            val matchQuery = normalizedQuery.isEmpty() || VietnameseSearch.normalize(text).contains(normalizedQuery)
            val matchKind = when (kind) {
                "living" -> !m.isDeceased
                "deceased" -> m.isDeceased
                else -> true
            }
            val matchBranch = branchFilter == "all" ||
                m.branchName == branchFilter ||
                (branchFilter == "Thủy Tổ" && m.generation == 1)
            val matchGeneration = generations.isEmpty() || m.generation in generations
            val birthYear = m.birthYear
            val matchBirthYear = when {
                birthYearFrom == null && birthYearTo == null -> true
                birthYear == null -> false
                birthYearFrom != null && birthYear < birthYearFrom -> false
                birthYearTo != null && birthYear > birthYearTo -> false
                else -> true
            }
            matchQuery && matchKind && matchBranch && matchGeneration && matchBirthYear
        }
    }

    fun daysInGregorianMonth(month: Int, year: Int): Int = when (month) {
        2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    fun ageText(birthYear: Int?, deathYear: Int?, currentYear: Int): String {
        val b = birthYear ?: return ""
        if (deathYear != null) {
            val age = deathYear - b
            return if (age >= 60) "Hưởng thọ ${age}t" else "Hưởng dương ${age}t"
        }
        return "${(currentYear - b).coerceAtLeast(0)} tuổi"
    }

    fun getGiMilestone(deathYear: Int?, currentYear: Int): GiMilestone {
        if (deathYear == null || deathYear < 1800) {
            return GiMilestone("thuong", null, "Giỗ thường niên", "Giỗ")
        }
        val index = currentYear - deathYear
        return when {
            index <= 0 -> GiMilestone("dau", index, "Năm đầu tang chế", "Năm đầu")
            index == 1 -> GiMilestone("dau", 1, "Giỗ Đầu (Tiểu Tường • Tròn 1 năm)", "Giỗ Đầu (1 năm)")
            index == 2 -> GiMilestone("het", 2, "Giỗ Hết (Đại Tường • Tròn 2 năm)", "Giỗ Hết (2 năm)")
            else -> GiMilestone("thuong", index, "Giỗ lần thứ $index", "Giỗ thứ $index")
        }
    }

    fun resolveOccurrence(item: AnniversaryItem, todayCal: Calendar): AnniversaryOccurrence? {
        val today = Calendar.getInstance().apply {
            set(todayCal.get(Calendar.YEAR), todayCal.get(Calendar.MONTH), todayCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val lunarToday = LunarCalendar.solarToLunar(
            today.get(Calendar.DAY_OF_MONTH),
            today.get(Calendar.MONTH) + 1,
            today.get(Calendar.YEAR)
        )
        for (y in lunarToday.year..(lunarToday.year + 2)) {
            var solar = LunarCalendar.lunarToSolar(item.lunarDay, item.lunarMonth, y)
            if (solar == null && item.lunarDay == 30) {
                solar = LunarCalendar.lunarToSolar(29, item.lunarMonth, y)
            }
            if (solar == null) continue
            val date = Calendar.getInstance().apply {
                set(solar.year, solar.month - 1, solar.day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val remaining = ((date.timeInMillis - today.timeInMillis) / 86400000L).toInt()
            if (remaining >= 0) {
                val tien = Calendar.getInstance().apply {
                    timeInMillis = date.timeInMillis
                    add(Calendar.DAY_OF_MONTH, -1)
                }
                val tienRemaining = ((tien.timeInMillis - today.timeInMillis) / 86400000L).toInt()
                return AnniversaryOccurrence(
                    solarDay = solar.day,
                    solarMonth = solar.month,
                    solarYear = solar.year,
                    daysRemaining = remaining,
                    tienDay = tien.get(Calendar.DAY_OF_MONTH),
                    tienMonth = tien.get(Calendar.MONTH) + 1,
                    tienYear = tien.get(Calendar.YEAR),
                    tienDaysRemaining = tienRemaining,
                    milestone = getGiMilestone(item.deathYear, y)
                )
            }
        }
        return null
    }

    /* ------------------------- Nghiệp vụ Cây Gia Phả ------------------------- */

    fun buildAnniversaryFromMember(member: Member, tree: FamilyTree): AnniversaryItem? {
        if (!member.isDeceased) return null
        val d = member.lunarDeathDay ?: return null
        val m = member.lunarDeathMonth ?: return null
        val honorific = member.roleBadge?.takeIf { it.isNotBlank() }
            ?: if (member.generation == 1) "Thủy Tổ Đại Tôn" else "Hương Linh"
        return AnniversaryItem(
            id = "gp-${member.id}",
            title = "Giỗ ${member.fullName}",
            category = "ngay-gio",
            bookLabel = if (tree.clanSide == "noi-toc") "Bên Nội" else "Bên Ngoại",
            gender = member.gender,
            lunarDay = d,
            lunarMonth = m,
            deathYear = member.deathYear,
            ancestorName = "$honorific ${member.fullName}".trim(),
            note = member.graveLocation ?: member.note ?: ""
        )
    }

    fun buildSampleMembers(): MutableList<Member> {
        val list = mutableListOf<Member>()
        fun add(
            id: String, name: String, gender: String, gen: Int, branch: String, order: Int,
            parent: String? = null, spouseOf: String? = null, spouseOrder: Int? = null,
            isDeceased: Boolean = true, birthYear: Int? = null, deathYear: Int? = null,
            huy: String? = null, lunarDay: Int? = null, lunarMonth: Int? = null,
            roleBadge: String? = null, residence: String? = null
        ) {
            list.add(
                Member(
                    id = id, fullName = name, gender = gender, generation = gen, branchName = branch,
                    birthOrder = order, parentId = parent, spouseOfId = spouseOf, spouseOrder = spouseOrder,
                    isDeceased = isDeceased, birthYear = birthYear, deathYear = deathYear, huyName = huy,
                    lunarDeathDay = lunarDay, lunarDeathMonth = lunarMonth, roleBadge = roleBadge,
                    residence = residence, autoSyncSoGio = lunarDay != null && lunarMonth != null
                )
            )
        }
        add("sp-1", "Nguyễn Văn Tổ", "nam", 1, "Thủy Tổ", 1, birthYear = 1910, deathYear = 1978, huy = "Đức Tổ", lunarDay = 12, lunarMonth = 8, roleBadge = "Thủy Tổ")
        add("sp-1-w", "Trần Thị Nghĩa", "nu", 1, "Thủy Tổ", 1, spouseOf = "sp-1", spouseOrder = 1, birthYear = 1915, deathYear = 1985, lunarDay = 3, lunarMonth = 5)
        add("sp-2", "Nguyễn Văn Trưởng", "nam", 2, "Chi Nhất", 1, parent = "sp-1", birthYear = 1938, deathYear = 2010, lunarDay = 20, lunarMonth = 10, roleBadge = "Trưởng Chi")
        add("sp-2-w", "Lê Thị Hòa", "nu", 2, "Chi Nhất", 1, spouseOf = "sp-2", spouseOrder = 1, birthYear = 1942, deathYear = 2015, lunarDay = 15, lunarMonth = 3)
        add("sp-3", "Nguyễn Văn Thứ", "nam", 2, "Chi Nhì", 2, parent = "sp-1", birthYear = 1942, deathYear = 2018, lunarDay = 8, lunarMonth = 12)
        add("sp-4", "Nguyễn Thị Ba", "nu", 2, "Chi Ba", 3, parent = "sp-1", birthYear = 1946, isDeceased = false, residence = "Hà Nội")
        add("sp-5", "Nguyễn Văn Bình", "nam", 3, "Chi Nhất", 1, parent = "sp-2", birthYear = 1970, isDeceased = false, residence = "Hà Nội")
        add("sp-6", "Nguyễn Văn Minh", "nam", 3, "Chi Nhất", 2, parent = "sp-2", birthYear = 1974, isDeceased = false, residence = "Đà Nẵng")
        add("sp-7", "Nguyễn Văn Hùng", "nam", 3, "Chi Nhì", 1, parent = "sp-3", birthYear = 1975, isDeceased = false, residence = "TP. Hồ Chí Minh")
        add("sp-8", "Nguyễn Thị Lan", "nu", 4, "Chi Nhất", 1, parent = "sp-5", birthYear = 2002, isDeceased = false, residence = "Hà Nội")
        return list
    }

    /* --------------------------- Xưng hô 3 miền --------------------------- */

    data class KinshipResult(val callOther: String, val selfCall: String, val reverseOther: String)

    private data class AncestorGraph(val depths: Map<String, Int>, val childOnPath: Map<String, String>)

    private fun parentTerm(gender: String, region: String): String = when (region) {
        "nam" -> if (gender == "nu") "Má" else "Ba"
        "trung" -> if (gender == "nu") "Mẹ" else "Bố"
        else -> if (gender == "nu") "Mẹ" else "Bố"
    }

    fun kinship(viewer: Member?, target: Member?, members: List<Member>, region: String): KinshipResult? {
        if (viewer == null || target == null) return null
        if (viewer.id == target.id) return KinshipResult("Chính bạn", "Bạn", "Chính bạn")
        val byId = members.associateBy { it.id }
        val viewerIsFemale = viewer.gender == "nu"
        val targetIsFemale = target.gender == "nu"

        // Quan hệ trực tiếp: cha/mẹ, con, vợ/chồng (không phụ thuộc tổ tiên chung).
        val isParentOfViewer = (viewer.parentId != null && (target.id == viewer.parentId || target.spouseOfId == viewer.parentId)) ||
            (viewer.motherId != null && target.id == viewer.motherId)
        val isChildOfViewer = (target.parentId != null && (target.parentId == viewer.id || target.parentId == viewer.spouseOfId)) ||
            (target.motherId != null && (target.motherId == viewer.id || target.motherId == viewer.spouseOfId))
        if (target.spouseOfId == viewer.id || viewer.spouseOfId == target.id) {
            val call = if (targetIsFemale) "Vợ" else "Chồng"
            val self = if (viewerIsFemale) "Vợ" else "Chồng"
            return KinshipResult(call, self, call)
        }
        if (isParentOfViewer) {
            return KinshipResult(parentTerm(target.gender, region), "Con/Cháu", "Con/Cháu")
        }
        if (isChildOfViewer) {
            val call = if (targetIsFemale) "Con gái" else "Con trai"
            return KinshipResult(call, parentTerm(if (viewerIsFemale) "nu" else "nam", region), call)
        }

        fun ancestorsWithPath(m: Member): AncestorGraph {
            val depths = LinkedHashMap<String, Int>()
            val childOnPath = LinkedHashMap<String, String>()
            val queue = ArrayDeque<Pair<Member, Int>>()
            val seen = HashSet<String>()
            seen.add(m.id)
            queue.add(m to 0)
            while (queue.isNotEmpty()) {
                val (cur, depth) = queue.removeFirst()
                val nextDepth = depth + 1
                val parents = ArrayList<Member>()
                cur.parentId?.let { byId[it] }?.let { parents.add(it) }
                cur.motherId?.let { byId[it] }?.let { parents.add(it) }
                if (cur.parentId == null && cur.motherId == null) {
                    cur.spouseOfId?.let { byId[it] }?.let { parents.add(it) }
                }
                for (p in parents) {
                    if (seen.add(p.id)) {
                        depths[p.id] = nextDepth
                        childOnPath[p.id] = cur.id
                        queue.add(p to nextDepth)
                    }
                }
            }
            return AncestorGraph(depths, childOnPath)
        }

        fun olderThan(a: Member, b: Member): Boolean {
            val ay = a.birthYear
            val by = b.birthYear
            if (ay != null && by != null && ay != by) return ay < by
            if (a.birthOrder != b.birthOrder) return a.birthOrder < b.birthOrder
            return false
        }

        val viewerGraph = ancestorsWithPath(viewer)
        val targetGraph = ancestorsWithPath(target)
        val va = viewerGraph.depths
        val ta = targetGraph.depths
        val common = va.keys.intersect(ta.keys).minByOrNull { va[it]!! + ta[it]!! }
        val genDiff = target.generation - viewer.generation

        if (common != null) {
            val upViewer = va[common] ?: 0
            val upTarget = ta[common] ?: 0
            // diff > 0: target ở đời dưới viewer; diff < 0: target thuộc đời trên viewer.
            val diff = upTarget - upViewer
            return when {
                diff == 0 -> if (targetIsFemale) {
                    KinshipResult("Chị/Em gái", "Em/Chị gái", "Chị/Em gái")
                } else {
                    KinshipResult("Anh/Em trai", "Em/Anh trai", "Anh/Em trai")
                }
                diff > 0 -> {
                    if (diff == 1) {
                        // Cháu ruột (con của anh/chị/em viewer).
                        val targetParent = targetGraph.childOnPath[common]?.let { byId[it] }
                        val targetParentIsMale = targetParent?.gender != "nu"
                        val call = if (targetIsFemale) "Cháu gái" else "Cháu trai"
                        val self = if (!viewerIsFemale) {
                            if (targetParentIsMale) {
                                if (targetParent != null && olderThan(viewer, targetParent)) "Bác" else "Chú"
                            } else "Cậu"
                        } else {
                            if (targetParentIsMale) "Cô" else "Dì"
                        }
                        return KinshipResult(call, self, self)
                    }
                    val call = if (diff == 2) {
                        if (targetIsFemale) "Cháu gái" else "Cháu trai"
                    } else {
                        if (targetIsFemale) "Chắt gái" else "Chắt trai"
                    }
                    val self = if (diff == 2) {
                        if (viewerIsFemale) "Bà" else "Ông"
                    } else {
                        if (viewerIsFemale) "Cụ bà" else "Cụ ông"
                    }
                    KinshipResult(call, self, call)
                }
                else -> {
                    if (-diff == 1) {
                        // Chú/Bác/Cô/Dì/Cậu — anh/chị/em của cha hoặc mẹ viewer.
                        val viewerParent = viewerGraph.childOnPath[common]?.let { byId[it] }
                        val paternalSide = viewerParent?.gender != "nu"
                        val call = if (targetIsFemale) {
                            if (paternalSide) "Cô" else "Dì"
                        } else if (paternalSide) {
                            if (viewerParent != null && olderThan(target, viewerParent)) "Bác" else "Chú"
                        } else {
                            "Cậu"
                        }
                        val reverse = if (viewerIsFemale) "Cháu gái" else "Cháu trai"
                        return KinshipResult(call, "Cháu", reverse)
                    }
                    val call = if (-diff == 2) {
                        if (targetIsFemale) "Bà" else "Ông"
                    } else {
                        if (targetIsFemale) "Cụ bà" else "Cụ ông"
                    }
                    val self = if (-diff == 2) "Cháu" else "Chắt"
                    KinshipResult(call, self, call)
                }
            }
        }

        // Không tìm thấy tổ tiên chung: suy luận theo chênh lệch đời.
        fun fallbackDescendantTerm(): String = when {
            genDiff == 1 -> if (targetIsFemale) "Con gái" else "Con trai"
            genDiff == 2 -> if (targetIsFemale) "Cháu gái" else "Cháu trai"
            else -> if (targetIsFemale) "Chắt gái" else "Chắt trai"
        }
        return when {
            genDiff <= -3 -> KinshipResult(if (targetIsFemale) "Cụ bà" else "Cụ ông", "Chắt", "Chắt")
            genDiff == -2 -> KinshipResult(if (targetIsFemale) "Bà" else "Ông", "Cháu", "Cháu")
            genDiff == -1 -> KinshipResult(
                parentTerm(target.gender, region),
                if (viewerIsFemale) "Con gái" else "Con trai",
                if (viewerIsFemale) "Con gái" else "Con trai"
            )
            genDiff == 0 -> if (targetIsFemale) {
                KinshipResult("Chị/Em gái", "Em/Chị gái", "Chị/Em gái")
            } else {
                KinshipResult("Anh/Em trai", "Em/Anh trai", "Anh/Em trai")
            }
            genDiff == 1 -> KinshipResult(
                fallbackDescendantTerm(),
                parentTerm(if (viewerIsFemale) "nu" else "nam", region),
                fallbackDescendantTerm()
            )
            else -> KinshipResult(
                fallbackDescendantTerm(),
                if (viewerIsFemale) "Bà" else "Ông",
                fallbackDescendantTerm()
            )
        }
    }

    /* ------------------------------ CSV ------------------------------ */

    val csvColumns = listOf(
        "id", "fullName", "gender", "generation", "branchName", "birthOrder", "parentId", "motherId",
        "spouseOfId", "spouseOrder", "isDeceased", "birthDay", "birthMonth", "birthYear", "deathYear",
        "huyName", "thuyName", "lunarDeathDay", "lunarDeathMonth", "graveLocation", "phone", "zaloPhone",
        "residence", "socialUrl", "roleBadge", "note"
    )

    private fun csvEscape(value: String?): String {
        if (value == null) return ""
        return if (Regex("[\",;\\n\\r]").containsMatchIn(value)) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    fun buildCsv(members: List<Member>): String {
        val sb = StringBuilder()
        sb.append(csvColumns.joinToString(",")).append("\n")
        for (m in members) {
            val values = listOf(
                m.id, m.fullName, m.gender, m.generation.toString(), m.branchName, m.birthOrder.toString(),
                m.parentId, m.motherId, m.spouseOfId, m.spouseOrder?.toString(), m.isDeceased.toString(),
                m.birthDay?.toString(), m.birthMonth?.toString(), m.birthYear?.toString(), m.deathYear?.toString(),
                m.huyName, m.thuyName, m.lunarDeathDay?.toString(), m.lunarDeathMonth?.toString(), m.graveLocation,
                m.phone, m.zaloPhone, m.residence, m.socialUrl, m.roleBadge, m.note
            )
            sb.append(values.joinToString(",") { csvEscape(it) }).append("\n")
        }
        return sb.toString()
    }

    private fun parseCsvRows(csv: String): List<List<String>> {
        val text = csv.removePrefix("\uFEFF")
        val rows = ArrayList<List<String>>()
        var row = ArrayList<String>()
        var cell = StringBuilder()
        var inQuotes = false
        var i = 0
        fun endCell() {
            row.add(cell.toString().trim())
            cell = StringBuilder()
        }
        fun endRow() {
            endCell()
            if (row.any { it.isNotBlank() }) rows.add(row)
            row = ArrayList()
        }
        while (i < text.length) {
            val ch = text[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        cell.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    cell.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> if (cell.isEmpty()) inQuotes = true else cell.append(ch)
                    ',', ';' -> endCell()
                    '\r' -> {
                        if (i + 1 < text.length && text[i + 1] == '\n') i++
                        endRow()
                    }
                    '\n' -> endRow()
                    else -> cell.append(ch)
                }
            }
            i++
        }
        if (cell.isNotEmpty() || row.isNotEmpty()) endRow()
        return rows
    }

    fun parseCsv(csv: String): MutableList<Member> {
        val rows = parseCsvRows(csv)
        if (rows.size < 2) return mutableListOf()
        val header = rows[0].map { it.trim() }
        val result = mutableListOf<Member>()
        for (i in 1 until rows.size) {
            val cells = rows[i]
            val row = HashMap<String, String>()
            header.forEachIndexed { idx, h -> row[h] = cells.getOrElse(idx) { "" } }
            val fullName = row["fullName"]?.trim().orEmpty()
            if (fullName.isEmpty()) continue
            fun num(key: String): Int? = row[key]?.takeIf { it.isNotBlank() }?.toIntOrNull()
            result.add(
                Member(
                    id = row["id"]?.takeIf { it.isNotBlank() } ?: "gp-${System.currentTimeMillis()}-$i",
                    fullName = fullName,
                    gender = if (row["gender"] == "nu") "nu" else "nam",
                    generation = (num("generation") ?: 1).coerceAtLeast(1),
                    branchName = row["branchName"]?.takeIf { it.isNotBlank() } ?: "Chi Nhất",
                    birthOrder = (num("birthOrder") ?: 1).coerceAtLeast(1),
                    parentId = row["parentId"]?.takeIf { it.isNotBlank() },
                    motherId = row["motherId"]?.takeIf { it.isNotBlank() },
                    spouseOfId = row["spouseOfId"]?.takeIf { it.isNotBlank() },
                    spouseOrder = num("spouseOrder"),
                    isDeceased = row["isDeceased"] == "true" || row["isDeceased"] == "1",
                    birthDay = num("birthDay"), birthMonth = num("birthMonth"), birthYear = num("birthYear"),
                    deathYear = num("deathYear"),
                    huyName = row["huyName"]?.takeIf { it.isNotBlank() },
                    thuyName = row["thuyName"]?.takeIf { it.isNotBlank() },
                    lunarDeathDay = num("lunarDeathDay"), lunarDeathMonth = num("lunarDeathMonth"),
                    graveLocation = row["graveLocation"]?.takeIf { it.isNotBlank() },
                    phone = row["phone"]?.takeIf { it.isNotBlank() },
                    zaloPhone = row["zaloPhone"]?.takeIf { it.isNotBlank() },
                    residence = row["residence"]?.takeIf { it.isNotBlank() },
                    socialUrl = row["socialUrl"]?.takeIf { it.isNotBlank() },
                    roleBadge = row["roleBadge"]?.takeIf { it.isNotBlank() },
                    note = row["note"]?.takeIf { it.isNotBlank() }
                )
            )
        }
        return result
    }

    fun buildArchiveJson(store: GiaPhaStore): String {
        val root = JSONObject()
        root.put("format", "LICHVIET_GIAPHA_ARCHIVE_V1")
        root.put("exportedAt", java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US).format(java.util.Date()))
        root.put("store", store.toJson())
        return root.toString(2)
    }

    fun parseArchiveJson(raw: String): GiaPhaStore? {
        return try {
            val root = JSONObject(raw)
            if (root.optString("format") != "LICHVIET_GIAPHA_ARCHIVE_V1") return null
            GiaPhaStore.fromJson(root.optJSONObject("store"))
        } catch (e: Exception) {
            null
        }
    }

    fun buildSoGioBackupJson(items: List<AnniversaryItem>, customLabels: List<String>, profile: Profile): String {
        val root = JSONObject()
        root.put("app", "Lịch Việt & Gia Lễ Cổ Truyền")
        root.put("version", 4)
        root.put("exportedAt", java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US).format(java.util.Date()))
        root.put("profile", JSONObject().apply {
            put("ownerName", profile.ownerName)
            put("spouseName", profile.spouseName)
            put("ancestorName", profile.ancestorName)
            put("address", profile.address)
            put("birthYear", profile.birthYear ?: 1991)
            put("mien", profile.mien)
        })
        root.put("customLabels", JSONArray(customLabels))
        val arr = JSONArray()
        items.forEach { arr.put(it.toJson()) }
        root.put("items", arr)
        return root.toString(2)
    }

    data class SoGioBackup(val items: List<AnniversaryItem>, val customLabels: List<String>)

    fun parseSoGioBackup(raw: String): SoGioBackup? {
        return try {
            val trimmed = raw.trim()
            val items = ArrayList<AnniversaryItem>()
            val labels = ArrayList<String>()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { items.add(AnniversaryItem.fromJson(it)) }
            } else {
                val root = JSONObject(trimmed)
                val arr = root.optJSONArray("items") ?: return null
                for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { items.add(AnniversaryItem.fromJson(it)) }
                root.optJSONArray("customLabels")?.let { l ->
                    for (i in 0 until l.length()) labels.add(l.optString(i))
                }
            }
            if (items.isEmpty()) null else SoGioBackup(sanitizeAnniversaryList(items), labels)
        } catch (e: Exception) {
            null
        }
    }
}
