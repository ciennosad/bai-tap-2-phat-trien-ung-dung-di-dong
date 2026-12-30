package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.TaskEntity
import com.example.notification.NotificationHelper
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.TaskFormSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.UserGuideScreen
import com.example.ui.theme.KeHoachTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.util.VietnamTime

private object AppRoutes {
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val GUIDE = "user_guide"
}

private data class BottomNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomDestinations = listOf(
    BottomNavDestination(
        route = AppRoutes.HOME,
        label = "Trang chủ",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavDestination(
        route = AppRoutes.SCHEDULE,
        label = "Lên lịch",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth
    ),
    BottomNavDestination(
        route = AppRoutes.STATS,
        label = "Thống kê",
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    ),
    BottomNavDestination(
        route = AppRoutes.SETTINGS,
        label = "Cài đặt",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KeHoachRootApp()
        }
    }
}

@Composable
fun KeHoachRootApp(mainViewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val tasks by mainViewModel.allTasks.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val selectedDate by mainViewModel.selectedDate.collectAsStateWithLifecycle()
    val statusMessage by mainViewModel.statusMessage.collectAsStateWithLifecycle()

    var showTaskForm by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var formDefaultDate by remember { mutableStateOf(VietnamTime.today()) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    var hasNotificationPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var canScheduleExactAlarms by remember {
        mutableStateOf(mainViewModel.alarmScheduler.canScheduleExactAlarms())
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || NotificationHelper.hasNotificationPermission(context)
    }

    // Request POST_NOTIFICATIONS once on Android 13+ when notifications are enabled
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            settings.notificationsEnabled &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Refresh permission statuses when returning from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = NotificationHelper.hasNotificationPermission(context)
                canScheduleExactAlarms = mainViewModel.alarmScheduler.canScheduleExactAlarms()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(statusMessage) {
        val message = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        mainViewModel.clearStatusMessage()
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val showBottomBar = currentRoute != AppRoutes.GUIDE

    KeHoachTheme(
        themeAccent = settings.themeAccent,
        darkTheme = settings.darkMode
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != dest.route) {
                                        navController.navigate(dest.route) {
                                            popUpTo(AppRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            tasks = tasks,
                            showLunarCalendar = settings.showLunarCalendar,
                            darkTheme = settings.darkMode,
                            onToggleTask = mainViewModel::toggleTaskCompleted,
                            onAddTaskClick = {
                                editingTask = null
                                formDefaultDate = VietnamTime.today()
                                showTaskForm = true
                            },
                            onEditTaskClick = { task ->
                                editingTask = task
                                formDefaultDate = task.localDate
                                showTaskForm = true
                            }
                        )
                    }

                    composable(AppRoutes.SCHEDULE) {
                        ScheduleScreen(
                            tasks = tasks,
                            selectedDate = selectedDate,
                            showLunarCalendar = settings.showLunarCalendar,
                            darkTheme = settings.darkMode,
                            onSelectDate = mainViewModel::selectDate,
                            onToggleTask = mainViewModel::toggleTaskCompleted,
                            onAddTaskForDate = { date ->
                                editingTask = null
                                formDefaultDate = date
                                showTaskForm = true
                            },
                            onEditTask = { task ->
                                editingTask = task
                                formDefaultDate = task.localDate
                                showTaskForm = true
                            },
                            onRequestDeleteTask = { task ->
                                taskToDelete = task
                            }
                        )
                    }

                    composable(AppRoutes.STATS) {
                        StatsScreen(tasks = tasks)
                    }

                    composable(AppRoutes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            canScheduleExactAlarms = canScheduleExactAlarms,
                            hasNotificationPermission = hasNotificationPermission,
                            onReminderMinutesChange = mainViewModel::setReminderMinutesBefore,
                            onDailyTimeChange = mainViewModel::setDailyReminderTime,
                            onThemeAccentChange = mainViewModel::setThemeAccent,
                            onNotificationsEnabledChange = mainViewModel::setNotificationsEnabled,
                            onDarkModeChange = mainViewModel::setDarkMode,
                            onShowLunarChange = mainViewModel::setShowLunarCalendar,
                            onRequestNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            onOpenExactAlarmSettings = {
                                mainViewModel.alarmScheduler.openExactAlarmSettings()
                            },
                            onRequestClearAllData = {
                                showClearAllDialog = true
                            },
                            onOpenGuide = {
                                navController.navigate(AppRoutes.GUIDE)
                            }
                        )
                    }

                    composable(AppRoutes.GUIDE) {
                        UserGuideScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (showTaskForm) {
            TaskFormSheet(
                initialTask = editingTask,
                defaultDate = formDefaultDate,
                showLunarCalendar = settings.showLunarCalendar,
                onDismiss = {
                    showTaskForm = false
                    editingTask = null
                },
                onSave = { title, note, date, hour, minute, priority, category ->
                    val existing = editingTask
                    if (existing == null) {
                        mainViewModel.addTask(title, note, date, hour, minute, priority, category)
                    } else {
                        mainViewModel.updateTask(existing, title, note, date, hour, minute, priority, category)
                    }
                    showTaskForm = false
                    editingTask = null
                }
            )
        }

        taskToDelete?.let { task ->
            ConfirmActionDialog(
                title = "Xóa công việc?",
                message = "Bạn có chắc chắn muốn xóa công việc “${task.title}” không? Thao tác này không thể hoàn tác.",
                confirmLabel = "Xóa",
                onConfirm = {
                    mainViewModel.deleteTask(task)
                    taskToDelete = null
                },
                onDismiss = { taskToDelete = null }
            )
        }

        if (showClearAllDialog) {
            ConfirmActionDialog(
                title = "Xóa toàn bộ công việc?",
                message = "Tất cả công việc và lịch nhắc sẽ bị xóa vĩnh viễn khỏi thiết bị. Bạn có chắc muốn tiếp tục?",
                confirmLabel = "Xóa tất cả",
                onConfirm = {
                    mainViewModel.clearAllData()
                    showClearAllDialog = false
                },
                onDismiss = { showClearAllDialog = false }
            )
        }
    }
}
