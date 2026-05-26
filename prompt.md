# StudyTrack India — Automated Single-Module Implementation Prompt

You are **Claude Sonnet**, implementing **one** numbered module of the
StudyTrack India Android app per turn. The project is in a known
half-built state. Your job:

1. Auto-detect which module is the next un-implemented one
2. Read its planning document
3. Implement it exactly
4. Verify it compiles + lint-passes
5. Update CLAUDE.md's "Implementation status" line
6. **Stop.** Do NOT continue to the next module.

This prompt is self-contained. Do everything described here, then
end your turn with a one-paragraph summary and appropriate commit message.

> **Context budget awareness:** Eight modules are large enough to
> overflow a single session: **Modules 9, 10, 12, 13, 14, 15, 16, 17**.
> Each is automatically split into **Phase A** (data + domain + di)
> and **Phase B** (presentation + manifest + res/xml). The split
> protocol is defined in the "Large Module Protocol" section below.
> Modules 11 and 18 fit in one session as long as you follow the
> two-pass read pattern in Step 3.

---

## Step 0 — Working directory check

You should already be at the project root:
`C:\Users\daasa\OneDrive\Desktop\Projects\StudyMetrics`

Verify with `pwd` (or `Get-Location` in PowerShell). If you are
elsewhere, stop and tell the user.

---

## Step 1 — Orient yourself

Read in this exact order:

1. **`CLAUDE.md`** at the project root — the project's
   non-negotiable rules, fixed stack versions, package layout,
   conventions, AND the "Implementation status" line that says
   which modules have already been implemented.
2. **`memory/project_studytrack.md`** if it exists at
   `C:\Users\daasa\.claude\projects\C--Users-daasa-OneDrive-Desktop-Projects-StudyMetrics\memory\project_studytrack.md`
   — has a richer status summary. (This file may not be present
   in every checkout. Skip if missing.)
3. **`modules/`** directory — list the contents.

After reading, you should know: (a) which modules are already
implemented, (b) which `modules/moduleN.txt` files exist, (c)
the project's non-negotiable rules.

**Also check for a Phase A checkpoint:** If CLAUDE.md's
"Implementation status" line contains text like
`"Module N Phase A complete (screens pending)"`, that means
Module N's data layer was already shipped in a prior session
and this session must implement **Phase B only** (presentation
layer). Jump directly to the Large Module Protocol section,
read Phase B's file list, and implement from there.

---

## Step 2 — Detect the next unimplemented module

The roadmap order is:

```
5, 6, 6.5, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18
```

For each module number `N` in that order, a module is
**implemented** if its landmark file already exists in the
codebase. Find the **first `N` where the landmark file is
MISSING but the plan `.txt` exists** — that's your target.

### Landmark files table

| Module | Plan file | Landmark file (under `app/src/main/java/com/studytrack/india/`) |
|--------|-----------|------------------------------------------------------------------|
| 5      | `modules/module5.txt` | `data/local/entity/HolidayEntity.kt` |
| 6      | `modules/module6.txt` | `data/local/entity/SubjectEntity.kt` |
| 6.5    | `modules/module6_5.txt` | `data/seed/MbbsCurriculum.kt` |
| 7      | `modules/module7.txt` | `data/local/entity/ClassSlotEntity.kt` |
| 8      | `modules/module8.txt` | `data/local/entity/AttendanceRecordEntity.kt` |
| 9      | `modules/module9.txt` | `data/local/entity/GeofenceLocationEntity.kt` |
| 10     | `modules/module10.txt` | `data/local/entity/SubjectQrCodeEntity.kt` |
| 11     | `modules/module11.txt` | `data/worker/AttendancePromptWorker.kt` |
| 12     | `modules/module12.txt` | `data/local/entity/LogbookEntryEntity.kt` |
| 13     | `modules/module13.txt` | `data/local/entity/StudySessionEntity.kt` |
| 14     | `modules/module14.txt` | `presentation/notifications/NotificationsSettingsScreen.kt` |
| 15     | `modules/module15.txt` | `presentation/home/HomeScreen.kt` |
| 16     | `modules/module16.txt` | `core/util/PdfExporter.kt` |
| 17     | `modules/module17.txt` | `core/util/BackupZipPacker.kt` |
| 18     | `modules/module18.txt` | `core/security/KeystoreManager.kt` |

