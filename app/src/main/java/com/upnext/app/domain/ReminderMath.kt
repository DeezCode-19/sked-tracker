package com.upnext.app.domain

import com.upnext.app.data.ScheduleEntry
import java.time.LocalDate
import java.time.LocalDateTime

data class ScheduledClassReminder(
    val entry: ScheduleEntry,
    val classStart: LocalDateTime,
    val triggerAt: LocalDateTime,
)

/**
 * Pure date/time math for automatic class & daily summary reminders.
 * Kept free of Android APIs so it can be unit tested directly.
 */
object ReminderMath {

    /**
     * Finds the next upcoming class whose reminder time (start - minutesBefore)
     * is strictly after [now]. Scans today through 7 days ahead.
     */
    fun nextClassReminder(
        schedule: List<ScheduleEntry>,
        now: LocalDateTime,
        minutesBefore: Int,
    ): ScheduledClassReminder? {
        if (schedule.isEmpty() || minutesBefore <= 0) return null
        val today = now.toLocalDate()
        var best: ScheduledClassReminder? = null

        for (offset in 0..7) {
            val date = today.plusDays(offset.toLong())
            val day = date.dayOfWeek.value
            val classes = schedule.filter { it.session.dayOfWeek == day }
            for (entry in classes) {
                val start = date.atStartOfDay().plusMinutes(entry.session.startMinute.toLong())
                val trigger = start.minusMinutes(minutesBefore.toLong())
                if (trigger.isAfter(now)) {
                    if (best == null || trigger.isBefore(best.triggerAt)) {
                        best = ScheduledClassReminder(entry = entry, classStart = start, triggerAt = trigger)
                    }
                }
            }
            if (best != null && offset > 0) break
        }
        return best
    }

    /**
     * Computes the next trigger timestamp for the daily task summary at [hour]:00.
     * Returns null when [hour] < 0 (disabled).
     */
    fun nextDailySummary(now: LocalDateTime, hour: Int): LocalDateTime? {
        if (hour !in 0..23) return null
        val todayTarget = LocalDate.from(now).atTime(hour, 0)
        return if (todayTarget.isAfter(now)) todayTarget else todayTarget.plusDays(1)
    }
}
