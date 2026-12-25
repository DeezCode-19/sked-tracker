package com.upnext.app.data

/**
 * Pure-Kotlin JSON serializer and parser for Sked Tracker backups and shared class schedules.
 * Uses zero external libraries so it stays tiny under R8 and runs directly in JVM unit tests.
 */
data class BackupPayload(
    val version: Int = 1,
    val mode: String = "full", // "full" or "schedule"
    val exportedAt: Long = System.currentTimeMillis(),
    val profile: BackupProfile? = null,
    val subjects: List<Subject> = emptyList(),
    val sessions: List<ClassSession> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val attendance: List<AttendanceRecord> = emptyList(),
)

data class BackupProfile(
    val name: String,
    val semester: String,
    val schoolDays: Set<Int>,
    val darkMode: Boolean,
    val classReminderMinutes: Int = 10,
    val dailySummaryHour: Int = 8,
)

data class BackupImportSummary(
    val mode: String,
    val subjectsCount: Int,
    val sessionsCount: Int,
    val tasksCount: Int,
    val attendanceCount: Int,
)

object BackupCodec {

    fun encode(payload: BackupPayload): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"app\": \"Sked Tracker\",\n")
        sb.append("  \"version\": ").append(payload.version).append(",\n")
        sb.append("  \"mode\": ").append(quote(payload.mode)).append(",\n")
        sb.append("  \"exportedAt\": ").append(payload.exportedAt).append(",\n")

        if (payload.profile != null) {
            val p = payload.profile
            sb.append("  \"profile\": {\n")
            sb.append("    \"name\": ").append(quote(p.name)).append(",\n")
            sb.append("    \"semester\": ").append(quote(p.semester)).append(",\n")
            sb.append("    \"schoolDays\": [").append(p.schoolDays.sorted().joinToString(",")).append("],\n")
            sb.append("    \"darkMode\": ").append(p.darkMode).append(",\n")
            sb.append("    \"classReminderMinutes\": ").append(p.classReminderMinutes).append(",\n")
            sb.append("    \"dailySummaryHour\": ").append(p.dailySummaryHour).append("\n")
            sb.append("  },\n")
        }

        sb.append("  \"subjects\": [\n")
        payload.subjects.forEachIndexed { i, s ->
            sb.append("    {")
            sb.append("\"id\":").append(s.id).append(",")
            sb.append("\"name\":").append(quote(s.name)).append(",")
            sb.append("\"code\":").append(quote(s.code)).append(",")
            sb.append("\"room\":").append(quote(s.room)).append(",")
            sb.append("\"professor\":").append(quote(s.professor)).append(",")
            sb.append("\"shade\":").append(s.shade).append(",")
            sb.append("\"category\":").append(quote(s.category)).append(",")
            sb.append("\"maxAbsences\":").append(s.maxAbsences)
            sb.append("}").append(if (i < payload.subjects.lastIndex) ",\n" else "\n")
        }
        sb.append("  ],\n")

        sb.append("  \"sessions\": [\n")
        payload.sessions.forEachIndexed { i, c ->
            sb.append("    {")
            sb.append("\"subjectId\":").append(c.subjectId).append(",")
            sb.append("\"dayOfWeek\":").append(c.dayOfWeek).append(",")
            sb.append("\"startMinute\":").append(c.startMinute).append(",")
            sb.append("\"endMinute\":").append(c.endMinute)
            sb.append("}").append(if (i < payload.sessions.lastIndex) ",\n" else "\n")
        }
        sb.append("  ],\n")

        sb.append("  \"tasks\": [\n")
        payload.tasks.forEachIndexed { i, t ->
            sb.append("    {")
            sb.append("\"subjectId\":").append(t.subjectId?.toString() ?: "null").append(",")
            sb.append("\"title\":").append(quote(t.title)).append(",")
            sb.append("\"notes\":").append(quote(t.notes)).append(",")
            sb.append("\"kind\":").append(quote(t.kind)).append(",")
            sb.append("\"dueEpochDay\":").append(t.dueEpochDay?.toString() ?: "null").append(",")
            sb.append("\"isDone\":").append(t.isDone).append(",")
            sb.append("\"createdAt\":").append(t.createdAt).append(",")
            sb.append("\"pinned\":").append(t.pinned)
            sb.append("}").append(if (i < payload.tasks.lastIndex) ",\n" else "\n")
        }
        sb.append("  ],\n")

        sb.append("  \"attendance\": [\n")
        payload.attendance.forEachIndexed { i, a ->
            sb.append("    {")
            sb.append("\"subjectId\":").append(a.subjectId).append(",")
            sb.append("\"epochDay\":").append(a.epochDay).append(",")
            sb.append("\"status\":").append(quote(a.status)).append(",")
            sb.append("\"note\":").append(quote(a.note)).append(",")
            sb.append("\"createdAt\":").append(a.createdAt)
            sb.append("}").append(if (i < payload.attendance.lastIndex) ",\n" else "\n")
        }
        sb.append("  ]\n")
        sb.append("}")
        return sb.toString()
    }

    fun decode(rawJson: String): Result<BackupPayload> = runCatching {
        val root = MiniJson.parse(rawJson) as? Map<*, *>
            ?: error("Backup file must be a valid JSON object.")

        val version = (root["version"] as? Number)?.toInt() ?: 1
        val mode = (root["mode"] as? String)?.lowercase()?.takeIf { it == "full" || it == "schedule" } ?: "full"
        val exportedAt = (root["exportedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()

        val profileObj = root["profile"] as? Map<*, *>
        val profile = profileObj?.let { p ->
            val days = (p["schoolDays"] as? List<*>)
                ?.mapNotNull { (it as? Number)?.toInt() }
                ?.filter { it in 1..7 }
                ?.toSet()
                .orEmpty()
                .ifEmpty { setOf(1, 2, 3, 4, 5) }
            BackupProfile(
                name = (p["name"] as? String).orEmpty().ifBlank { "Student" },
                semester = (p["semester"] as? String).orEmpty().ifBlank { "School Year 2026" },
                schoolDays = days,
                darkMode = (p["darkMode"] as? Boolean) ?: false,
                classReminderMinutes = (p["classReminderMinutes"] as? Number)?.toInt() ?: 10,
                dailySummaryHour = (p["dailySummaryHour"] as? Number)?.toInt() ?: 8,
            )
        }

        val subjects = (root["subjects"] as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val name = (m["name"] as? String)?.trim().orEmpty()
            if (name.isEmpty()) return@mapNotNull null
            Subject(
                id = (m["id"] as? Number)?.toLong() ?: 0L,
                name = name,
                code = (m["code"] as? String).orEmpty(),
                room = (m["room"] as? String).orEmpty(),
                professor = (m["professor"] as? String).orEmpty(),
                shade = (m["shade"] as? Number)?.toInt() ?: 0,
                category = (m["category"] as? String).orEmpty().ifBlank { "General" },
                maxAbsences = ((m["maxAbsences"] as? Number)?.toInt() ?: 5).coerceIn(1, 30),
            )
        }

        val sessions = (root["sessions"] as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val subjectId = (m["subjectId"] as? Number)?.toLong() ?: return@mapNotNull null
            val day = (m["dayOfWeek"] as? Number)?.toInt() ?: return@mapNotNull null
            val start = (m["startMinute"] as? Number)?.toInt() ?: return@mapNotNull null
            val end = (m["endMinute"] as? Number)?.toInt() ?: return@mapNotNull null
            if (day !in 1..7 || start !in 0..1438 || end !in 1..1439 || end <= start) return@mapNotNull null
            ClassSession(subjectId = subjectId, dayOfWeek = day, startMinute = start, endMinute = end)
        }

        val tasks = (root["tasks"] as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val title = (m["title"] as? String)?.trim().orEmpty()
            if (title.isEmpty()) return@mapNotNull null
            Task(
                subjectId = (m["subjectId"] as? Number)?.toLong(),
                title = title,
                notes = (m["notes"] as? String).orEmpty(),
                kind = (m["kind"] as? String).orEmpty().ifBlank { TaskKind.Assignment.name },
                dueEpochDay = (m["dueEpochDay"] as? Number)?.toLong(),
                isDone = (m["isDone"] as? Boolean) ?: false,
                createdAt = (m["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                pinned = (m["pinned"] as? Boolean) ?: false,
            )
        }

        val attendance = (root["attendance"] as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val subjectId = (m["subjectId"] as? Number)?.toLong() ?: return@mapNotNull null
            val epochDay = (m["epochDay"] as? Number)?.toLong() ?: return@mapNotNull null
            AttendanceRecord(
                subjectId = subjectId,
                epochDay = epochDay,
                status = AttendanceStatus.from((m["status"] as? String).orEmpty()).name,
                note = (m["note"] as? String).orEmpty(),
                createdAt = (m["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
            )
        }

        if (subjects.isEmpty() && tasks.isEmpty() && profile == null) {
            error("This file does not contain any Sked Tracker data.")
        }

        BackupPayload(
            version = version,
            mode = mode,
            exportedAt = exportedAt,
            profile = profile,
            subjects = subjects,
            sessions = sessions,
            tasks = tasks,
            attendance = attendance,
        )
    }

    private fun quote(s: String): String {
        val sb = StringBuilder(s.length + 2)
        sb.append('"')
        for (ch in s) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append(String.format("\\u%04x", ch.code))
                } else {
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }
}

private class MiniJson(private val src: String) {
    private var pos = 0

    companion object {
        fun parse(text: String): Any? {
            val parser = MiniJson(text)
            val result = parser.parseValue()
            parser.skipWs()
            if (parser.pos != text.length) error("Unexpected trailing characters in JSON.")
            return result
        }
    }

    private fun skipWs() {
        while (pos < src.length && src[pos] in " \t\r\n") pos++
    }

    private fun parseValue(): Any? {
        skipWs()
        if (pos >= src.length) error("Unexpected end of JSON.")
        return when (val ch = src[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> { expect("true"); true }
            'f' -> { expect("false"); false }
            'n' -> { expect("null"); null }
            '-', in '0'..'9' -> parseNumber()
            else -> error("Unexpected character '$ch' at position $pos.")
        }
    }

    private fun expect(word: String) {
        if (!src.startsWith(word, pos)) error("Expected '$word' at position $pos.")
        pos += word.length
    }

    private fun parseObject(): Map<String, Any?> {
        pos++ // '{'
        val map = LinkedHashMap<String, Any?>()
        skipWs()
        if (pos < src.length && src[pos] == '}') {
            pos++
            return map
        }
        while (true) {
            skipWs()
            if (pos >= src.length || src[pos] != '"') error("Expected string key at position $pos.")
            val key = parseString()
            skipWs()
            if (pos >= src.length || src[pos] != ':') error("Expected ':' at position $pos.")
            pos++
            map[key] = parseValue()
            skipWs()
            if (pos >= src.length) error("Unterminated JSON object.")
            when (src[pos]) {
                ',' -> pos++
                '}' -> { pos++; return map }
                else -> error("Expected ',' or '}' at position $pos.")
            }
        }
    }

    private fun parseArray(): List<Any?> {
        pos++ // '['
        val list = ArrayList<Any?>()
        skipWs()
        if (pos < src.length && src[pos] == ']') {
            pos++
            return list
        }
        while (true) {
            list.add(parseValue())
            skipWs()
            if (pos >= src.length) error("Unterminated JSON array.")
            when (src[pos]) {
                ',' -> pos++
                ']' -> { pos++; return list }
                else -> error("Expected ',' or ']' at position $pos.")
            }
        }
    }

    private fun parseString(): String {
        pos++ // '"'
        val sb = StringBuilder()
        while (pos < src.length) {
            val ch = src[pos++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (pos >= src.length) error("Unterminated escape sequence.")
                    when (val esc = src[pos++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = src.substring(pos, (pos + 4).coerceAtMost(src.length))
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(ch)
            }
        }
        error("Unterminated JSON string.")
    }

    private fun parseNumber(): Number {
        val start = pos
        if (src[pos] == '-') pos++
        while (pos < src.length && src[pos] in '0'..'9') pos++
        var isFloat = false
        if (pos < src.length && src[pos] == '.') {
            isFloat = true
            pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
        }
        if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
            isFloat = true
            pos++
            if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
        }
        val token = src.substring(start, pos)
        return if (isFloat) token.toDouble() else token.toLong()
    }
}
