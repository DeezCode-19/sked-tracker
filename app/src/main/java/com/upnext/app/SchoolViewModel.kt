package com.upnext.app

import android.app.Application
import android.net.Uri
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upnext.app.data.AppDatabase
import com.upnext.app.data.AttendanceRecord
import com.upnext.app.data.AttendanceStatus
import com.upnext.app.data.BackupCodec
import com.upnext.app.data.BackupImportSummary
import com.upnext.app.data.BackupPayload
import com.upnext.app.data.BackupProfile
import com.upnext.app.data.ClassSession
import com.upnext.app.data.ProfilePhotoStore
import com.upnext.app.data.ScheduleEntry
import com.upnext.app.data.Subject
import com.upnext.app.data.Task
import com.upnext.app.data.TaskEntry
import com.upnext.app.data.TaskKind
import com.upnext.app.data.UserPrefs
import com.upnext.app.data.UserProfile
import com.upnext.app.domain.ParsedScheduleItem
import com.upnext.app.domain.TodayState
import com.upnext.app.domain.UpNext
import com.upnext.app.notifications.ReminderScheduler
import com.upnext.app.ui.theme.SHADE_COUNT
import com.upnext.app.ui.theme.SubjectCategory
import com.upnext.app.widgets.WidgetHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

class SchoolViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).dao()
    private val prefs = UserPrefs(app)
    private val sharing = SharingStarted.WhileSubscribed(5_000)

    val profile: StateFlow<UserProfile> = prefs.profile

    val subjects: StateFlow<List<Subject>> =
        dao.subjects().stateIn(viewModelScope, sharing, emptyList())

    val schedule: StateFlow<List<ScheduleEntry>> =
        dao.schedule().stateIn(viewModelScope, sharing, emptyList())

    val tasks: StateFlow<List<TaskEntry>> =
        dao.tasks().stateIn(viewModelScope, sharing, emptyList())

    val attendance: StateFlow<List<AttendanceRecord>> =
        dao.attendance().stateIn(viewModelScope, sharing, emptyList())

    val now: StateFlow<LocalDateTime> = flow {
        while (true) {
            emit(LocalDateTime.now())
            delay(60_000 - System.currentTimeMillis() % 60_000)
        }
    }.stateIn(viewModelScope, sharing, LocalDateTime.now())

    val today: StateFlow<TodayState> =
        combine(schedule, now) { s, n -> UpNext.compute(s, n) }
            .stateIn(viewModelScope, sharing, TodayState())

    init {
        ReminderScheduler.syncAsync(app)
    }

    private val _readNotificationIds = MutableStateFlow<Set<String>>(emptySet())
    val readNotificationIds: StateFlow<Set<String>> = _readNotificationIds.asStateFlow()

    fun markNotificationsRead(ids: Collection<String>) {
        _readNotificationIds.value = _readNotificationIds.value + ids
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.setNotificationsEnabled(enabled)
        ReminderScheduler.syncAsync(getApplication())
    }

    fun setClassReminderMinutes(minutes: Int) {
        prefs.setClassReminderMinutes(minutes)
        ReminderScheduler.syncAsync(getApplication())
    }

    fun setDailySummaryHour(hour: Int) {
        prefs.setDailySummaryHour(hour)
        ReminderScheduler.syncAsync(getApplication())
    }

    /* ---------- Onboarding, Profile & Settings ---------- */

    fun completeOnboarding(name: String, semester: String, schoolDays: Set<Int>, loadSampleData: Boolean) {
        val current = prefs.profile.value
        val cleanName = name.trim().ifEmpty { "Student" }
        prefs.save(
            current.copy(
                name = cleanName,
                semester = semester.trim().ifEmpty { "School Year 2026" },
                schoolDays = schoolDays.ifEmpty { setOf(1, 2, 3, 4, 5) },
                onboardingDone = true,
                walkthroughDone = false,
            )
        )
        if (loadSampleData) {
            viewModelScope.launch {
                if (dao.subjectCount() == 0) seedExamples(schoolDays)
                refreshWidgets()
            }
        }
    }

    fun completeWalkthrough() {
        prefs.setWalkthroughDone(true)
    }

    private fun refreshWidgets() {
        WidgetHelper.refreshAll(getApplication())
        ReminderScheduler.syncAsync(getApplication())
    }

    fun updateProfile(name: String, semester: String) {
        val current = prefs.profile.value
        prefs.save(
            current.copy(
                name = name.trim().ifEmpty { current.name },
                semester = semester.trim().ifEmpty { current.semester },
            )
        )
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.setDarkMode(enabled)
    }

    fun updateProfilePhoto(uri: Uri, onDone: (Boolean) -> Unit = {}) = viewModelScope.launch {
        val saved = ProfilePhotoStore.saveFromUri(getApplication(), uri)
        if (saved != null) {
            prefs.setAvatarPath(saved)
            onDone(true)
        } else {
            onDone(false)
        }
    }

    fun removeProfilePhoto() = viewModelScope.launch {
        ProfilePhotoStore.clearAllFiles(getApplication())
        prefs.setAvatarPath("")
    }

    private suspend fun seedExamples(days: Set<Int>) {
        val activeDays = days.sorted().ifEmpty { listOf(1, 2, 3, 4, 5) }
        val groupA = activeDays.filterIndexed { i, _ -> i % 2 == 0 }.ifEmpty { listOf(1, 3, 5) }
        val groupB = activeDays.filterIndexed { i, _ -> i % 2 == 1 }.ifEmpty { listOf(2, 4) }

        val mathId = dao.insertSubject(
            Subject(
                name = "Mathematics",
                code = "MATH 101",
                room = "Room 204",
                professor = "Mr. Santos",
                shade = 0,
                category = SubjectCategory.Math.name,
            )
        )
        val sciId = dao.insertSubject(
            Subject(
                name = "General Science",
                code = "SCI 102",
                room = "Lab 3",
                professor = "Ms. Reyes",
                shade = 1,
                category = SubjectCategory.Science.name,
            )
        )
        val engId = dao.insertSubject(
            Subject(
                name = "English & Literature",
                code = "ENG 101",
                room = "Room 108",
                professor = "Ms. Lim",
                shade = 2,
                category = SubjectCategory.Languages.name,
            )
        )
        val histId = dao.insertSubject(
            Subject(
                name = "World History",
                code = "HIST 105",
                room = "Room 310",
                professor = "Mr. Cruz",
                shade = 3,
                category = SubjectCategory.Social.name,
            )
        )

        dao.insertSessions(
            groupA.map { ClassSession(subjectId = mathId, dayOfWeek = it, startMinute = 9 * 60, endMinute = 10 * 60 + 30) } +
                groupA.map { ClassSession(subjectId = sciId, dayOfWeek = it, startMinute = 13 * 60, endMinute = 14 * 60 + 30) } +
                groupB.map { ClassSession(subjectId = engId, dayOfWeek = it, startMinute = 10 * 60, endMinute = 11 * 60 + 30) } +
                groupB.map { ClassSession(subjectId = histId, dayOfWeek = it, startMinute = 14 * 60, endMinute = 15 * 60 + 30) }
        )

        val todayEpoch = LocalDate.now().toEpochDay()
        dao.insertTask(Task(subjectId = mathId, title = "Complete practice worksheet", notes = "Pages 42 to 44.", kind = TaskKind.Assignment.name, dueEpochDay = todayEpoch))
        dao.insertTask(Task(subjectId = sciId, title = "Review notes for lab quiz", notes = "Focus on chapter 3 terms.", kind = TaskKind.Quiz.name, dueEpochDay = todayEpoch + 1))
        dao.insertTask(Task(subjectId = mathId, title = "Midterm Exam", notes = "Chapters 1 to 4. Bring calculator.", kind = TaskKind.Exam.name, dueEpochDay = todayEpoch + 4, pinned = true))
        dao.insertTask(Task(subjectId = engId, title = "Final Project Defense", notes = "Slides and printed outline ready.", kind = TaskKind.Project.name, dueEpochDay = todayEpoch + 9, pinned = true))
        dao.insertTask(Task(subjectId = histId, title = "Read chapter summary", kind = TaskKind.Note.name, dueEpochDay = todayEpoch + 5))
    }

    /* ---------- Subjects ---------- */

    suspend fun loadSubject(id: Long): Subject? = dao.subject(id)

    fun saveSubject(subject: Subject, onSaved: (Long) -> Unit = {}) = viewModelScope.launch {
        if (subject.id == 0L) {
            onSaved(dao.insertSubject(subject))
        } else {
            dao.updateSubject(subject)
            onSaved(subject.id)
        }
        refreshWidgets()
    }

    fun deleteSubject(subject: Subject) = viewModelScope.launch {
        dao.deleteSubject(subject)
        refreshWidgets()
    }

    fun importScannedSubjects(items: List<ParsedScheduleItem>, onDone: (Int) -> Unit = {}) = viewModelScope.launch {
        val active = items.filter { it.selected && it.name.isNotBlank() && it.days.isNotEmpty() && it.endMinute > it.startMinute }
        if (active.isEmpty()) {
            onDone(0)
            return@launch
        }

        val existingCount = dao.subjectCount()
        val insertedByKey = HashMap<String, Long>()
        var shadeIdx = existingCount

        for (item in active) {
            val key = item.code.trim().lowercase().ifEmpty { item.name.trim().lowercase() }
            val subjectId = insertedByKey.getOrPut(key) {
                val id = dao.insertSubject(
                    Subject(
                        name = item.name.trim(),
                        code = item.code.trim(),
                        room = item.room.trim(),
                        shade = shadeIdx % SHADE_COUNT,
                        category = item.category,
                    )
                )
                shadeIdx++
                id
            }
            dao.insertSessions(
                item.days.sorted().map { day ->
                    ClassSession(
                        subjectId = subjectId,
                        dayOfWeek = day,
                        startMinute = item.startMinute,
                        endMinute = item.endMinute,
                    )
                }
            )
        }

        refreshWidgets()
        onDone(insertedByKey.size)
    }

    /* ---------- Class sessions ---------- */

    fun addSessions(subjectId: Long, days: Set<Int>, startMinute: Int, endMinute: Int) =
        viewModelScope.launch {
            dao.insertSessions(
                days.sorted().map { ClassSession(subjectId = subjectId, dayOfWeek = it, startMinute = startMinute, endMinute = endMinute) }
            )
            refreshWidgets()
        }

    fun deleteSession(session: ClassSession) = viewModelScope.launch {
        dao.deleteSession(session)
        refreshWidgets()
    }

    /* ---------- Tasks ---------- */

    suspend fun loadTask(id: Long): Task? = dao.task(id)

    fun quickAddTask(title: String, kind: TaskKind = TaskKind.Assignment, dueEpochDay: Long? = LocalDate.now().toEpochDay(), subjectId: Long? = null) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.insertTask(
                Task(
                    title = clean,
                    kind = kind.name,
                    dueEpochDay = dueEpochDay,
                    subjectId = subjectId,
                )
            )
            refreshWidgets()
        }
    }

    fun saveTask(task: Task) = viewModelScope.launch {
        if (task.id == 0L) dao.insertTask(task) else dao.updateTask(task)
        refreshWidgets()
    }

    fun setTaskDone(id: Long, done: Boolean) = viewModelScope.launch {
        dao.setTaskDone(id, done)
        refreshWidgets()
    }

    fun setTaskPinned(id: Long, pinned: Boolean) = viewModelScope.launch {
        dao.setTaskPinned(id, pinned)
        refreshWidgets()
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        dao.deleteTask(task)
        refreshWidgets()
    }

    /* ---------- Attendance ---------- */

    fun logAttendance(
        subjectId: Long,
        status: AttendanceStatus,
        epochDay: Long = LocalDate.now().toEpochDay(),
        note: String = "",
    ) = viewModelScope.launch {
        dao.insertAttendance(
            AttendanceRecord(
                subjectId = subjectId,
                epochDay = epochDay,
                status = status.name,
                note = note.trim(),
            )
        )
    }

    fun deleteAttendance(record: AttendanceRecord) = viewModelScope.launch {
        dao.deleteAttendance(record)
    }

    /* ---------- Backup & Schedule Share ---------- */

    suspend fun exportBackupJson(scheduleOnly: Boolean): String {
        val subjects = dao.allSubjectsNow()
        val sessions = dao.allSessionsNow()
        val payload = if (scheduleOnly) {
            BackupPayload(
                mode = "schedule",
                subjects = subjects,
                sessions = sessions,
            )
        } else {
            val p = prefs.profile.value
            BackupPayload(
                mode = "full",
                profile = BackupProfile(
                    name = p.name,
                    semester = p.semester,
                    schoolDays = p.schoolDays,
                    darkMode = p.darkMode,
                    classReminderMinutes = p.classReminderMinutes,
                    dailySummaryHour = p.dailySummaryHour,
                ),
                subjects = subjects,
                sessions = sessions,
                tasks = dao.allTasksNow(),
                attendance = dao.allAttendanceNow(),
            )
        }
        return BackupCodec.encode(payload)
    }

    fun parseBackupPreview(rawJson: String): Result<BackupPayload> = BackupCodec.decode(rawJson)

    suspend fun importBackupJson(rawJson: String, replaceExisting: Boolean): Result<BackupImportSummary> {
        val parsed = BackupCodec.decode(rawJson).getOrElse { return Result.failure(it) }
        val scheduleOnly = parsed.mode == "schedule"

        if (replaceExisting) {
            if (!scheduleOnly) {
                dao.deleteAllTasks()
                dao.deleteAllAttendance()
            }
            dao.deleteAllSessions()
            dao.deleteAllSubjects()
        }

        val idMap = HashMap<Long, Long>()
        for (subject in parsed.subjects) {
            val newId = dao.insertSubject(subject.copy(id = 0))
            if (subject.id != 0L) idMap[subject.id] = newId
        }

        val newSessions = parsed.sessions.mapNotNull { session ->
            val mappedSubjectId = idMap[session.subjectId] ?: return@mapNotNull null
            session.copy(id = 0, subjectId = mappedSubjectId)
        }
        if (newSessions.isNotEmpty()) {
            dao.insertSessions(newSessions)
        }

        var importedTasks = 0
        var importedAttendance = 0
        if (!scheduleOnly) {
            for (task in parsed.tasks) {
                val mappedSubjectId = task.subjectId?.let { idMap[it] }
                dao.insertTask(task.copy(id = 0, subjectId = mappedSubjectId))
                importedTasks++
            }
            for (record in parsed.attendance) {
                val mappedSubjectId = idMap[record.subjectId] ?: continue
                dao.insertAttendance(record.copy(id = 0, subjectId = mappedSubjectId))
                importedAttendance++
            }
            if (replaceExisting) {
                parsed.profile?.let { bp ->
                    val current = prefs.profile.value
                    prefs.save(
                        current.copy(
                            name = bp.name,
                            semester = bp.semester,
                            schoolDays = bp.schoolDays,
                            darkMode = bp.darkMode,
                            classReminderMinutes = bp.classReminderMinutes,
                            dailySummaryHour = bp.dailySummaryHour,
                            onboardingDone = true,
                            walkthroughDone = true,
                        )
                    )
                }
            }
        }

        refreshWidgets()
        return Result.success(
            BackupImportSummary(
                mode = parsed.mode,
                subjectsCount = parsed.subjects.size,
                sessionsCount = newSessions.size,
                tasksCount = importedTasks,
                attendanceCount = importedAttendance,
            )
        )
    }

    /* ---------- Data & Privacy ---------- */

    fun deleteCompletedTasks() = viewModelScope.launch {
        dao.deleteCompletedTasks()
        refreshWidgets()
    }

    fun deleteAllTasks() = viewModelScope.launch {
        dao.deleteAllTasks()
        refreshWidgets()
    }

    fun deleteAllSubjectsAndSchedule() = viewModelScope.launch {
        dao.deleteAllAttendance()
        dao.deleteAllSessions()
        dao.deleteAllSubjects()
        refreshWidgets()
    }

    fun deleteAllData() = viewModelScope.launch {
        dao.deleteAllAttendance()
        dao.deleteAllTasks()
        dao.deleteAllSessions()
        dao.deleteAllSubjects()
        ProfilePhotoStore.clearAllFiles(getApplication())
        prefs.clearAll()
        _readNotificationIds.value = emptySet()
        NotificationManagerCompat.from(getApplication()).cancelAll()
        refreshWidgets()
    }
}
