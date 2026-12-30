package com.lichvannien.giapha.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lichvannien.giapha.AppContainer
import com.lichvannien.giapha.ui.calendar.CalendarHomeScreen
import com.lichvannien.giapha.ui.calendar.CalendarViewModel
import com.lichvannien.giapha.ui.calendar.DayDetailScreen
import com.lichvannien.giapha.ui.events.EventEditorScreen
import com.lichvannien.giapha.ui.events.EventsScreen
import com.lichvannien.giapha.ui.events.EventsViewModel
import com.lichvannien.giapha.ui.family.FamilyTreeScreen
import com.lichvannien.giapha.ui.family.FamilyViewModel
import com.lichvannien.giapha.ui.family.MemberDetailScreen
import com.lichvannien.giapha.ui.family.MemberEditorScreen
import com.lichvannien.giapha.ui.prayers.PrayerDetailScreen
import com.lichvannien.giapha.ui.prayers.PrayerListScreen
import com.lichvannien.giapha.ui.prayers.PrayerViewModel
import com.lichvannien.giapha.ui.settings.SettingsScreen
import com.lichvannien.giapha.ui.settings.SettingsViewModel
import com.lichvannien.giapha.ui.wallpaper.WallpaperScreen
import com.lichvannien.giapha.ui.wallpaper.WallpaperViewModel
import java.time.LocalDate

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val bottomDestinations = listOf(
    BottomDestination(Routes.Calendar, "Lịch", Icons.Outlined.CalendarMonth),
    BottomDestination(Routes.Family, "Gia phả", Icons.Outlined.AccountTree),
    BottomDestination(Routes.Events, "Sự kiện", Icons.Outlined.Event),
    BottomDestination(Routes.Prayers, "Văn khấn", Icons.Outlined.MenuBook),
)

@Composable
fun AppNavHost(
    container: AppContainer,
    startDestination: String = Routes.Calendar,
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val factory = remember(container) {
        AppViewModelFactory(container, context.applicationContext)
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentRoute != null && currentRoute in Routes.mainRoutes) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onSelect = ::navigateTab,
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Routes.Calendar) { entry ->
                val vm: CalendarViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                CalendarHomeScreen(
                    viewModel = vm,
                    onOpenDay = { date -> navController.navigate(Routes.day(date)) },
                    onOpenSettings = { navController.navigate(Routes.Settings) },
                    onOpenWallpaper = { navController.navigate(Routes.Wallpaper) },
                    onOpenPrayers = { navigateTab(Routes.Prayers) },
                    onAddEvent = { date -> navController.navigate(Routes.eventEdit(presetDate = date)) },
                    onOpenEvents = { navigateTab(Routes.Events) },
                )
            }

            composable(
                route = Routes.Day,
                arguments = listOf(navArgument("date") { type = NavType.StringType }),
            ) { entry ->
                val date = entry.arguments?.getString("date")?.let { LocalDate.parse(it) } ?: LocalDate.now()
                val vm: CalendarViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                DayDetailScreen(
                    initialDate = date,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onAddEvent = { selected -> navController.navigate(Routes.eventEdit(presetDate = selected)) },
                    onEditEvent = { id -> navController.navigate(Routes.eventEdit(id = id)) },
                    onOpenPrayer = { id -> navController.navigate(Routes.prayer(id)) },
                )
            }

            composable(Routes.Family) { entry ->
                val vm: FamilyViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                FamilyTreeScreen(
                    viewModel = vm,
                    onOpenMember = { id -> navController.navigate(Routes.member(id)) },
                    onAdd = { navController.navigate(Routes.memberEdit()) },
                )
            }

            composable(
                route = Routes.Member,
                arguments = listOf(navArgument("memberId") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("memberId").orEmpty()
                val vm: FamilyViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                MemberDetailScreen(
                    memberId = id,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.memberEdit(id)) },
                    onOpenMember = { otherId -> navController.navigate(Routes.member(otherId)) },
                )
            }

            composable(
                route = Routes.MemberEdit,
                arguments = listOf(navArgument("memberId") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("memberId")?.takeUnless { it == "new" }
                val vm: FamilyViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                MemberEditorScreen(
                    memberId = id,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.Events) { entry ->
                val vm: EventsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                EventsScreen(
                    viewModel = vm,
                    onEdit = { id -> navController.navigate(Routes.eventEdit(id = id)) },
                    onAdd = { navController.navigate(Routes.eventEdit()) },
                )
            }

            composable(
                route = Routes.EventEdit,
                arguments = listOf(
                    navArgument("eventId") { type = NavType.StringType; defaultValue = "" },
                    navArgument("date") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val id = entry.arguments?.getString("eventId")?.takeIf { it.isNotBlank() }
                val presetDate = entry.arguments?.getString("date")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                val vm: EventsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                EventEditorScreen(
                    eventId = id,
                    presetDate = presetDate,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.Prayers) { entry ->
                val vm: PrayerViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                PrayerListScreen(
                    viewModel = vm,
                    onOpenPrayer = { id -> navController.navigate(Routes.prayer(id)) },
                )
            }

            composable(
                route = Routes.PrayerDetail,
                arguments = listOf(navArgument("prayerId") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("prayerId").orEmpty()
                val vm: PrayerViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                PrayerDetailScreen(
                    prayerId = id,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.Settings) { entry ->
                val vm: SettingsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                SettingsScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenWallpaper = { navController.navigate(Routes.Wallpaper) },
                )
            }

            composable(Routes.Wallpaper) { entry ->
                val vm: WallpaperViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                WallpaperScreen(
                    viewModel = vm,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Routes.Calendar) { launchSingleTop = true }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        bottomDestinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onSelect(destination.route) },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
                alwaysShowLabel = true,
            )
        }
    }
}
