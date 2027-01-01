package com.lichvannien.giapha.wallpaper

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.data.SettingsRepository
import com.lichvannien.giapha.notification.NotificationChannels
import kotlinx.coroutines.CancellationException
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

enum class DailyWallpaperOutcome { DONE, SKIPPED, RETRY }

/**
 * One daily refresh: renders today's calendar onto the selected template (or the saved photo
 * layout) and sets it as the lock screen. Shared by the midnight alarm receiver and the
 * WorkManager worker so both paths behave identically.
 */
object DailyWallpaperUpdater {
    /** True when the wallpaper has not been rendered yet for today. */
    fun isRefreshDue(context: Context): Boolean {
        val prefs = context.applicationContext
            .getSharedPreferences(DailyWallpaperWorker.PREFS, Context.MODE_PRIVATE)
        return WallpaperRefreshRules.isDue(
            prefs.getString(DailyWallpaperWorker.KEY_LAST_DATE, null),
            LocalDate.now(),
        )
    }

    suspend fun run(context: Context, force: Boolean): DailyWallpaperOutcome {
        val app = context.applicationContext as LichGiaApp
        val settings = app.container.settingsRepository.settings.value
        if (!settings.autoWallpaper && !force) return DailyWallpaperOutcome.SKIPPED
        val prefs = app.getSharedPreferences(DailyWallpaperWorker.PREFS, Context.MODE_PRIVATE)
        val today = LocalDate.now().toString()
        if (!force && prefs.getString(DailyWallpaperWorker.KEY_LAST_DATE, null) == today) {
            return DailyWallpaperOutcome.SKIPPED
        }
        val outcome = try {
            app.container.eventRepository.refresh()
            val result = app.container.wallpaperService.generateAndSet()
            if (!result.lockSet) {
                NotificationChannels.notifyWallpaper(app, result.message)
            }
            prefs.edit().putString(DailyWallpaperWorker.KEY_LAST_RESULT, result.message).apply()
            if (result.lockSet || result.savedUri != null) {
                prefs.edit().putString(DailyWallpaperWorker.KEY_LAST_DATE, today).apply()
                DailyWallpaperOutcome.DONE
            } else {
                DailyWallpaperOutcome.RETRY
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            DailyWallpaperOutcome.RETRY
        }
        // Records that this run actually happened, so the UI can wait for it instead of guessing.
        prefs.edit().putLong(DailyWallpaperWorker.KEY_LAST_RUN, System.currentTimeMillis()).apply()
        return outcome
    }
}

class DailyWallpaperWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val force = inputData.getBoolean(KEY_FORCE, false)
        return when (DailyWallpaperUpdater.run(applicationContext, force)) {
            DailyWallpaperOutcome.DONE, DailyWallpaperOutcome.SKIPPED -> Result.success()
            DailyWallpaperOutcome.RETRY -> Result.retry()
        }
    }

    companion object {
        const val PREFS = "daily_wallpaper"
        const val KEY_LAST_DATE = "last_date"
        const val KEY_LAST_RESULT = "last_result"
        const val KEY_LAST_RUN = "last_run"
        const val KEY_FORCE = "force"
    }
}

object WallpaperWorkScheduler {
    private const val UNIQUE_DAILY = "daily_wallpaper"
    private const val UNIQUE_NOW = "daily_wallpaper_now"

