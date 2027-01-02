package com.lichvannien.giapha.ui

import android.app.Application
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.lifecycle.ViewModelStoreOwner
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
import com.lichvannien.giapha.ui.calendar.MonthObservancesScreen
import com.lichvannien.giapha.ui.events.EventDetailScreen
import com.lichvannien.giapha.ui.events.EventEditorScreen
import com.lichvannien.giapha.ui.events.EventsScreen
import com.lichvannien.giapha.ui.events.EventsViewModel
import com.lichvannien.giapha.ui.settings.AppearanceScreen
import com.lichvannien.giapha.ui.settings.AutoWallpaperScreen
import com.lichvannien.giapha.ui.settings.PermissionsScreen
import com.lichvannien.giapha.ui.settings.SettingsScreen
import com.lichvannien.giapha.ui.settings.SettingsViewModel
import com.lichvannien.giapha.ui.theme.DarkSecondaryText
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.NavyBlue
import com.lichvannien.giapha.ui.theme.findActivity
import com.lichvannien.giapha.ui.upstream.UpstreamDetailScreen
import com.lichvannien.giapha.ui.upstream.UpstreamGiaTienTab
import com.lichvannien.giapha.ui.upstream.UpstreamMissing
import com.lichvannien.giapha.ui.upstream.UpstreamVanKhanTab
import com.lichvannien.giapha.ui.wallpaper.WallpaperScreen
import com.lichvannien.giapha.ui.wallpaper.WallpaperTemplatesScreen
import com.lichvannien.giapha.ui.wallpaper.WallpaperViewModel
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.ContentRepository
import com.lichvannien.giapha.ui.ProfileScreen
import com.lichvannien.giapha.ui.giatien.MemberDetailScreen
import com.lichvannien.giapha.ui.giatien.MemberFormScreen
import com.lichvannien.giapha.ui.giatien.TranhPhaDoScreen
import com.lichvannien.giapha.ui.vankhan.ClassicalDetailScreen
import com.lichvannien.giapha.ui.vankhan.GuideDetailScreen
import com.lichvannien.giapha.ui.vankhan.ModernPrayerScreen
import java.time.LocalDate
import java.time.YearMonth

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
        AppViewModelFactory(container, context.applicationContext as Application)
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val darkTheme = LocalDarkTheme.current
    var vanKhanSubTab by rememberSaveable { mutableStateOf(0) }
    var giaTienSubTab by rememberSaveable { mutableStateOf(0) }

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
                        onOpenMonthObservances = { month ->
                            navController.navigate(Routes.monthObservances(month))
                        },
                        onOpenWallpaper = { navController.navigate(Routes.Wallpaper) },
                        onOpenPrayers = { navigateTab(Routes.Prayers) },
                        onAddEvent = { date -> navController.navigate(Routes.eventEdit(presetDate = date)) },
                        onOpenEvents = { navigateTab(Routes.Events) },
                    )
                }

                composable(
                    route = Routes.MonthObservances,
                    arguments = listOf(
                        navArgument("year") { type = NavType.IntType },
                        navArgument("month") { type = NavType.IntType },
                    ),
                ) { entry ->
                    val year = entry.arguments?.getInt("year") ?: YearMonth.now().year
                    val month = entry.arguments?.getInt("month") ?: YearMonth.now().monthValue
                    val initialMonth = runCatching { YearMonth.of(year, month) }.getOrElse { YearMonth.now() }
                    val vm: CalendarViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                    MonthObservancesScreen(
                        initialMonth = initialMonth,
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        onOpenDay = { date -> navController.navigate(Routes.day(date)) },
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
                        onOpenPrayer = { suggestionId ->
                            navController.navigate(
                                Routes.giaTienPrayer(modernPrayerForSuggestion(suggestionId)),
                            )
                        },
                    )
                }

                composable(Routes.Family) { entry ->
                    val legacyVm = rememberLegacyViewModel()
                    val eventsVm: EventsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                    UpstreamGiaTienTab(
                        vm = legacyVm,
                        subTab = giaTienSubTab,
                        onSubTabChange = { giaTienSubTab = it },
                        onOpenModernPrayer = { prayerId, ancestor ->
                            vanKhanSubTab = 0
                            navController.navigate(Routes.giaTienPrayer(prayerId, ancestor))
                        },
                        onOpenMemberDetail = { id -> navController.navigate(Routes.giaTienMember(id)) },
                        onOpenMemberForm = { memberId, parentId, spouseOfId, addAncestor ->
                            navController.navigate(
                                Routes.giaTienMemberForm(memberId, parentId, spouseOfId, addAncestor),
                            )
                        },
                        onOpenTranh = { navController.navigate(Routes.GiaTienTranh) },
                        onOpenProfile = { navController.navigate(Routes.GiaTienProfile) },
                        onCreateGiReminder = { id, title, ancestorName, lunarDay, lunarMonth, onResult ->
                            eventsVm.saveBookGiReminder(
                                entryId = id,
                                entryTitle = title,
                                ancestorName = ancestorName,
                                lunarDay = lunarDay,
                                lunarMonth = lunarMonth,
                                onResult = onResult,
                            )
                        },
                    )
                }

                composable(
                    route = Routes.GiaTienMember,
                    arguments = listOf(navArgument("memberId") { type = NavType.StringType }),
                ) { entry ->
                    val memberId = entry.arguments?.getString("memberId").orEmpty()
                    val legacyVm = rememberLegacyViewModel()
                    val eventsVm: EventsViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
                    UpstreamDetailScreen {
                        MemberDetailScreen(
                            vm = legacyVm,
                            memberId = memberId,
                            onBack = { navController.popBackStack() },
                            onOpenPrayer = { prayerId, ancestor ->
                                vanKhanSubTab = 0
                                navController.navigate(Routes.giaTienPrayer(prayerId, ancestor))
                            },
                            onEdit = { id -> navController.navigate(Routes.giaTienMemberForm(memberId = id)) },
                            onAddMember = { parentId, spouseOfId ->
                                navController.navigate(
                                    Routes.giaTienMemberForm(parentId = parentId, spouseOfId = spouseOfId),
                                )
                            },
                            onOpenTranh = { navController.navigate(Routes.GiaTienTranh) },
                            onCreateGiReminder = { id, name, lunarDay, lunarMonth, leadDays, onResult ->
                                eventsVm.saveGiReminder(
                                    memberId = id,
                                    memberName = name,
                                    lunarDay = lunarDay,
                                    lunarMonth = lunarMonth,
                                    leadDays = leadDays,
                                    onResult = onResult,
                                )
                            },
                            onCreateBirthdayReminder = { id, name, birthDay, birthMonth, birthYear, onResult ->
                                eventsVm.saveBirthdayReminder(
                                    memberId = id,
                                    memberName = name,
                                    birthDay = birthDay,
                                    birthMonth = birthMonth,
                                    birthYear = birthYear,
                                    onResult = onResult,
                                )
                            },
                        )
                    }
                }

                composable(
                    route = Routes.GiaTienMemberForm,
                    arguments = listOf(
                        navArgument("memberId") { type = NavType.StringType; defaultValue = "" },
                        navArgument("parentId") { type = NavType.StringType; defaultValue = "" },
                        navArgument("spouseOfId") { type = NavType.StringType; defaultValue = "" },
                        navArgument("addAncestor") { type = NavType.StringType; defaultValue = "false" },
                    ),
                ) { entry ->
                    val memberId = entry.arguments?.getString("memberId")?.takeIf { it.isNotBlank() }
                    val parentId = entry.arguments?.getString("parentId")?.takeIf { it.isNotBlank() }
                    val spouseOfId = entry.arguments?.getString("spouseOfId")?.takeIf { it.isNotBlank() }
                    val addAncestor = entry.arguments?.getString("addAncestor") == "true"
                    val legacyVm = rememberLegacyViewModel()
                    UpstreamDetailScreen {
                        MemberFormScreen(
                            vm = legacyVm,
                            memberId = memberId,
                            parentId = parentId,
                            spouseOfId = spouseOfId,
                            addAncestor = addAncestor,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

                composable(Routes.GiaTienTranh) {
                    val legacyVm = rememberLegacyViewModel()
                    UpstreamDetailScreen {
                        TranhPhaDoScreen(vm = legacyVm, onBack = { navController.popBackStack() })
                    }
                }

                composable(Routes.GiaTienProfile) {
                    val legacyVm = rememberLegacyViewModel()
                    UpstreamDetailScreen {
                        ProfileScreen(vm = legacyVm, onBack = { navController.popBackStack() })
                    }
                }

                composable(
                    route = Routes.GiaTienPrayer,
                    arguments = listOf(
                        navArgument("prayerId") { type = NavType.StringType },
                        navArgument("ancestor") { type = NavType.StringType; defaultValue = "" },
                    ),
                ) { entry ->
                    val prayerId = entry.arguments?.getString("prayerId").orEmpty()
                    val ancestor = entry.arguments?.getString("ancestor").orEmpty()
                    val legacyVm = rememberLegacyViewModel()
                    val prayer = remember(prayerId) {
                        ContentRepository.modernPrayers.firstOrNull { it.id == prayerId }
                    }
                    UpstreamDetailScreen {
                        if (prayer != null) {
                            ModernPrayerScreen(
                                vm = legacyVm,
                                prayer = prayer,
                                ancestor = ancestor,
                                onBack = { navController.popBackStack() },
                            )
                        } else {
                            UpstreamMissing(
                                title = "Sớ Khấn",
                                message = "Không tìm thấy bài văn khấn này.",
                            ) { navController.popBackStack() }
                        }
                    }
                }

                composable(
                    route = Routes.GiaTienClassical,
                    arguments = listOf(navArgument("prayerId") { type = NavType.IntType }),
                ) { entry ->
                    val id = entry.arguments?.getInt("prayerId") ?: 0
                    val legacyVm = rememberLegacyViewModel()
                    val prayer = remember(id) {
                        ContentRepository.classicalPrayers.firstOrNull { it.id == id }
                    }
                    UpstreamDetailScreen {
                        if (prayer != null) {
                            ClassicalDetailScreen(
                                vm = legacyVm,
                                prayer = prayer,
                                onBack = { navController.popBackStack() },
                            )
                        } else {
                            UpstreamMissing(
                                title = "Văn khấn cổ",
                                message = "Không tìm thấy bài văn khấn này.",
                            ) { navController.popBackStack() }
                        }
                    }
                }

                composable(
                    route = Routes.GiaTienGuide,
                    arguments = listOf(
                        navArgument("groupId") { type = NavType.StringType },
                        navArgument("index") { type = NavType.IntType },
                    ),
                ) { entry ->
                    val groupId = entry.arguments?.getString("groupId").orEmpty()
                    val index = entry.arguments?.getInt("index") ?: 0
                    val legacyVm = rememberLegacyViewModel()
                    val group = remember(groupId) {
                        ContentRepository.guideGroups.firstOrNull { it.id == groupId }
                    }
                    val article = group?.articles?.getOrNull(index)
                    UpstreamDetailScreen {
                        if (group != null && article != null) {
                            GuideDetailScreen(
                                vm = legacyVm,
                                group = group,
                                article = article,
                                onBack = { navController.popBackStack() },
                            )
                        } else {
                            UpstreamMissing(
                                title = "Phong tục",
                                message = "Không tìm thấy bài hướng dẫn này.",
                            ) { navController.popBackStack() }
                        }
                    }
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

                composable(Routes.Prayers) {
                    val legacyVm = rememberLegacyViewModel()
                    UpstreamVanKhanTab(
                        vm = legacyVm,
                        subTab = vanKhanSubTab,
                        onSubTabChange = { vanKhanSubTab = it },
                        onOpenModernPrayer = { prayerId, ancestor ->
                            navController.navigate(Routes.giaTienPrayer(prayerId, ancestor))
                        },
                        onOpenClassical = { id ->
                            navController.navigate(Routes.giaTienClassical(id))
                        },
                        onOpenGuide = { groupId, index ->
                            navController.navigate(Routes.giaTienGuide(groupId, index))
                        },
                        onOpenProfile = { navController.navigate(Routes.GiaTienProfile) },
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

/** Maps the calendar's daily prayer suggestion to a modern prayer of the imported library. */
private fun modernPrayerForSuggestion(suggestionId: String): String = when (suggestionId) {
    "tet-nguyen-dan", "ong-cong-ong-tao" -> "khan-giao-thua-tet"
    "mung-mot", "ram-thang-gieng", "ram" -> "khan-ram-mung-1"
    "vu-lan" -> "khan-le-tiet-trong-nam"
    else -> "khan-cung-gio"
}

/**
 * The imported Văn Khấn / Gia Tiên view model is created only when one of their screens opens and
 * is shared through the activity store, so app launch does not parse their content assets.
 */
@Composable
private fun rememberLegacyViewModel(): AppViewModel {
    val context = LocalContext.current
    val owner = remember(context) { context.findActivity() as? ViewModelStoreOwner }
    return if (owner != null) {
        viewModel(viewModelStoreOwner = owner)
    } else {
        viewModel()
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
