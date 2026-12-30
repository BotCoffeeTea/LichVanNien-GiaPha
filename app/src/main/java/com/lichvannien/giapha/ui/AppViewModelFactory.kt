package com.lichvannien.giapha.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lichvannien.giapha.AppContainer
import com.lichvannien.giapha.ui.calendar.CalendarViewModel
import com.lichvannien.giapha.ui.events.EventsViewModel
import com.lichvannien.giapha.ui.family.FamilyViewModel
import com.lichvannien.giapha.ui.prayers.PrayerViewModel
import com.lichvannien.giapha.ui.settings.SettingsViewModel
import com.lichvannien.giapha.ui.wallpaper.WallpaperViewModel

class AppViewModelFactory(
    private val container: AppContainer,
    private val context: Context,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(CalendarViewModel::class.java) ->
            CalendarViewModel(container.dayInfoProvider, container.eventRepository) as T

        modelClass.isAssignableFrom(EventsViewModel::class.java) ->
            EventsViewModel(container.eventRepository, container.reminderScheduler) as T

        modelClass.isAssignableFrom(FamilyViewModel::class.java) ->
            FamilyViewModel(container.familyRepository, container.eventRepository) as T

        modelClass.isAssignableFrom(PrayerViewModel::class.java) ->
            PrayerViewModel(container.prayerRepository) as T

        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(container.settingsRepository, context) as T

        modelClass.isAssignableFrom(WallpaperViewModel::class.java) ->
            WallpaperViewModel(
                container.wallpaperService,
                container.eventRepository,
                container.settingsRepository,
                context,
            ) as T

        else -> error("Unknown ViewModel ${modelClass.name}")
    }
}
