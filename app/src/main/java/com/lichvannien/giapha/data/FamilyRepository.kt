package com.lichvannien.giapha.data

import android.content.Context
import com.lichvannien.giapha.core.family.FamilyTreeRules
import com.lichvannien.giapha.data.model.FamilyMember
import com.lichvannien.giapha.data.model.Gender
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

class FamilyRepository(
    context: Context,
    private val scope: CoroutineScope,
) {
    private val store = JsonStore(context, "family_members.json")
    private val writeMutex = Mutex()
    private val _members = MutableStateFlow<List<FamilyMember>>(emptyList())
    val members: StateFlow<List<FamilyMember>> = _members.asStateFlow()
    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    init {
        scope.launch { refresh() }
    }

    suspend fun refresh() = writeMutex.withLock {
        _members.value = store.readArray().toMembers()
        _loaded.value = true
    }

    fun find(id: String): FamilyMember? = _members.value.firstOrNull { it.id == id }

    fun childrenOf(id: String): List<FamilyMember> = FamilyTreeRules.childrenOf(_members.value, id)

    suspend fun upsert(member: FamilyMember): FamilyMember = writeMutex.withLock {
        val id = member.id.ifBlank { UUID.randomUUID().toString() }
        val saved = member.copy(id = id)
        var updated = _members.value.toMutableList()
        val index = updated.indexOfFirst { it.id == id }
        val previousSpouseId = updated.getOrNull(index)?.spouseId
        if (index >= 0) updated[index] = saved else updated.add(saved)
        updated = updated.linkSpouse(id, saved.spouseId, previousSpouseId)
        persist(updated)
        saved.copy(spouseId = updated.first { it.id == id }.spouseId)
    }

    suspend fun delete(id: String) = writeMutex.withLock {
        val updated = _members.value
            .filterNot { it.id == id }
            .map { member ->
                member.copy(
                    fatherId = member.fatherId?.takeUnless { it == id },
                    motherId = member.motherId?.takeUnless { it == id },
                    spouseId = member.spouseId?.takeUnless { it == id },
                )
            }
        persist(updated)
    }

    private suspend fun persist(members: List<FamilyMember>) {
        _members.value = members
        store.writeArray(JSONArray().apply { members.forEach { put(it.toJson()) } })
    }

    private fun List<FamilyMember>.linkSpouse(
        memberId: String,
        spouseId: String?,
        previousSpouseId: String?,
    ): MutableList<FamilyMember> {
        var list = toMutableList()
        if (previousSpouseId != null && previousSpouseId != spouseId) {
            list = list.map { if (it.id == previousSpouseId) it.copy(spouseId = null) else it }.toMutableList()
        }
        if (spouseId == null) {
            list = list.map { if (it.id == memberId) it.copy(spouseId = null) else it }.toMutableList()
            return list
        }
        val spouse = list.firstOrNull { it.id == spouseId } ?: return list
        val oldPartner = spouse.spouseId
        if (oldPartner != null && oldPartner != memberId) {
            list = list.map { if (it.id == oldPartner) it.copy(spouseId = null) else it }.toMutableList()
        }
        list = list.map {
            when (it.id) {
                memberId -> it.copy(spouseId = spouseId)
                spouseId -> it.copy(spouseId = memberId)
                else -> it
            }
        }.toMutableList()
        return list
    }

    private fun JSONArray.toMembers(): List<FamilyMember> = buildList {
        for (i in 0 until length()) {
            optJSONObject(i)?.toMember()?.let(::add)
        }
    }

    private fun FamilyMember.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("fullName", fullName)
        put("gender", gender.name)
        put("birthDate", birthDate?.toString() ?: JSONObject.NULL)
        put("deathDate", deathDate?.toString() ?: JSONObject.NULL)
        put("hometown", hometown)
        put("notes", notes)
        put("fatherId", fatherId ?: JSONObject.NULL)
        put("motherId", motherId ?: JSONObject.NULL)
        put("spouseId", spouseId ?: JSONObject.NULL)
    }

    private fun JSONObject.toMember(): FamilyMember? {
        val id = nullableString("id") ?: return null
        val name = nullableString("fullName") ?: return null
        return FamilyMember(
            id = id,
            fullName = name,
            gender = runCatching { Gender.valueOf(optString("gender")) }.getOrDefault(Gender.OTHER),
            birthDate = nullableString("birthDate")?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            deathDate = nullableString("deathDate")?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            hometown = optString("hometown"),
            notes = optString("notes"),
            fatherId = nullableString("fatherId"),
            motherId = nullableString("motherId"),
            spouseId = nullableString("spouseId"),
        )
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
}
