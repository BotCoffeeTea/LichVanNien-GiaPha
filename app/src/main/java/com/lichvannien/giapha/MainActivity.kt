package com.lichvannien.giapha

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.notification.LockscreenCalendar
import com.lichvannien.giapha.ui.AppNavHost
import com.lichvannien.giapha.ui.Routes
import com.lichvannien.giapha.ui.theme.LichGiaTheme
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        // Post the lock-screen calendar bar as soon as the permission is granted.
        (application as? LichGiaApp)?.let { refreshLockscreenCalendar(it) }
    }
    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    private val pendingRoute = mutableStateOf<String?>(null)
    private val userPresentReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_USER_PRESENT) return
            val app = this@MainActivity.application as LichGiaApp
            WallpaperWorkScheduler.catchUpIfDue(app)
            WallpaperWorkScheduler.syncDayAlarm(app)
            this@MainActivity.refreshLockscreenCalendar(app)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as LichGiaApp).container
        requestNotificationPermissionIfNeeded()
        requestLegacyStoragePermissionIfNeeded()

        pendingRoute.value = routeFromIntent(intent)
        registerUserPresentReceiver()

        setContent {
            val settings by container.settingsRepository.settings.collectAsStateWithLifecycle()
            LichGiaTheme(themeMode = settings.themeMode) {
                AppNavHost(
                    container = container,
                    deepLinkRoute = pendingRoute.value,
                    onDeepLinkConsumed = { pendingRoute.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routeFromIntent(intent)?.let { pendingRoute.value = it }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(userPresentReceiver) }
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        // Catches a missed midnight refresh when the app comes back to the foreground later that day.
        WallpaperWorkScheduler.catchUpIfDue(this)
        WallpaperWorkScheduler.syncDayAlarm(this)
        refreshLockscreenCalendar(application as LichGiaApp)
    }

    private fun refreshLockscreenCalendar(app: LichGiaApp) {
        app.container.scope.launch(Dispatchers.IO) { LockscreenCalendar.refreshIfEnabled(app) }
    }

    /**
     * Registered for the activity's lifetime (not only while visible) so unlocking the phone while
     * the app sits in the background still refreshes the lock screen.
     */
    private fun registerUserPresentReceiver() {
        runCatching {
            ContextCompat.registerReceiver(
                this,
                userPresentReceiver,
                IntentFilter(Intent.ACTION_USER_PRESENT),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }
    }

    /**
     * Notification and widget taps carry a request to open the calendar, a day, a month, an event
     * or the Gia Tiên tab. The extras are consumed so a configuration change does not repeat it.
     */
    private fun routeFromIntent(intent: Intent?): String? {
        if (intent == null) return null
        val openCalendar = intent.getBooleanExtra(EXTRA_OPEN_CALENDAR, false)
        val openDate = intent.getStringExtra(EXTRA_OPEN_DATE)
        val openMonth = intent.getStringExtra(EXTRA_OPEN_MONTH)
        val openWallpaper = intent.getBooleanExtra(EXTRA_OPEN_WALLPAPER, false)
        val openFamily = intent.getBooleanExtra(EXTRA_OPEN_FAMILY, false)
        val eventId = intent.getStringExtra(EXTRA_EVENT_ID)
        intent.removeExtra(EXTRA_OPEN_CALENDAR)
        intent.removeExtra(EXTRA_OPEN_DATE)
        intent.removeExtra(EXTRA_OPEN_MONTH)
        intent.removeExtra(EXTRA_OPEN_WALLPAPER)
        intent.removeExtra(EXTRA_OPEN_FAMILY)
        intent.removeExtra(EXTRA_EVENT_ID)
        return when {
            openCalendar -> Routes.Calendar
            !openDate.isNullOrBlank() -> runCatching { Routes.day(LocalDate.parse(openDate)) }
                .getOrNull() ?: Routes.Calendar
            !openMonth.isNullOrBlank() -> runCatching { Routes.monthObservances(YearMonth.parse(openMonth)) }
                .getOrNull() ?: Routes.Calendar
            openWallpaper -> Routes.Wallpaper
            openFamily -> Routes.Family
            !eventId.isNullOrBlank() -> Routes.event(eventId)
            else -> null
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun requestLegacyStoragePermissionIfNeeded() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    companion object {
        const val EXTRA_OPEN_CALENDAR = "openCalendar"
        const val EXTRA_OPEN_DATE = "openDate"
        const val EXTRA_OPEN_MONTH = "openMonth"
        const val EXTRA_OPEN_WALLPAPER = "openWallpaper"
        const val EXTRA_OPEN_FAMILY = "openFamily"
        const val EXTRA_EVENT_ID = "eventId"
    }
}