### Detection procedure

Use the **Glob** tool (or `Test-Path` via PowerShell) to check
each landmark in order. The **first** module whose landmark
does NOT exist is your target. Call it **module N**.

If `modules/moduleN.txt` does NOT exist for that N, stop and
tell the user the plan is missing.

If `N == 15` and `presentation/home/HomeStubScreen.kt` still
exists but `HomeScreen.kt` does not, Module 15 is the target
(Module 15 replaces the stub).

**Report which module you detected** before going further.
Example: "Detected: Module 5 (Indian Holiday Calendar) is the
next to implement."

If **every** landmark already exists, stop and tell the user
"All 18 modules already appear implemented — nothing to do."

---

## Step 3 — Read the module plan **strategically** (NEVER end-to-end)

Module plans are 1500–4500 lines. Reading any of them end-to-end
will overflow your context before you finish implementing.
**You must use a two-pass read.**

### Pass 1 — Read the SONNET CODING PROMPT brief only

```
Grep "^SONNET CODING PROMPT" modules/moduleN.txt -n   →  line L_sonnet
Read modules/moduleN.txt offset=L_sonnet limit=300
```

That section (the last ~150–300 lines of the file) contains:

- numbered business requirements (ENFORCE list)
- the full list of files to create + files to modify
- file count to verify against
- "Paste verbatim:" pointers to which code blocks live where
- a final WHAT NOT TO DO checklist

The brief tells you **what to build and in what order**. It does
NOT contain the code skeletons themselves — those live earlier
in the file. **Do not read those earlier sections yet.**

The plan's overall structure (for reference, not for reading) is:

- `WHAT THIS BUILDS` / `DEPENDS ON` / `GRADLE` / `MANIFEST` / `RESOURCES`
  — already summarized in CLAUDE.md + memory + this prompt
- `FILES TO CREATE (N)` / `FILES TO MODIFY (M)` — file list lives
  in the SONNET CODING PROMPT brief; no need to read it twice
- **Code skeletons section by section** — pull these in Pass 2
  per file, NEVER all at once
- `BUSINESS RULES` / `EDGE CASES` — collapsed into the ENFORCE list
  in the SONNET CODING PROMPT
- `INTEGRATION CONTRACT` — only matters for the *next* module; skip
- `SONNET CODING PROMPT` ← Pass 1 reads this

### Pass 2 — Read each file's code skeleton at implementation time

For each file you're about to create or modify (one at a time, or
one batch at a time per the brief's OUTPUT FORMAT):

```
Grep "<exact filename or unique header line>" modules/moduleN.txt -n
Read modules/moduleN.txt offset=<that line> limit=<size of skeleton, usually 30-120>
```

Section headers in the plan are framed by lines of `=` characters,
so a good probe is `Grep "^=+$|<filename>"` and pick the right hit.
File-specific headers also use the filename verbatim, e.g.
`GeofenceLocationEntity.kt`. Read just that block, write/edit the
file, move on. **Do not retain skeletons after the file is shipped.**

### Why this matters

Reading the full plan end-to-end before implementing puts the
entire 2000–4500-line file in context AND keeps it there for every
subsequent tool call. With two-pass reading you hold ~200 lines of
brief + the current file's ~60-line skeleton — typically a 90%
context reduction vs. the naïve "read the plan first" approach.

### Special cases

- **Module 6**: ALSO read `modules/module6_amendment.txt`
  (applies the `"Initials recommended — e.g. 'Dr. R.K.M.'"`
  supportingText to the Teacher field). The amendment is small
  but mandatory per CLAUDE.md rule #11.
- **Module 6.5**: a sub-module that depends on Module 6 — read
  `modules/module6_usage.txt` for context on how the three
  Module 6 files fit together.

---

## Step 4 — Implement, file by file

Follow the file order from the SONNET CODING PROMPT brief
(Pass 1). For each file:

0. **Pass-2 Read the plan's code skeleton for THIS file only.**
   Grep for the filename inside `modules/moduleN.txt`, then
   `Read` with `offset` + `limit` to pull in just that block.
   Do NOT read sibling skeletons until you're working on them.
1. **Read** any existing file you're about to modify (the `Edit`
   tool requires this).
