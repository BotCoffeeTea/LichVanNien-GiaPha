package com.lichvannien.giapha.ui

import java.time.LocalDate

object Routes {
    const val Calendar = "calendar"
    const val Day = "day/{date}"
    const val Family = "family"
    const val Member = "member/{memberId}"
    const val MemberEdit = "member/edit/{memberId}"
    const val Events = "events"
    const val EventDetail = "event/{eventId}"
    const val EventEdit = "event-edit?eventId={eventId}&date={date}"
    const val Prayers = "prayers"
    const val PrayerDetail = "prayer/{prayerId}"
    const val Settings = "settings"
    const val SettingsAppearance = "settings/appearance"
    const val SettingsPermissions = "settings/permissions"
    const val SettingsAutoWallpaper = "settings/wallpaper"
    const val Wallpaper = "wallpaper"
    const val WallpaperTemplates = "wallpaper/templates"

    val mainRoutes = setOf(Calendar, Family, Events, Prayers, Settings)

    fun day(date: LocalDate): String = "day/$date"

    fun event(id: String): String = "event/$id"

    fun member(id: String): String = "member/$id"

    fun memberEdit(id: String? = null): String = "member/edit/${id ?: "new"}"

    fun eventEdit(id: String? = null, presetDate: LocalDate? = null): String {
        val params = buildList {
            if (!id.isNullOrBlank()) add("eventId=$id")
            if (presetDate != null) add("date=$presetDate")
        }
        return if (params.isEmpty()) "event-edit" else "event-edit?${params.joinToString("&")}"
    }

    fun prayer(id: String): String = "prayer/$id"
}
