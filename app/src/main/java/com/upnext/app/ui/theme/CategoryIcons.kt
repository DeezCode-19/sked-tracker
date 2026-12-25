package com.upnext.app.ui.theme

import androidx.annotation.DrawableRes
import com.upnext.app.R
import com.upnext.app.data.TaskKind

/** Universal subject categories flexible for junior high, senior high, and any college course. */
enum class SubjectCategory(val label: String, @DrawableRes val iconRes: Int, val defaultShade: Int) {
    Math("Math", R.drawable.ic_cat_math, 0),
    Science("Science", R.drawable.ic_cat_lab, 1),
    Languages("Languages", R.drawable.ic_cat_book, 2),
    Social("History & Social", R.drawable.ic_cat_globe, 3),
    Arts("Arts & Design", R.drawable.ic_cat_design, 1),
    Tech("Tech & Major", R.drawable.ic_cat_code, 0),
    Health("PE & Health", R.drawable.ic_cat_health, 2),
    General("General", R.drawable.ic_cat_general, 4);

    companion object {
        fun from(name: String): SubjectCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
                ?: when (name.lowercase()) {
                    "code", "database" -> Tech
                    "analytics" -> Math
                    "design" -> Arts
                    "book" -> Languages
                    "lab" -> Science
                    "pe", "health", "pe & health" -> Health
                    else -> General
                }
    }
}

@DrawableRes
fun TaskKind.iconRes(): Int = when (this) {
    TaskKind.Assignment -> R.drawable.ic_task_assignment
    TaskKind.Quiz -> R.drawable.ic_task_quiz
    TaskKind.Exam -> R.drawable.ic_task_exam
    TaskKind.Project -> R.drawable.ic_task_project
    TaskKind.Note -> R.drawable.ic_task_note
}
