# StudyTrack India

Offline-first Android attendance and study tracker for Indian engineering and MBBS/BDS students. UGC 75% rule for engineering; NMC 75%-per-pillar for medical.

## Stack (fixed — do not change versions)

- Kotlin 1.9.22, AGP 8.2.2, JDK 17, minSdk 26, compileSdk/targetSdk 34
- Jetpack Compose (BOM 2024.02.00, compiler 1.5.10), Material3
- Hilt 2.50 (kapt), Room 2.6.1 (KSP 1.9.22-1.0.17)
- Navigation Compose 2.7.7, Coroutines 1.7.3
- Timber 5.0.1 (added Module 4), LeakCanary 2.13 (debug only)
- Core library desugaring (`desugar_jdk_libs:2.0.4`) — required for `java.time` on API 26

## Architecture

MVVM + Clean Architecture: `data/` (Room entities, DAOs, repository impls) → `domain/` (models, repository interfaces, use cases) → `presentation/` (Compose screens, ViewModels). Presentation never sees entities — only domain models.

## Non-negotiable rules

1. **All date/time goes through `IndianClock`** (`ZoneId.of("Asia/Kolkata")`). Never `ZoneId.systemDefault()`, `LocalDate.now()`, etc. The only exception is `DatePickerUtil` which uses `ZoneOffset.UTC` because Material3 DatePicker mandates UTC.
2. **`INTERNET` permission is FORBIDDEN forever.** This app is offline-only by architecture, not by convention. No analytics, no remote crash SDKs (Firebase/Crashlytics/Sentry/Mixpanel), no auto-upload. Backups (Module 17) are user-initiated share intents only. This protects against DPDP Act 2023 + SPDI Rules exposure on medical data.
3. **Attendance % uses `.toFloat()` division** — integer division is a bug.
4. **DETAINED status uses `maxAchievable%`**, not `current%` — never confuse them.
5. **Theory, Practical, Clinical % are computed independently** — never averaged.
6. **Geofencing uses PendingIntent triggers only** — never LocationListener or continuous updates.
7. **Holiday check is mandatory** before any slot is counted as "held".
8. **Medical features gated by:** `if (settings.studentProfile == StudentProfile.MEDICAL) { ... }`.
9. **Logbook (Module 12)** must use `FLAG_SECURE` to block screenshots, must force-anonymize patient field UI ("initials only, no full names"), and warn against patient-identifying photos.
10. **All data lives in app-private `filesDir`.** Never external storage. Never `SharedPreferences` for sensitive fields.
11. **Third-party name fields default to initials.** Any UI that stores a teacher / faculty / staff name (Module 6 `teacherName`, Module 12 `facultyName`) MUST render a `supportingText` hint reading exactly `"Initials recommended — e.g. 'Dr. R.K.M.'"`. Storage limit stays at the entity's MAX, but the placeholder/hint explicitly steers users toward initials. **Why:** DPDP Act 2023 treats third-party name + institutional context as personal data; nudging toward initials reduces lawful-basis exposure for a personal-use app. See `modules/module6_amendment.txt` for the targeted Module 6 UI fix.
12. **Backups are encrypted at rest.** Module 17 export files MUST be password-protected ZIP with a user-chosen password (no plaintext fallback). Module 18 (SQLCipher) is **REQUIRED, not optional** — it encrypts the live Room DB so even a rooted-device extraction needs the password. **Why:** the moment the user shares a backup to Drive/WhatsApp/email, plaintext logbook data becomes cloud-resident — neutralizing the no-INTERNET architectural defense. The encryption layer is what makes Module 17's share-intent path legally defensible under DPDP + NMC ethics 7.14.
13. **DPDP §13 right-to-erase is exposed in Settings.** Module 17 must include a "Wipe all data" action in Settings → About that double-confirms then atomically deletes the Room DB, all `filesDir` contents (crash logs, backup staging, attached photos, logbook media), and resets `AppSettings` to factory defaults. No partial-wipe granularity — one button, full reset, irreversible.

## Module workflow

This project is being built in numbered modules. Each module is planned in chat and saved verbatim as `modules/moduleN.txt`. The saved file is the handoff artifact for Sonnet (or me in a future session) to implement.

