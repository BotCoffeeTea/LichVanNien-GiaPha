package com.lichvannien.giapha.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Profile(
    var ownerName: String = "",
    var spouseName: String = "",
    var ancestorName: String = "",
    var address: String = "",
    var phone: String = "",
    var birthYear: Int? = null,
    var mien: String = "bac"
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("ownerName", ownerName)
        put("spouseName", spouseName)
        put("ancestorName", ancestorName)
        put("address", address)
        put("phone", phone)
        if (birthYear != null) put("birthYear", birthYear) else put("birthYear", JSONObject.NULL)
        put("mien", mien)
    }

    companion object {
        fun fromJson(o: JSONObject?): Profile {
            if (o == null) return Profile()
            return Profile(
                ownerName = o.optString("ownerName", ""),
                spouseName = o.optString("spouseName", ""),
                ancestorName = o.optString("ancestorName", ""),
                address = o.optString("address", ""),
                phone = o.optString("phone", ""),
                birthYear = if (o.has("birthYear") && !o.isNull("birthYear")) o.optInt("birthYear") else null,
                mien = o.optString("mien", "bac").ifBlank { "bac" }
            )
        }
    }
}

data class AnniversaryItem(
    val id: String = "gt-" + UUID.randomUUID().toString().take(8),
    var title: String = "",
    var category: String = "ngay-gio",
    var bookLabel: String? = null,
    var gender: String? = null,
    var lunarDay: Int = 1,
    var lunarMonth: Int = 1,
    var deathYear: Int? = null,
    var solarDeathDate: String? = null,
    var ancestorName: String? = null,
    var note: String = "",
    var readOnly: Boolean = false,
    var localOverrideLabel: String? = null
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("category", category)
        if (bookLabel != null) put("bookLabel", bookLabel) else put("bookLabel", JSONObject.NULL)
        if (gender != null) put("gender", gender) else put("gender", JSONObject.NULL)
        put("lunarDay", lunarDay)
        put("lunarMonth", lunarMonth)
        if (deathYear != null) put("deathYear", deathYear) else put("deathYear", JSONObject.NULL)
        if (solarDeathDate != null) put("solarDeathDate", solarDeathDate) else put("solarDeathDate", JSONObject.NULL)
        if (ancestorName != null) put("ancestorName", ancestorName) else put("ancestorName", JSONObject.NULL)
        put("note", note)
        put("readOnly", readOnly)
        if (localOverrideLabel != null) put("localOverrideLabel", localOverrideLabel) else put("localOverrideLabel", JSONObject.NULL)
    }

    fun resolveBookLabel(): String {
        if (readOnly && !localOverrideLabel.isNullOrBlank()) return localOverrideLabel!!.trim()
        if (!bookLabel.isNullOrBlank()) return bookLabel!!.trim()
        return if (category == "ky-niem" || category == "ho-toc" || readOnly) "Bên Nội" else "Sổ Cá Nhân"
    }

    companion object {
        fun fromJson(o: JSONObject): AnniversaryItem = AnniversaryItem(
            id = o.optString("id", "gt-" + UUID.randomUUID().toString().take(8)),
            title = o.optString("title", ""),
            category = normalizeCategory(o.optString("category", "ngay-gio")),
            bookLabel = if (o.has("bookLabel") && !o.isNull("bookLabel")) o.optString("bookLabel") else null,
            gender = if (o.has("gender") && !o.isNull("gender")) o.optString("gender") else null,
            lunarDay = o.optInt("lunarDay", 1).coerceIn(1, 30),
            lunarMonth = o.optInt("lunarMonth", 1).coerceIn(1, 12),
            deathYear = if (o.has("deathYear") && !o.isNull("deathYear")) o.optInt("deathYear") else null,
            solarDeathDate = if (o.has("solarDeathDate") && !o.isNull("solarDeathDate")) o.optString("solarDeathDate") else null,
            ancestorName = if (o.has("ancestorName") && !o.isNull("ancestorName")) o.optString("ancestorName") else null,
            note = o.optString("note", ""),
            readOnly = o.optBoolean("readOnly", false),
            localOverrideLabel = if (o.has("localOverrideLabel") && !o.isNull("localOverrideLabel")) o.optString("localOverrideLabel") else null
        )

        fun normalizeCategory(value: String?): String = when (value) {
            "ky-niem", "tao-mo", "ho-toc" -> value
            else -> "ngay-gio"
        }
    }
}

