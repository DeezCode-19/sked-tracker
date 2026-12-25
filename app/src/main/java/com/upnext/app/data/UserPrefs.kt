package com.upnext.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(
    val name: String = "",
    val semester: String = "School Year 2026",
    val schoolDays: Set<Int> = setOf(1, 2, 3, 4, 5),
    val onboardingDone: Boolean = false,
    val walkthroughDone: Boolean = false,
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val classReminderMinutes: Int = 10,
    val dailySummaryHour: Int = 8, // 0..23, or -1 for Off
    val avatarPath: String = "",
)

/** Local SharedPreferences store for onboarding, profile, and appearance settings. */
class UserPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("user_profile", Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(read())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private fun read(): UserProfile {
        val rawDays = prefs.getString("school_days", "1,2,3,4,5").orEmpty()
        val days = rawDays.split(",").mapNotNull { it.toIntOrNull() }.toSet().ifEmpty { setOf(1, 2, 3, 4, 5) }
        val onboardingDone = prefs.getBoolean("onboarding_done", false)
        return UserProfile(
            name = prefs.getString("name", "").orEmpty(),
            semester = prefs.getString("semester", "School Year 2026").orEmpty(),
            schoolDays = days,
            onboardingDone = onboardingDone,
            walkthroughDone = prefs.getBoolean("walkthrough_done", onboardingDone),
            darkMode = prefs.getBoolean("dark_mode", false),
            notificationsEnabled = prefs.getBoolean("notifications_enabled", true),
            classReminderMinutes = prefs.getInt("class_reminder_minutes", 10),
            dailySummaryHour = prefs.getInt("daily_summary_hour", 8),
            avatarPath = prefs.getString("avatar_path", "").orEmpty(),
        )
    }

    fun save(profile: UserProfile) {
        prefs.edit()
            .putString("name", profile.name)
            .putString("semester", profile.semester)
            .putString("school_days", profile.schoolDays.sorted().joinToString(","))
            .putBoolean("onboarding_done", profile.onboardingDone)
            .putBoolean("walkthrough_done", profile.walkthroughDone)
            .putBoolean("dark_mode", profile.darkMode)
            .putBoolean("notifications_enabled", profile.notificationsEnabled)
            .putInt("class_reminder_minutes", profile.classReminderMinutes)
            .putInt("daily_summary_hour", profile.dailySummaryHour)
            .putString("avatar_path", profile.avatarPath)
            .apply()
        _profile.value = profile
    }

    fun setDarkMode(enabled: Boolean) {
        save(_profile.value.copy(darkMode = enabled))
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        save(_profile.value.copy(notificationsEnabled = enabled))
    }

    fun setClassReminderMinutes(minutes: Int) {
        save(_profile.value.copy(classReminderMinutes = minutes))
    }

    fun setDailySummaryHour(hour: Int) {
        save(_profile.value.copy(dailySummaryHour = hour))
    }

    fun setAvatarPath(path: String) {
        save(_profile.value.copy(avatarPath = path))
    }

    fun setWalkthroughDone(done: Boolean) {
        save(_profile.value.copy(walkthroughDone = done))
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        _profile.value = UserProfile()
    }
}
