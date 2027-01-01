package com.lichvannien.giapha.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.MainActivity
import com.lichvannien.giapha.R
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.calendar.LockscreenOptions
import com.lichvannien.giapha.core.calendar.LockscreenText
import com.lichvannien.giapha.core.calendar.LockscreenTexts
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.UpcomingCandidate
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.SettingsRepository
import com.lichviet.offline.data.AnniversaryItem
import com.lichviet.offline.data.GiaPhaHelpers
import com.lichviet.offline.data.JsonFileStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Calendar

/**
 * Ongoing, silent, public notification that puts today's calendar and the next countdown on the
 * lock screen without changing the wallpaper. Mirrors the Lich Viet Offline approach: the night
 * alarm, boot and unlock refresh it, and tapping it opens the app.
 */
object LockscreenCalendar {
    const val PREFS = SettingsRepository.PREFS_NAME
    const val KEY_ENABLED = SettingsRepository.KEY_LOCKSCREEN_CALENDAR
    const val CHANNEL_ID = "lockscreen_calendar"
    const val NOTIFICATION_ID = 9002
    private const val ITEMS_FILE = "lv_anniversary_book_v1.json"
    private const val UPSTREAM_PREFS = "lichviet_offline_prefs"
    private val EXCLUDED_IDS = setOf("gio-gia-tien-mau", "gio-to-hung-vuong", "le-vu-lan-bao-hieu")

    fun isEnabled(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, false)

    fun optionsFromPrefs(context: Context): LockscreenOptions {
        val prefs = context.applicationContext
            .getSharedPreferences(SettingsRepository.PREFS_NAME, Context.MODE_PRIVATE)
        return LockscreenOptions(
            showLunar = prefs.getBoolean(SettingsRepository.KEY_LOCKSCREEN_SHOW_LUNAR, true),
            showCountdown = prefs.getBoolean(SettingsRepository.KEY_LOCKSCREEN_SHOW_COUNTDOWN, true),
            showLeap = prefs.getBoolean(SettingsRepository.KEY_LOCKSCREEN_SHOW_LEAP, true),
        )
    }

    /** Today's bar content for the in-app preview, using the chosen visibility options. */
    suspend fun textsForToday(context: Context, options: LockscreenOptions): LockscreenTexts =
        withContext(Dispatchers.IO) {
            val today = LocalDate.now()
            val provider = DayInfoProvider()
            val dayInfo = provider.dayInfo(today)
            val upcoming = LockscreenText.pickNearest(gatherCandidates(context, today, provider))
            LockscreenText.build(dayInfo, upcoming, options)
        }

    fun canPost(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Lịch trên màn hình khóa",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Thanh lịch Âm Dương cố định trên màn hình khóa, im lặng và không tốn pin"
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    /** Persists the switch and posts or removes the notification right away. */
    suspend fun setEnabled(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
        if (enabled) update(context) else cancel(context)
    }

    suspend fun refreshIfEnabled(context: Context, force: Boolean = false) {
        if (isEnabled(context) || force) update(context)
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
    }

    suspend fun update(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        if (!isEnabled(appContext)) {
            cancel(appContext)
            return@withContext
        }
        ensureChannel(appContext)
        if (!NotificationManagerCompat.from(appContext).areNotificationsEnabled()) return@withContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) return@withContext

        val options = optionsFromPrefs(appContext)
        val texts = textsForToday(appContext, options)

        val views = RemoteViews(appContext.packageName, R.layout.notif_lockscreen_calendar).apply {
            setTextViewText(R.id.ls_weekday, texts.weekday)
            setTextViewText(R.id.ls_solar_date, texts.solarShort)
            setTextViewText(R.id.ls_lunar_line, texts.lunarLine)
            setViewVisibility(R.id.ls_lunar_line, if (texts.lunarLine.isBlank()) View.GONE else View.VISIBLE)
            setTextViewText(R.id.ls_countdown_line, texts.countdownLine)
            setViewVisibility(
                R.id.ls_countdown_line,
                if (texts.countdownLine.isBlank()) View.GONE else View.VISIBLE,
            )
        }
        val contentText = listOf(texts.lunarLine, texts.countdownLine)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = PendingIntent.getActivity(
            appContext,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${texts.weekday} ${texts.solarShort}")
            .setContentText(contentText)
            .setCustomContentView(views)
            .setCustomBigContentView(views)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
    }

    private suspend fun gatherCandidates(
        context: Context,
        today: LocalDate,
        provider: DayInfoProvider,
    ): List<UpcomingCandidate> {
        val candidates = ArrayList<UpcomingCandidate>()
        val app = context.applicationContext as? LichGiaApp

        // User events (lunar or solar, one-time or yearly).
        if (app != null) {
            runCatching { app.container.eventRepository.refresh() }
            for (event in app.container.eventRepository.events.value) {
                val next = EventSchedule.nextOccurrence(event, today) ?: continue
                val days = ChronoUnit.DAYS.between(today, next).toInt()
                if (days in 0..LockscreenText.MAX_COUNTDOWN_DAYS) {
                    candidates.add(UpcomingCandidate(days, 0, event.title))
                }
            }
        }

        // Family anniversaries stored by the imported Gia Tiên book.
        for (item in loadAnniversaries(context)) {
            if (item.id in EXCLUDED_IDS || item.lunarDay < 1 || item.lunarMonth < 1) continue
            val occurrence = runCatching { GiaPhaHelpers.resolveOccurrence(item, Calendar.getInstance()) }
                .getOrNull() ?: continue
            if (occurrence.daysRemaining in 0..LockscreenText.MAX_COUNTDOWN_DAYS) {
                val title = item.title.ifBlank { "Ngày Giỗ Gia Tiên" }
                candidates.add(UpcomingCandidate(occurrence.daysRemaining, 0, title))
            }
        }

        // Public holidays.
        for (occurrence in provider.upcomingHolidays(today, 12)) {
            val days = ChronoUnit.DAYS.between(today, occurrence.date).toInt()
            if (days in 0..LockscreenText.MAX_COUNTDOWN_DAYS) {
                candidates.add(UpcomingCandidate(days, 1, occurrence.holiday.name))
            }
        }

        // Nearest Mùng 1 or Rằm (always within ~15 days), matching the upstream countdown choice.
        var ram: UpcomingCandidate? = null
        var mungMot: UpcomingCandidate? = null
        for (offset in 0..16) {
            val lunar = LunarCalendar.solarToLunar(today.plusDays(offset.toLong()))
            if (lunar.day == 15 && ram == null) {
                ram = UpcomingCandidate(offset, 3, "Rằm tháng ${lunar.month} Âm lịch")
            }
            if (lunar.day == 1 && mungMot == null) {
                mungMot = UpcomingCandidate(offset, 3, "Mùng 1 tháng ${lunar.month} Âm lịch")
            }
            if (ram != null && mungMot != null) break
        }
        ram?.let(candidates::add)
        mungMot?.let(candidates::add)
        return candidates
    }

    private fun loadAnniversaries(context: Context): List<AnniversaryItem> {
        val raw = runCatching {
            JsonFileStore(context.filesDir).read(ITEMS_FILE)
                ?: context.getSharedPreferences(UPSTREAM_PREFS, Context.MODE_PRIVATE)
                    .getString(ITEMS_FILE, null)
        }.getOrNull() ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                runCatching {
                    array.optJSONObject(index)?.let { AnniversaryItem.fromJson(it) }
                }.getOrNull()
            }
        }.getOrDefault(emptyList())
    }
}
