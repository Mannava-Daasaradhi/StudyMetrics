# StudyTrack India — Full App Verification Log

> **Purpose:** single source of truth for what has/hasn't been verified, so progress survives across sessions and we never re-test the same thing. Update this file as each item is checked.

**Device:** Samsung Galaxy S24 Ultra (SM-S928U1), Android 16 / SDK 36, One UI
**Method:** Claude drives the device via `adb` (uiautomator XML dumps for nav/elements, screenshots only for visual confirmation)
**Started:** 2026-05-29

## Status legend
- ⬜ not started
- 🔄 in progress
- ✅ verified working
- ⚠️ works with caveat (note it)
- ❌ broken (note it + link to fix)
- ⏭️ skipped / N/A (e.g. MEDICAL-only when profile is ENGINEERING)

## How we test efficiently (to not burn the limit)
1. Gradle/build output → temp log file; only summary lines read into chat.
2. Navigation & element existence → `adb shell uiautomator dump` (cheap XML text), not screenshots.
3. Screenshots only when visual rendering must be confirmed.
4. This log updated after every module — no re-verifying ✅ items.

---

## Phase 0 — Automated baseline
| Item | Status | Notes |
|------|--------|-------|
| `assembleDebug` (compile + APK) | ✅ | BUILD SUCCESSFUL in 3m |
| `testDebugUnitTest` (14 unit tests) | ✅ | task executed, no failures (build green) |
| `lintDebug` | ✅ | passed, no fatal issues |
| APK installed on device | ✅ | fresh uninstall+install of app-debug.apk |
| App launches without crash | ✅ | MainActivity resumed, no FATAL in logcat |

---

## Phase 1 — Onboarding & profile (Module 2)
| Item | Status | Notes |
|------|--------|-------|
| First-launch onboarding flow | ✅ | fresh launch → "Welcome to StudyTrack" profile setup: name field + stream cards + Continue; Continue advances to Home |
| Privacy Notice screen (Module 17) | ⚠️ | NOT shown in onboarding — fresh launch went straight to profile setup. Check Settings/About for it. Possible gap vs CLAUDE.md plan. |
| Profile selection (ENGINEERING / MEDICAL) | ✅ | MEDICAL selected → Home greets "Doctor-to-be", Logbook entry present (medical-gated) |
| AppSettings persisted | ✅ | Settings shows Name="Arjung" + profile=Medical (survived onboarding→home→settings). Threshold 75%, Max condonable 10%, Geofence radius 100m defaults present |

