package com.lichvannien.giapha

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.ui.AppNavHost
import com.lichvannien.giapha.ui.Routes
import com.lichvannien.giapha.ui.theme.LichGiaTheme

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as LichGiaApp).container
        requestNotificationPermissionIfNeeded()
        requestLegacyStoragePermissionIfNeeded()

        val openWallpaper = intent?.getBooleanExtra("openWallpaper", false) == true
        val openEvent = intent?.getStringExtra("eventId") != null
        val startDestination = when {
            openWallpaper -> Routes.Wallpaper
            openEvent -> Routes.Events
            else -> Routes.Calendar
        }

        setContent {
            val settings by container.settingsRepository.settings.collectAsStateWithLifecycle()
            LichGiaTheme(themeMode = settings.themeMode) {
                AppNavHost(container = container, startDestination = startDestination)
            }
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
}
