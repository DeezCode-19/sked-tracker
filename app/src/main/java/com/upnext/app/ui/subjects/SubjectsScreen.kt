package com.upnext.app.ui.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upnext.app.SchoolViewModel
import com.upnext.app.domain.StudyExtras
import com.upnext.app.ui.components.CategorySvgTile
import com.upnext.app.ui.components.EmptyState
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.ListRow
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.scheduleSummary
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.SubjectCategory
import com.upnext.app.ui.theme.card

@Composable
fun SubjectsScreen(
    vm: SchoolViewModel,
    onOpenSubject: (Long) -> Unit,
    onAddSubject: () -> Unit,
    onScanSchedule: () -> Unit = {},
) {
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    val schedule by vm.schedule.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val sessionsBySubject = remember(schedule) { schedule.groupBy({ it.session.subjectId }, { it.session }) }
    val attendanceBySubject = remember(attendance) { attendance.groupBy { it.subjectId } }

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
                    "Subjects",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Upload COR",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.card)
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .clickable(onClick = onScanSchedule)
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .clickable(onClick = onAddSubject)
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
                        Text("Add", style = MaterialTheme.typography.labelLarge, color = LimeInk)
                    }
                }
            }
        }
        if (subjects.isEmpty()) {
            item {
                EmptyState(
                    title = "No subjects yet",
                    message = "Add your subjects for this term, then set their weekly class times.",
                    actionLabel = "Add subject",
                    onAction = onAddSubject,
                )
            }
        } else {
            item {
                GroupedSection(footer = "${subjects.size} ${if (subjects.size == 1) "subject" else "subjects"}") {
                    subjects.forEachIndexed { index, subject ->
                        if (index > 0) RowDivider(68.dp)
                        val summary = scheduleSummary(sessionsBySubject[subject.id].orEmpty()) ?: "No class times yet"
                        val attendanceSummary = StudyExtras.summarizeAttendance(
                            attendanceBySubject[subject.id].orEmpty(),
                            subject.maxAbsences,
                        )
                        val category = SubjectCategory.from(subject.category)
                        ListRow(
                            title = subject.name,
                            subtitle = listOf(subject.code, summary).filter { it.isNotBlank() }.joinToString(" · "),
                            leading = { CategorySvgTile(iconRes = category.iconRes, shade = subject.shade) },
                            trailing = if (attendanceSummary.absent > 0) {
                                {
                                    val warn = attendanceSummary.nearLimit || attendanceSummary.overLimit
                                    Box(
                                        Modifier
                                            .clip(CircleShape)
                                            .background(
                                                if (warn) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                                else MaterialTheme.colorScheme.surfaceVariant,
                                            )
                                            .padding(horizontal = 9.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            "${attendanceSummary.absent}/${subject.maxAbsences} abs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (warn) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                            showChevron = true,
                            onClick = { onOpenSubject(subject.id) },
                        )
                    }
                }
            }
        }
    }
}
