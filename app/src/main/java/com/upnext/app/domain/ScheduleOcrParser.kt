package com.upnext.app.domain

import kotlin.math.abs
import kotlin.math.max

/** Represents a single OCR-detected text line with optional bounding coordinates for row reconstruction. */
data class OcrLine(
    val text: String,
    val left: Float = 0f,
    val top: Float = 0f,
    val bottom: Float = 0f,
) {
    val centerY: Float get() = (top + bottom) / 2f
    val height: Float get() = max(1f, bottom - top)
}

/** A detected class schedule entry ready for user review before importing into SQLite. */
data class ParsedScheduleItem(
    val id: Int,
    val name: String,
    val code: String = "",
    val room: String = "",
    val days: Set<Int> = setOf(1, 3, 5),
    val startMinute: Int = 9 * 60,
    val endMinute: Int = 10 * 60 + 30,
    val category: String = "General",
    val selected: Boolean = true,
)

/**
 * Pure-Kotlin schedule parser for school portal screenshots and COR timetables.
 * Reconstructs tabular rows from ML Kit bounding boxes and extracts subject code, title,
 * meeting days, start/end times, room, and suggested category completely offline.
 */
object ScheduleOcrParser {

    private data class TimeRange(val startMinute: Int, val endMinute: Int, val rawMatch: String)

    // Matches: 9:00 AM - 10:30 AM, 9:00-10:30AM, 13:00 - 14:30, 7:30am to 9:00am, 8:00 AM–9:30 AM
    private val TIME_RANGE_REGEX = Regex(
        pattern = """(?i)\b(\d{1,2})[:.](\d{2})\s*(am|pm|a\.m\.|p\.m\.)?\s*(?:-|–|—|to)\s*(\d{1,2})[:.](\d{2})\s*(am|pm|a\.m\.|p\.m\.)?\b""",
    )

    // Subject codes like IS 204, IT-101, CS102L, MATH 101, GE-001, PE 2, NSTP 1
    private val CODE_REGEX = Regex(
        pattern = """\b([A-Z]{2,6}(?:[- ]?\d{1,4}[A-Z]?))\b""",
    )

    // Rooms like Room 204, Rm 305, Rm. 108, Lab 302, ComLab 1, CL-2, Bldg 3, AVR, Gym, Online, TBA
    private val ROOM_REGEX = Regex(
        pattern = """(?i)\b((?:room|rm\.?|lab|comlab|cl|bldg\.?|building|hall|avr)\s*[-#]?\s*[a-z0-9]{1,6}(?:-[a-z0-9]{1,4})?|gym|online|tba)\b""",
    )

    private val HEADER_NOISE = setOf(
        "schedule", "class schedule", "certificate of registration", "subject", "subjects",
        "course", "code", "description", "title", "time", "day", "days", "room", "units",
        "section", "instructor", "professor", "faculty", "total units", "semester",
    )

    /**
     * Groups ML Kit bounding-box lines into horizontal table rows, then parses schedules.
     */
    fun parseLines(ocrLines: List<OcrLine>): List<ParsedScheduleItem> {
        val clean = ocrLines
            .map { it.copy(text = it.text.trim().replace(Regex("\\s+"), " ")) }
            .filter { it.text.isNotEmpty() }
        if (clean.isEmpty()) return emptyList()

        val hasCoords = clean.any { it.bottom > it.top }
        val rows: List<String> = if (!hasCoords) {
            clean.map { it.text }
        } else {
            reconstructRows(clean)
        }
        return parseRows(rows)
    }