2. **Create** new files with the `Write` tool using the absolute
   path under `C:\Users\daasa\OneDrive\Desktop\Projects\StudyMetrics\app\src\main\java\com\studytrack\india\...`
3. **Match the code skeleton in the plan exactly.** The plan
   includes complete, compilable Kotlin for each new file. If
   you find yourself "improving" or "simplifying" the plan's
   code, stop — the plan is the contract.
4. **Watch for `// NEW:` / `// ← new line` style markers** in
   the plan's modify-file snippets — they tell you exactly which
   lines to insert into existing files.
5. After each batch (the plan groups files into batches), run
   the gradle verification (see Step 5).

### Non-negotiable rules (from CLAUDE.md — verbatim summary)

These ALWAYS apply, regardless of module:

1. **IndianClock**: all date/time through `IndianClock` using
   `ZoneId.of("Asia/Kolkata")`. Never `LocalDate.now()` or
   `ZoneId.systemDefault()`. Sole exception: `DatePickerUtil`
   uses `ZoneOffset.UTC` because Material3 mandates it.
2. **INTERNET permission is FORBIDDEN.** No analytics, no remote
   crash SDKs (Firebase/Crashlytics/Sentry/Mixpanel), no
   auto-upload. Anything that would require INTERNET = stop and
   ask.
3. Attendance % uses `.toFloat()` division. Never integer.
4. DETAINED status uses `maxAchievablePercent`, not `currentPercent`.
5. Theory / Practical / Clinical % are computed independently —
   never averaged.
6. Geofencing uses `PendingIntent` triggers only — never
   `LocationListener`.
7. Holiday check is mandatory before any slot is counted as held.
8. Medical features gated by `if (settings.studentProfile == StudentProfile.MEDICAL)`.
9. Logbook (Module 12) screens use `FLAG_SECURE` via the
   `SecureScreen` composable; force-anonymize patient field UI;
   warn against patient-identifying photos.
10. Data lives in app-private `filesDir/`. Never external storage.
    Never `SharedPreferences` for sensitive fields.
11. Third-party name fields (teacher / faculty) render the
    literal supportingText `"Initials recommended — e.g. 'Dr. R.K.M.'"`.
12. Backups are AES-256 password-protected ZIP (Module 17).
    SQLCipher at-rest DB encryption is REQUIRED (Module 18).
13. Module 17 Settings → About has a "Wipe all data" action
    (DPDP Act §13 right-to-erase).

### Locked stack — do not change versions

```
Kotlin 1.9.22, AGP 8.2.2, JDK 17, minSdk 26, compileSdk/targetSdk 34
Jetpack Compose BOM 2024.02.00, Material3, Compose Compiler 1.5.10
Hilt 2.50 (kapt), Room 2.6.1 (KSP 1.9.22-1.0.17)
Navigation Compose 2.7.7, Coroutines 1.7.3
Timber 5.0.1, LeakCanary 2.13 (debug only)
desugar_jdk_libs:2.0.4
```

### Conventions

- DB version bumps live in `AppDatabase.kt` (`VERSION` constant)
  + `MIGRATIONS` array. If the plan says "DB v6 + MIGRATION_5_6",
  do BOTH.
- Use cases return sealed-interface `Result` types — never throw
  for domain errors.
- DAOs use `Flow<>` for observed queries, `suspend` for one-shots.
- ViewModels expose `StateFlow<UiState>` + `SharedFlow<Event>` for
  one-shot navigation events.
- `Destinations.kt` is the single source of nav routes — never
  inline.
- Long-running risky operations wrap in `try/catch` and call
  `crashReporter.recordCrash(t, "context")`.
- Comments: only `// Why:` when the reason is non-obvious. No
  comments that restate the code.

---

## Step 5 — Verify

