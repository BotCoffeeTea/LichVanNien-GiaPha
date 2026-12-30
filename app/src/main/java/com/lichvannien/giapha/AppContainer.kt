package com.lichvannien.giapha

import android.content.Context
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.FamilyRepository
import com.lichvannien.giapha.data.PrayerRepository
import com.lichvannien.giapha.data.SettingsRepository
import com.lichvannien.giapha.notification.ReminderScheduler
import com.lichvannien.giapha.wallpaper.WallpaperService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val scope = CoroutineScope(SupervisorJob())
    val dayInfoProvider = DayInfoProvider()
    val familyRepository = FamilyRepository(appContext, scope)
    val eventRepository = EventRepository(appContext, scope)
    val prayerRepository = PrayerRepository(appContext, scope)
    val settingsRepository = SettingsRepository(appContext)
    val reminderScheduler = ReminderScheduler(appContext, eventRepository)
    val wallpaperService = WallpaperService(appContext, eventRepository, settingsRepository)

    init {
        scope.launch {
            eventRepository.refresh()
            reminderScheduler.scheduleAll(eventRepository.events.value)
        }
    }
}
