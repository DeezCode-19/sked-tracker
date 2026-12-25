package com.upnext.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {

    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE")
    fun subjects(): Flow<List<Subject>>

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun subjectCount(): Int

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun subject(id: Long): Subject?

    @Insert
    suspend fun insertSubject(subject: Subject): Long

    @Update
    suspend fun updateSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query(
        """
        SELECT cs.*,
               s.name      AS subjectName,
               s.code      AS subjectCode,
               s.room      AS room,
               s.professor AS professor,
               s.shade     AS shade,
               s.category  AS category
        FROM class_sessions cs
        INNER JOIN subjects s ON s.id = cs.subjectId
        ORDER BY cs.dayOfWeek, cs.startMinute
        """
    )
    fun schedule(): Flow<List<ScheduleEntry>>

    @Insert
    suspend fun insertSessions(sessions: List<ClassSession>)

    @Delete
    suspend fun deleteSession(session: ClassSession)

    @Query(
        """
        SELECT t.*,
               s.name  AS subjectName,
               s.shade AS shade
        FROM tasks t
        LEFT JOIN subjects s ON s.id = t.subjectId
        ORDER BY t.isDone, t.dueEpochDay IS NULL, t.dueEpochDay, t.createdAt
        """
    )
    fun tasks(): Flow<List<TaskEntry>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun task(id: Long): Task?

    @Insert
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Query("UPDATE tasks SET isDone = :done WHERE id = :id")
    suspend fun setTaskDone(id: Long, done: Boolean)

    @Query("UPDATE tasks SET pinned = :pinned WHERE id = :id")
    suspend fun setTaskPinned(id: Long, pinned: Boolean)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM attendance_records ORDER BY epochDay DESC, createdAt DESC")
    fun attendance(): Flow<List<AttendanceRecord>>

    @Insert
    suspend fun insertAttendance(record: AttendanceRecord): Long

    @Delete
    suspend fun deleteAttendance(record: AttendanceRecord)

    @Query("DELETE FROM attendance_records")
    suspend fun deleteAllAttendance()

    @Query("SELECT * FROM subjects ORDER BY id")
    suspend fun allSubjectsNow(): List<Subject>

    @Query("SELECT * FROM class_sessions ORDER BY id")
    suspend fun allSessionsNow(): List<ClassSession>

    @Query("SELECT * FROM tasks ORDER BY id")
    suspend fun allTasksNow(): List<Task>

    @Query("SELECT * FROM attendance_records ORDER BY id")
    suspend fun allAttendanceNow(): List<AttendanceRecord>

    @Query("DELETE FROM tasks WHERE isDone = 1")
    suspend fun deleteCompletedTasks()

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("DELETE FROM class_sessions")
    suspend fun deleteAllSessions()

    @Query("DELETE FROM subjects")
    suspend fun deleteAllSubjects()
}