data class Member(
    val id: String = "gp-" + UUID.randomUUID().toString().take(8),
    var fullName: String = "",
    var gender: String = "nam",
    var generation: Int = 1,
    var branchName: String = "Chi Nhất",
    var birthOrder: Int = 1,
    var manualOrderOverride: Int? = null,
    var roleBadge: String? = null,
    var parentId: String? = null,
    var motherId: String? = null,
    var spouseOfId: String? = null,
    var spouseOrder: Int? = null,
    var isDeceased: Boolean = false,
    var birthDay: Int? = null,
    var birthMonth: Int? = null,
    var birthYear: Int? = null,
    var deathYear: Int? = null,
    var huyName: String? = null,
    var thuyName: String? = null,
    var lunarDeathDay: Int? = null,
    var lunarDeathMonth: Int? = null,
    var graveLocation: String? = null,
    var autoSyncSoGio: Boolean = true,
    var phone: String? = null,
    var zaloPhone: String? = null,
    var socialUrl: String? = null,
    var residence: String? = null,
    var note: String? = null,
    var avatarDataUrl: String? = null
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("fullName", fullName)
        put("gender", gender)
        put("generation", generation)
        put("branchName", branchName)
        put("birthOrder", birthOrder)
        put("manualOrderOverride", manualOrderOverride ?: JSONObject.NULL)
        put("roleBadge", roleBadge ?: JSONObject.NULL)
        put("parentId", parentId ?: JSONObject.NULL)
        put("motherId", motherId ?: JSONObject.NULL)
        put("spouseOfId", spouseOfId ?: JSONObject.NULL)
        put("spouseOrder", spouseOrder ?: JSONObject.NULL)
        put("isDeceased", isDeceased)
        put("birthDay", birthDay ?: JSONObject.NULL)
        put("birthMonth", birthMonth ?: JSONObject.NULL)
        put("birthYear", birthYear ?: JSONObject.NULL)
        put("deathYear", deathYear ?: JSONObject.NULL)
        put("huyName", huyName ?: JSONObject.NULL)
        put("thuyName", thuyName ?: JSONObject.NULL)
        put("lunarDeathDay", lunarDeathDay ?: JSONObject.NULL)
        put("lunarDeathMonth", lunarDeathMonth ?: JSONObject.NULL)
        put("graveLocation", graveLocation ?: JSONObject.NULL)
        put("autoSyncSoGio", autoSyncSoGio)
        put("phone", phone ?: JSONObject.NULL)
        put("zaloPhone", zaloPhone ?: JSONObject.NULL)
        put("socialUrl", socialUrl ?: JSONObject.NULL)
        put("residence", residence ?: JSONObject.NULL)
        put("note", note ?: JSONObject.NULL)
        put("avatarDataUrl", avatarDataUrl ?: JSONObject.NULL)
    }

    companion object {
        private fun optIntOrNull(o: JSONObject, key: String): Int? =
            if (o.has(key) && !o.isNull(key)) o.optInt(key) else null
        private fun optStrOrNull(o: JSONObject, key: String): String? =
            if (o.has(key) && !o.isNull(key)) o.optString(key).takeIf { it.isNotEmpty() } else null

        fun fromJson(o: JSONObject): Member = Member(
            id = o.optString("id", "gp-" + UUID.randomUUID().toString().take(8)),
            fullName = o.optString("fullName", ""),
            gender = if (o.optString("gender", "nam") == "nu") "nu" else "nam",
            generation = o.optInt("generation", 1).coerceAtLeast(1),
            branchName = o.optString("branchName", "Chi Nhất").ifBlank { "Chi Nhất" },
            birthOrder = o.optInt("birthOrder", 1).coerceAtLeast(1),
            manualOrderOverride = optIntOrNull(o, "manualOrderOverride"),
            roleBadge = optStrOrNull(o, "roleBadge"),
            parentId = optStrOrNull(o, "parentId"),
            motherId = optStrOrNull(o, "motherId"),
            spouseOfId = optStrOrNull(o, "spouseOfId"),
            spouseOrder = optIntOrNull(o, "spouseOrder"),
            isDeceased = o.optBoolean("isDeceased", false),
            birthDay = optIntOrNull(o, "birthDay"),
            birthMonth = optIntOrNull(o, "birthMonth"),
            birthYear = optIntOrNull(o, "birthYear"),
            deathYear = optIntOrNull(o, "deathYear"),
            huyName = optStrOrNull(o, "huyName"),
            thuyName = optStrOrNull(o, "thuyName"),
            lunarDeathDay = optIntOrNull(o, "lunarDeathDay"),
            lunarDeathMonth = optIntOrNull(o, "lunarDeathMonth"),
            graveLocation = optStrOrNull(o, "graveLocation"),
            autoSyncSoGio = o.optBoolean("autoSyncSoGio", true),
            phone = optStrOrNull(o, "phone"),
            zaloPhone = optStrOrNull(o, "zaloPhone"),
            socialUrl = optStrOrNull(o, "socialUrl"),
            residence = optStrOrNull(o, "residence"),
            note = optStrOrNull(o, "note"),
            avatarDataUrl = optStrOrNull(o, "avatarDataUrl")
        )
    }
}