    /** Convenience helper for plain text input & unit tests. */
    fun parseRawText(rawText: String): List<ParsedScheduleItem> {
        val rows = rawText
            .lineSequence()
            .map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.isNotEmpty() }
            .toList()
        return parseRows(rows)
    }

    private fun reconstructRows(lines: List<OcrLine>): List<String> {
        val sorted = lines.sortedWith(compareBy<OcrLine> { it.centerY }.thenBy { it.left })
        val groups = mutableListOf<MutableList<OcrLine>>()

        for (line in sorted) {
            val match = groups.lastOrNull { group ->
                val avgY = group.map { it.centerY }.average().toFloat()
                val avgH = group.map { it.height }.average().toFloat()
                abs(line.centerY - avgY) <= avgH * 0.62f
            }
            if (match != null) {
                match.add(line)
            } else {
                groups.add(mutableListOf(line))
            }
        }

        return groups.map { group ->
            group.sortedBy { it.left }.joinToString(" | ") { it.text }
        }
    }

    private fun parseRows(rows: List<String>): List<ParsedScheduleItem> {
        val results = mutableListOf<ParsedScheduleItem>()
        var nextId = 1

        var i = 0
        while (i < rows.size) {
            val row = rows[i]
            val time = extractTimeRange(row)
            if (time == null) {
                i++
                continue
            }

            var combined = row
            // Look back 1 row if current row has almost no subject title (common in stacked card schedules)
            val strippedNow = stripMetadata(row, time)
            if (strippedNow.length < 3 && i > 0) {
                val prev = rows[i - 1]
                if (extractTimeRange(prev) == null && !isHeaderRow(prev)) {
                    combined = "$prev | $row"
                }
            }
            // Look ahead 1 row if room or days appear right underneath
            var lookaheadConsumed = false
            if (i + 1 < rows.size) {
                val next = rows[i + 1]
                val nextHasTime = extractTimeRange(next) != null
                if (!nextHasTime && !isHeaderRow(next)) {
                    val curDays = extractDays(combined)
                    val curRoom = extractRoom(combined)
                    val nextDays = extractDays(next)
                    val nextRoom = extractRoom(next)
                    if ((curDays.isEmpty() && nextDays.isNotEmpty()) || (curRoom.isEmpty() && nextRoom.isNotEmpty())) {
                        combined = "$combined | $next"
                        lookaheadConsumed = true
                    }
                }
            }

            val days = extractDays(combined).ifEmpty { setOf(1, 3, 5) }
            val code = extractCode(combined)
            val room = extractRoom(combined)
            var name = stripMetadata(combined, time, code, room)

            if (name.length < 2) {
                name = code.ifBlank { "Class $nextId" }
            }

            results += ParsedScheduleItem(
                id = nextId++,
                name = cleanTitleCaseIfShouting(name),
                code = code,
                room = room,
                days = days,
                startMinute = time.startMinute,
                endMinute = time.endMinute,
                category = guessCategory(name, code),
            )

            i += if (lookaheadConsumed) 2 else 1
        }

        return results
    }

    private fun isHeaderRow(row: String): Boolean {
        val lower = row.lowercase().trim()
        if (lower in HEADER_NOISE) return true
        val words = lower.split(Regex("[\\s|/]+")).filter { it.isNotBlank() }
        return words.isNotEmpty() && words.count { it in HEADER_NOISE } >= (words.size + 1) / 2
    }

    private fun extractTimeRange(text: String): TimeRange? {
        val m = TIME_RANGE_REGEX.find(text) ?: return null
        val sh = m.groupValues[1].toIntOrNull() ?: return null
        val sm = m.groupValues[2].toIntOrNull() ?: return null
        val sMer = normalizeMeridiem(m.groupValues[3])
        val eh = m.groupValues[4].toIntOrNull() ?: return null
        val em = m.groupValues[5].toIntOrNull() ?: return null
        val eMer = normalizeMeridiem(m.groupValues[6])

        if (sm !in 0..59 || em !in 0..59 || sh !in 0..23 || eh !in 0..23) return null

        var resolvedEnd = to24Hour(eh, eMer, fallbackSchoolHour = true)
        val resolvedStart = when {
            sMer != null -> to24Hour(sh, sMer, fallbackSchoolHour = false)
            eMer != null -> {
                // Infer start AM/PM when omitted (e.g. 9:00-10:30 AM -> 9:00 AM, 11:00-12:30 PM -> 11:00 AM)
                val sameMer = to24Hour(sh, eMer, fallbackSchoolHour = false)
                val startMinSame = sameMer * 60 + sm
                val endMin = resolvedEnd * 60 + em
                if (startMinSame < endMin) sameMer
                else to24Hour(sh, if (eMer == "PM") "AM" else "PM", fallbackSchoolHour = false)
            }
            else -> to24Hour(sh, null, fallbackSchoolHour = true)
        }

        if (eMer == null && resolvedEnd <= resolvedStart && resolvedEnd < 12 && eh in 1..11) {
            resolvedEnd += 12
        }

        val startMinute = resolvedStart * 60 + sm
        val endMinute = resolvedEnd * 60 + em
        if (endMinute <= startMinute || startMinute !in 0..1439 || endMinute !in 1..1439) return null

        return TimeRange(startMinute = startMinute, endMinute = endMinute, rawMatch = m.value)
    }

    private fun normalizeMeridiem(raw: String): String? = when {
        raw.contains("a", ignoreCase = true) -> "AM"
        raw.contains("p", ignoreCase = true) -> "PM"
        else -> null
    }

    private fun to24Hour(hour: Int, mer: String?, fallbackSchoolHour: Boolean): Int {
        if (hour > 12) return hour
        return when (mer) {
            "AM" -> if (hour == 12) 0 else hour
            "PM" -> if (hour == 12) 12 else hour + 12
            else -> if (fallbackSchoolHour && hour in 1..6) hour + 12 else hour
        }
    }

    fun extractDays(text: String): Set<Int> {
        val found = linkedSetOf<Int>()
        val lower = text.lowercase()

        // 1. Full or 3-letter day names
        val named = listOf(
            Regex("""\bmon(?:day)?\b""") to 1,
            Regex("""\btue(?:s|sday)?\b""") to 2,
            Regex("""\bwed(?:nesday)?\b""") to 3,
            Regex("""\bthu(?:r|rs|rsday)?\b""") to 4,
            Regex("""\bfri(?:day)?\b""") to 5,
            Regex("""\bsat(?:urday)?\b""") to 6,
            Regex("""\bsun(?:day)?\b""") to 7,
        )
        for ((rx, day) in named) {
            if (rx.containsMatchIn(lower)) found += day
        }
        if (found.isNotEmpty()) return found

        // 2. Compact Philippine / US school day codes (MWF, TTh, MTWThF, M/W/F, T-Th, etc.)
        val tokens = text.split(Regex("[\\s|,]+")).filter { it.isNotBlank() }
        for (rawTok in tokens) {
            val cleaned = rawTok.replace("/", "").replace("-", "")
            if (cleaned.length !in 1..8) continue
            val parsed = parseCompactDayToken(cleaned)
            if (parsed.isNotEmpty()) {
                found += parsed
            }
        }
        return found
    }

    private fun parseCompactDayToken(token: String): Set<Int> {
        // Avoid accidentally matching common words or codes like "MATH", "IT", "IS", "AM", "PM", "RM", "LAB"
        val upper = token.uppercase()
        if (upper in setOf("AM", "PM", "IS", "IT", "MS", "SM", "FM", "RM", "MT", "ST")) return emptySet()

        val days = linkedSetOf<Int>()
        var idx = 0
        while (idx < upper.length) {
            when {
                upper.startsWith("TH", idx) -> { days += 4; idx += 2 }
                upper.startsWith("SU", idx) -> { days += 7; idx += 2 }
                upper.startsWith("SA", idx) -> { days += 6; idx += 2 }
                upper[idx] == 'M' -> { days += 1; idx++ }
                upper[idx] == 'T' -> { days += 2; idx++ }
                upper[idx] == 'W' -> { days += 3; idx++ }
                upper[idx] == 'H' || upper[idx] == 'R' -> { days += 4; idx++ }
                upper[idx] == 'F' -> { days += 5; idx++ }
                upper[idx] == 'S' -> { days += 6; idx++ }
                else -> return emptySet()
            }
        }
        // Single-letter token only counts if it's clearly a standalone day (M, T, W, F, S) and not lowercase text
        if (token.length == 1 && token[0].isLowerCase()) return emptySet()
        return days
    }

    private fun extractCode(text: String): String {
        val m = CODE_REGEX.findAll(text).firstOrNull { match ->
            val v = match.value.uppercase()
            !v.startsWith("RM") && !v.startsWith("LAB") && !v.startsWith("BLDG") && !v.startsWith("AM") && !v.startsWith("PM")
        } ?: return ""
        return m.value.trim().replace(Regex("\\s+"), " ")
    }

    private fun extractRoom(text: String): String {
        val m = ROOM_REGEX.find(text) ?: return ""
        return m.value.trim().replace(Regex("\\s+"), " ")
    }

    private fun stripMetadata(
        text: String,
        time: TimeRange,
        code: String = "",
        room: String = "",
    ): String {
        var s = text
        s = s.replace(time.rawMatch, " ")
        if (code.isNotBlank()) s = s.replace(code, " ")
        if (room.isNotBlank()) s = s.replace(room, " ", ignoreCase = true)

        // Remove named days & compact day tokens
        s = s.replace(Regex("""(?i)\b(mon(?:day)?|tue(?:s|sday)?|wed(?:nesday)?|thu(?:r|rs|rsday)?|fri(?:day)?|sat(?:urday)?|sun(?:day)?)\b"""), " ")
        s = s.split(Regex("\\s+")).filterNot { tok ->
            val cleaned = tok.replace("/", "").replace("-", "").replace(",", "").replace("|", "")
            cleaned.length in 1..8 && parseCompactDayToken(cleaned).isNotEmpty()
        }.joinToString(" ")

        // Remove unit counts like "3.0", "3 units", "Lec", "Lab", section tags like "BSIS-2A"
        s = s.replace(Regex("""(?i)\b\d+(?:\.\d+)?\s*(?:units?|hrs?|hours?)\b"""), " ")
        s = s.replace(Regex("""\b\d\.\d\b"""), " ")
        s = s.replace(Regex("""[|•·]+"""), " ")
        s = s.replace(Regex("""^[\s\-:,/()]+|[\s\-:,/()]+$"""), "")
        s = s.replace(Regex("""\s{2,}"""), " ")
        return s.trim()
    }

    private fun cleanTitleCaseIfShouting(text: String): String {
        val letters = text.filter { it.isLetter() }
        if (letters.length >= 6 && letters.all { it.isUpperCase() }) {
            val small = setOf("and", "of", "in", "to", "for", "the", "with", "on")
            return text.lowercase().split(" ").mapIndexed { idx, word ->
                if (idx > 0 && word in small) word else word.replaceFirstChar { it.uppercase() }
            }.joinToString(" ")
        }
        return text
    }

    private fun guessCategory(name: String, code: String): String {
        val text = "$name $code".lowercase()
        return when {
            Regex("""\b(math|calc|stat|algebra|geom|trig|quant)\b""").containsMatchIn(text) -> "Math"
            Regex("""\b(sci|bio|chem|phys|earth|envi|anat|lab)\b""").containsMatchIn(text) -> "Science"
            Regex("""\b(eng|lit|fil|comm|lang|writ|speech|read|purposive)\b""").containsMatchIn(text) -> "Languages"
            Regex("""\b(hist|soc|pol|econ|rizal|ethic|phil|psych|contemp)\b""").containsMatchIn(text) -> "Social"
            Regex("""\b(art|design|hci|ui|ux|media|music|draw|graph)\b""").containsMatchIn(text) -> "Arts"
            Regex("""\b(web|data|prog|comp|net|soft|algo|sys|info|code|dbms|is|it|cs)\b""").containsMatchIn(text) -> "Tech"
            Regex("""\b(pe|pathfit|health|sport|fitness|nstp)\b""").containsMatchIn(text) -> "Health"
            else -> "General"
        }
    }
}
