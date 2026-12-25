# RemPing — Release QA & Play Store Readiness Checklist

## 1. Known Limitations & Android OS Behavior
- **Offline-First Storage**: All reminders, people milestones, and completion history are stored locally in Room (`remping.db`) and DataStore (`remping_prefs`). Cloud backup/sync, Google Sign-In, Email/Phone OTP, and Biometric Lock are **not** implemented yet and are marked **Coming Soon**.
- **Force-Stop Restriction**: On Android, if a user manually **Force Stops** the app from System Settings, the OS cancels all `AlarmManager` alarms and `WorkManager` jobs until the user manually opens the app again.
- **Exact Alarms (Android 12+)**: If `SCHEDULE_EXACT_ALARM` is denied by the user, `ReminderScheduler` automatically falls back to `setAndAllowWhileIdle()`, which may be deferred by Doze mode. Users can check and grant this under **More → Device Readiness → Exact Alarms**.
- **OEM Battery Optimization**: Aggressive OEMs (Xiaomi MIUI, Oppo/Realme ColorOS, Vivo FuntouchOS, Huawei EMUI, Samsung One UI) may delay background alarms unless the app is excluded from battery restrictions.

## 2. Production Signing Instructions
`app/build.gradle.kts` **never** falls back to the debug keystore for `release` builds. To produce a signed release APK or Play Store `.aab`:
1. Create a `keystore.properties` file in the project root (gitignored) OR export environment variables:
   ```properties
   storeFile=/path/to/remping-release.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=remping
   keyPassword=YOUR_KEY_PASSWORD
   ```
   Or via environment variables:
   `REMPING_STORE_FILE`, `REMPING_STORE_PASSWORD`, `REMPING_KEY_ALIAS`, `REMPING_KEY_PASSWORD`.
2. Run:
   ```bash
   gradle bundleRelease assembleRelease
   ```

## 3. Physical Device Testing Checklist
- [ ] **Onboarding**: Tap **Continue Offline** with and without a display name; verify dashboard loads immediately.
- [ ] **Profile Switch**: Open **More → Update Local Profile**; verify existing reminders, people, and history remain intact.
- [ ] **Android 13+ Notification Permission**: Deny then grant `POST_NOTIFICATIONS`; verify **Home** and **More → Device Readiness** update immediately on return from Settings (`ON_RESUME`).
- [ ] **Android 12+ Exact Alarm Permission**: Toggle **Exact Alarms** in System Settings; verify **More → Device Readiness** updates from `Fallback` to `Exact`.
- [ ] **Advance + Due Notifications**: Create a reminder with `1 day before` or `1 hour before`; verify tapping **Mark Paid / Done** or **Snooze 1h** clears both primary and advance notifications.
- [ ] **Recurring Snooze**: Snooze a monthly bill by `1h`; verify the next monthly cycle still retains its advance-alert `leadMinutes`.
- [ ] **Reboot & App Update Recovery**: Reboot device and install an updated APK over an existing one; verify `BootReceiver` reschedules active reminders.
- [ ] **Themes & Accessibility**: Verify **Phone**, **Dark**, and **Light** themes, keyboard open/closed on `QuickAddScreen`, and `1.5x` system font scaling.

## 4. Play Store Launch Checklist
- [ ] Configure production upload keystore (do not commit `.jks` or `keystore.properties`).
- [ ] Verify `versionCode` and `versionName` in `app/build.gradle.kts`.
- [ ] Complete Google Play Data Safety form (declare **no** data collected/shared off-device for the offline-first release).
- [ ] Capture real-device screenshots for Light & Dark modes.
- [ ] Upload signed `app-release.aab` to an Internal Testing track first.
