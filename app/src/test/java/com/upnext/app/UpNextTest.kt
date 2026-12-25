package com.upnext.app

import com.upnext.app.data.AttendanceRecord
import com.upnext.app.data.AttendanceStatus
import com.upnext.app.data.BackupCodec
import com.upnext.app.data.BackupPayload
import com.upnext.app.data.BackupProfile
import com.upnext.app.data.ClassSession
import com.upnext.app.data.ScheduleEntry
import com.upnext.app.data.Subject
import com.upnext.app.data.Task
import com.upnext.app.data.TaskEntry
import com.upnext.app.data.TaskKind
import com.upnext.app.domain.OcrLine
import com.upnext.app.domain.ReminderMath
import com.upnext.app.domain.ScheduleOcrParser
import com.upnext.app.domain.StudyExtras
import com.upnext.app.domain.TaskGroups
import com.upnext.app.domain.UpNext
import com.upnext.app.ui.theme.SubjectCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class UpNextTest {

    private fun entry(name: String, day: Int, start: Int, end: Int) = ScheduleEntry(
        session = ClassSession(subjectId = 1, dayOfWeek = day, startMinute = start, endMinute = end),
        subjectName = name, subjectCode = "", room = "", professor = "", shade = 0,
    )

    // Monday 2026-12-21
    private val monday = LocalDate.of(2026, 12, 21)

    private val schedule = listOf(
        entry("Math", 1, 9 * 60, 10 * 60 + 30),
        entry("Programming", 1, 13 * 60, 14 * 60 + 30),
        entry("Ethics", 3, 8 * 60, 9 * 60),
    )

    @Test
    fun beforeFirstClass_nextIsFirstClassToday() {
        val state = UpNext.compute(schedule, monday.atTime(8, 30))
        assertNull(state.current)
        assertEquals("Math", state.next?.subjectName)
        assertEquals(30L, state.minutesUntilNext)
        assertEquals(2, state.todaysClasses.size)
    }

    @Test
    fun duringClass_currentAndNextAreSet() {
        val state = UpNext.compute(schedule, monday.atTime(9, 45))
        assertEquals("Math", state.current?.subjectName)
        assertEquals("Programming", state.next?.subjectName)
        assertEquals(monday, state.nextDate)
    }

    @Test
    fun afterLastClass_nextIsOnALaterDay() {
        val state = UpNext.compute(schedule, monday.atTime(18, 0))
        assertNull(state.current)
        assertEquals("Ethics", state.next?.subjectName)
        assertEquals(monday.plusDays(2), state.nextDate)
    }

    @Test
    fun emptySchedule_nothingNext() {
        val state = UpNext.compute(emptyList(), LocalDateTime.of(2026, 12, 21, 10, 0))
        assertNull(state.next)
        assertNull(state.minutesUntilNext)
    }

    @Test
    fun tasksAreGroupedByDueDate() {
        fun task(title: String, due: LocalDate?) =
            TaskEntry(Task(title = title, dueEpochDay = due?.toEpochDay()), null, null)

        val groups = TaskGroups.byDueDate(
            listOf(
                task("Late essay", monday.minusDays(1)),
                task("Quiz", monday),
                task("Lab", monday.plusDays(3)),
                task("Reading", null),
            ),
            monday,
        )
        assertEquals(listOf("Overdue", "Today", "This week", "No due date"), groups.map { it.first })
    }

    @Test
    fun nextClassReminder_triggersTenMinutesBeforeClass() {
        val next = ReminderMath.nextClassReminder(schedule, monday.atTime(8, 30), minutesBefore = 10)
        assertEquals("Math", next?.entry?.subjectName)
        assertEquals(monday.atTime(8, 50), next?.triggerAt)
    }

    @Test
    fun nextClassReminder_skipsPassedWindowAndPicksNextClass() {
        // At 8:55 AM, Math's 8:50 AM reminder has already passed, so next is Programming at 12:50 PM
        val next = ReminderMath.nextClassReminder(schedule, monday.atTime(8, 55), minutesBefore = 10)
        assertEquals("Programming", next?.entry?.subjectName)
        assertEquals(monday.atTime(12, 50), next?.triggerAt)
    }

    @Test
    fun nextDailySummary_schedulesTodayOrTomorrow() {
        assertEquals(monday.atTime(8, 0), ReminderMath.nextDailySummary(monday.atTime(7, 30), hour = 8))
        assertEquals(monday.plusDays(1).atTime(8, 0), ReminderMath.nextDailySummary(monday.atTime(8, 5), hour = 8))
        assertNull(ReminderMath.nextDailySummary(monday.atTime(7, 30), hour = -1))
    }

    @Test
    fun backupCodec_fullRoundTripPreservesSubjectsSessionsTasksAndAttendance() {
        val original = BackupPayload(
            version = 1,
            mode = "full",
            exportedAt = 1_700_000_000_000L,
            profile = BackupProfile(
                name = "Al-Dison",
                semester = "2nd Sem 2026",
                schoolDays = setOf(1, 2, 3, 4, 5),
                darkMode = true,
                classReminderMinutes = 15,
                dailySummaryHour = 7,
            ),
            subjects = listOf(
                Subject(
                    id = 1L,
                    name = "Calculus",
                    code = "MATH 101",
                    room = "Room 204",
                    professor = "Dr. \"Ana\" Reyes",
                    shade = 2,
                    category = "Math",
                    maxAbsences = 6,
                ),
            ),
            sessions = listOf(
                ClassSession(subjectId = 1L, dayOfWeek = 1, startMinute = 9 * 60, endMinute = 10 * 60 + 30),
            ),
            tasks = listOf(
                Task(
                    subjectId = 1L,
                    title = "Midterm Exam",
                    notes = "Chapters 1 to 4\nBring calculator",
                    kind = TaskKind.Exam.name,
                    dueEpochDay = monday.plusDays(4).toEpochDay(),
                    isDone = false,
                    createdAt = 10_000L,
                    pinned = true,
                ),
            ),
            attendance = listOf(
                AttendanceRecord(
                    subjectId = 1L,
                    epochDay = monday.toEpochDay(),
                    status = AttendanceStatus.Absent.name,
                    note = "Fever",
                    createdAt = 20_000L,
                ),
            ),
        )

        val encoded = BackupCodec.encode(original)
        val decoded = BackupCodec.decode(encoded).getOrThrow()

        assertEquals("full", decoded.mode)
        assertEquals(original.exportedAt, decoded.exportedAt)
        assertEquals(original.profile, decoded.profile)
        assertEquals(1, decoded.subjects.size)
        assertEquals(original.subjects.first(), decoded.subjects.first())
        assertEquals(original.sessions, decoded.sessions)
        assertEquals(original.tasks, decoded.tasks)
        assertEquals(original.attendance, decoded.attendance)
    }

    @Test
    fun backupCodec_scheduleOnlyExportExcludesTasksAndProfile() {
        val original = BackupPayload(
            mode = "schedule",
            exportedAt = 1_700_000_000_000L,
            subjects = listOf(
                Subject(id = 10L, name = "Ethics", code = "ETH 101", room = "Room 310"),
            ),
            sessions = listOf(
                ClassSession(subjectId = 10L, dayOfWeek = 3, startMinute = 8 * 60, endMinute = 9 * 60),
            ),
        )

        val decoded = BackupCodec.decode(BackupCodec.encode(original)).getOrThrow()

        assertEquals("schedule", decoded.mode)
        assertNull(decoded.profile)
        assertTrue(decoded.tasks.isEmpty())
        assertTrue(decoded.attendance.isEmpty())
        assertEquals(1, decoded.subjects.size)
        assertEquals("Ethics", decoded.subjects.first().name)
        assertEquals(1, decoded.sessions.size)
    }

    @Test
    fun studyExtras_countdownsIncludesPinnedAndUpcomingExamsSorted() {
        fun taskEntry(
            title: String,
            kind: TaskKind,
            due: LocalDate?,
            pinned: Boolean = false,
            done: Boolean = false,
        ) = TaskEntry(
            task = Task(
                title = title,
                kind = kind.name,
                dueEpochDay = due?.toEpochDay(),
                pinned = pinned,
                isDone = done,
            ),
            subjectName = "Math",
            shade = 0,
        )

        val items = StudyExtras.countdowns(
            tasks = listOf(
                taskEntry("Done exam", TaskKind.Exam, monday.plusDays(1), pinned = true, done = true),
                taskEntry("No date pinned", TaskKind.Project, null, pinned = true),
                taskEntry("Regular homework", TaskKind.Assignment, monday.plusDays(2), pinned = false),
                taskEntry("Far exam", TaskKind.Exam, monday.plusDays(40), pinned = false),
                taskEntry("Upcoming exam", TaskKind.Exam, monday.plusDays(5), pinned = false),
                taskEntry("Pinned project", TaskKind.Project, monday.plusDays(2), pinned = true),
                taskEntry("Overdue pinned", TaskKind.Assignment, monday.minusDays(1), pinned = true),
            ),
            today = monday,
        )

        assertEquals(listOf("Overdue pinned", "Pinned project", "Upcoming exam"), items.map { it.entry.task.title })
        assertEquals(listOf(-1L, 2L, 5L), items.map { it.daysLeft })
        assertEquals("1d overdue", StudyExtras.countdownBadge(-1L))
        assertEquals("Today", StudyExtras.countdownBadge(0L))
        assertEquals("Tomorrow", StudyExtras.countdownBadge(1L))
        assertEquals("5 days left", StudyExtras.countdownBadge(5L))
    }

    @Test
    fun studyExtras_attendanceSummaryCalculatesRemainingAndLimit() {
        fun record(status: AttendanceStatus, dayOffset: Long) = AttendanceRecord(
            subjectId = 1L,
            epochDay = monday.plusDays(dayOffset).toEpochDay(),
            status = status.name,
        )

        val safe = StudyExtras.summarizeAttendance(
            records = listOf(
                record(AttendanceStatus.Present, 0),
                record(AttendanceStatus.Present, 1),
                record(AttendanceStatus.Late, 2),
                record(AttendanceStatus.Absent, 3),
            ),
            maxAbsences = 4,
        )
        assertEquals(4, safe.totalLogged)
        assertEquals(2, safe.present)
        assertEquals(1, safe.late)
        assertEquals(1, safe.absent)
        assertEquals(3, safe.remainingAbsences)
        assertFalse(safe.nearLimit)
        assertFalse(safe.overLimit)

        val near = StudyExtras.summarizeAttendance(
            records = listOf(
                record(AttendanceStatus.Absent, 0),
                record(AttendanceStatus.Absent, 1),
                record(AttendanceStatus.Absent, 2),
            ),
            maxAbsences = 4,
        )
        assertEquals(1, near.remainingAbsences)
        assertTrue(near.nearLimit)
        assertFalse(near.overLimit)

        val over = StudyExtras.summarizeAttendance(
            records = List(5) { i -> record(AttendanceStatus.Absent, i.toLong()) },
            maxAbsences = 4,
        )
        assertEquals(0, over.remainingAbsences)
        assertTrue(over.nearLimit)
        assertTrue(over.overLimit)
    }

    @Test
    fun scheduleOcrParser_reconstructsTabularCorRowsByBoundingBox() {
        val lines = listOf(
            // Header row
            OcrLine("Code", left = 10f, top = 10f, bottom = 30f),
            OcrLine("Description", left = 120f, top = 10f, bottom = 30f),
            OcrLine("Schedule", left = 400f, top = 10f, bottom = 30f),
            // Row 1 (out of x-order to verify left-to-right sorting)
            OcrLine("Lab 302", left = 650f, top = 52f, bottom = 74f),
            OcrLine("IS 204", left = 12f, top = 50f, bottom = 72f),
            OcrLine("MWF 9:00 AM - 10:30 AM", left = 400f, top = 51f, bottom = 73f),
            OcrLine("Web Development", left = 120f, top = 50f, bottom = 72f),
            // Row 2
            OcrLine("IS 208", left = 12f, top = 100f, bottom = 122f),
            OcrLine("DATABASE SYSTEMS", left = 120f, top = 101f, bottom = 123f),
            OcrLine("TTh 1:00-2:30 PM", left = 400f, top = 100f, bottom = 122f),
            OcrLine("Room 204", left = 650f, top = 101f, bottom = 123f),
        )

        val parsed = ScheduleOcrParser.parseLines(lines)
        assertEquals(2, parsed.size)

        assertEquals("IS 204", parsed[0].code)
        assertEquals("Web Development", parsed[0].name)
        assertEquals("Lab 302", parsed[0].room)
        assertEquals(setOf(1, 3, 5), parsed[0].days)
        assertEquals(9 * 60, parsed[0].startMinute)
        assertEquals(10 * 60 + 30, parsed[0].endMinute)
        assertEquals("Tech", parsed[0].category)

        assertEquals("IS 208", parsed[1].code)
        assertEquals("Database Systems", parsed[1].name)
        assertEquals("Room 204", parsed[1].room)
        assertEquals(setOf(2, 4), parsed[1].days)
        assertEquals(13 * 60, parsed[1].startMinute)
        assertEquals(14 * 60 + 30, parsed[1].endMinute)
    }

    @Test
    fun scheduleOcrParser_handlesStackedMultiLineAndInferredMeridiem() {
        val raw = """
            MATH 101 Discrete Mathematics
            Mon/Wed 11:00 - 12:30 PM
            Rm. 305
        """.trimIndent()

        val parsed = ScheduleOcrParser.parseRawText(raw)
        assertEquals(1, parsed.size)
        val item = parsed.first()
        assertEquals("MATH 101", item.code)
        assertEquals("Discrete Mathematics", item.name)
        assertEquals(setOf(1, 3), item.days)
        assertEquals(11 * 60, item.startMinute)
        assertEquals(12 * 60 + 30, item.endMinute)
        assertEquals("Rm. 305", item.room)
        assertEquals("Math", item.category)
    }

    @Test
    fun backupCodec_rejectsOutOfRangeSessionMinutes() {
        val payload = BackupPayload(
            mode = "schedule",
            exportedAt = 1_700_000_000_000L,
            subjects = listOf(
                Subject(id = 1L, name = "Math", code = "MATH 101"),
            ),
            sessions = listOf(
                ClassSession(subjectId = 1L, dayOfWeek = 1, startMinute = -10, endMinute = 60),
                ClassSession(subjectId = 1L, dayOfWeek = 2, startMinute = 1380, endMinute = 1440),
                ClassSession(subjectId = 1L, dayOfWeek = 3, startMinute = 9 * 60, endMinute = 10 * 60 + 30),
            ),
        )

        val decoded = BackupCodec.decode(BackupCodec.encode(payload)).getOrThrow()

        assertEquals(1, decoded.sessions.size)
        assertEquals(3, decoded.sessions.first().dayOfWeek)
        assertEquals(9 * 60, decoded.sessions.first().startMinute)
        assertEquals(10 * 60 + 30, decoded.sessions.first().endMinute)
    }

    @Test
    fun scheduleOcrParser_handlesEveningOmittedEndMeridiemAndHealthCategory() {
        val parsed = ScheduleOcrParser.parseRawText("PE 2 PATHFIT | TTh 5:30 PM - 7:00 | Gym")
        assertEquals(1, parsed.size)
        val item = parsed.first()
        assertEquals("PE 2", item.code)
        assertTrue(item.name.equals("PATHFIT", ignoreCase = true))
        assertEquals(setOf(2, 4), item.days)
        assertEquals(17 * 60 + 30, item.startMinute)
        assertEquals(19 * 60, item.endMinute)
        assertEquals("Gym", item.room)
        assertEquals("Health", item.category)
    }

    @Test
    fun subjectCategory_fromMapsLegacyAndCaseInsensitiveNames() {
        assertEquals(SubjectCategory.Tech, SubjectCategory.from("code"))
        assertEquals(SubjectCategory.Tech, SubjectCategory.from("database"))
        assertEquals(SubjectCategory.Math, SubjectCategory.from("analytics"))
        assertEquals(SubjectCategory.Arts, SubjectCategory.from("design"))
        assertEquals(SubjectCategory.Languages, SubjectCategory.from("book"))
        assertEquals(SubjectCategory.Science, SubjectCategory.from("lab"))
        assertEquals(SubjectCategory.Health, SubjectCategory.from("health"))
        assertEquals(SubjectCategory.General, SubjectCategory.from("unknown"))
    }
}
