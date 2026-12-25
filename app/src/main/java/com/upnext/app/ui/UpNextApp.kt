package com.upnext.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upnext.app.R
import com.upnext.app.SchoolViewModel
import com.upnext.app.notifications.NotificationHelper
import com.upnext.app.notifications.ReminderScheduler
import com.upnext.app.ui.components.FloatingPillNavBar
import com.upnext.app.ui.components.FloatingTabItem
import com.upnext.app.ui.components.QuickAddTaskSheet
import com.upnext.app.ui.onboarding.IntroScreen
import com.upnext.app.ui.onboarding.OnboardingScreen
import com.upnext.app.ui.onboarding.WalkthroughScreen
import com.upnext.app.ui.schedule.ScheduleScreen
import com.upnext.app.ui.settings.SettingsScreen
import com.upnext.app.ui.subjects.ScheduleScanScreen
import com.upnext.app.ui.subjects.SubjectDetailScreen
import com.upnext.app.ui.subjects.SubjectEditScreen
import com.upnext.app.ui.subjects.SubjectsScreen
import com.upnext.app.ui.tasks.TaskEditScreen
import com.upnext.app.ui.tasks.TasksScreen
import com.upnext.app.ui.today.TodayScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.launch

private object TabRoutes {
    const val TODAY = "today"
    const val SCHEDULE = "schedule"
    const val TASKS = "tasks"
    const val SUBJECTS = "subjects"
}

private val TabOrder = listOf(TabRoutes.TODAY, TabRoutes.SCHEDULE, TabRoutes.TASKS, TabRoutes.SUBJECTS)

private val LeftTabs = listOf(
    FloatingTabItem(TabRoutes.TODAY, "Today", R.drawable.ic_nav_today),
    FloatingTabItem(TabRoutes.SCHEDULE, "Schedule", R.drawable.ic_nav_schedule),
)

private val RightTabs = listOf(
    FloatingTabItem(TabRoutes.TASKS, "Tasks", R.drawable.ic_nav_tasks),
    FloatingTabItem(TabRoutes.SUBJECTS, "Subjects", R.drawable.ic_nav_subjects),
)

private object Routes {
    const val SETTINGS = "settings"
    const val SCHEDULE_SCAN = "schedule-scan"

    const val SUBJECT = "subject/{id}"
    fun subject(id: Long) = "subject/$id"

    const val SUBJECT_EDIT = "subject-edit/{id}"
    fun subjectEdit(id: Long = 0) = "subject-edit/$id"

    const val TASK_EDIT = "task-edit/{id}?subjectId={subjectId}"
    fun taskEdit(id: Long = 0, subjectId: Long? = null) = "task-edit/$id?subjectId=${subjectId ?: -1}"
}

private enum class AppStage { Intro, Onboarding, Walkthrough, Main }

@Composable
fun UpNextApp(vm: SchoolViewModel = viewModel()) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    var introDone by rememberSaveable(profile.onboardingDone) { mutableStateOf(profile.onboardingDone) }

    val stage = when {
        !profile.onboardingDone && !introDone -> AppStage.Intro
        !profile.onboardingDone -> AppStage.Onboarding
        !profile.walkthroughDone -> AppStage.Walkthrough
        else -> AppStage.Main
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                when {
                    initialState == AppStage.Intro && targetState == AppStage.Onboarding -> {
                        (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 24 }) togetherWith
                            fadeOut(tween(140, easing = FastOutSlowInEasing))
                    }
                    initialState == AppStage.Walkthrough && targetState == AppStage.Main -> {
                        (fadeIn(tween(340, delayMillis = 60, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(360, delayMillis = 60, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(360, delayMillis = 60, easing = FastOutSlowInEasing)) { it / 16 }) togetherWith
                            (fadeOut(tween(240, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 0.95f, animationSpec = tween(260, easing = FastOutSlowInEasing)) +
                                slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { -it / 18 })
                    }
                    initialState == AppStage.Onboarding && targetState == AppStage.Walkthrough -> {
                        (fadeIn(tween(300, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 10 }) togetherWith
                            (fadeOut(tween(220, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 12 })
                    }
                    else -> {
                        fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(200, easing = FastOutSlowInEasing))
                    }
                }
            },
            label = "appStage",
        ) { currentStage ->
            when (currentStage) {
                AppStage.Intro -> IntroScreen(onComplete = { introDone = true })
                AppStage.Onboarding -> OnboardingScreen(
                    initialName = profile.name,
                    initialSemester = profile.semester,
                    onFinish = { name, semester, days, loadExamples ->
                        vm.completeOnboarding(name, semester, days, loadExamples)
                    },
                )
                AppStage.Walkthrough -> WalkthroughScreen(onFinish = { vm.completeWalkthrough() })
                AppStage.Main -> MainAppShell(vm)
            }
        }
    }
}

