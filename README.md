# Sked Tracker

![License: MIT](https://img.shields.io/badge/License-MIT-DCF473?style=flat-square&labelColor=141416)
![Platform: Android](https://img.shields.io/badge/Android-8.0%2B-DCF473?style=flat-square&labelColor=141416)
![Offline](https://img.shields.io/badge/Offline-100%25%20Local-DCF473?style=flat-square&labelColor=141416)

Free and open-source, offline-first Android school schedule and task planner built with Kotlin, Jetpack Compose, and Room (SQLite).

Built by **Al-dison Ahadain** (BS Information Systems).

![Sked Tracker Showcase](assets/sked-tracker-teaser.png)

## Why I built this

I wanted a fast, clean class schedule and deadline tracker that works without accounts, ads, internet, or server costs. All data stays locally on your Android phone using SQLite, and every line of source code is open to inspect.

## Download and install (Android)

1. Download the latest signed APK from [GitHub Releases](https://github.com/DeezCode-19/sked-tracker/releases/latest) (`SkedTracker-v1.0.0-release.apk`, ~3.6 MB).
2. Tap the downloaded APK on your phone.
3. If Android asks for permission to install from your browser or file manager, allow it once and tap **Install**.

## Features

- **Upload your COR / Schedule (On-Device OCR):** Pick a screenshot of your COR or school portal timetable. Uses Google Play Services ML Kit on-device text recognition to extract subjects, days, times, and rooms locally with a review screen before importing.
- **Today dashboard:** Live current class progress bar, electric-lime **Up Next** hero card with countdown and linked tasks, compact 1-line pinned exam countdown pills, today's classes, category filters, and tasks due soon.
- **Weekly schedule:** Day-by-day timetable with markers on days that have classes.
- **Tasks:** Assignments, quizzes, exams, projects, and notes grouped by due date (Overdue, Today, Tomorrow, This week, Later, No due date), with a floating frosted-glass navbar quick-add `+` button and full task form.
- **Subjects and absence tracker:** Manage subjects with code, room, professor, category icon, recurring class times, and customizable per-subject absence limits (`Present`, `Late`, `Absent`).
- **Automatic local reminders:** Uses Android `AlarmManager` and `BroadcastReceiver` to alert before class (5, 10, 15, or 30 min) and send a daily morning summary of tasks due today. Restores alarms automatically after reboot.
- **6 native home screen widgets:** Android `AppWidgetProvider` widgets in `2x1`, `2x2`, `4x2`, and `4x4` sizes.
- **Offline backup and schedule sharing:** Export or import a full JSON backup, or share a schedule-only JSON file with blockmates.
- **Personalization and privacy:** Custom profile picture upload, light and dark mode toggle, skippable 4-slide walkthrough after onboarding, and granular delete controls in Settings.

## Database design (Room / SQLite)

The local SQLite database (`upnext.db`, schema v3 with `MIGRATION_2_3`) uses four tables in `app/src/main/java/com/upnext/app/data/Entities.kt`:

- `subjects`: Primary key `id`, plus `name`, `code`, `room`, `professor`, `shade`, `category`, and `maxAbsences`.
- `class_sessions`: Foreign key `subjectId` -> `subjects.id` (`ON DELETE CASCADE`), plus `dayOfWeek`, `startMinute`, and `endMinute`. Deleting a subject removes its class times.
- `tasks`: Nullable foreign key `subjectId` -> `subjects.id` (`ON DELETE SET NULL`), plus `title`, `notes`, `kind`, `dueEpochDay`, `isDone`, `createdAt`, and `pinned`. Deleting a subject keeps its tasks.
- `attendance_records`: Foreign key `subjectId` -> `subjects.id` (`ON DELETE CASCADE`), plus `epochDay`, `status` (`Present`, `Late`, `Absent`), `note`, and `createdAt`.

Queries in `SchoolDao.kt` use an `INNER JOIN` for schedule entries and a `LEFT JOIN` for tasks so personal tasks without a subject still appear.

## Project structure

```text
app/src/main/java/com/upnext/app/
  MainActivity.kt          App entry point and edge-to-edge system bar sync
  SchoolViewModel.kt       StateFlow state, CRUD, backup, OCR import, widget & alarm sync
  data/
    Entities.kt            Room tables (Subject, ClassSession, Task, AttendanceRecord)
    AppDatabase.kt         Room database setup and schema migration (v2 -> v3)
    SchoolDao.kt           SQLite queries and CRUD operations
    UserPrefs.kt           SharedPreferences for profile, theme, walkthrough, and reminders
    ProfilePhotoStore.kt   Local EXIF-aware square avatar image storage
    BackupCodec.kt         Pure-Kotlin JSON serializer/parser for backups and shared schedules
    ScheduleOcrScanner.kt  On-device Google ML Kit OCR wrapper with ModuleInstall check
  domain/
    UpNext.kt              Logic for current class, next class, and countdown time
    TaskGroups.kt          Groups tasks by due date
    ReminderMath.kt        Calculates next class alarm and daily summary trigger times
    StudyExtras.kt         Countdown sorting and attendance summary helpers
    ScheduleOcrParser.kt   Tabular COR/timetable parser for days, times, codes, and rooms
  notifications/
    NotificationHelper.kt  Notification channel and builders
    ReminderScheduler.kt   AlarmManager scheduling and boot receiver
  ui/
    UpNextApp.kt           Stage transitions, navigation graph, and floating pill navbar
    today/                 TodayScreen
    schedule/              ScheduleScreen
    tasks/                 TasksScreen and TaskEditScreen
    subjects/              SubjectsScreen, SubjectDetailScreen, SubjectEditScreen, ScheduleScanScreen
    settings/              SettingsScreen (theme, profile photo, backup, privacy, about)
    onboarding/            IntroScreen, OnboardingScreen, WalkthroughScreen
    components/            Reusable cards, rows, quick-add sheet, floating navbar
    theme/                 Colors, AlloVariable typography, category SVG mappings
  widgets/                 6 Android home screen AppWidgetProvider implementations

app/src/test/java/com/upnext/app/
  UpNextTest.kt            17 JUnit unit tests (schedule, tasks, reminders, backup, attendance, OCR)
```

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Room (SQLite), Coroutines / StateFlow, Navigation Compose
- Google Play Services ML Kit Text Recognition (on-device OCR)
- Haze (frosted glass blur), R8 release minification
- JUnit 4

## Build from source

Open this folder in Android Studio (JDK 17 and Android SDK 35) and click **Run**, or build from the terminal:

```powershell
.\gradlew.bat testDebugUnitTest assembleRelease
```

If no local `keystore.properties` file is present, release builds automatically fall back to debug signing so anyone cloning the repository can build and test right away.

## License

Released under the [MIT License](LICENSE). Copyright (c) 2026 Al-dison Ahadain.
