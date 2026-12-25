package com.upnext.app.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upnext.app.SchoolViewModel
import com.upnext.app.domain.StudyExtras
import com.upnext.app.domain.TaskGroups
import com.upnext.app.ui.components.EmptyState
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.components.SegmentedControl
import com.upnext.app.ui.components.TaskRow
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk

@Composable
fun TasksScreen(vm: SchoolViewModel, onOpenTask: (Long) -> Unit, onAddTask: () -> Unit) {
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val now by vm.now.collectAsStateWithLifecycle()
    val today = now.toLocalDate()

    var showDone by rememberSaveable { mutableStateOf(false) }
    val visible = remember(tasks, showDone) { tasks.filter { it.task.isDone == showDone } }
    val groups = remember(visible, showDone, today) {
        if (showDone) listOf("Completed" to visible) else TaskGroups.byDueDate(visible, today)
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp + navBottom),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "Tasks",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(LimeAccent)
                        .clickable(onClick = onAddTask)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = null,
                        tint = LimeInk,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("New Task", style = MaterialTheme.typography.labelLarge, color = LimeInk)
                }
            }
        }
        item {
            SegmentedControl(
                options = listOf("To do", "Done"),
                selectedIndex = if (showDone) 1 else 0,
                onSelect = { showDone = it == 1 },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        if (visible.isEmpty()) {
            item {
                if (showDone) {
                    EmptyState("Nothing done yet", "Tasks you check off show up here.")
                } else {
                    EmptyState(
                        "All clear",
                        "Tap New Task above for a full task form, or tap + in the navbar for a quick add.",
                        actionLabel = "Create detailed task",
                        onAction = onAddTask,
                    )
                }
            }
        } else {
            groups.forEach { (label, items) ->
                item(key = label) {
                    GroupedSection(header = label, modifier = Modifier.animateItem()) {
                        items.forEachIndexed { index, entry ->
                            if (index > 0) RowDivider(56.dp)
                            val dueDay = entry.task.dueEpochDay
                            if (!showDone && entry.task.pinned && dueDay != null) {
                                val daysLeft = dueDay - today.toEpochDay()
                                val overdue = daysLeft < 0L
                                Column(Modifier.fillMaxWidth()) {
                                    TaskRow(
                                        entry = entry,
                                        today = today,
                                        onToggle = { vm.setTaskDone(entry.task.id, it) },
                                        onClick = { onOpenTask(entry.task.id) },
                                    )
                                    Text(
                                        "Pinned · ${StudyExtras.countdownBadge(daysLeft)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (overdue) MaterialTheme.colorScheme.onError else LimeInk,
                                        modifier = Modifier
                                            .padding(start = 54.dp, end = 16.dp, bottom = 10.dp)
                                            .clip(CircleShape)
                                            .background(if (overdue) MaterialTheme.colorScheme.error else LimeAccent)
                                            .clickable { onOpenTask(entry.task.id) }
                                            .padding(horizontal = 9.dp, vertical = 3.dp),
                                    )
                                }
                            } else {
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
        }
    }
}
