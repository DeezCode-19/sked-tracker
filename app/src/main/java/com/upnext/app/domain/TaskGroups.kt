package com.upnext.app.domain

import com.upnext.app.data.TaskEntry
import java.time.LocalDate

/** Splits open tasks into sections like "Overdue", "Today", "This week". */
object TaskGroups {

    fun byDueDate(tasks: List<TaskEntry>, today: LocalDate): List<Pair<String, List<TaskEntry>>> {
        val t = today.toEpochDay()
        val groups = linkedMapOf<String, MutableList<TaskEntry>>(
            "Overdue" to mutableListOf(),
            "Today" to mutableListOf(),
            "Tomorrow" to mutableListOf(),
            "This week" to mutableListOf(),
            "Later" to mutableListOf(),
            "No due date" to mutableListOf(),
        )
        for (entry in tasks) {
            val due = entry.task.dueEpochDay
            val key = when {
                due == null -> "No due date"
                due < t -> "Overdue"
                due == t -> "Today"
                due == t + 1 -> "Tomorrow"
                due < t + 7 -> "This week"
                else -> "Later"
            }
            groups.getValue(key).add(entry)
        }
        return groups.filterValues { it.isNotEmpty() }.map { it.key to it.value.toList() }
    }
}
