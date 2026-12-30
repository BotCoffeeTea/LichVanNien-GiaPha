package com.lichvannien.giapha.data.model

import java.time.LocalDate

enum class Gender(val label: String) {
    MALE("Nam"),
    FEMALE("Nữ"),
    OTHER("Khác"),
}

data class FamilyMember(
    val id: String,
    val fullName: String,
    val gender: Gender = Gender.OTHER,
    val birthDate: LocalDate? = null,
    val deathDate: LocalDate? = null,
    val hometown: String = "",
    val notes: String = "",
    val fatherId: String? = null,
    val motherId: String? = null,
    val spouseId: String? = null,
) {
    val isDeceased: Boolean get() = deathDate != null
    val initials: String
        get() = fullName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .takeLast(2)
            .joinToString("") { it.first().uppercase() }
}
