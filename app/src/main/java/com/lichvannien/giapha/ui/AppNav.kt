package com.lichvannien.giapha.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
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
import com.lichvannien.giapha.R
import com.lichvannien.giapha.ui.calendar.CalendarHomeScreen
import com.lichvannien.giapha.ui.calendar.CalendarViewModel
import com.lichvannien.giapha.ui.calendar.DayDetailScreen
import com.lichvannien.giapha.ui.events.EventDetailScreen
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
import com.lichvannien.giapha.ui.settings.AppearanceScreen
import com.lichvannien.giapha.ui.settings.AutoWallpaperScreen
import com.lichvannien.giapha.ui.settings.PermissionsScreen
import com.lichvannien.giapha.ui.settings.SettingsScreen
import com.lichvannien.giapha.ui.settings.SettingsViewModel
import com.lichvannien.giapha.ui.theme.DarkSecondaryText
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.NavyBlue
import com.lichvannien.giapha.ui.wallpaper.WallpaperScreen
import com.lichvannien.giapha.ui.wallpaper.WallpaperTemplatesScreen
import com.lichvannien.giapha.ui.wallpaper.WallpaperViewModel
import java.time.LocalDate

private data class BottomDestination(
    val route: String,
    val label: String,
    val iconRes: Int,
)

private val bottomDestinations = listOf(
    BottomDestination(Routes.Calendar, "Lịch", R.drawable.ic_tab_calendar),
    BottomDestination(Routes.Family, "Gia phả", R.drawable.ic_tab_family),
    BottomDestination(Routes.Events, "Sự kiện", R.drawable.ic_tab_events),
    BottomDestination(Routes.Prayers, "Văn khấn", R.drawable.ic_tab_prayers),
    BottomDestination(Routes.Settings, "Cài đặt", R.drawable.ic_tab_settings),
)

@Composable
fun AppNavHost(
    container: AppContainer,
    startDestination: String = Routes.Calendar,
    deepLinkRoute: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val factory = remember(container) {
        AppViewModelFactory(container, context.applicationContext)
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val darkTheme = LocalDarkTheme.current
    var familyTreeRequest by remember { mutableStateOf(0) }

    LaunchedEffect(deepLinkRoute) {
        val route = deepLinkRoute ?: return@LaunchedEffect
        navController.navigate(route) { launchSingleTop = true }
        onDeepLinkConsumed()
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (!darkTheme) {
            Image(
                painter = painterResource(R.drawable.paper_background),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        }
        Scaffold(
            containerColor = Color.Transparent,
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
                        onOpenEvents = { navigateTab(Routes.Events) },
                        onOpenEvent = { id -> navController.navigate(Routes.event(id)) },
                        openTreeRequest = familyTreeRequest,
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
                        onViewInTree = {
                            familyTreeRequest += 1
                            navController.popBackStack()
                        },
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
                        onOpenEvent = { id -> navController.navigate(Routes.event(id)) },
                        onAdd = { navController.navigate(Routes.eventEdit()) },
                    )
                }

                composable(
                    route = Routes.EventDetail,
                    arguments = listOf(navArgument("eventId") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("eventId").orEmpty()
                    val vm: EventsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                    EventDetailScreen(
                        eventId = id,
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        onEdit = { eventId -> navController.navigate(Routes.eventEdit(id = eventId)) },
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
                        onBack = null,
                        onOpenWallpaper = { navController.navigate(Routes.Wallpaper) },
                        onOpenTemplates = { navController.navigate(Routes.WallpaperTemplates) },
                        onOpenAutoWallpaper = { navController.navigate(Routes.SettingsAutoWallpaper) },
                        onOpenAppearance = { navController.navigate(Routes.SettingsAppearance) },
                        onOpenPermissions = { navController.navigate(Routes.SettingsPermissions) },
                    )
                }

                composable(Routes.SettingsAppearance) { entry ->
                    val vm: SettingsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                    AppearanceScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(Routes.SettingsPermissions) {
                    PermissionsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenEvents = { navigateTab(Routes.Events) },
                    )
                }

                composable(Routes.SettingsAutoWallpaper) { entry ->
                    val vm: SettingsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                    AutoWallpaperScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        onOpenTemplates = { navController.navigate(Routes.WallpaperTemplates) },
                        onOpenPreview = { navController.navigate(Routes.Wallpaper) },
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
                        onOpenTemplates = { navController.navigate(Routes.WallpaperTemplates) },
                        onOpenAutoSettings = { navController.navigate(Routes.SettingsAutoWallpaper) },
                    )
                }

                composable(Routes.WallpaperTemplates) { entry ->
                    val vm: WallpaperViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                    WallpaperTemplatesScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
) {
    val dark = LocalDarkTheme.current
    val inactiveTint = if (dark) DarkSecondaryText else NavyBlue
    Surface(
        color = if (dark) MaterialTheme.colorScheme.surface
        else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth().height(66.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                bottomDestinations.forEach { destination ->
                    val selected = currentRoute == destination.route
                    val tint = if (selected) MaterialTheme.colorScheme.primary else inactiveTint
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelect(destination.route) }
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(destination.iconRes),
                            contentDescription = destination.label,
                            tint = tint,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
