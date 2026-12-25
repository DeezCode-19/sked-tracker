# Sked Tracker

Offline-first Android school schedule and task planner built with Kotlin, Jetpack Compose, and Room (SQLite). Also includes a standalone HTML/CSS/JavaScript web preview that can be added to an iPhone Home Screen.

Built by **Al-dison Ahadain** (BS Information Systems).

## Try it now

- **Android APK (v1.0.0):** Download from [GitHub Releases](https://github.com/DeezCode-19/sked-tracker/releases/latest)
- **iPhone & Web App:** Open [Sked Tracker Web Preview](https://deezcode-19.github.io/sked-tracker/) (on iPhone Safari, tap **Share -> Add to Home Screen**)
- **Intro Video:** [Watch SkedTracker-Intro.mp4](https://deezcode-19.github.io/sked-tracker/SkedTracker-Intro.mp4)

![Sked Tracker Home Screen Widgets](preview/sked-tracker-widgets.jpg)

## Why I built this

I wanted a fast class schedule and assignment tracker that works without a backend, account login, or monthly server costs. Everything is stored locally on the phone using SQLite, with a clean monochrome and electric lime UI.

## Features

- **Today dashboard:** Shows the current class with progress bar, the next class with countdown and linked tasks, compact 1-line pinned exam countdown pills, today's classes, category filters, and tasks due soon.
- **Weekly schedule:** Day-by-day timetable with markers on days that have classes.
- **Upload COR / Schedule Scanner (on-device ML Kit OCR):** Pick a screenshot of a COR or school portal timetable to extract subjects, codes, days, times, and rooms 100% offline via Google Play Services ML Kit, review/edit detected rows, and import them in one tap.
- **Tasks:** Assignments, quizzes, exams, projects, and notes grouped by due date (Overdue, Today, Tomorrow, This week, Later, No due date). Supports quick-add from the floating navbar, full task creation, and pinning major exams or deadlines to Today.
- **Subjects and absence tracker:** Manage subjects with code, room, professor, category icon, recurring class times, and per-subject absence limits (log Present, Late, or Absent and see remaining absences).
- **Automatic local reminders:** Uses Android `AlarmManager` and `BroadcastReceiver` to alert before class (5, 10, 15, or 30 min) and send a daily morning summary of tasks due today. Restores alarms automatically after reboot.
- **6 home screen widgets:** Native Android `AppWidgetProvider` widgets in `2x1`, `2x2`, `4x2`, and `4x4` sizes.
- **Offline backup and schedule sharing:** Export or import a full JSON backup, or export a schedule-only JSON file to share class times with blockmates.
- **Theme and data privacy:** Light and dark mode toggle, plus granular delete options in Settings.

## Database design (Room / SQLite)

The local SQLite database (`upnext.db`, schema v3 with `MIGRATION_2_3`) has four tables defined in `app/src/main/java/com/upnext/app/data/Entities.kt`:

- `subjects`: Primary key `id`, plus `name`, `code`, `room`, `professor`, `shade`, `category`, and `maxAbsences`.
- `class_sessions`: Foreign key `subjectId` -> `subjects.id` (`ON DELETE CASCADE`), plus `dayOfWeek`, `startMinute`, and `endMinute`. Deleting a subject removes its class times.
- `tasks`: Nullable foreign key `subjectId` -> `subjects.id` (`ON DELETE SET NULL`), plus `title`, `notes`, `kind`, `dueEpochDay`, `isDone`, `createdAt`, and `pinned`. Deleting a subject keeps its tasks.
- `attendance_records`: Foreign key `subjectId` -> `subjects.id` (`ON DELETE CASCADE`), plus `epochDay`, `status` (`Present`, `Late`, `Absent`), `note`, and `createdAt`.

Queries in `SchoolDao.kt` use an `INNER JOIN` for schedule entries and a `LEFT JOIN` for tasks so personal tasks without a subject still load cleanly.

## Project structure

```text
app/src/main/java/com/upnext/app/
  MainActivity.kt          App entry point
  SchoolViewModel.kt       State management, CRUD actions, backup, widget & alarm sync
  data/
    Entities.kt            Room tables (Subject, ClassSession, Task, AttendanceRecord)
    AppDatabase.kt         Room database setup and schema migration (v2 -> v3)
    SchoolDao.kt           SQLite queries and CRUD methods
    UserPrefs.kt           SharedPreferences for profile, theme, and reminder settings
    BackupCodec.kt         Pure-Kotlin JSON serializer/parser for backups and shared schedules
    ScheduleOcrScanner.kt  On-device Google ML Kit OCR wrapper for COR / timetable images
  domain/
    UpNext.kt              Logic for current class, next class, and countdown time
    TaskGroups.kt          Groups tasks by due date
    ReminderMath.kt        Calculates next class alarm and daily summary trigger times
    StudyExtras.kt         Countdown sorting and attendance summary helpers
    ScheduleOcrParser.kt   Bounding-box row reconstructor & COR/schedule text parser
  notifications/
    NotificationHelper.kt  Notification channel and builders
    ReminderScheduler.kt   AlarmManager scheduling and boot receiver
  ui/
    UpNextApp.kt           Navigation graph and floating frosted-glass pill navbar
    today/                 TodayScreen
    schedule/              ScheduleScreen
    tasks/                 TasksScreen and TaskEditScreen
    subjects/              SubjectsScreen, SubjectDetailScreen, SubjectEditScreen, ScheduleScanScreen
    settings/              SettingsScreen (theme, profile, backup, privacy, about)
    onboarding/            IntroScreen and OnboardingScreen
    components/            Reusable cards, rows, quick-add sheet, floating navbar
    theme/                 Colors, AlloVariable typography, category SVG mappings
  widgets/                 6 Android home screen AppWidgetProvider implementations

app/src/test/java/com/upnext/app/
  UpNextTest.kt            14 JUnit unit tests (schedule, tasks, reminders, backup, attendance, OCR parser)

preview/                   HTML/CSS/JS local web and iPhone PWA version
```

## Tech stack

- **Android:** Kotlin, Jetpack Compose, Material 3, Room, Coroutines/StateFlow, Navigation Compose, Google Play Services ML Kit (on-device OCR), Haze (frosted glass blur), R8 release minification
- **Web preview:** Vanilla HTML, CSS, JavaScript, LocalStorage, Web App Manifest
- **Testing:** JUnit 4

## How to run

### Web preview (fastest way to explore in VS Code)

```powershell
python -m http.server 8080 --directory preview
```

Open `http://127.0.0.1:8080` in your browser.

### Android app

Open this folder in Android Studio (JDK 17 and Android SDK 35) and click Run, or build from the terminal:

```powershell
.\gradlew.bat testDebugUnitTest assembleRelease
```

The release APK outputs to `app/build/outputs/apk/release/SkedTracker-v1.0.0-release.apk`.
