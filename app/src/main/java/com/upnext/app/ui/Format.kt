package com.upnext.app.ui

import com.upnext.app.data.ClassSession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
private val shortDate = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
private val fullDate = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())

/** Greeting matching reference style: small muted "Good Morning" on top, bold "AL-DISON" underneath. */
fun greetingText(now: LocalDateTime, name: String): Pair<String, String> {
    val salutation = when (now.hour) {
        in 5..11 -> "Good Morning"
        in 12..17 -> "Good Afternoon"
        else -> "Good Evening"
    }
    val displayName = name.trim().ifEmpty { "Student" }
    return salutation to displayName
}

fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("[\\s-]+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "U"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

fun formatTime(minuteOfDay: Int): String {
    val safe = minuteOfDay.coerceIn(0, 1439)
    return LocalTime.of(safe / 60, safe % 60).format(timeFormatter)
}

fun formatRange(start: Int, end: Int): String = "${formatTime(start)} - ${formatTime(end)}"

fun formatDuration(minutes: Long): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0L -> "$m min"
        m == 0L -> "$h hr"
        else -> "$h hr $m min"
    }
}

fun dayName(dayOfWeek: Int, short: Boolean = false): String =
    DayOfWeek.of(dayOfWeek).getDisplayName(if (short) TextStyle.SHORT else TextStyle.FULL, Locale.getDefault())

fun relativeDay(date: LocalDate, today: LocalDate): String = when {
    date == today -> "Today"
    date == today.plusDays(1) -> "Tomorrow"
    date.isBefore(today.plusDays(7)) -> dayName(date.dayOfWeek.value)
    else -> date.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
}

fun isOverdue(epochDay: Long?, today: LocalDate): Boolean =
    epochDay != null && epochDay < today.toEpochDay()

fun dueLabel(epochDay: Long?, today: LocalDate): String? {
    if (epochDay == null) return null
    val date = LocalDate.ofEpochDay(epochDay)
    val days = epochDay - today.toEpochDay()
    return when {
        days < 0 -> "Overdue · ${date.format(shortDate)}"
        days == 0L -> "Due today"
        days == 1L -> "Due tomorrow"
        days < 7 -> "Due ${dayName(date.dayOfWeek.value, short = true)}"
        else -> "Due ${date.format(shortDate)}"
    }
}

fun formatDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(fullDate)

fun scheduleSummary(sessions: List<ClassSession>): String? {
    if (sessions.isEmpty()) return null
    val sorted = sessions.sortedWith(compareBy({ it.dayOfWeek }, { it.startMinute }))
    val days = sorted.map { it.dayOfWeek }.distinct().joinToString(", ") { dayName(it, short = true) }
    val starts = sorted.map { it.startMinute }.distinct()
    return if (starts.size == 1) "$days at ${formatTime(starts.first())}" else days
}
