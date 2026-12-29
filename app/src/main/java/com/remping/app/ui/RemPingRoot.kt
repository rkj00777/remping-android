package com.remping.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.remping.app.data.RecurrenceType
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.data.ThemeMode
import com.remping.app.ui.components.RemPingBackground
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingQuickAddFab
import com.remping.app.ui.screens.HomeDashboardScreen
import com.remping.app.ui.screens.LoginScreen
import com.remping.app.ui.screens.MoreScreen
import com.remping.app.ui.screens.PeopleScreen
import com.remping.app.ui.screens.QuickAddScreen
import com.remping.app.ui.screens.ReminderDetailsScreen
import com.remping.app.ui.screens.RemindersListScreen
import com.remping.app.ui.screens.UpcomingTimelineScreen
import com.remping.app.ui.theme.RemPingMotion
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingTheme
import com.remping.app.ui.theme.RemPingThemeTokens
import kotlinx.coroutines.flow.collectLatest

sealed class RemPingRoute(val route: String) {
    data object Home : RemPingRoute("home")
    data object Reminders : RemPingRoute("reminders")
    data object People : RemPingRoute("people")
    data object More : RemPingRoute("more")
    data object Timeline : RemPingRoute("timeline")
    data object QuickAdd : RemPingRoute("quick_add")
    data object Details : RemPingRoute("details/{reminderId}") {
        fun create(id: Long) = "details/$id"
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(RemPingRoute.Home.route, "Home", Icons.Outlined.Home),
    BottomTab(RemPingRoute.Reminders.route, "Reminders", Icons.AutoMirrored.Outlined.FormatListBulleted),
    BottomTab(RemPingRoute.People.route, "People", Icons.Outlined.PeopleOutline),
    BottomTab(RemPingRoute.More.route, "More", Icons.Outlined.MoreHoriz)
)

@Composable
fun RemPingRoot(
    viewModel: RemPingViewModel,
    initialReminderId: Long? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (state.preferences.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    RemPingTheme(darkTheme = useDarkTheme) {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val recentHistory by viewModel.observeRecentHistory().collectAsStateWithLifecycle(initialValue = emptyList())

        var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
        var initialAddCategory by remember { mutableStateOf<ReminderCategory?>(null) }
        var editSingleOccurrenceOnly by remember { mutableStateOf(false) }

        LaunchedEffect(initialReminderId) {
            if (initialReminderId != null && initialReminderId > 0L) {
                navController.navigate(RemPingRoute.Details.create(initialReminderId))
            }
        }

        LaunchedEffect(Unit) {
            viewModel.events.collectLatest { event ->
                when (event) {
                    is RemPingUiEvent.ShowUndoSnackbar -> {
                        val result = snackbarHostState.showSnackbar(
                            message = event.message,
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            viewModel.restore(event.previousState)
                        }
                    }
                    is RemPingUiEvent.ShowMessage -> {
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val showBottomBar = currentRoute in bottomTabs.map { it.route }

        Box(modifier = Modifier.fillMaxSize()) {
            RemPingBackground()

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                if (!state.isPreferencesLoaded) {
                    // Brief transparent wait while DataStore emits initial preferences
                    Box(modifier = Modifier.fillMaxSize())
                } else {
                    AnimatedContent(
                        targetState = state.preferences.hasCompletedOnboarding,
                        transitionSpec = { fadeIn(RemPingMotion.standardTween()) togetherWith fadeOut(RemPingMotion.standardTween()) },
                        label = "auth_gate"
                    ) { onboarded ->
                        if (!onboarded) {
                            LoginScreen(
                                initialName = state.preferences.userName,
                                currentTheme = state.preferences.themeMode,
                                currentCurrency = state.preferences.defaultCurrency,
                                currentDefaultHour = state.preferences.defaultReminderHour,
                                onThemeChange = { viewModel.setThemeMode(it) },
                                onCurrencyChange = { viewModel.setDefaultCurrency(it) },
                                onDefaultHourChange = { viewModel.setDefaultReminderTime(it, 0) },
                                onContinueOffline = { name ->
                                    viewModel.completeOfflineOnboarding(name)
                                },
                                modifier = Modifier
                                    .widthIn(max = 520.dp)
                                    .statusBarsPadding()
                            )
                        } else {
                            Scaffold(
                                containerColor = Color.Transparent,
                                modifier = Modifier
                                    .widthIn(max = 720.dp)
                                    .fillMaxSize(),
                                snackbarHost = {
                                    SnackbarHost(
                                        hostState = snackbarHostState,
                                        modifier = Modifier.padding(bottom = if (showBottomBar) 88.dp else 16.dp)
                                    )
                                },
                                bottomBar = {
                                    if (showBottomBar) {
                                        RemPingBottomBar(
                                            currentRoute = currentRoute,
                                            onNavigate = { target ->
                                                navController.navigate(target) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            onQuickAddClick = {
                                                editingReminder = null
                                                initialAddCategory = null
                                                editSingleOccurrenceOnly = false
                                                navController.navigate(RemPingRoute.QuickAdd.route)
                                            }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                NavHost(
                                    navController = navController,
                                    startDestination = RemPingRoute.Home.route,
                                    enterTransition = { fadeIn(RemPingMotion.standardTween()) },
                                    exitTransition = { fadeOut(RemPingMotion.standardTween()) },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .statusBarsPadding()
                                ) {
                                    composable(RemPingRoute.Home.route) {
                                        HomeDashboardScreen(
                                            state = state,
                                            onReminderClick = { id -> navController.navigate(RemPingRoute.Details.create(id)) },
                                            onCompleteClick = { viewModel.completeOrAdvance(it) },
                                            onSnoozeClick = { id -> viewModel.snooze(id, 60) },
                                            onQuickAddWithCategory = { cat ->
                                                editingReminder = null
                                                initialAddCategory = cat
                                                editSingleOccurrenceOnly = false
                                                navController.navigate(RemPingRoute.QuickAdd.route)
                                            },
                                            onOpenMore = {
                                                navController.navigate(RemPingRoute.More.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        )
                                    }

                                    composable(RemPingRoute.Reminders.route) {
                                        RemindersListScreen(
                                            state = state,
                                            onFilterChange = { viewModel.setListFilter(it) },
                                            onSearchChange = { viewModel.setSearchQuery(it) },
                                            onSortChange = { viewModel.setSortOrder(it) },
                                            onReminderClick = { id -> navController.navigate(RemPingRoute.Details.create(id)) },
                                            onCompleteClick = { viewModel.completeOrAdvance(it) },
                                            onSnoozeClick = { id -> viewModel.snooze(id, 60) },
                                            onAddClick = {
                                                editingReminder = null
                                                initialAddCategory = null
                                                editSingleOccurrenceOnly = false
                                                navController.navigate(RemPingRoute.QuickAdd.route)
                                            }
                                        )
                                    }

                                    composable(RemPingRoute.People.route) {
                                        PeopleScreen(
                                            state = state,
                                            onAddPersonClick = {
                                                editingReminder = null
                                                initialAddCategory = ReminderCategory.BIRTHDAY
                                                editSingleOccurrenceOnly = false
                                                navController.navigate(RemPingRoute.QuickAdd.route)
                                            },
                                            onPersonReminderClick = { id -> navController.navigate(RemPingRoute.Details.create(id)) }
                                        )
                                    }

                                    composable(RemPingRoute.More.route) {
                                        MoreScreen(
                                            state = state,
                                            recentHistory = recentHistory,
                                            onOpenTimeline = { navController.navigate(RemPingRoute.Timeline.route) },
                                            onThemeChange = { viewModel.setThemeMode(it) },
                                            onCurrencyChange = { viewModel.setDefaultCurrency(it) },
                                            onUserNameChange = { viewModel.setUserName(it) },
                                            onSwitchProfile = { viewModel.reopenOnboarding() }
                                        )
                                    }

                                    composable(RemPingRoute.Timeline.route) {
                                        UpcomingTimelineScreen(
                                            state = state,
                                            onBack = { navController.popBackStack() },
                                            onToggleCompactMode = { viewModel.setTimelineCompactMode(it) },
                                            onReminderClick = { id -> navController.navigate(RemPingRoute.Details.create(id)) },
                                            onCompleteClick = { viewModel.completeOrAdvance(it) }
                                        )
                                    }

                                    composable(
                                        route = RemPingRoute.QuickAdd.route,
                                        enterTransition = {
                                            fadeIn(RemPingMotion.standardTween()) +
                                                slideInVertically(RemPingMotion.gentleSpring()) { it / 6 }
                                        },
                                        exitTransition = {
                                            fadeOut(RemPingMotion.standardTween()) +
                                                slideOutVertically(RemPingMotion.standardTween()) { it / 8 }
                                        }
                                    ) {
                                        QuickAddScreen(
                                            editingReminder = editingReminder,
                                            initialCategory = initialAddCategory,
                                            editSingleOccurrenceOnly = editSingleOccurrenceOnly,
                                            defaultCurrency = state.preferences.defaultCurrency,
                                            defaultHour = state.preferences.defaultReminderHour,
                                            defaultMinute = state.preferences.defaultReminderMinute,
                                            onBack = { navController.popBackStack() },
                                onSave = { id, title, cat, due, rec, interval, amt, curr, autoPay, imp, lead, person, rel, year, notes ->
                                    viewModel.saveReminder(
                                        editingId = id,
                                        title = title,
                                        category = cat,
                                        dueDateMillis = due,
                                        recurrence = rec,
                                        customInterval = interval,
                                        amount = amt,
                                        currencySymbol = curr,
                                        isAutoPay = autoPay,
                                        isImportant = imp,
                                        leadMinutes = lead,
                                        personName = person,
                                        relationship = rel,
                                        milestoneYear = year,
                                        notes = notes,
                                        editSingleOccurrenceOnly = editSingleOccurrenceOnly,
                                        originalForOccurrenceEdit = editingReminder
                                    )
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(
                            route = RemPingRoute.Details.route,
                            arguments = listOf(navArgument("reminderId") { type = NavType.LongType })
                        ) { entry ->
                            val reminderId = entry.arguments?.getLong("reminderId") ?: -1L
                            val reminder by viewModel.observeReminder(reminderId).collectAsStateWithLifecycle(initialValue = null)
                            val history by viewModel.observeHistory(reminderId).collectAsStateWithLifecycle(initialValue = emptyList())

                            ReminderDetailsScreen(
                                reminder = reminder,
                                history = history,
                                onBack = { navController.popBackStack() },
                                onComplete = { item ->
                                    viewModel.completeOrAdvance(item)
                                    if (item.recurrence == RecurrenceType.NONE) {
                                        navController.popBackStack()
                                    }
                                },
                                onSnooze = { id, mins -> viewModel.snooze(id, mins) },
                                onEditSeries = { item ->
                                    editingReminder = item
                                    initialAddCategory = item.category
                                    editSingleOccurrenceOnly = false
                                    navController.navigate(RemPingRoute.QuickAdd.route)
                                },
                                onEditSingleOccurrence = { item ->
                                    editingReminder = item
                                    initialAddCategory = item.category
                                    editSingleOccurrenceOnly = true
                                    navController.navigate(RemPingRoute.QuickAdd.route)
                                },
                                onDelete = { item ->
                                    viewModel.delete(item)
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun RemPingBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onQuickAddClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        RemPingGlassSurface(
            shape = RemPingShapes.large,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                bottomTabs.take(2).forEach { tab ->
                    BottomTabItem(
                        tab = tab,
                        selected = currentRoute == tab.route,
                        onClick = { onNavigate(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(0.9f)
                        .offset(y = (-4).dp)
                ) {
                    RemPingQuickAddFab(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Quick Add Reminder",
                        onClick = onQuickAddClick,
                        size = 46.dp
                    )
                }

                bottomTabs.drop(2).forEach { tab ->
                    BottomTabItem(
                        tab = tab,
                        selected = currentRoute == tab.route,
                        onClick = { onNavigate(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    tab: BottomTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val tint = if (selected) colors.champagneGold else colors.textMuted
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp)
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = tab.label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = tint
        )
    }
}