- **All module plans live in the `modules/` directory** at the project root (NOT the project root itself). Files: `modules/module1.txt` through `modules/module11.txt`, plus `modules/module6_5.txt` (sub-module), `modules/module6_amendment.txt` (rule #11 UI patch), and `modules/module6_usage.txt` (how to feed the three Module 6 files to Sonnet).
- The `modules/` directory and `CLAUDE.md` are gitignored — they're local-only planning artifacts. They live on the user's machine for Sonnet handoff but never get pushed.
- Plans follow the strict output format from the user's system prompt: What this builds / Depends on / Gradle / Manifest / Files to create / Files to modify / Entity & DAO code / Repository interface + impl / Use cases / ViewModel / Compose / Business rules / Edge cases / Integration contract / Sonnet coding prompt.
- One module per response. End with `✅ Module N planned. Proceed to Module N+1: <name>?` and wait for confirmation.
- When user says "yeah", continue to the next module per the roadmap below.

## Module roadmap

> **For current done/next state, locked Tier A/B MBBS additions, and decision history, READ `memory/project_studytrack.md` — it's authoritative. This CLAUDE.md only lists the stable roadmap shape.**

Planned so far (saved as `modules/moduleN.txt` — see memory for the latest "next" pointer):

1. Project Foundation
2. AppSettings + Room DB + Profile Selection (Module 17's Privacy Notice screen to be inserted in onboarding)
3. Academic Period System (engineering Semester / medical MBBS Phase, shared entity)
4. Debug & Diagnostic Infrastructure (Timber, StrictMode, LeakCanary, CrashReporter, DevMenu)
5. Indian Holiday Calendar (seeded + custom, `IsHolidayUseCase` contract)
6. Subject Management (engineering + medical fields, `GetAllSubjectsForActivePeriodUseCase` contract)
6.5. Pre-seeded MBBS Curriculum Quick-Add (Phase-aware subject templates, ModalBottomSheet on SubjectListScreen)
7. Class Slots + Clinical Postings (medical) — includes EMERGENCY session type
8. Attendance Core — `AttendanceRecord`, % calculator (theory/practical/clinical), status enum, condonation, manual check-in; includes live "X hours short of posting" counter
9. GPS Geofencing — `GeofenceLocation`, Geofencing API, `BootReceiver`, ±15min window prompt
10. QR Code Scanning — ML Kit (bundled), `SubjectQrCode`, payload `STUDYTRACK:[code]:[slotId]:[date]`, FileProvider for sharing
11. WorkManager Auto-prompts — `@HiltWorker` 5-min-after-class "did you attend?" prompts; `MainActivity` deep-link extras pattern

Next (still to plan):

12. **Medical Logbook (EXPANDED)** — patient initials (anonymized), diagnosis, case type (IPD/OPD/Emergency/Bedside), case notes, faculty initials, optional photo (local), `LogEntryType` enum (PROCEDURE vs CASE), `FLAG_SECURE` enabled
13. Study Session Timer — Foreground Service with persistent notification
14. Notifications System — 4 channels (class reminder, daily 08:00 attendance alert, clinical posting, IA)
15. **Home + Subject Detail + Battery banner (EXPANDED)** — IA countdown on Home; per-OEM battery whitelist walkthrough for all major Indian brands (Xiaomi/MIUI, Samsung, Realme, Vivo/iQOO, OPPO, OnePlus, Motorola, Nothing, Pixel, Tecno/Infinix + fallback)
16. Export — PDF (iText7), CSV (OpenCSV), WhatsApp share
17. **Backup / Restore + Wipe (EXPANDED)** — user-initiated local backup file + Android share intent (Drive/email/themselves). Backup file is **password-protected ZIP** per rule #12 (user picks the password on each export). Includes **"Wipe all data"** action per rule #13 (atomic reset of Room DB + filesDir + AppSettings). Never auto-upload. Hard requirement: works with no INTERNET permission.
18. **SQLCipher at-rest database encryption — REQUIRED, not optional** per rule #12. Wraps the live Room DB so the on-disk SQLite file is encrypted even before backup. Password lives in Android Keystore (asymmetric-key-wrapped) so it survives app updates but cannot be exfiltrated.

Final count: **18 modules** (SQLCipher locked in per non-negotiable rule #12).

## Package layout (fixed)

```
com.studytrack.india
├── core/{model, util, debug}
├── data/{local/{entity, dao, migration}, repository}
├── domain/{model, repository, usecase/<feature>}
├── di
└── presentation/{<screen-feature>, common, theme, navigation, debug}
```

## Conventions

- Each module modifies `AppDatabase.VERSION` + appends to `AppDatabase.MIGRATIONS` when entities are added.
- Use cases return sealed-interface `Result` types — never throw for domain errors.
- DAOs use `Flow<>` for observed queries, `suspend` for one-shots.
- ViewModels expose `StateFlow<UiState>` and emit `SharedFlow<Event>` for one-shot navigation events.
- `Destinations.kt` is the single source of nav routes — never inline them.
- Long-running risky operations wrap in `try/catch` and call `crashReporter.recordCrash(t, "context")` (Module 4).
- No comments that just restate the code. Only `// Why:` comments when the reason is non-obvious.

## When in doubt

Read the most recent `modules/moduleN.txt` — every module's contract, exposed types, and consumed dependencies are documented at the bottom in the "Integration contract" section. The `modules/` directory is at the project root (was relocated from inline at the root; CLAUDE.md and memory have been updated accordingly).

## Implementation status (modules 1–4 verified compiling)

- Modules 1, 2, 3, 4 have been implemented in `app/src/main/java/` and compile cleanly (`./gradlew compileDebugKotlin testDebugUnitTest lintDebug` is green).
- `app/schemas/` contains exported Room schemas for DB v1 (Module 2) and v2 (Module 3).
- Modules 5 onwards are PLANNED (in `modules/`) but NOT yet implemented.
- CI is wired at `.github/workflows/ci.yml` — runs rule checks + compile + lint + unit tests on every push. Use this to verify each module after Sonnet ships it.