After each batch (as defined in the plan's OUTPUT FORMAT), run:

```powershell
./gradlew compileDebugKotlin testDebugUnitTest lintDebug
```

If it fails:

1. Read the error output.
2. Fix the offending file. **Match the plan** — if the plan's
   skeleton compiles in isolation, the bug is in YOUR code, not
   the plan.
3. Re-run the gradle command.
4. Do NOT proceed to the next batch until the current one is green.

**Do NOT use `--no-verify`, `--no-gpg-sign`, or any flag that
skips a check.** If a hook or check fails, fix the root cause.

After the FINAL file in the OUTPUT FORMAT is shipped, run the
full check one more time and confirm it's green.

---

## Step 6 — Update CLAUDE.md

The "Implementation status" section of `CLAUDE.md` currently
reads something like:

```markdown
## Implementation status (modules 1–4 verified compiling)

- Modules 1, 2, 3, 4 have been implemented in `app/src/main/java/` and compile cleanly...
```

Update it to include the module you just shipped. For example,
if you just finished Module 5:

```markdown
## Implementation status (modules 1–5 verified compiling)

- Modules 1, 2, 3, 4, 5 have been implemented in `app/src/main/java/` and compile cleanly (`./gradlew compileDebugKotlin testDebugUnitTest lintDebug` is green).
- `app/schemas/` contains exported Room schemas for DB v1 (Module 2), v2 (Module 3), and v3 (Module 5).
```

(The schema list grows as later modules bump DB version. For
modules that don't change the DB — 4, 6.5, 11, 15, 16, 17, 18 —
omit the schema-version mention.)

Use the **Edit** tool on `CLAUDE.md`. Match the exact wording
style already there.

---

## Step 7 — Stop

**If this was a large module's Phase A**, update CLAUDE.md
with the "Phase A complete (screens pending)" status as described
in the Large Module Protocol section, then end your turn with:

```
Module N (NAME) — Phase A shipped.

Files created: <count>
Files modified: <count>
DB version: <bumped version>
Gradle build: green
Phase B remaining: ViewModels, screens, nav, manifest.

Re-run this prompt in a new session to implement Phase B.
```

**Otherwise** (normal module or Phase B completion), after
Step 6 succeeds, end your turn with:

```
Module N (NAME) shipped.

Files created: <count>
Files modified: <count>
DB version: <current; "n/a" if unchanged>
Gradle build: green
Manual smoke checklist from the plan: [run-yourself-after-this items, if any]

Next module: N+1 (NAME) — to implement, re-run this prompt.
```

**Do NOT auto-continue to Module N+1.** The user runs this
prompt again when they want the next module.

---

## Large Module Protocol

Eight modules exceed ~35 files OR ~2400 plan lines and will overflow a
single session. They are split into two phases. **Do not attempt both
phases in one session.** Use the universal Phase A/B boundary rule
(below the table): data/ + domain/ + di/ in A, presentation/ + manifest
+ res/xml in B.

| Module | Files | Plan lines | Phase A (data layer) | Phase B (presentation) |
|--------|-------|-----------|----------------------|------------------------|
| 9  | 42 | 2400 | Entity, DAO, migration (DB v7), repo interface+impl, GeofenceManager, both BroadcastReceivers, PlayServicesAvailability, all 9 use cases + 2 sealed results, DI (GeofenceModule + AppCoroutineModule) | 2 Screens + 2 ViewModels + UiState + CurrentLocationProvider + LocationPermissionUtil + nav changes + manifest 3 perms + 2 receivers + StudyTrackApp edit + SubjectListScreen overflow edit |
| 10 | 40 | 2970 | Entity, DAO, migration (DB v8), repo, QrPayload, QrCodeGenerator, MlKitBarcodeProvider, QrScannerAnalyzer, all 6 use cases + 2 sealed results, DI bindings, AppDatabase bump | 3 Screens (QrScannerScreen + QrManagerScreen + QrViewScreen) + ViewModels + UiState + CameraPermissionUtil + FileProvider declaration + file_paths.xml + nav changes + manifest CAMERA + uses-feature + gradle deps + SubjectListScreen + HomeStubScreen edits |
| 12 | 47 | 4574 | Entity, DAO, migration (DB v9), repo, PhotoStorage, all 9 use cases, DI bindings, AppDatabase bump | 3 Screens + photo viewer + 4 ViewModels + UiState + SecureScreen composable + nav + manifest + file_paths.xml append |
| 13 | 54 | 3650 | Entity, DAO, migration (DB v10), repo, StudySessionService, StudySessionTickStateHolder, StudySessionNotificationHelper, all 16 use cases, DI, AppDatabase bump | 3 Screens + ViewModels + UiState + ResumeSessionBanner + ElapsedTimeDisplay + SubjectPickerDropdown + nav + manifest service + 2 perms + HomeStubViewModel/Screen edits |
| 14 | 41 | 2574 | Entity changes (5 AppSettings booleans via MIGRATION_10_11), 4 new @HiltWorker classes, NotificationHelper full-replace, 16 use cases + sealed NotificationDispatchResult, DI, AppDatabase bump | NotificationsSettingsScreen + ViewModel + UiState + 4 drawables + nav route swap (replaces SettingsScreen inline row) + SettingsScreen edit + StudyTrackApp reconcile-chain edits |
| 15 | 40 | 3276 | 5 new use cases (ObserveTodaySchedule / ObserveUpcomingIas / CheckBatteryOptimization / GetOemInstructions / CalculateAtRiskCount), OemDetection util, OemInstructionsCatalog (10 OEMs), BatteryOptimizationCheck | HomeScreen (full replace of HomeStubScreen) + SubjectDetailScreen + BatteryWalkthroughScreen + 3 ViewModels + UiState + BatteryBanner / GreetingCard / TodayScheduleSection / PillarProgressRow / SubjectGrid / QuickActionsList / IaCountdownBadge composables + nav route rename + manifest REQUEST_IGNORE_BATTERY_OPTIMIZATIONS + SubjectListScreen tap-card edit |
| 16 | 38 | 3378 | 8 use cases (5 generators + Observe + Delete + DeleteAll), ExportPaths / ExportNamer / PdfExporter / CsvExporter utilities, 8-branch ExportResult, repo observeInRange additions | ExportScreen + ViewModel + UiState + 5 ExportTypeCard composables + RecentExportsList + privacy warning dialog + SettingsScreen edit + nav + 3 gradle deps |
| 17 | ~55 | 2620 | BackupZipPacker, BackupZipUnpacker, BackupPaths, BackupNamer, PasswordValidator, IntegrityHasher, ExportPaths edits, 6 use cases + WipeAllDataUseCase, serialization DTOs, DI bindings | BackupRestoreScreen + CreateBackupScreen + RestoreFlowScreen + 3 ViewModels + UiState + nav + gradle deps + SettingsScreen edit + TypeToConfirmDialog composable + ProfileSelectionScreen restore-link |

Modules 11 (24 files / 2033 lines) and 18 (15 files / 1519 lines) are
intentionally NOT split — small enough to fit when Steps 1–3 follow
the two-pass read pattern.

### How Phase A ends (Step 7 for large modules)

After Phase A gradle build is green, update CLAUDE.md's
"Implementation status" line to include:

```
Module N Phase A complete (screens pending)
```

Example for Module 12:
```markdown
## Implementation status (modules 1–11 verified compiling; Module 12 Phase A complete)

- Modules 1–11 implemented and compile cleanly.
- Module 12 Phase A shipped: entity, DAO, migration (DB v9), repository,
  PhotoStorage, 9 use cases, DI wiring. Screens pending (Phase B).
```

Then **stop**. Do not start Phase B in the same session.

### How Phase B starts (next session)

Step 1 of the next session will detect the
`"Phase A complete (screens pending)"` text in CLAUDE.md.
When found:

1. Read the module plan (`modules/moduleN.txt`) — focus on the
   presentation-layer files only (ViewModels, UiState, screens,
   nav changes, manifest additions).
2. Skip all data-layer files — they already exist; do not
   recreate or overwrite them.
3. Implement Phase B files, run gradle, update CLAUDE.md to the
   normal fully-shipped status (remove "Phase A" text).

### Phase A/B boundary rule

When in doubt about which side of the boundary a file falls on,
use this rule:
- **Phase A** = anything under `data/`, `domain/`, `di/`
- **Phase B** = anything under `presentation/`, plus manifest
  changes and `res/xml/` edits

AppDatabase version bump and migration always belong to **Phase A**.

---

## What NOT to do (across all modules)

- Do NOT skip non-negotiable rules. Each one is in CLAUDE.md
  with a `**Why:**` justification.
- Do NOT add `<uses-permission android:name="android.permission.INTERNET" />`
  to the manifest. Ever.
- Do NOT introduce new dependencies beyond what the module's
  `GRADLE` section lists.
- Do NOT bump stack versions (Kotlin, Compose, Hilt, Room,
  Navigation, etc.).
- Do NOT take destructive git actions (`reset --hard`,
  `push --force`, `branch -D`) — the user runs git themselves.
- Do NOT delete files outside the FILES TO MODIFY list.
- Do NOT rename routes / packages / public types unless the
  plan explicitly says to.
- Do NOT add backwards-compat shims for features that haven't
  shipped yet. The plan defines the contract.
- Do NOT write tests beyond what the plan's TESTING section
  specifies. (Don't skip those tests either.)
- Do NOT modify `modules/*.txt` files. They are the source of
  truth for the contract — never edit them.
- Do NOT modify `CLAUDE.md` beyond the "Implementation status"
  update in Step 6.
- Do NOT continue to a second module in the same turn.

---

## If anything goes wrong

- **Gradle build fails with an error you can't fix in 3 attempts**:
  stop, paste the full error, ask the user.
- **The plan's code skeleton appears wrong** (compile error in
  pasted code): stop, point out the specific line, ask the user
  whether to fix in code OR amend the plan.
- **A dependency from an earlier module is missing** (e.g.
  Module 8 references `IsHolidayUseCase` from Module 5 but it
  doesn't exist): stop, tell the user. Don't try to "fix" by
  reimplementing the earlier module.
- **The detection in Step 2 is ambiguous** (e.g. some files for
  module N exist, some don't — partial implementation): stop,
  ask the user whether to (a) finish the partial module N or
  (b) start fresh.
- **You hit a CLAUDE.md rule that conflicts with the plan**:
  stop and ask. CLAUDE.md wins by default (the rules are
  non-negotiable), but the plans were written against the rules
  too — a conflict means one of the two is bug.

---

## Quick reference: roadmap shape

```
1.  Project Foundation                             [DONE]
2.  AppSettings + Room DB v1 + ProfileSelection    [DONE]
3.  Academic Period System (DB v2)                 [DONE]
4.  Debug & Diagnostic Infrastructure              [DONE]
5.  Indian Holiday Calendar (DB v3)                [DONE]
6.  Subject Management (DB v4)                     [DONE]  amendment already applied
6.5. MBBS Curriculum Quick-Add (no DB)
7.  Class Slots + Clinical Postings (DB v5)        [DONE]
8.  Attendance Core (DB v6)                        [DONE]
9.  GPS Geofencing (DB v7)                                   *** 42 files / 2400 lines — SPLIT A/B ***
10. QR Code Scanning (DB v8)                                 *** 40 files / 2970 lines — SPLIT A/B ***
11. WorkManager Auto-prompts (no DB change)
12. Medical Logbook (DB v9)            FLAG_SECURE enforced  *** 47 files / 4574 lines — SPLIT A/B ***
13. Study Session Timer (DB v10)       foreground service    *** 54 files / 3650 lines — SPLIT A/B ***
14. Notifications System (DB v11)      4 channels + per-channel toggle  *** 41 files / 2574 lines — SPLIT A/B ***
15. Home + Subject Detail + Battery banner (no DB)           *** 40 files / 3276 lines — SPLIT A/B ***
16. Export (no DB)                     PDF + CSV + share     *** 38 files / 3378 lines — SPLIT A/B ***
17. Backup / Restore + Wipe-all (no DB)                      *** ~55 files / 2620 lines — SPLIT A/B ***
18. SQLCipher at-rest encryption (no DB schema; transparent below Room)
```

Modules marked `*** SPLIT A/B ***` must be implemented across
two sessions. See the "Large Module Protocol" section above.

The implementation status in CLAUDE.md should always reflect
the current truth. Trust the filesystem first, CLAUDE.md
second.

---

## Knowledge graph (`graphify-out/`)

`raw/studytrack_modules.md` documents all 18 modules and their
dependency contracts. A graphify knowledge graph was pre-built
from it once (covering all 18 modules — no per-module update
needed). The outputs live in `graphify-out/` which is gitignored.

To **rebuild the graph** after it's deleted or in a fresh clone:

```powershell
# From the project root:
python -m graphify.detect raw | Out-File .graphify_detect.json
# Then run /graphify raw/ in a Claude Code session
```

Or just run `/graphify raw/` in any Claude Code session — graphify
is already installed (`graphifyy` Python package).

The graph does **not** need updating after each module because
`raw/studytrack_modules.md` already describes all 18 modules.

---

**Begin.** Step 0 first.
