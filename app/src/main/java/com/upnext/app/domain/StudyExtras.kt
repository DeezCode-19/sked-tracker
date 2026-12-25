package com.upnext.app.domain

import com.upnext.app.data.AttendanceRecord
import com.upnext.app.data.AttendanceStatus
import com.upnext.app.data.TaskEntry
import com.upnext.app.data.TaskKind
import java.time.LocalDate

data class CountdownItem(
    val entry: TaskEntry,
    val daysLeft: Long,
)

data class AttendanceSummary(
    val present: Int,
    val late: Int,
    val absent: Int,
    val maxAbsences: Int,
) {
    val totalLogged: Int get() = present + late + absent
    val remainingAbsences: Int get() = (maxAbsences - absent).coerceAtLeast(0)
    val overLimit: Boolean get() = absent > maxAbsences
    val nearLimit: Boolean get() = maxAbsences > 0 && remainingAbsences <= 1
}

object StudyExtras {

    /**
     * Returns active countdown tasks sorted soonest-first:
     * any open task with a due date that is explicitly pinned,
     * OR any open Exam due within the next 30 days.
     */
    fun countdowns(tasks: List<TaskEntry>, today: LocalDate, limit: Int = 5): List<CountdownItem> {
        val todayEpoch = today.toEpochDay()
        return tasks
            .asSequence()
            .filter { !it.task.isDone && it.task.dueEpochDay != null }
            .map { entry -> CountdownItem(entry = entry, daysLeft = entry.task.dueEpochDay!! - todayEpoch) }
            .filter { item ->
                item.entry.task.pinned ||
                    (item.entry.task.kind == TaskKind.Exam.name && item.daysLeft in 0..30)
            }
            .sortedWith(compareBy<CountdownItem> { it.daysLeft }.thenBy { it.entry.task.createdAt })
            .take(limit)
            .toList()
    }

    fun countdownBadge(daysLeft: Long): String = when {
        daysLeft < 0L -> "${-daysLeft}d overdue"
        daysLeft == 0L -> "Today"
        daysLeft == 1L -> "Tomorrow"
        else -> "$daysLeft days left"
    }

    fun summarizeAttendance(records: List<AttendanceRecord>, maxAbsences: Int): AttendanceSummary {
        var present = 0
        var late = 0
        var absent = 0
        for (r in records) {
            when (AttendanceStatus.from(r.status)) {
                AttendanceStatus.Present -> present++
                AttendanceStatus.Late -> late++
                AttendanceStatus.Absent -> absent++
            }
        }
        return AttendanceSummary(
            present = present,
            late = late,
            absent = absent,
            maxAbsences = maxAbsences.coerceAtLeast(1),
        )
    }
}