data class BranchDelegate(
    val delegateCode: String,
    var delegateName: String,
    val branchRootId: String,
    val branchLabel: String,
    var active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("delegateCode", delegateCode)
        put("delegateName", delegateName)
        put("branchRootId", branchRootId)
        put("branchLabel", branchLabel)
        put("active", active)
        put("createdAt", createdAt)
    }

    companion object {
        fun fromJson(o: JSONObject) = BranchDelegate(
            delegateCode = o.optString("delegateCode", ""),
            delegateName = o.optString("delegateName", ""),
            branchRootId = o.optString("branchRootId", ""),
            branchLabel = o.optString("branchLabel", ""),
            active = o.optBoolean("active", true),
            createdAt = o.optLong("createdAt", System.currentTimeMillis())
        )
    }
}

data class FamilyTree(
    val clanSide: String = "noi-toc",
    var clanTitle: String = "Gia Phả Nội Tộc",
    var ancestralHallLocation: String = "",
    var patriarchName: String = "",
    var viewerMemberId: String? = null,
    var isSampleDemo: Boolean = false,
    var branchDelegates: MutableList<BranchDelegate> = mutableListOf(),
    var members: MutableList<Member> = mutableListOf()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("clanSide", clanSide)
        put("clanTitle", clanTitle)
        put("ancestralHallLocation", ancestralHallLocation)
        put("patriarchName", patriarchName)
        put("viewerMemberId", viewerMemberId ?: JSONObject.NULL)
        put("isSampleDemo", isSampleDemo)
        val del = JSONArray()
        branchDelegates.forEach { del.put(it.toJson()) }
        put("branchDelegates", del)
        val arr = JSONArray()
        members.forEach { arr.put(it.toJson()) }
        put("members", arr)
    }

    companion object {
        fun fromJson(o: JSONObject, side: String): FamilyTree {
            val tree = FamilyTree(
                clanSide = side,
                clanTitle = o.optString("clanTitle", if (side == "noi-toc") "Gia Phả Nội Tộc" else "Gia Phả Ngoại Tộc"),
                ancestralHallLocation = o.optString("ancestralHallLocation", ""),
                patriarchName = o.optString("patriarchName", ""),
                viewerMemberId = if (o.has("viewerMemberId") && !o.isNull("viewerMemberId")) o.optString("viewerMemberId") else null,
                isSampleDemo = o.optBoolean("isSampleDemo", false)
            )
            o.optJSONArray("branchDelegates")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { tree.branchDelegates.add(BranchDelegate.fromJson(it)) }
                }
            }
            o.optJSONArray("members")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { tree.members.add(Member.fromJson(it)) }
                }
            }
            return tree
        }
    }
}

