package com.upnext.app.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * Database tables (Room turns each @Entity into a SQLite table).
 *
 * subjects        1 ──< class_sessions   (one subject meets many times a week)
 * subjects        1 ──< tasks            (one subject has many tasks)
 */

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String = "",
    val room: String = "",
    val professor: String = "",
    val shade: Int = 0,
    val category: String = "General",
    val maxAbsences: Int = 5,
)

@Entity(
    tableName = "class_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("subjectId")],
)
data class ClassSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val dayOfWeek: Int,   // 1 = Monday ... 7 = Sunday
    val startMinute: Int, // minutes after midnight
    val endMinute: Int,
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("subjectId")],
)
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long? = null,
    val title: String,
    val notes: String = "",
    val kind: String = TaskKind.Assignment.name,
    val dueEpochDay: Long? = null,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val pinned: Boolean = false,
)

@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("subjectId")],
)
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val epochDay: Long,
    val status: String = AttendanceStatus.Present.name,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

enum class AttendanceStatus(val label: String) {
    Present("Present"),
    Late("Late"),
    Absent("Absent");

    companion object {
        fun from(name: String): AttendanceStatus = entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: Present
    }
}

enum class TaskKind(val label: String) {
    Assignment("Assignment"),
    Quiz("Quiz"),
    Exam("Exam"),
    Project("Project"),
    Note("Note");

    companion object {
        fun from(name: String): TaskKind = entries.firstOrNull { it.name == name } ?: Assignment
    }
}

/* ---------- Results of JOIN queries (not tables) ---------- */

data class ScheduleEntry(
    @Embedded val session: ClassSession,
    val subjectName: String,
    val subjectCode: String,
    val room: String,
    val professor: String,
    val shade: Int,
    val category: String = "General",
)

data class TaskEntry(
    @Embedded val task: Task,
    val subjectName: String?,
    val shade: Int?,
)
