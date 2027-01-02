package com.lichvannien.giapha.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lichvannien.giapha.AppContainer
import com.lichvannien.giapha.ui.calendar.CalendarViewModel
import com.lichvannien.giapha.ui.events.EventsViewModel
import com.lichvannien.giapha.ui.settings.SettingsViewModel
import com.lichvannien.giapha.ui.wallpaper.WallpaperViewModel

class AppViewModelFactory(
    private val container: AppContainer,
    private val app: Application,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(CalendarViewModel::class.java) ->
            CalendarViewModel(
                container.dayInfoProvider,
                container.eventRepository,
                container.gioBookRepository,
            ) as T

        modelClass.isAssignableFrom(EventsViewModel::class.java) ->
            EventsViewModel(
                container.eventRepository,
                container.reminderScheduler,
                app,
                container.gioBookRepository,
            ) as T

        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(container.settingsRepository, container.eventRepository, app) as T

        modelClass.isAssignableFrom(WallpaperViewModel::class.java) ->
            WallpaperViewModel(
                container.wallpaperService,
                container.eventRepository,
                container.settingsRepository,
                app,
            ) as T

        else -> error("Unknown ViewModel ${modelClass.name}")
    }
}