@Composable
private fun MainAppShell(vm: SchoolViewModel) {

    val context = LocalContext.current
    val profile by vm.profile.collectAsStateWithLifecycle()
    var askedPerm by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            NotificationHelper.ensureChannel(context)
            ReminderScheduler.syncAsync(context)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !askedPerm &&
            profile.notificationsEnabled &&
            !NotificationHelper.hasSystemPermission(context)
        ) {
            askedPerm = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val onTab = currentRoute in setOf(TabRoutes.TODAY, TabRoutes.SCHEDULE, TabRoutes.TASKS, TabRoutes.SUBJECTS)
    val snackbarHostState = remember { SnackbarHostState() }
    val hazeState = remember { HazeState() }
    val scope = rememberCoroutineScope()
    var quickAddOpen by remember { mutableStateOf(false) }

    val openSubject: (Long) -> Unit = { nav.navigate(Routes.subject(it)) }
    val openTask: (Long) -> Unit = { nav.navigate(Routes.taskEdit(it)) }
    val addSubject: () -> Unit = { nav.navigate(Routes.subjectEdit()) }
    val openScanSchedule: () -> Unit = { nav.navigate(Routes.SCHEDULE_SCAN) }
    val openSettings: () -> Unit = { nav.navigate(Routes.SETTINGS) }
    val modalRoutes = setOf(Routes.SUBJECT_EDIT, Routes.TASK_EDIT, Routes.SCHEDULE_SCAN)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = if (onTab) 88.dp else 12.dp),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            NavHost(
                navController = nav,
                startDestination = TabRoutes.TODAY,
                modifier = Modifier.fillMaxSize().haze(state = hazeState),
                enterTransition = {
                    val fromIdx = TabOrder.indexOf(initialState.destination.route)
                    val toIdx = TabOrder.indexOf(targetState.destination.route)
                    when {
                        fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx -> {
                            val dir = if (toIdx > fromIdx) 1 else -1
                            slideInHorizontally(tween(180, easing = FastOutSlowInEasing)) { dir * it / 16 } +
                                fadeIn(tween(180, easing = FastOutSlowInEasing))
                        }
                        targetState.destination.route in modalRoutes -> {
                            slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 10 } +
                                fadeIn(tween(220, easing = FastOutSlowInEasing))
                        }
                        else -> {
                            slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 6 } +
                                fadeIn(tween(240, easing = FastOutSlowInEasing))
                        }
                    }
                },
                exitTransition = {
                    val fromIdx = TabOrder.indexOf(initialState.destination.route)
                    val toIdx = TabOrder.indexOf(targetState.destination.route)
                    when {
                        fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx -> {
                            val dir = if (toIdx > fromIdx) -1 else 1
                            slideOutHorizontally(tween(140, easing = FastOutSlowInEasing)) { dir * it / 16 } +
                                fadeOut(tween(140))
                        }
                        targetState.destination.route in modalRoutes -> {
                            fadeOut(tween(180))
                        }
                        else -> {
                            slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { -it / 10 } +
                                fadeOut(tween(180))
                        }
                    }
                },
                popEnterTransition = {
                    val fromIdx = TabOrder.indexOf(initialState.destination.route)
                    val toIdx = TabOrder.indexOf(targetState.destination.route)
                    when {
                        fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx -> {
                            val dir = if (toIdx > fromIdx) 1 else -1
                            slideInHorizontally(tween(180, easing = FastOutSlowInEasing)) { dir * it / 16 } +
                                fadeIn(tween(180, easing = FastOutSlowInEasing))
                        }
                        initialState.destination.route in modalRoutes -> {
                            fadeIn(tween(220, easing = FastOutSlowInEasing))
                        }
                        else -> {
                            slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 10 } +
                                fadeIn(tween(220, easing = FastOutSlowInEasing))
                        }
                    }
                },
                popExitTransition = {
                    val fromIdx = TabOrder.indexOf(initialState.destination.route)
                    val toIdx = TabOrder.indexOf(targetState.destination.route)
                    when {
                        fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx -> {
                            val dir = if (toIdx > fromIdx) -1 else 1
                            slideOutHorizontally(tween(140, easing = FastOutSlowInEasing)) { dir * it / 16 } +
                                fadeOut(tween(140))
                        }
                        initialState.destination.route in modalRoutes -> {
                            slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it / 10 } +
                                fadeOut(tween(180))
                        }
                        else -> {
                            slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 } +
                                fadeOut(tween(180))
                        }
                    }
                },
            ) {
                composable(TabRoutes.TODAY) {
                    TodayScreen(
                        vm = vm,
                        onOpenSubject = openSubject,
                        onOpenTask = openTask,
                        onAddSubject = addSubject,
                        onOpenSettings = openSettings,
                    )
                }
                composable(TabRoutes.SCHEDULE) {
                    ScheduleScreen(vm, onOpenSubject = openSubject, onScanSchedule = openScanSchedule)
                }
                composable(TabRoutes.TASKS) {
                    TasksScreen(vm, onOpenTask = openTask, onAddTask = { nav.navigate(Routes.taskEdit()) })
                }
                composable(TabRoutes.SUBJECTS) {
                    SubjectsScreen(vm, onOpenSubject = openSubject, onAddSubject = addSubject, onScanSchedule = openScanSchedule)
                }
                composable(Routes.SCHEDULE_SCAN) {
                    ScheduleScanScreen(
                        vm = vm,
                        onBack = { nav.popBackStack() },
                        onImported = { count ->
                            nav.popBackStack()
                            scope.launch {
                                snackbarHostState.showSnackbar("Imported $count ${if (count == 1) "subject" else "subjects"} from schedule")
                            }
                        },
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(vm = vm, onBack = { nav.popBackStack() })
                }

                composable(Routes.SUBJECT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    SubjectDetailScreen(
                        subjectId = id,
                        vm = vm,
                        onBack = { nav.popBackStack() },
                        onEdit = { nav.navigate(Routes.subjectEdit(id)) },
                        onOpenTask = openTask,
                        onAddTask = { nav.navigate(Routes.taskEdit(0, id)) },
                    )
                }

                composable(Routes.SUBJECT_EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    SubjectEditScreen(
                        subjectId = id,
                        vm = vm,
                        onClose = { nav.popBackStack() },
                        onCreated = { newId ->
                            nav.navigate(Routes.subject(newId)) {
                                popUpTo(Routes.SUBJECT_EDIT) { inclusive = true }
                            }
                        },
                        onDeleted = {
                            if (!nav.popBackStack(Routes.SUBJECT, inclusive = true)) nav.popBackStack()
                        },
                    )
                }

                composable(
                    Routes.TASK_EDIT,
                    arguments = listOf(
                        navArgument("id") { type = NavType.LongType },
                        navArgument("subjectId") { type = NavType.LongType; defaultValue = -1L },
                    ),
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    val subjectId = entry.arguments?.getLong("subjectId")?.takeIf { it > 0 }
                    TaskEditScreen(taskId = id, presetSubjectId = subjectId, vm = vm, onClose = { nav.popBackStack() })
                }
            }

            if (onTab) {
                FloatingPillNavBar(
                    leftTabs = LeftTabs,
                    rightTabs = RightTabs,
                    selectedRoute = currentRoute,
                    hazeState = hazeState,
                    onSelectTab = { route ->
                        nav.navigate(route) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onQuickAddClick = { quickAddOpen = true },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }

    if (quickAddOpen) {
        QuickAddTaskSheet(
            onDismiss = { quickAddOpen = false },
            onAddTask = { title, kind, due ->
                vm.quickAddTask(title = title, kind = kind, dueEpochDay = due)
                scope.launch {
                    snackbarHostState.showSnackbar("Added task: $title")
                }
            },
        )
    }
}
