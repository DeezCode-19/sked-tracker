package com.upnext.app.domain

import com.upnext.app.data.ScheduleEntry
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/** Everything the Today screen needs, computed from the schedule and the current time. */
data class TodayState(
    val current: ScheduleEntry? = null,   // class happening right now
    val next: ScheduleEntry? = null,      // next class to start
    val nextDate: LocalDate? = null,      // which day the next class is on
    val minutesUntilNext: Long? = null,
    val todaysClasses: List<ScheduleEntry> = emptyList(),
)

/** Pure logic, no Android code, so it is easy to unit test. */
object UpNext {

    fun compute(schedule: List<ScheduleEntry>, now: LocalDateTime): TodayState {
        val today = now.toLocalDate()
        val nowMinute = now.hour * 60 + now.minute

        val todays = classesOn(schedule, today.dayOfWeek.value)
        val current = todays.firstOrNull {
            nowMinute >= it.session.startMinute && nowMinute < it.session.endMinute
        }

        // Look for the next class later today, then up to 7 days ahead.
        var next: ScheduleEntry? = null
        var nextDate: LocalDate? = null
        for (offset in 0..7) {
            val date = today.plusDays(offset.toLong())
            val candidates = classesOn(schedule, date.dayOfWeek.value)
            val found = if (offset == 0) {
                candidates.firstOrNull { it.session.startMinute > nowMinute }
            } else {
                candidates.firstOrNull()
            }
            if (found != null) {
                next = found
                nextDate = date
                break
            }
        }

        val minutesUntil = if (next != null && nextDate != null) {
            val start = nextDate.atStartOfDay().plusMinutes(next.session.startMinute.toLong())
            Duration.between(now.withSecond(0).withNano(0), start).toMinutes()
        } else {
            null
        }

        return TodayState(
            current = current,
            next = next,
            nextDate = nextDate,
            minutesUntilNext = minutesUntil,
            todaysClasses = todays,
        )
    }

    private fun classesOn(schedule: List<ScheduleEntry>, dayOfWeek: Int) =
        schedule.filter { it.session.dayOfWeek == dayOfWeek }.sortedBy { it.session.startMinute }
}
