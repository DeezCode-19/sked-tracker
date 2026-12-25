package com.upnext.app.ui.subjects

import android.app.TimePickerDialog
import android.content.Context
import android.text.format.DateFormat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upnext.app.SchoolViewModel
import com.upnext.app.data.AttendanceRecord
import com.upnext.app.data.AttendanceStatus
import com.upnext.app.domain.AttendanceSummary
import com.upnext.app.domain.StudyExtras
import com.upnext.app.ui.components.AddRow
import com.upnext.app.ui.components.CategorySvgTile
import com.upnext.app.ui.components.DayStrip
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.LargeTitle
import com.upnext.app.ui.components.ListRow
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.components.TaskRow
import com.upnext.app.ui.components.ValueRow
import com.upnext.app.ui.dayName
import com.upnext.app.ui.formatDate
import com.upnext.app.ui.formatRange
import com.upnext.app.ui.formatTime
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.SubjectCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectId: Long,
    vm: SchoolViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onOpenTask: (Long) -> Unit,
    onAddTask: () -> Unit,
) {
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val schedule by vm.schedule.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val allAttendance by vm.attendance.collectAsStateWithLifecycle()
    val now by vm.now.collectAsStateWithLifecycle()

    val subject = subjects.firstOrNull { it.id == subjectId }
    val sessions = schedule.filter { it.session.subjectId == subjectId }
    val subjectTasks = tasks.filter { it.task.subjectId == subjectId }
    val subjectAttendance = remember(allAttendance, subjectId) {
        allAttendance.filter { it.subjectId == subjectId }
    }
    val maxAbsences = subject?.maxAbsences ?: 5
    val summary = remember(subjectAttendance, maxAbsences) {
        StudyExtras.summarizeAttendance(subjectAttendance, maxAbsences)
    }
    var addSessionOpen by remember { mutableStateOf(false) }
    var showAllAttendance by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    TextButton(onClick = onEdit, enabled = subject != null) {
                        Text("Edit", style = MaterialTheme.typography.titleSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        if (subject == null) return@Scaffold
        val category = SubjectCategory.from(subject.category)

        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    CategorySvgTile(iconRes = category.iconRes, shade = subject.shade, size = 46.dp, iconSize = 23.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        if (subject.code.isNotBlank()) {
                            Text(subject.code.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(category.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                LargeTitle(subject.name, modifier = Modifier.padding(top = 0.dp))
            }

            if (subject.room.isNotBlank() || subject.professor.isNotBlank()) {
                item {
                    GroupedSection {
                        if (subject.room.isNotBlank()) ValueRow("Room", subject.room)
                        if (subject.room.isNotBlank() && subject.professor.isNotBlank()) RowDivider()
                        if (subject.professor.isNotBlank()) ValueRow("Professor", subject.professor)
                    }
                }
            }

            item {
                GroupedSection(header = "Class times") {
                    sessions.forEach { entry ->
                        val s = entry.session
                        ListRow(
                            title = dayName(s.dayOfWeek),
                            subtitle = formatRange(s.startMinute, s.endMinute),
                            trailing = {
                                IconButton(onClick = { vm.deleteSession(s) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove class time", tint = MaterialTheme.colorScheme.outline)
                                }
                            },
                        )
                        RowDivider()
                    }
                    AddRow("Add class time") { addSessionOpen = true }
                }
            }

            item {
                GroupedSection(header = "Attendance") {
                    AttendanceSummaryBlock(summary = summary)
                    RowDivider()
                    AttendanceQuickLogRow(
                        onLog = { status ->
                            vm.logAttendance(subjectId, status, now.toLocalDate().toEpochDay())
                        },
                    )
                    if (subjectAttendance.isNotEmpty()) {
                        RowDivider()
                        val visibleRecords = if (showAllAttendance) subjectAttendance else subjectAttendance.take(6)
                        visibleRecords.forEachIndexed { index, record ->
                            if (index > 0) RowDivider()
                            AttendanceRecordRow(
                                record = record,
                                onDelete = { vm.deleteAttendance(record) },
                            )
                        }
                        if (subjectAttendance.size > 6) {
                            RowDivider()
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { showAllAttendance = !showAllAttendance }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    if (showAllAttendance) "Show recent" else "Show all (${subjectAttendance.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item {
                GroupedSection(header = "Tasks") {
                    subjectTasks.forEach { entry ->
                        TaskRow(
                            entry = entry,
                            today = now.toLocalDate(),
                            showSubject = false,
                            onToggle = { vm.setTaskDone(entry.task.id, it) },
                            onClick = { onOpenTask(entry.task.id) },
                        )
                        RowDivider(56.dp)
                    }
                    AddRow("Add task", onAddTask)
                }
            }
        }
    }

    if (addSessionOpen) {
        AddSessionDialog(
            onDismiss = { addSessionOpen = false },
            onAdd = { days, start, end ->
                vm.addSessions(subjectId, days, start, end)
                addSessionOpen = false
            },
        )
    }
}

@Composable
private fun AttendanceSummaryBlock(summary: AttendanceSummary) {
    val targetRatio = (summary.absent.toFloat() / summary.maxAbsences.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val progress by animateFloatAsState(targetValue = targetRatio, label = "attendance-progress")
    val pillBg: Color
    val pillFg: Color
    val pillText: String
    when {
        summary.overLimit -> {
            pillBg = MaterialTheme.colorScheme.errorContainer
            pillFg = MaterialTheme.colorScheme.onErrorContainer
            pillText = "Limit reached"
        }
        summary.nearLimit -> {
            pillBg = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
            pillFg = MaterialTheme.colorScheme.error
            pillText = "${summary.remainingAbsences} left"
        }
        else -> {
            pillBg = LimeAccent
            pillFg = LimeInk
            pillText = "${summary.remainingAbsences} left"
        }
    }

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Absences: ${summary.absent} / ${summary.maxAbsences}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(pillBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(pillText, style = MaterialTheme.typography.labelSmall, color = pillFg)
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (progress > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            if (summary.overLimit || summary.nearLimit) MaterialTheme.colorScheme.error
                            else LimeAccent,
                        ),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${summary.present} present · ${summary.late} late · ${summary.absent} absent",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AttendanceQuickLogRow(onLog: (AttendanceStatus) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            "Log today",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AttendanceLogPill(
                label = AttendanceStatus.Present.label,
                background = LimeAccent,
                contentColor = LimeInk,
                modifier = Modifier.weight(1f),
                onClick = { onLog(AttendanceStatus.Present) },
            )
            AttendanceLogPill(
                label = AttendanceStatus.Late.label,
                background = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                onClick = { onLog(AttendanceStatus.Late) },
            )
            AttendanceLogPill(
                label = AttendanceStatus.Absent.label,
                background = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
                onClick = { onLog(AttendanceStatus.Absent) },
            )
        }
    }
}

@Composable
private fun AttendanceLogPill(
    label: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = contentColor)
    }
}

@Composable
private fun AttendanceRecordRow(record: AttendanceRecord, onDelete: () -> Unit) {
    val status = AttendanceStatus.from(record.status)
    val (badgeBg, badgeFg) = when (status) {
        AttendanceStatus.Present -> LimeAccent to LimeInk
        AttendanceStatus.Late -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurface
        AttendanceStatus.Absent -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f) to MaterialTheme.colorScheme.error
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                formatDate(record.epochDay),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (record.note.isNotBlank()) {
                Text(
                    record.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(CircleShape)
                .background(badgeBg)
                .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
            Text(status.label, style = MaterialTheme.typography.labelSmall, color = badgeFg)
        }
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = "Remove attendance record",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun AddSessionDialog(onDismiss: () -> Unit, onAdd: (Set<Int>, Int, Int) -> Unit) {
    val context = LocalContext.current
    var days by remember { mutableStateOf(emptySet<Int>()) }
    var start by remember { mutableIntStateOf(9 * 60) }
    var end by remember { mutableIntStateOf(10 * 60 + 30) }
    val validTimes = end > start

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Add class time", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text("Days", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                DayStrip(
                    selected = days,
                    onToggle = { d -> days = if (d in days) days - d else days + d },
                    circleSize = 34.dp,
                    shortLabels = true,
                )
                Spacer(Modifier.height(12.dp))
                ValueRow("Starts", formatTime(start)) {
                    pickTime(context, start) { picked ->
                        start = picked
                        if (end <= picked) end = (picked + 90).coerceAtMost(23 * 60 + 59)
                    }
                }
                ValueRow("Ends", formatTime(end)) {
                    pickTime(context, end) { end = it }
                }
                if (!validTimes) {
                    Text("End time must be after start time.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(days, start, end) }, enabled = days.isNotEmpty() && validTimes) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun pickTime(context: Context, initialMinute: Int, onPicked: (Int) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute -> onPicked(hour * 60 + minute) },
        initialMinute / 60,
        initialMinute % 60,
        DateFormat.is24HourFormat(context),
    ).show()
}
