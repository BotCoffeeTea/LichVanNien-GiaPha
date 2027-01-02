package com.lichvannien.giapha.ui

import android.net.Uri
import java.time.LocalDate
import java.time.YearMonth

object Routes {
    const val Calendar = "calendar"
    const val Day = "day/{date}"
    const val MonthObservances = "calendar/observances/{year}/{month}"
    const val Family = "family"
    const val Events = "events"
    const val EventDetail = "event/{eventId}"
    const val EventEdit = "event-edit?eventId={eventId}&date={date}"
    const val Prayers = "prayers"
    const val Settings = "settings"
    const val SettingsAppearance = "settings/appearance"
    const val SettingsPermissions = "settings/permissions"
    const val SettingsAutoWallpaper = "settings/wallpaper"
    const val Wallpaper = "wallpaper"
    const val WallpaperTemplates = "wallpaper/templates"

    // Lịch Việt Offline suites (Văn Khấn & Gia Tiên) hosted inside the app.
    const val GiaTienMember = "giatien/member/{memberId}"
    const val GiaTienMemberForm =
        "giatien/member-form?memberId={memberId}&parentId={parentId}&spouseOfId={spouseOfId}&addAncestor={addAncestor}"
    const val GiaTienTranh = "giatien/tranh"
    const val GiaTienProfile = "giatien/profile"
    const val GiaTienPrayer = "giatien/prayer/{prayerId}?ancestor={ancestor}"
    const val GiaTienClassical = "giatien/classical/{prayerId}"
    const val GiaTienGuide = "giatien/guide/{groupId}/{index}"

    val mainRoutes = setOf(Calendar, Family, Events, Prayers, Settings)

    fun day(date: LocalDate): String = "day/$date"

    fun monthObservances(month: YearMonth): String =
        "calendar/observances/${month.year}/${month.monthValue}"

    fun event(id: String): String = "event/${Uri.encode(id)}"

    fun eventEdit(id: String? = null, presetDate: LocalDate? = null): String {
        val params = buildList {
            if (!id.isNullOrBlank()) add("eventId=${Uri.encode(id)}")
            if (presetDate != null) add("date=$presetDate")
        }
        return if (params.isEmpty()) "event-edit" else "event-edit?${params.joinToString("&")}"
    }

    fun giaTienMember(id: String): String = "giatien/member/${Uri.encode(id)}"

    fun giaTienMemberForm(
        memberId: String? = null,
        parentId: String? = null,
        spouseOfId: String? = null,
        addAncestor: Boolean = false,
    ): String = "giatien/member-form" +
        "?memberId=${Uri.encode(memberId.orEmpty())}" +
        "&parentId=${Uri.encode(parentId.orEmpty())}" +
        "&spouseOfId=${Uri.encode(spouseOfId.orEmpty())}" +
        "&addAncestor=$addAncestor"

    fun giaTienPrayer(prayerId: String, ancestor: String = ""): String {
        val base = "giatien/prayer/${Uri.encode(prayerId)}"
        return if (ancestor.isBlank()) base else "$base?ancestor=${Uri.encode(ancestor)}"
    }

    fun giaTienClassical(prayerId: Int): String = "giatien/classical/$prayerId"

    fun giaTienGuide(groupId: String, index: Int): String =
        "giatien/guide/${Uri.encode(groupId)}/$index"
}