data class GiaPhaStore(
    var region: String = "bac",
    var activeClan: String = "noi-toc",
    var noiToc: FamilyTree = FamilyTree(clanSide = "noi-toc", clanTitle = "Gia Phả Nội Tộc"),
    var ngoaiToc: FamilyTree = FamilyTree(clanSide = "ngoai-toc", clanTitle = "Gia Phả Ngoại Tộc")
) {
    fun activeTree(): FamilyTree = if (activeClan == "ngoai-toc") ngoaiToc else noiToc
    fun setActiveTree(tree: FamilyTree) {
        if (activeClan == "ngoai-toc") ngoaiToc = tree else noiToc = tree
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("region", region)
        put("activeClan", activeClan)
        put("noiToc", noiToc.toJson())
        put("ngoaiToc", ngoaiToc.toJson())
    }

    companion object {
        fun fromJson(o: JSONObject?): GiaPhaStore {
            if (o == null) return GiaPhaStore()
            val store = GiaPhaStore(
                region = o.optString("region", "bac").ifBlank { "bac" },
                activeClan = if (o.optString("activeClan", "noi-toc") == "ngoai-toc") "ngoai-toc" else "noi-toc"
            )
            o.optJSONObject("noiToc")?.let { store.noiToc = FamilyTree.fromJson(it, "noi-toc") }
            o.optJSONObject("ngoaiToc")?.let { store.ngoaiToc = FamilyTree.fromJson(it, "ngoai-toc") }
            return store
        }
    }
}

data class GiMilestone(
    val kind: String,
    val yearIndex: Int?,
    val fullLabel: String,
    val shortLabel: String
)

data class AnniversaryOccurrence(
    val solarDay: Int,
    val solarMonth: Int,
    val solarYear: Int,
    val daysRemaining: Int,
    val tienDay: Int,
    val tienMonth: Int,
    val tienYear: Int,
    val tienDaysRemaining: Int,
    val milestone: GiMilestone
)

data class HonorificRole(
    val value: String,
    val label: String,
    val triggerLabel: String,
    val subLabel: String,
    val badge: String,
    val petitionerTitle: String,
    val maleHonorific: String,
    val femaleHonorific: String,
    val neutralHonorific: String,
    val isMaternal: Boolean = false
)

data class ClassicalSection(val heading: String, val body: String)

data class ClassicalPrayer(
    val id: Int,
    val category: String,
    val title: String,
    val file: String,
    val intro: String,
    val sections: List<ClassicalSection>,
    val fullText: String
)

data class ModernPrayer(
    val id: String,
    val daiSuMatch: String,
    val title: String,
    val subtitle: String,
    val categoryBadge: String,
    val bowRule: String,
    val incenseCount: String,
    val offeringsBac: List<String>,
    val offeringsTrung: List<String>,
    val offeringsNam: List<String>
) {
    fun offeringsFor(mien: String): List<String> = when (mien) {
        "trung" -> offeringsTrung
        "nam" -> offeringsNam
        else -> offeringsBac
    }
}

data class GuideArticle(val title: String, val body: String)
data class GuideGroup(val id: String, val title: String, val icon: String, val articles: List<GuideArticle>)
