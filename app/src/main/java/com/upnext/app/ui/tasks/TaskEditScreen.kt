package com.upnext.app.ui.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upnext.app.SchoolViewModel
import com.upnext.app.data.Task
import com.upnext.app.data.TaskKind
import com.upnext.app.ui.components.FormTextField
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.ListRow
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.components.SubjectDot
import com.upnext.app.ui.components.ValueRow
import com.upnext.app.ui.formatDate
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.LocalDarkTheme
import com.upnext.app.ui.theme.MonoWhite
import com.upnext.app.ui.theme.iconRes
import java.time.LocalDate

private const val DAY_MILLIS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(taskId: Long, presetSubjectId: Long?, vm: SchoolViewModel, onClose: () -> Unit) {
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val isNew = taskId == 0L
    val isDark = LocalDarkTheme.current

    var original by remember { mutableStateOf<Task?>(null) }
    var loaded by rememberSaveable { mutableStateOf(isNew) }
    var title by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(TaskKind.Assignment) }
    var subjectId by rememberSaveable { mutableStateOf(presetSubjectId) }
    var due by rememberSaveable { mutableStateOf<Long?>(null) }
    var pinned by rememberSaveable { mutableStateOf(false) }
    var pinnedTouched by rememberSaveable { mutableStateOf(false) }

    var subjectMenuOpen by remember { mutableStateOf(false) }
    var datePickerOpen by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) {
        if (!isNew) {
            val task = vm.loadTask(taskId)
            original = task
            if (!loaded && task != null) {
                title = task.title
                notes = task.notes
                kind = TaskKind.from(task.kind)
                subjectId = task.subjectId
                due = task.dueEpochDay
                pinned = task.pinned
                pinnedTouched = true
                loaded = true
            }
        }
    }

    val canSave = title.isNotBlank() && (isNew || original != null) && !saving

    fun save() {
        if (saving) return
        saving = true
        val base = original ?: Task(title = "")
        vm.saveTask(
            base.copy(
                title = title.trim(),
                notes = notes.trim(),
                kind = kind.name,
                subjectId = subjectId,
                dueEpochDay = due,
                pinned = pinned && due != null,
            )
        )
        onClose()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (isNew) "New Task" else "Edit Task", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                },
                actions = {
                    TextButton(onClick = ::save, enabled = canSave) {
                        Text("Save", style = MaterialTheme.typography.titleSmall)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            GroupedSection {
                FormTextField(value = title, onValueChange = { title = it }, placeholder = "Title")
            }

            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskKind.entries.forEach { k ->
                    val selected = kind == k
                    FilterChip(
                        selected = selected,
                        onClick = {
                            kind = k
                            if (isNew && k == TaskKind.Exam && !pinnedTouched) {
                                pinned = true
                            }
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(k.iconRes()),
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text(k.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            GroupedSection {
                Box {
                    ValueRow(
                        label = "Subject",
                        value = subjects.firstOrNull { it.id == subjectId }?.name ?: "None",
                        onClick = { subjectMenuOpen = true },
                    )
                    DropdownMenu(expanded = subjectMenuOpen, onDismissRequest = { subjectMenuOpen = false }) {
                        DropdownMenuItem(text = { Text("None") }, onClick = { subjectId = null; subjectMenuOpen = false })
                        subjects.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s.name) },
                                leadingIcon = { SubjectDot(s.shade) },
                                onClick = { subjectId = s.id; subjectMenuOpen = false },
                            )
                        }
                    }
                }
                RowDivider()
                ValueRow(
                    label = "Due date",
                    value = due?.let(::formatDate) ?: "None",
                    onClick = { datePickerOpen = true },
                )
                if (due != null) {
                    RowDivider()
                    ListRow(
                        title = "Remove due date",
                        onClick = { due = null },
                        showChevron = false,
                        titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                RowDivider()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (due != null) {
                                pinned = !pinned
                                pinnedTouched = true
                            } else {
                                datePickerOpen = true
                            }
                        }
                        .heightIn(min = 58.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Pin countdown on Today",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            if (due != null) "Shows days left on Today" else "Set a due date to show a countdown",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = pinned && due != null,
                        onCheckedChange = {
                            pinned = it
                            pinnedTouched = true
                        },
                        enabled = due != null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = LimeInk,
                            checkedTrackColor = LimeAccent,
                            uncheckedThumbColor = MonoWhite,
                            uncheckedTrackColor = if (isDark) Color(0xFF3A3A42) else Color(0xFFD4D4D8),
                        ),
                    )
                }
            }

            GroupedSection(header = "Notes") {
                FormTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = "Pages, instructions, links...",
                    singleLine = false,
                    minLines = 4,
                )
            }

            if (!isNew && original != null) {
                GroupedSection {
                    ListRow(
                        title = "Delete task",
                        onClick = {
                            original?.let { vm.deleteTask(it) }
                            onClose()
                        },
                        showChevron = false,
                        titleColor = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (datePickerOpen) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (due ?: LocalDate.now().toEpochDay()) * DAY_MILLIS,
        )
        DatePickerDialog(
            onDismissRequest = { datePickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { due = it / DAY_MILLIS }
                    datePickerOpen = false
                }) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = { datePickerOpen = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
