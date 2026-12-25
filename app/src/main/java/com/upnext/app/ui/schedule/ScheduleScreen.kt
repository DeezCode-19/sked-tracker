package com.upnext.app.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upnext.app.SchoolViewModel
import com.upnext.app.ui.components.ClassRow
import com.upnext.app.ui.components.DayStrip
import com.upnext.app.ui.components.EmptyState
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.dayName
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk

@Composable
fun ScheduleScreen(
    vm: SchoolViewModel,
    onOpenSubject: (Long) -> Unit,
    onScanSchedule: () -> Unit = {},
) {
    val schedule by vm.schedule.collectAsStateWithLifecycle()
    val now by vm.now.collectAsStateWithLifecycle()
    val todayDay = now.dayOfWeek.value

    var selectedDay by rememberSaveable { mutableIntStateOf(todayDay) }
    val daysWithClasses = remember(schedule) { schedule.map { it.session.dayOfWeek }.toSet() }
    val dayEntries = remember(schedule, selectedDay) { schedule.filter { it.session.dayOfWeek == selectedDay } }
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
                    "Schedule",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    "Upload COR",
                    style = MaterialTheme.typography.labelLarge,
                    color = LimeInk,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(LimeAccent)
                        .clickable(onClick = onScanSchedule)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                )
            }
        }
        item {
            DayStrip(
                selected = setOf(selectedDay),
                onToggle = { selectedDay = it },
                today = todayDay,
                marked = daysWithClasses,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        item {
            if (dayEntries.isEmpty()) {
                EmptyState(
                    title = "No classes on ${dayName(selectedDay)}",
                    message = "Open a subject to add its class times.",
                )
            } else {
                GroupedSection(header = dayName(selectedDay), footer = "${dayEntries.size} ${if (dayEntries.size == 1) "class" else "classes"}") {
                    dayEntries.forEachIndexed { index, entry ->
                        if (index > 0) RowDivider()
                        ClassRow(entry = entry, onClick = { onOpenSubject(entry.session.subjectId) })
                    }
                }
            }
        }
    }
}