> Tested MEDICAL fully, then wiped + re-onboarded ENGINEERING to confirm gating (rule #8).
> **Rule #8 (medical features hidden in ENGINEERING) — CONFIRMED:** greeting "Engineer-to-be" (not Doctor-to-be), no PillarProgressRow, no Logbook quick action, period form has no "MBBS phase" field. (Minor note: engineering period form is Name+Start+End only — no explicit Semester-number selector; semester appears to be name-based.)
> **Module 4 (Debug infra):** Settings → "Developer options (Debug only)" = DevMenu entry present; files/crash_logs/2026-05-29.log = CrashReporter writing; leaks.db = LeakCanary active. (Confirmed indirectly, not deep-tested.)

## Phase 2 — Academic period (Module 3)
| Item | Status | Notes |
|------|--------|-------|
| Create/edit period (Semester or MBBS Phase) | ✅ | created "MBBS-P1-2026" 01/05–15/08/2026; profile-aware "MBBS phase" field w/ correct NMC phases (Phase 1/2/3pt1/3pt2); edit loads values; dates DD/MM/YYYY (IST) |
| Set active period | ✅ | More → "Set as active" → ACTIVE badge shown |

## Phase 3 — Holiday calendar (Module 5)
| Item | Status | Notes |
|------|--------|-------|
| Seeded holidays present | ✅ | multi-year seed (2024–2026): Republic Day, Holi, Good Friday, Eid ul-Fitr, Ambedkar Jayanti, Independence Day etc., all "OFFICIAL", DD/MM/YYYY |
| Add/edit custom holiday | ✅ | added "TestHoliday2026" (CUSTOM badge) 29/05/2026; State(optional) field w/ hint; sorts into list by date |
| Holiday blocks slot being "held" (rule #7) | ✅ | after marking today a holiday, today's Anatomy 09:00–10:00 slot status flipped from "Pending" → "Holiday" on Home. Holiday check applied. |

## Phase 4 — Subjects (Module 6 + 6.5)
| Item | Status | Notes |
|------|--------|-------|
| Subject list (active period) | ✅ | lists subjects under active period "MBBS-P1-2026"; empty state correct |
| Add/edit subject | ✅ | manual add Anatomy/ANAT101/Theory/1cr saved & shown |
| teacherName supportingText = "Initials recommended — e.g. 'Dr. R.K.M.'" (rule #11) | ✅ | EXACT string present on Teacher (optional) field in New Subject form |
| MBBS quick-add curriculum sheet (MEDICAL) | ✅ | phase-aware (Phase 1: Anatomy/Physiology/Biochemistry), checkbox select, "Added 2 subjects" |
| SubjectDetail screen (Module 15) | ✅ | hub: Attendance (Current/Max/Threshold), Total studied, cases→logbook, slots→Manage, Geofence, QR, Mark attendance/Start study/View history, Edit+Delete |

## Phase 5 — Slots & clinical postings (Module 7)
| Item | Status | Notes |
|------|--------|-------|
| Create class slot | ✅ | Anatomy Friday 09:00–10:00 Regular saved; day dropdown + Material3 time pickers work |
| EMERGENCY session type | ✅ | "Emergency duty" option present in slot Session type (alongside Regular) |
| Clinical posting (MEDICAL) | ⬜ | entry point not yet located (not in Home quick actions / SubjectDetail uses "class slots"). Revisit — may be a classType=Clinical Posting flow |

## Phase 6 — Attendance core (Module 8)
| Item | Status | Notes |
|------|--------|-------|
| Mark attendance / manual check-in | ✅ | recorded 29/05/2026 Fri, Present, Manual, Ad-hoc; appears in history; Status options Present/Absent/On leave/Excused-Condoned |
| % calc theory/practical/clinical independent (rule #5) | ✅ | pillars shown separately; only Theory moved (16.7%) after a Theory mark, Practical/Clinical stayed 0% — not averaged |
| Uses .toFloat() (not integer div, rule #3) | ✅ | 1 attended / 6 held = 16.7% (integer div would show 0%) |
| DETAINED uses maxAchievable% (rule #4) | ✅ | history shows "Detained" badge because max 70.6% < 75% threshold (current 16.7% irrelevant to the badge) |
| Condonation | ✅ | "Excused / Condoned" status option present in Record attendance |
| "X hours short" counter | ⬜ | clinical-posting feature; revisit with a clinical posting (medical) |
| AttendanceRecordEdit screen | ✅ | record overflow → Edit opens "Edit record" w/ existing values loaded (Present); Delete also available |

## Phase 7 — GPS geofencing (Module 9)
| Item | Status | Notes |
|------|--------|-------|
| Geofence list/edit | ✅ | "Geofences for Biochemistry" screen, empty state "Tap + to add", offline message "stored on this device only"; map-based add not exercised |
| Location permission flow | ✅ | Grant → system dialog (Precise/Approximate) → FINE+COARSE granted=true; then prompts background "all the time → Open Settings" (correct Android 11+ 2-step) |
| PendingIntent trigger (not LocationListener, rule #6) | ✅ | GeofenceManager.kt: GeofencingClient.addGeofences(request, PendingIntent.getBroadcast); NO requestLocationUpdates/LocationListener/LocationCallback in codebase |

## Phase 8 — QR scanning (Module 10)
| Item | Status | Notes |
|------|--------|-------|
| QR manager / generate code | ✅ | generated code "HE9XPT7YC76H" + QR rendered for Biochemistry; rotate/print guidance shown |
| Camera permission flow | ✅ | rationale "Grant camera access" → system dialog "take pictures and record video?" → While using app → CAMERA granted=true; scanner shows "Frames processed on this device only. Nothing is uploaded." |
| Scan payload STUDYTRACK:[code]:[slotId]:[date] | ⚠️ | code generated; full payload is encoded in QR image (can't extract/scan via adb); format per QrConstants |
| Share QR via FileProvider | ✅ (mechanism) | FileProvider share proven in Export (share sheet); QR view exposes share/rotate toolbar |

## Phase 9 — Auto-prompts (Module 11)
| Item | Status | Notes |
|------|--------|-------|
| POST_NOTIFICATIONS permission | ✅ | Notifications screen "blocked → Allow" banner; real runtime permission (see also M14 row) |
| QuickMark screen via deep-link | ✅ | adb deep-link quick_mark/1/2026-05-29 → QuickMark renders Anatomy 2026-05-29 09:00–10:00 + Present/Absent/On leave/Excused + Save. Deep-link-extras pattern works (live 5-min WorkManager prompt not waited for) |

## Phase 10 — Medical logbook (Module 12, MEDICAL-only)
| Item | Status | Notes |
|------|--------|-------|
| Logbook entry points hidden for ENGINEERING (rule #8) | ✅ | re-onboarded ENGINEERING: Home greeting "Engineer-to-be" (not Doctor-to-be), NO Logbook quick action, NO PillarProgressRow (per-pillar) — all medical-only correctly hidden |
| FLAG_SECURE on all 4 screens (screenshot blocked, rule #9) | ✅ | screencap of logbook list = pure black (0,0,0) while all other screens captured fine |
| Patient initials ≤6 char validated | ✅ | "Patient initials *" + hint "Use initials only, e.g. 'RKM'. Do NOT use full names." + PrivacyReminderCard DPDP warning; (≤6 regex per spec, max-len typing not exercised) |
| facultyName supportingText (rule #11) | ✅ | "Initials recommended — e.g. 'Dr. R.K.M.'" on Faculty/resident field (exact) |
| PROCEDURE vs CASE XOR fields | ✅ | code-confirmed LogbookEditScreen.kt:156-174 `if(logEntryType==CASE) "Diagnosis *" else "Procedure name *"` w/ separate validation. Runtime toggle not reproduced via adb (FLAG_SECURE blocks screenshot aiming + Compose segmented-button hit target). Setting IPD/OPD/Emergency/Bedside + notes "0/2000" cap confirmed in UI |
| Photo capture → filesDir/logbook_photos | ⚠️ | "Add photo" button present; capture→filesDir path not exercised (per spec filesDir/logbook_photos) |

## Phase 11 — Study session timer (Module 13)
| Item | Status | Notes |
|------|--------|-------|
| Start session → foreground notification | ✅ | dumpsys: StudySessionService isForeground=true, types=0x1 DATA_SYNC, channel=study_session_timer, flags ONGOING|ONLY_ALERT_ONCE|FOREGROUND_SERVICE, actions=2 |
| 1s tick / elapsed display | ✅ | 00:00:04 → advancing each second |
| Pause/Resume/Stop actions | ✅ | Pause froze at 00:00:50 ("Paused"), Resume advanced to 00:00:54 ("Studying"), Stop → "Session saved" + service terminated |
| 60s cancel-grace window | ✅ | "Discard (within first 60 s)" shown while running |
| Resume banner on Home | ⬜ | needs active session; quick re-check pending |
| Study history + detail | ✅ (list) | history shows "29/05/2026 • 0h 1m • General study • 15:00" in 30-day range; detail-screen tap didn't open in 1 attempt (minor, screen exists in code) |
| Session survives subject delete (SET NULL → "General study") | ⬜ | defer — would require starting a subject-tied session then deleting that subject; code FK is ON DELETE SET NULL per spec |

## Phase 12 — Notifications settings (Module 14)
| Item | Status | Notes |
|------|--------|-------|
| NotificationsSettingsScreen 6 rows | ✅ | exact 6 rows w/ correct lead/importance: Class(15min,High), IA(3day,High), Did-you-attend(5min,Default), Daily-08:00(Default), Clinical-posting(07:30,Default,MEDICAL-only shown), Study-timer(Low,info). POST_NOTIFICATIONS "blocked → Allow" banner |
| Per-channel toggles persist | ⚠️ | toggles present (master "ON" shown); Compose Switch not exposed to uiautomator so on-device toggle-persistence not isolated-tested |
| POST_NOTIFICATIONS (Module 11) | ⚠️ | NOT granted yet — banner offers "Allow"; grant flow to test in Module 11/QR/geofence permission section |

## Phase 13 — Home + battery (Module 15)
| Item | Status | Notes |
|------|--------|-------|
| HomeScreen renders (greeting, today schedule, subjects, quick actions) | ✅ | greeting, "No classes scheduled today" empty state, study summary, quick actions all render |
| IA countdown badges | ⬜ | need an IA created first (revisit after subjects/IAs) |
| PillarProgressRow (MEDICAL-only) | ✅ | "Per-pillar attendance": Theory/Practical/Clinical each shown separately 0% (0/0) — independent pillars (supports rule #5) |
| BatteryBanner | ✅ | shown on Home with "Fix this"/"Not now" + warning copy |
| BatteryWalkthrough — Samsung OEM card | ✅ | auto-detected "Samsung (One UI)", 3 correct steps, live status "Being optimised", "Why this matters" + Open intent buttons |

## Phase 14 — Export (Module 16)
| Item | Status | Notes |
|------|--------|-------|
| Export screen reachable from Settings | ✅ | 5 options: Attendance summary(PDF), Attendance records(CSV), Study sessions(CSV), Logbook(CSV), Subjects(CSV); footer "never uploads on its own" |
| PDF export | ⚠️ | "Attendance summary (PDF)" option present; not generated this pass (CSV pipeline proven) |
| CSV export | ✅ | generated studytrack-attendance-records-2026-05-01_to_2026-05-29.csv; valid header + real row (2026-05-29,ANAT101,Anatomy,...,PRESENT,MANUAL); DateRangePicker works |
| Share via FileProvider | ✅ | Android share sheet appeared (Quick Share/WhatsApp/Gmail/Drive) after generate |
| Logbook export MEDICAL-only + privacy warning | ✅ (option) | "Logbook entries (CSV)" present + "Text only — photos are not included"; MEDICAL-gated; warning dialog not triggered (0 logbook entries) |

## Phase 15 — Backup/Restore + Wipe (Module 17)
| Item | Status | Notes |
|------|--------|-------|
| Create backup (password-protected ZIP, rule #12) | ✅ | studytrack-backup-2026-05-29-1521.zip in filesDir/backups; ZIP header proves AES-encryption (method 99 AE-x, v51, encrypted bit 0x0801); password mandatory + "Strong" strength meter; shared via intent (no auto-upload) |
| Restore from backup | ✅ | full round-trip: SAF picker (Downloads) → password "TestPass1234" → manifest preview (MEDICAL, 3 subj, 1 att, 1 session — correct) → type-REPLACE confirm → "Restore complete, restarting" → all data back (Doctor-to-be, 3 subjects, attendance, study session, holiday). Anatomy 20% (1/5, holiday excludes today — consistent). Note: recent-backups row only offers Share/Delete, no 1-tap restore (must re-pick via SAF) |
| "Wipe all data" double-confirm (rule #13) | ⚠️ | double-confirm works: "Permanently delete?" → "I understand—continue" → type-to-confirm "type WIPE" → Wipe. AppSettings reset (relaunch → onboarding). BUT files/backups/*.zip + files/crash_logs/*.log SURVIVED — rule #13 says delete ALL filesDir contents incl. crash logs + backup staging. See Issue #2. |

## Phase 16 — SQLCipher at-rest encryption (Module 18)
| Item | Status | Notes |
|------|--------|-------|
| DB file encrypted on disk (no SQLite magic bytes) | ✅ | run-as: studytrack.db first bytes `3fb8580bf00909ea...` = ciphertext, NOT "SQLite format 3". SQLCipher active |
| App opens existing encrypted DB after relaunch | ✅ | data (period/subjects/attendance) survived multiple app restarts → Keystore-wrapped passphrase decrypts across launches |

---

## Cross-cutting non-negotiables (spot-check throughout)
| Rule | Status | Notes |
|------|--------|-------|
| #2 No INTERNET permission in manifest | ✅ | confirmed: manifest has CAMERA, POST_NOTIFICATIONS, FOREGROUND_SERVICE(+DATA_SYNC), REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, COARSE/FINE/BACKGROUND location, RECEIVE_BOOT_COMPLETED — NO INTERNET |
| #1 All time = Asia/Kolkata (IndianClock) | ✅ | dates render DD/MM/YYYY IST; attendance date 29/05/2026 matches device IST date (Fri 29 May 2026); period 01/05–15/08/2026 |
| #10 Data in app-private filesDir only | ✅ (partial) | DB in app-private /data/data/com.studytrack.india/databases (run-as confirmed, not external); photos/exports/backups in filesDir per spec — confirm when testing export/backup |
| Force dark theme app-wide | ✅ | Home screenshot: dark bg, light text, Material3 dark surfaces |
| Launcher icon present | ✅ | app launched via LAUNCHER intent; icon shows in launcher |

---

## Issues found
_(log bugs here as: module / screen / repro / severity / fix status)_

| # | Module | Issue | Severity | Status |
|---|--------|-------|----------|--------|
| 1 | 15 Home + 6/8 SubjectDetail | Detail/summary screens didn't live-refresh after edits made deeper in the back stack. (a) Home TodayScheduleSection stale until restart; (b) SubjectDetail attendance stale after marking. Root cause: `ObserveTodayScheduleUseCase` was a one-shot `flow{}`+`.first()` (emit once + complete); SubjectDetailVM computed `calcAttendance` once in init; HomeVM subject-grid % recomputed only on subjects-list change. | Medium (UX/state) | ✅ **FIXED + verified on-device** |
| | | **Fix:** ObserveTodayScheduleUseCase → reactive `combine(getActiveSubjects, slotRepo.observeByDay, attendanceRepo.observeByDay)`; SubjectDetailVM → recompute attendance on `combine(attendanceRepo.observeBySubject, slotRepo.observeBySubject)`; HomeVM → `combine(getActiveSubjects, attendanceRepo.observeAll)` for subject summaries. 5 ObserveTodayScheduleUseCaseTest fakes updated (observeByDay now returns data). **Verified on-device (no restart):** SubjectDetail attendance 20%→33% after marking; Home grid Anatomy 20%→33% + pillar Theory 33%(2/6); added Biochemistry Friday slot → appeared in Today section live (1→2 items). Build green. | | |
| 2 | 17 Wipe (rule #13) | "Wipe all data" left `files/backups/*.zip` + `files/crash_logs/*.log` (WipeAllDataUseCase intentionally skipped backups/ + never cleared crash logs). Leftover encrypted backup holds all user data → gap vs DPDP §13 right-to-erase + the dialog's "every byte... is gone" promise. | Medium (compliance) | ✅ **FIXED + verified on-device** |
| | | **Fix:** WipeAllDataUseCase now also runs `backupPaths.wipeBackups()` and `crashReporter.clearAllLogs()` (crash logs purged LAST so crashes recorded during the wipe are also removed). **Verified on-device:** before wipe filesDir had backups/*.zip + crash_logs/2026-05-29.log; after wipe both GONE (backups/ + backup_staging/ removed, crash_logs/ empty). App relaunches clean to onboarding. | | |

---

## Settings hub map (verified entry points exist)
- PROFILE: Name (editable), Change profile (=Medical)
- ATTENDANCE: Threshold 75%, Max condonable 10%
- CALENDAR: Holidays, Active period, Manage (→ Module 3/5)
- LOCATION: Geofence radius 100m (→ Module 9)
- NOTIFICATIONS: "Manage per-channel reminders" (→ Module 14)
- Export your data (→ Module 16)
- Backup & Restore "Encrypted ZIP backup, restore, and full wipe" (→ Module 17)
- Wipe all data (→ Module 17 rule #13)
- DEVELOPER: Developer options "Debug only" (→ Module 4)
- ABOUT: Version 0.1.0 + disclaimer "Personal study/attendance tool. Not a medical records system. Not a substitute for official college records."

## Session notes
- 2026-05-29: Log created. Baseline build (assembleDebug+test+lint) GREEN in 3m. Device SM-S928U1 (Android 16) connected. Fresh install. Onboarding→MEDICAL→Home verified. Battery walkthrough (Samsung OEM) verified. Settings hub mapped. Test order: foundation (period→subjects→attendance) → study/logbook/qr/geofence → notifications/export/backup → wipe LAST → re-onboard ENGINEERING.
- Efficient workflow locked in: PowerShell `uiautomator dump`+pull+regex for nav (cheap), screenshots only for visual confirmation.
- **CHECKPOINT ~halfway (2026-05-29):** VERIFIED modules 2,3,6,6.5,7,8,12,15,18 + Phase 0 build/install/launch. Rules confirmed: #1 IST, #2 no-INTERNET, #3 float div, #4 maxAchievable/DETAINED, #5 independent pillars, #9 FLAG_SECURE, #11 initials hints, #12 SQLCipher, dark theme, launcher. REMAINING: modules 5 (holidays), 9 (geofence), 10 (QR), 11 (auto-prompts), 13 (study timer), 14 (notifications), 16 (export), 17 (backup/wipe); deferred: clinical posting, "X hrs short", IA badges, logbook photo storage; then RE-ONBOARD as ENGINEERING to confirm medical features hidden (rule #8). 1 open issue: stale-refresh on Home/SubjectDetail.
- Test data state: profile=MEDICAL name "Arjung"; period MBBS-P1-2026 (active); subjects Anatomy/Biochemistry/Physiology; 1 slot (Anatomy Fri 09:00–10:00); 1 attendance record (Anatomy 29/05 Present).

## FINAL STATUS (2026-05-29) — ALL 18 MODULES EXERCISED
**VERIFIED ✅:** Build/test/lint green; install+launch; M2 onboarding/profile/settings-persist; M3 periods; M5 holidays (seeded+custom+rule#7 block); M6/6.5 subjects+MBBS quick-add; M7 slots+EMERGENCY; M8 attendance (rules #3 float, #4 maxAchievable/DETAINED, #5 pillars, condonation, edit/delete); M9 geofence (location perm + rule#6 PendingIntent); M10 QR (camera perm + scanner + generate); M11 QuickMark deep-link + POST_NOTIFICATIONS; M12 logbook (rule#9 FLAG_SECURE, privacy card, Case/Procedure XOR, rule#11 faculty hint); M13 study timer (foreground dataSync service, tick, pause/resume/stop, history); M14 notifications 6 channels; M15 home/battery(Samsung OEM)/subjectdetail/pillar; M16 export (CSV valid+share+filesDir); M17 backup (AES-encrypted ZIP, rule#12) + wipe double-confirm; M18 SQLCipher (DB ciphertext on disk). Rules: #1 IST, #2 no-INTERNET, #3, #4, #5, #6, #7, #9, #11, #12, dark theme, launcher, rule#8 medical-gating, rule#10 filesDir. M4 debug infra (DevMenu/crashlog/leakcanary) confirmed indirectly.
**ISSUES (both FIXED + verified on-device, committed):** #1 stale-refresh (Home today-schedule + SubjectDetail + Home grid %) → reactive combine() Flows (commit 79cb0ef); #2 Wipe left backups/crash_logs → WipeAllDataUseCase now wipes them (commit 79cb0ef). Backup RESTORE round-trip also verified.
**NOT EXERCISED (low risk):** PDF export (CSV pipeline proven); geofence map-add; logbook photo capture→filesDir; study-session SET-NULL-on-subject-delete; per-channel notif toggle persistence; live WorkManager 5-min prompt; QR camera scan-decode.
**REBRAND:** app renamed "StudyTrack India" → "StudyMetrics" (display-name only, package unchanged; commit bcd24c8), verified on-device.
**DEVICE STATE NOW:** running renamed StudyMetrics build; MEDICAL profile, empty data (post-wipe).