    fun sync(context: Context, enabled: Boolean) {
        val manager = WorkManager.getInstance(context)
        if (enabled) {
            val delay = delayUntilNextMidnight()
            val request = PeriodicWorkRequestBuilder<DailyWallpaperWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
                .build()
            manager.enqueueUniquePeriodicWork(
                UNIQUE_DAILY,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        } else {
            manager.cancelUniqueWork(UNIQUE_DAILY)
        }
        syncDayAlarm(context)
    }

    /**
     * Schedules or cancels the midnight alarm based on both switches: automatic wallpaper and the
     * lock-screen calendar notification share the same daily wake-up.
     */
    fun syncDayAlarm(context: Context) {
        val prefs = context.applicationContext
            .getSharedPreferences(SettingsRepository.PREFS_NAME, Context.MODE_PRIVATE)
        val autoWallpaper = prefs.getBoolean(SettingsRepository.KEY_AUTO_WALLPAPER, false)
        val lockscreenCalendar = prefs.getBoolean(SettingsRepository.KEY_LOCKSCREEN_CALENDAR, false)
        if (autoWallpaper || lockscreenCalendar) scheduleNext(context) else cancelNext(context)
    }

    /** Schedules the reliable midnight alarm that refreshes the lock screen for the new day. */
    fun scheduleNext(context: Context) {
        WallpaperDayAlarm.schedule(context)
    }

    /** Cancels the midnight alarm (also used when auto wallpaper is turned off). */
    fun cancelNext(context: Context) {
        WallpaperDayAlarm.cancel(context)
    }

    /** Refreshes right away when auto wallpaper is on and today's wallpaper has not been set yet. */
    fun catchUpIfDue(context: Context) {
        val app = context.applicationContext as? LichGiaApp ?: return
        if (!app.container.settingsRepository.settings.value.autoWallpaper) return
        scheduleNext(app)
        if (DailyWallpaperUpdater.isRefreshDue(app)) enqueueNow(app)
    }

    fun enqueueNow(context: Context, force: Boolean = false) {
        val request = OneTimeWorkRequestBuilder<DailyWallpaperWorker>()
            .setInputData(workDataOf(DailyWallpaperWorker.KEY_FORCE to force))
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_NOW,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    /** Stamp of the last run that actually rendered a wallpaper, 0 when none has run yet. */
    fun lastRunStamp(context: Context): Long =
        context.applicationContext
            .getSharedPreferences(DailyWallpaperWorker.PREFS, Context.MODE_PRIVATE)
            .getLong(DailyWallpaperWorker.KEY_LAST_RUN, 0L)

    /**
     * Waits (bounded) until a run newer than [previousStamp] finishes, so the UI can refresh real
     * state after a forced run instead of trusting a work state that may still be the old one.
     */
    suspend fun awaitRunFinished(
        context: Context,
        previousStamp: Long,
        timeoutMs: Long = 15000L,
    ): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val prefs = context.applicationContext
            .getSharedPreferences(DailyWallpaperWorker.PREFS, Context.MODE_PRIVATE)
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (prefs.getLong(DailyWallpaperWorker.KEY_LAST_RUN, 0L) != previousStamp) {
                return@withContext true
            }
            Thread.sleep(200L)
        }
        false
    }

    /** Reads the real WorkManager state of the periodic daily wallpaper work. */
    suspend fun workStatus(context: Context): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching {
            val infos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(UNIQUE_DAILY)
                .get()
            val info = infos.firstOrNull() ?: return@runCatching "Chưa lên lịch"
            when (info.state) {
                androidx.work.WorkInfo.State.ENQUEUED -> "Đã lên lịch"
                androidx.work.WorkInfo.State.RUNNING -> "Đang chạy"
                androidx.work.WorkInfo.State.BLOCKED -> "Tạm chờ điều kiện"
                androidx.work.WorkInfo.State.SUCCEEDED -> "Đã chạy"
                androidx.work.WorkInfo.State.FAILED -> "Lỗi"
                androidx.work.WorkInfo.State.CANCELLED -> "Chưa lên lịch"
            }
        }.getOrDefault("Không xác định")
    }

    private fun delayUntilNextMidnight(): Duration {
        val now = LocalDateTime.now()
        val next = LocalDateTime.of(now.toLocalDate().plusDays(1), LocalTime.MIDNIGHT)
        return Duration.between(now, next).let { if (it.isNegative) Duration.ofMinutes(1) else it }
    }
}
