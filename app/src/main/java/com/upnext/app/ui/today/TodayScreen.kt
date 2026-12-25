package com.upnext.app.ui.today

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upnext.app.R
import com.upnext.app.SchoolViewModel
import com.upnext.app.data.ProfilePhotoStore
import com.upnext.app.data.ScheduleEntry
import com.upnext.app.data.TaskEntry
import com.upnext.app.domain.CountdownItem
import com.upnext.app.domain.ReminderMath
import com.upnext.app.domain.StudyExtras
import com.upnext.app.domain.TodayState
import com.upnext.app.notifications.AppNotification
import com.upnext.app.notifications.NotificationHelper
import com.upnext.app.ui.components.CategorySvgTile
import com.upnext.app.ui.components.ClassRow
import com.upnext.app.ui.components.EmptyState
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.ListRow
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.components.TaskRow
import com.upnext.app.ui.dueLabel
import com.upnext.app.ui.formatDuration
import com.upnext.app.ui.formatRange
import com.upnext.app.ui.formatTime
import com.upnext.app.ui.greetingText
import com.upnext.app.ui.initialsOf
import com.upnext.app.ui.relativeDay
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeDeep
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.LimeLight
import com.upnext.app.ui.theme.LimeMuted
import com.upnext.app.ui.theme.LocalDarkTheme
import com.upnext.app.ui.theme.MonoWhite
import com.upnext.app.ui.theme.SubjectCategory
import com.upnext.app.ui.theme.card
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun TodayScreen(
    vm: SchoolViewModel,
    onOpenSubject: (Long) -> Unit,
    onOpenTask: (Long) -> Unit,
    onAddSubject: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val state by vm.today.collectAsStateWithLifecycle()
    val now by vm.now.collectAsStateWithLifecycle()
    val schedule by vm.schedule.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val readNotificationIds by vm.readNotificationIds.collectAsStateWithLifecycle()

    val today = now.toLocalDate()
    val nowMinute = now.hour * 60 + now.minute
    val openTasks = remember(tasks) { tasks.filter { !it.task.isDone } }
    val alerts = remember(state, tasks, today) { NotificationHelper.buildAlerts(state, tasks, today) }
    val unreadCount = remember(alerts, readNotificationIds) { alerts.count { it.id !in readNotificationIds } }
    var notificationsOpen by remember { mutableStateOf(false) }

    val nextTasks = remember(state.next, openTasks) {
        state.next?.let { next -> openTasks.filter { it.task.subjectId == next.session.subjectId } }.orEmpty()
    }
    val dueSoon = remember(openTasks, today) {
        val cutoff = today.plusDays(3).toEpochDay()
        openTasks.filter { t -> t.task.dueEpochDay?.let { it <= cutoff } == true }
    }
    val countdowns = remember(tasks, today) { StudyExtras.countdowns(tasks, today) }
    val (salutation, displayName) = greetingText(now, profile.name)
    var activeCategory by remember { mutableStateOf<SubjectCategory?>(null) }
    val isDark = LocalDarkTheme.current
    var avatarBitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(profile.avatarPath) {
        avatarBitmap = withContext(Dispatchers.IO) { ProfilePhotoStore.loadBitmap(profile.avatarPath) }
    }

    val filteredTodays = remember(state.todaysClasses, activeCategory) {
        if (activeCategory == null) state.todaysClasses else state.todaysClasses.filter { SubjectCategory.from(it.category) == activeCategory }
    }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp + navBottom),
    ) {
        // Greeting header with avatar, time-of-day salutation, and action buttons
        item(key = "greeting") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF27272C) else Color(0xFF141416))
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = avatarBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Profile picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            initialsOf(profile.name),
                            style = MaterialTheme.typography.titleSmall,
                            color = MonoWhite,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        salutation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .then(if (!isDark) Modifier.shadow(4.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f)) else Modifier)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.card)
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .clickable { notificationsOpen = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bell),
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 1.dp, end = 1.dp)
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(LimeAccent)
                                .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(44.dp)
                        .then(if (!isDark) Modifier.shadow(4.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f)) else Modifier)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.card)
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (schedule.isEmpty()) {
            item {
                EmptyState(
                    title = "No classes yet",
                    message = "Add your subjects and their weekly class times. This screen will then show what is up next.",
                    actionLabel = "Add subject",
                    onAction = onAddSubject,
                )
            }
            if (countdowns.isNotEmpty()) {
                item(key = "countdowns") {
                    CountdownsSection(
                        countdowns = countdowns,
                        onOpenTask = onOpenTask,
                    )
                }
            }
        } else {
            state.current?.let { current ->
                item(key = "now") {
                    NowCard(current, nowMinute, onClick = { onOpenSubject(current.session.subjectId) })
                }
            }
            state.next?.let { next ->
                item(key = "next") {
                    NextCard(next, state, today, nextTasks, onOpenSubject, onOpenTask)
                }
            }

            if (countdowns.isNotEmpty()) {
                item(key = "countdowns") {
                    CountdownsSection(
                        countdowns = countdowns,
                        onOpenTask = onOpenTask,
                    )
                }
            }

            item(key = "classes") {
                GroupedSection(header = if (activeCategory != null) "${activeCategory?.label} today" else "Today's Classes") {
                    if (filteredTodays.isEmpty()) {
                        ListRow(title = "No classes today", subtitle = "Enjoy the break.")
                    }
                    filteredTodays.forEachIndexed { index, entry ->
                        if (index > 0) RowDivider(70.dp)
                        ClassRow(
                            entry = entry,
                            onClick = { onOpenSubject(entry.session.subjectId) },
                            dimmed = entry.session.endMinute <= nowMinute,
                            badge = if (entry == state.current) "Now" else null,
                        )
                    }
                }
            }

            // Category filter tiles below Today's Classes
            item(key = "categories") {
                Column(Modifier.padding(top = 8.dp, bottom = 6.dp)) {
                    Text(
                        "Categories",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 22.dp, bottom = 10.dp),
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SubjectCategory.entries.forEach { cat ->
                            val selected = activeCategory == cat
                            Column(
                                Modifier
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.card)
                                    .border(
                                        width = 0.75.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = MaterialTheme.shapes.medium,
                                    )
                                    .clickable { activeCategory = if (selected) null else cat }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                                            else MaterialTheme.colorScheme.primary
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(cat.iconRes),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    cat.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (dueSoon.isNotEmpty()) {
            item(key = "due") {
                GroupedSection(header = "Due Soon") {
                    dueSoon.forEachIndexed { index, entry ->
                        if (index > 0) RowDivider(56.dp)
                        TaskRow(
                            entry = entry,
                            today = today,
                            onToggle = { vm.setTaskDone(entry.task.id, it) },
                            onClick = { onOpenTask(entry.task.id) },
                        )
                    }
                }
            }
        }
    }

    if (notificationsOpen) {
        val nextScheduled = remember(schedule, now, profile.classReminderMinutes) {
            ReminderMath.nextClassReminder(schedule, now, profile.classReminderMinutes)
        }
        NotificationsSheet(
            alerts = alerts,
            readIds = readNotificationIds,
            notificationsEnabled = profile.notificationsEnabled,
            classReminderMinutes = profile.classReminderMinutes,
            dailySummaryHour = profile.dailySummaryHour,
            nextScheduledText = nextScheduled?.let {
                "${it.entry.subjectName} · ${relativeDay(it.triggerAt.toLocalDate(), today)} at ${formatTime(it.triggerAt.hour * 60 + it.triggerAt.minute)}"
            },
            onToggleEnabled = { vm.setNotificationsEnabled(it) },
            onSelectClassMinutes = { vm.setClassReminderMinutes(it) },
            onSelectDailyHour = { vm.setDailySummaryHour(it) },
            onMarkAllRead = { vm.markNotificationsRead(alerts.map { it.id }) },
            onAlertClick = { alert ->
                vm.markNotificationsRead(listOf(alert.id))
                notificationsOpen = false
                when {
                    alert.taskId != null -> onOpenTask(alert.taskId)
                    alert.subjectId != null -> onOpenSubject(alert.subjectId)
                }
            },
            onDismiss = { notificationsOpen = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationsSheet(
    alerts: List<AppNotification>,
    readIds: Set<String>,
    notificationsEnabled: Boolean,
    classReminderMinutes: Int,
    dailySummaryHour: Int,
    nextScheduledText: String?,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectClassMinutes: (Int) -> Unit,
    onSelectDailyHour: (Int) -> Unit,
    onMarkAllRead: () -> Unit,
    onAlertClick: (AppNotification) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = LocalDarkTheme.current
    val unreadCount = alerts.count { it.id !in readIds }

    var hasPerm by remember { mutableStateOf(NotificationHelper.hasSystemPermission(context)) }
    var permissionDenied by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPerm = NotificationHelper.hasSystemPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPerm = granted
        if (!granted) {
            permissionDenied = true
            onToggleEnabled(false)
        }
    }

    fun openNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun requestOrOpenSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionDenied) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openNotificationSettings()
        }
    }

    fun handleToggle(enable: Boolean) {
        onToggleEnabled(enable)
        if (enable && !NotificationHelper.hasSystemPermission(context)) {
            requestOrOpenSettings()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.card,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            // Header + Mark all read
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Notifications",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onMarkAllRead,
                    enabled = unreadCount > 0,
                ) {
                    Text(
                        "Mark all read",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Toggle row: Automatic class & deadline reminders
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { handleToggle(!notificationsEnabled) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Automatic reminders",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        if (notificationsEnabled) {
                            nextScheduledText?.let { "Next class alert: $it" } ?: "Scheduled automatically on this device"
                        } else {
                            "Reminders paused"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = ::handleToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LimeInk,
                        checkedTrackColor = LimeAccent,
                        uncheckedThumbColor = MonoWhite,
                        uncheckedTrackColor = if (isDark) Color(0xFF3A3A42) else Color(0xFFD4D4D8),
                    ),
                )
            }

            if (notificationsEnabled && !hasPerm) {
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Allow notifications in Android settings to receive reminders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Allow",
                        style = MaterialTheme.typography.labelMedium,
                        color = LimeInk,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .clickable { requestOrOpenSettings() }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }

            if (notificationsEnabled) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Before class",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(5, 10, 15, 30).forEach { mins ->
                        val active = classReminderMinutes == mins
                        Text(
                            "$mins min",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) LimeInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) LimeAccent else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onSelectClassMinutes(mins) }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    "Daily tasks due summary",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(7 to "7:00 AM", 8 to "8:00 AM", 9 to "9:00 AM", -1 to "Off").forEach { (hour, label) ->
                        val active = dailySummaryHour == hour
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) LimeInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) LimeAccent else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onSelectDailyHour(hour) }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            if (alerts.isEmpty()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "All caught up",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Live alerts for upcoming classes and due tasks will show here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.card)
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
                ) {
                    alerts.forEachIndexed { index, alert ->
                        if (index > 0) RowDivider(16.dp)
                        val isUnread = alert.id !in readIds
                        val tagBg = if (alert.isUrgent) LimeAccent else MaterialTheme.colorScheme.surfaceVariant
                        val tagFg = if (alert.isUrgent) LimeInk else MaterialTheme.colorScheme.onSurfaceVariant

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onAlertClick(alert) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        alert.tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tagFg,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(tagBg)
                                            .padding(horizontal = 9.dp, vertical = 3.dp),
                                    )
                                    if (isUnread) {
                                        Box(
                                            Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(LimeAccent)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    alert.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (alert.body.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        alert.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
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

@Composable
private fun NowCard(entry: ScheduleEntry, nowMinute: Int, onClick: () -> Unit) {
    val s = entry.session
    val total = (s.endMinute - s.startMinute).coerceAtLeast(1)
    val progress by animateFloatAsState(((nowMinute - s.startMinute).toFloat() / total).coerceIn(0f, 1f), label = "progress")
    val category = SubjectCategory.from(entry.category)

    Column(
        Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.card)
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "IN CLASS NOW",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${formatDuration((s.endMinute - nowMinute).toLong())} left",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategorySvgTile(iconRes = category.iconRes, shade = entry.shade)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.subjectName, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOf(entry.room, "until ${formatTime(s.endMinute)}").filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(LimeAccent),
            )
        }
    }
}

/** Electric lime hero card with soft ambient shadow. */
@Composable
private fun NextCard(
    entry: ScheduleEntry,
    state: TodayState,
    today: LocalDate,
    tasks: List<TaskEntry>,
    onOpenSubject: (Long) -> Unit,
    onOpenTask: (Long) -> Unit,
) {
    val onHero = LimeInk
    val muted = LimeMuted
    val s = entry.session
    val nextDate = state.nextDate ?: today
    val category = SubjectCategory.from(entry.category)
    val headline = if (nextDate == today && state.minutesUntilNext != null) {
        "in ${formatDuration(state.minutesUntilNext)}"
    } else {
        relativeDay(nextDate, today)
    }

    Column(
        Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = MaterialTheme.shapes.large,
                ambientColor = LimeDeep.copy(alpha = 0.5f),
                spotColor = LimeDeep.copy(alpha = 0.5f),
            )
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(colors = listOf(LimeLight, LimeAccent, LimeDeep)))
            .clickable { onOpenSubject(s.subjectId) }
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Up Next",
                style = MaterialTheme.typography.labelMedium,
                color = muted,
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(LimeInk.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(category.iconRes),
                    contentDescription = null,
                    tint = onHero,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(headline, style = MaterialTheme.typography.displaySmall, color = onHero)
        Spacer(Modifier.height(6.dp))
        Text(entry.subjectName, style = MaterialTheme.typography.titleLarge, color = onHero, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(2.dp))
        Text(
            listOf(formatRange(s.startMinute, s.endMinute), entry.room, entry.professor)
                .filter { it.isNotBlank() }
                .joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = muted,
        )

        if (tasks.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(thickness = 0.75.dp, color = LimeInk.copy(alpha = 0.14f))
            Spacer(Modifier.height(12.dp))
            Text("For this class", style = MaterialTheme.typography.labelSmall, color = muted)
            Spacer(Modifier.height(6.dp))
            tasks.take(3).forEach { t ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable { onOpenTask(t.task.id) }
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(onHero))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        t.task.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = onHero,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    dueLabel(t.task.dueEpochDay, today)?.let {
                        Spacer(Modifier.width(8.dp))
                        Text(it, style = MaterialTheme.typography.labelSmall, color = muted)
                    }
                }
            }
            if (tasks.size > 3) {
                Text("+${tasks.size - 3} more", style = MaterialTheme.typography.labelSmall, color = muted)
            }
        }
    }
}

@Composable
private fun CountdownsSection(
    countdowns: List<CountdownItem>,
    onOpenTask: (Long) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        countdowns.forEach { item ->
            CountdownPill(
                item = item,
                onClick = { onOpenTask(item.entry.task.id) },
            )
        }
    }
}

@Composable
private fun CountdownPill(
    item: CountdownItem,
    onClick: () -> Unit,
) {
    val task = item.entry.task
    val overdue = item.daysLeft < 0L
    val badgeBg = if (overdue) MaterialTheme.colorScheme.error else LimeAccent
    val badgeFg = if (overdue) MaterialTheme.colorScheme.onError else LimeInk
    val compactBadge = when {
        item.daysLeft < 0L -> "${-item.daysLeft}d late"
        item.daysLeft == 0L -> "Today"
        item.daysLeft == 1L -> "Tomorrow"
        else -> "${item.daysLeft}d left"
    }

    Row(
        Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.card)
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick)
            .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            compactBadge,
            style = MaterialTheme.typography.labelSmall,
            color = badgeFg,
            maxLines = 1,
            modifier = Modifier
                .clip(CircleShape)
                .background(badgeBg)
                .padding(horizontal = 9.dp, vertical = 4.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            task.title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
