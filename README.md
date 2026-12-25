# RemPing — Personal Life Reminder App

RemPing is an offline-first Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, **WorkManager**, and **Navigation Compose**. It features a dark glassmorphism UI designed as a personal assistant briefing rather than a traditional calendar grid.

## Features
- **Home Dashboard**: Personalized greeting, `Due Soon / This Week / This Month` briefing, `Needs Attention (Overdue)`, `Today`, `Important`, and `Upcoming` sections.
- **Quick Add (with Voice & Smart Parsing)**: Natural-language prompt (*"What do you want to remember?"*), voice input (`RecognizerIntent`), 6 category modes (`Bill / Payment`, `Birthday`, `Anniversary`, `Task`, `One-Time Reminder`, `Future Activity`), 1-tap date presets, and custom notification lead times.
- **Bills & Recurring Payments**: Amount, currency (`₹`, `$`, `€`, `£`), `Monthly`, `Weekly`, `Yearly`, `Every X days`, and `Custom (months)` recurrence. Marking a bill paid records completion history and advances to the next billing cycle automatically.
- **Birthdays, Anniversaries & People**: Contact-style celebration cards with relationship, age/anniversary-year calculation, days remaining, and yearly advance notifications.
- **Upcoming Timeline**: Grouped chronologically (`Today`, `Tomorrow`, `This Week`, `Later This Month`, `Next Month`) with a DataStore-persisted toggle between **Timeline** and **Compact** modes.
- **Reminders Manager & Details**: Search, sort, 7 filter modes, snooze (`1h` / `1 day`), completion history, and **Edit This Occurrence** vs **Edit Entire Series** for recurring items.
- **Real Local Notifications**: `AlarmManager` (`setExactAndAllowWhileIdle` with safe fallback) + `WorkManager` periodic guard + `BootReceiver` across device restarts, with inline **Mark Paid / Done** and **Snooze 1h** notification actions.

## Project Structure
```
app/src/main/java/com/remping/app/
├── alarm/
│   ├── BootReceiver.kt
│   ├── ReminderAlarmReceiver.kt
│   ├── ReminderScheduler.kt
│   └── RescheduleWorker.kt
├── data/
│   ├── CompletionHistoryEntity.kt
│   ├── Converters.kt
│   ├── NaturalInputParser.kt
│   ├── RecurrenceEngine.kt
│   ├── RemPingDatabase.kt
│   ├── ReminderCategory.kt
│   ├── ReminderDao.kt
│   ├── ReminderEntity.kt
│   ├── ReminderRepository.kt
│   └── UserPreferencesRepository.kt
└── ui/
    ├── components/
    │   ├── GlassPrimitives.kt
    │   └── ReminderCard.kt
    ├── screens/
    │   ├── HomeDashboardScreen.kt
    │   ├── PeopleScreen.kt
    │   ├── QuickAddScreen.kt
    │   ├── ReminderDetailsScreen.kt
    │   ├── RemindersListScreen.kt
    │   └── UpcomingTimelineScreen.kt
    ├── theme/Theme.kt
    ├── RemPingRoot.kt
    └── RemPingViewModel.kt
```

## Offline-First & Device Readiness
- RemPing stores all reminders, people milestones, and completion history locally via **Room** and **DataStore**—no account or internet connection is required.
- Cloud Sign-In options (Google, Email, Phone/Passkey, Biometric) are marked **Coming Soon** until a backend is connected.
- Under **More → Device Readiness**, users can inspect live OS **Notifications** and **Exact Alarms** permissions.

## Build & Test Instructions
- **Run unit tests**:
  ```bash
  gradle testDebugUnitTest
  ```
- **Build Debug APK**:
  ```bash
  gradle assembleDebug
  # Output: app/build/outputs/apk/debug/app-debug.apk
  ```
- **Build Release APK / App Bundle**:
  ```bash
  gradle assembleRelease bundleRelease
  ```
  > Release signing is configured via `keystore.properties` or `REMPING_*` environment variables and never falls back to the debug key. See [`RELEASE_QA_CHECKLIST.md`](RELEASE_QA_CHECKLIST.md) for signing, device QA, and Play Store launch steps.
