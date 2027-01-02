package com.lichvannien.giapha

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.BranchDelegate
import com.lichvannien.giapha.data.ContentRepository
import com.lichvannien.giapha.data.FamilyTree
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.GiaPhaStore
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.data.PrayerFavorites
import com.lichvannien.giapha.data.Profile
import com.lichvannien.giapha.reminder.ReminderScheduler
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("lichviet_offline_prefs", Context.MODE_PRIVATE)
    private val fileStore = com.lichvannien.giapha.data.JsonFileStore(application.filesDir)
    private val itemsFile = "lv_anniversary_book_v1.json"
    private val giaPhaFile = "lv_family_genealogy_v1.json"

    var profile by mutableStateOf(Profile())
        private set
    val items = mutableStateListOf<AnniversaryItem>()
    val customLabels = mutableStateListOf<String>()
    var anniversaryViewMode by mutableStateOf("full")
    var giaPhaViewMode by mutableStateOf("branch-tree")
    var notifyDays by mutableStateOf(listOf(7, 3, 1, 0))
    var notifyHour by mutableStateOf("06:00")
    var giaPhaStore by mutableStateOf(GiaPhaStore())
        private set
    var favoritePrayers by mutableStateOf(setOf<String>())
        private set
    var toastMessage by mutableStateOf<String?>(null)

    init {
        ContentRepository.load(application)
        loadAll()
        ReminderScheduler.schedule(application, notifyHour)
    }

    private fun loadAll() {
        profile = runCatching { Profile.fromJson(JSONObject(prefs.getString("lv_profile_json", "{}") ?: "{}")) }
            .getOrDefault(Profile())
        loadItems()
        loadLabels()
        anniversaryViewMode = if (prefs.getString("lv_anniversary_view_mode", "full") == "compact") "compact" else "full"
        val savedMode = prefs.getString("lv_giapha_view_mode_v2", "branch-tree")
        giaPhaViewMode = if (savedMode in listOf("branch-tree", "map-tree", "by-gen", "directory")) savedMode!! else "branch-tree"
        notifyDays = prefs.getString("lv_notify_days_pref", null)?.let { raw ->
            runCatching {
                val arr = JSONArray(raw)
                val list = ArrayList<Int>()
                for (i in 0 until arr.length()) list.add(arr.optInt(i))
                if (list.isEmpty()) listOf(7, 3, 1, 0) else list
            }.getOrDefault(listOf(7, 3, 1, 0))
        } ?: listOf(7, 3, 1, 0)
        notifyHour = prefs.getString("lv_notify_days_pref_hour", "06:00") ?: "06:00"
        favoritePrayers = PrayerFavorites.parse(prefs.getString(PrayerFavorites.PREFS_KEY, null))
        giaPhaStore = runCatching {
            val raw = fileStore.readOrMigrate(giaPhaFile, prefs.getString("lv_family_genealogy_v1", null)) {
                prefs.edit().remove("lv_family_genealogy_v1").apply()
            }
            GiaPhaStore.fromJson(JSONObject(raw ?: "{}"))
        }.getOrDefault(GiaPhaStore())
    }

    private fun loadItems() {
        items.clear()
        val raw = fileStore.readOrMigrate(itemsFile, prefs.getString("lv_anniversary_book_v1", null)) {
            prefs.edit().remove("lv_anniversary_book_v1").apply()
        } ?: return
        runCatching {
            val arr = JSONArray(raw)
            val parsed = ArrayList<AnniversaryItem>()
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { parsed.add(AnniversaryItem.fromJson(it)) }
            items.addAll(GiaPhaHelpers.sanitizeAnniversaryList(parsed))
        }
    }

    private fun saveItems() {
        val arr = JSONArray()
        items.forEach { arr.put(it.toJson()) }
        val json = arr.toString()
        if (!fileStore.write(itemsFile, json)) {
            prefs.edit().putString("lv_anniversary_book_v1", json).apply()
        }
        val app = getApplication<Application>()
        if (app is com.lichvannien.giapha.LichGiaApp) {
            app.container.scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                com.lichvannien.giapha.notification.LockscreenCalendar.refreshIfEnabled(app)
                com.lichvannien.giapha.widget.LunarWidgetProvider.updateAll(app)
            }
        }
    }

    private fun loadLabels() {
        customLabels.clear()
        runCatching {
            val arr = JSONArray(prefs.getString("lv_custom_book_labels_v1", "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotEmpty()) customLabels.add(s)
            }
        }
    }

    private fun saveLabels() {
        prefs.edit().putString("lv_custom_book_labels_v1", JSONArray(customLabels).toString()).apply()
    }

    fun saveProfile(newProfile: Profile) {
        profile = newProfile
        prefs.edit().putString("lv_profile_json", newProfile.toJson().toString()).apply()
    }

    fun togglePrayerFavorite(key: String) {
        favoritePrayers = PrayerFavorites.toggle(favoritePrayers, key)
        prefs.edit().putString(PrayerFavorites.PREFS_KEY, PrayerFavorites.encode(favoritePrayers)).apply()
    }

    fun setViewMode(mode: String) {
        anniversaryViewMode = mode
        prefs.edit().putString("lv_anniversary_view_mode", mode).apply()
    }

    fun updateGiaPhaViewMode(mode: String) {
        giaPhaViewMode = mode
        prefs.edit().putString("lv_giapha_view_mode_v2", mode).apply()
    }

    fun setNotifyPrefs(days: List<Int>, hour: String) {
        notifyDays = days
        notifyHour = hour
        prefs.edit()
            .putString("lv_notify_days_pref", JSONArray(days).toString())
            .putString("lv_notify_days_pref_hour", hour)
            .apply()
        ReminderScheduler.schedule(getApplication(), hour)
    }

    /* ------------------------------ Sổ Giỗ ------------------------------ */

    fun addCustomLabel(raw: String): String {
        val label = GiaPhaHelpers.normalizeName(raw)
        if (label.isEmpty()) return ""
        if (customLabels.none { it.equals(label, ignoreCase = true) } &&
            GiaPhaHelpers.defaultBookLabels.none { it.equals(label, ignoreCase = true) }
        ) {
            customLabels.add(label)
            saveLabels()
        }
        return label
    }

    fun addItem(item: AnniversaryItem) {
        items.add(0, item)
        item.bookLabel?.let { addCustomLabel(it) }
        saveItems()
    }

    fun updateItem(updated: AnniversaryItem) {
        val idx = items.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            items[idx] = updated
            saveItems()
        }
    }

    fun upsertItem(item: AnniversaryItem) {
        val idx = items.indexOfFirst { it.id == item.id }
        if (idx >= 0) {
            val old = items[idx]
            items[idx] = item.copy(readOnly = old.readOnly)
        } else {
            items.add(0, item)
        }
        saveItems()
    }

    fun deleteItem(id: String) {
        items.removeAll { it.id == id }
        saveItems()
    }

    fun changeItemLabel(id: String, label: String) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val item = items[idx]
            addCustomLabel(label)
            items[idx] = item.copy(bookLabel = label, localOverrideLabel = if (item.readOnly) label else null)
            saveItems()
        }
    }

    fun importSoGioBackup(raw: String, merge: Boolean): String =
        importSoGioBackupParsed(GiaPhaHelpers.parseSoGioBackup(raw), merge)

    fun importSoGioBackupParsed(parsed: GiaPhaHelpers.SoGioBackup?, merge: Boolean): String {
        if (parsed == null) return "⚠️ Tệp không đúng định dạng Sổ Gia Tiên (.json)."
        return if (merge) {
            val (merged, added) = GiaPhaHelpers.mergeAnniversaryLists(items, parsed.items)
            items.clear()
            items.addAll(merged)
            parsed.customLabels.forEach { addCustomLabel(it) }
            saveItems()
            "✅ Đã gộp Sổ Giỗ (${items.size} ngày lễ, thêm $added)."
        } else {
            items.clear()
            items.addAll(parsed.items)
            parsed.customLabels.forEach { addCustomLabel(it) }
            saveItems()
            "✅ Đã khôi phục ${items.size} ngày lễ từ tệp Sổ Giỗ."
        }
    }

    /* ---------------------------- Cây Gia Phả ---------------------------- */

    private fun persistGiaPha() {
        val json = giaPhaStore.toJson().toString()
        if (!fileStore.write(giaPhaFile, json)) {
            prefs.edit().putString("lv_family_genealogy_v1", json).apply()
        }
    }

    fun activeTree(): FamilyTree = giaPhaStore.activeTree()

    fun switchClan(side: String) {
        giaPhaStore = giaPhaStore.copy(activeClan = side)
        persistGiaPha()
    }

    fun setRegion(region: String) {
        giaPhaStore = giaPhaStore.copy(region = region)
        persistGiaPha()
    }

    fun updateActiveTree(updater: (FamilyTree) -> FamilyTree) {
        val updated = updater(activeTree())
        val next = giaPhaStore.copy()
        next.setActiveTree(updated)
        giaPhaStore = next
        persistGiaPha()
    }

    fun updateClanMeta(title: String, hall: String, patriarch: String) {
        updateActiveTree {
            it.copy(
                clanTitle = GiaPhaHelpers.normalizeName(title).ifEmpty { it.clanTitle },
                ancestralHallLocation = hall.trim(),
                patriarchName = patriarch.trim(),
                isSampleDemo = false
            )
        }
    }

    private fun syncMemberToSoGio(member: Member, tree: FamilyTree) {
        if (!member.isDeceased) return
        if (!member.autoSyncSoGio) return
        val item = GiaPhaHelpers.buildAnniversaryFromMember(member, tree) ?: return
        upsertItem(item)
    }

    fun addMember(member: Member): Member {
        val normalized = member.copy(
            fullName = GiaPhaHelpers.normalizeName(member.fullName),
            branchName = member.branchName.ifBlank { "Chi Nhất" }
        )
        updateActiveTree { tree ->
            val list = tree.members.toMutableList()
            list.add(normalized)
            list.sortWith(compareBy({ it.generation }, { it.birthYear ?: 9999 }, { it.birthOrder }))
            val newTree = tree.copy(
                isSampleDemo = false,
                members = list,
                viewerMemberId = tree.viewerMemberId ?: normalized.id
            )
            syncMemberToSoGio(normalized, newTree)
            newTree
        }
        return normalized
    }

    fun updateMember(memberId: String, updater: (Member) -> Member) {
        updateActiveTree { tree ->
            val list = tree.members.map { m ->
                if (m.id == memberId) {
                    val updated = updater(m)
                    updated.copy(fullName = GiaPhaHelpers.normalizeName(updated.fullName))
                } else m
            }.toMutableList()
            val newTree = tree.copy(isSampleDemo = false, members = list)
            list.firstOrNull { it.id == memberId }?.let { syncMemberToSoGio(it, newTree) }
            newTree
        }
    }

    fun deleteMember(memberId: String, mode: String) {
        updateActiveTree { tree ->
            val target = tree.members.firstOrNull { it.id == memberId } ?: return@updateActiveTree tree
            val removeIds = HashSet<String>()
            removeIds.add(memberId)
            if (mode == "with-spouses") {
                tree.members.filter { it.spouseOfId == memberId }.forEach { removeIds.add(it.id) }
            } else if (mode == "subtree") {
                val queue = ArrayDeque<String>()
                queue.add(memberId)
                while (queue.isNotEmpty()) {
                    val id = queue.removeFirst()
                    for (m in tree.members) {
                        if (m.parentId == id && m.spouseOfId == null && removeIds.add(m.id)) queue.add(m.id)
                    }
                }
            }
            tree.copy(isSampleDemo = false, members = tree.members.filter { !removeIds.contains(it.id) }.toMutableList())
        }
    }

    fun addAncestorAbove(
        fullName: String, spouseName: String, huyName: String,
        lunarDay: Int?, lunarMonth: Int?, deathYear: Int?
    ) {
        val name = GiaPhaHelpers.normalizeName(fullName)
        if (name.isEmpty()) return
        val ancestorId = "gp-${System.currentTimeMillis()}-root"
        updateActiveTree { tree ->
            val shifted = tree.members.map { it.copy(generation = it.generation + 1) }.toMutableList()
            val root = Member(
                id = ancestorId, fullName = name, gender = "nam", generation = 1,
                branchName = "Thủy Tổ", birthOrder = 1, isDeceased = true,
                huyName = huyName.trim().ifEmpty { null },
                lunarDeathDay = lunarDay, lunarDeathMonth = lunarMonth, deathYear = deathYear,
                autoSyncSoGio = lunarDay != null && lunarMonth != null
            )
            shifted.add(0, root)
            val spouse = GiaPhaHelpers.normalizeName(spouseName)
            if (spouse.isNotEmpty()) {
                shifted.add(
                    Member(
                        id = "gp-${System.currentTimeMillis()}-root-spouse", fullName = spouse, gender = "nu",
                        generation = 1, branchName = "Thủy Tổ", birthOrder = 1,
                        spouseOfId = ancestorId, spouseOrder = 1, isDeceased = true
                    )
                )
            }
            val newTree = tree.copy(isSampleDemo = false, viewerMemberId = tree.viewerMemberId ?: ancestorId, members = shifted)
            syncMemberToSoGio(root, newTree)
            newTree
        }
    }

    fun moveMemberOrder(memberId: String, direction: String) {
        updateActiveTree { tree ->
            val target = tree.members.firstOrNull { it.id == memberId } ?: return@updateActiveTree tree
            val siblings = tree.members
                .filter { it.spouseOfId == null && it.parentId == target.parentId }
                .sortedBy { it.manualOrderOverride ?: it.birthOrder }
                .toMutableList()
            val idx = siblings.indexOfFirst { it.id == memberId }
            if (idx < 0) return@updateActiveTree tree
            val swapIdx = if (direction == "up") idx - 1 else idx + 1
            if (swapIdx < 0 || swapIdx >= siblings.size) return@updateActiveTree tree
            val tmp = siblings[idx]
            siblings[idx] = siblings[swapIdx]
            siblings[swapIdx] = tmp
            val orderMap = siblings.mapIndexed { i, m -> m.id to (i + 1) }.toMap()
            tree.copy(members = tree.members.map { m ->
                if (orderMap.containsKey(m.id)) m.copy(manualOrderOverride = orderMap[m.id]) else m
            }.toMutableList())
        }
    }

    fun setViewerMember(memberId: String?) {
        updateActiveTree { it.copy(viewerMemberId = memberId) }
    }

    fun resetToSampleTree() {
        updateActiveTree {
            it.copy(
                clanTitle = "Cây Gia Phả Mẫu 4 Đời",
                isSampleDemo = true,
                members = GiaPhaHelpers.buildSampleMembers(),
                branchDelegates = mutableListOf()
            )
        }
    }

    fun clearTree(sideTitle: String) {
        updateActiveTree {
            it.copy(clanTitle = sideTitle, isSampleDemo = false, members = mutableListOf(), branchDelegates = mutableListOf())
        }
    }

    fun grantDelegate(delegateName: String, branchRootId: String, branchLabel: String): BranchDelegate {
        val code = "GPC-" + (100000 + (Math.random() * 899999).toInt())
        val delegate = BranchDelegate(
            delegateCode = code,
            delegateName = delegateName.uppercase(),
            branchRootId = branchRootId,
            branchLabel = branchLabel,
            active = true
        )
        updateActiveTree { it.copy(branchDelegates = (it.branchDelegates + delegate).toMutableList()) }
        return delegate
    }

    fun revokeDelegate(code: String) {
        updateActiveTree {
            it.copy(branchDelegates = it.branchDelegates.map { d ->
                if (d.delegateCode == code) d.copy(active = false) else d
            }.toMutableList())
        }
    }

    fun importGiaPhaArchive(raw: String): Boolean =
        applyGiaPhaArchive(GiaPhaHelpers.parseArchiveJson(raw))

    fun applyGiaPhaArchive(parsed: GiaPhaStore?): Boolean {
        if (parsed == null) return false
        val next = parsed.copy(region = parsed.region.ifBlank { giaPhaStore.region })
        giaPhaStore = next
        persistGiaPha()
        return true
    }

    fun importCsv(raw: String): Int = importCsvMembers(GiaPhaHelpers.parseCsv(raw))

    fun importCsvMembers(members: List<Member>): Int {
        if (members.isEmpty()) return 0
        updateActiveTree { tree ->
            tree.copy(isSampleDemo = false, members = members.sortedWith(compareBy({ it.generation }, { it.birthYear ?: 9999 }, { it.birthOrder })).toMutableList())
        }
        return members.size
    }

    fun showToast(msg: String) {
        toastMessage = msg
    }
}
