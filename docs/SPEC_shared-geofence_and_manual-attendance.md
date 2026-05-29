# Design Spec — Shared-campus geofence + timetable-driven manual attendance

**Status:** IMPLEMENTED on branch `fix/reactive-refresh-and-full-wipe` (commits 63435e0 data/domain, 4da0310 manual-attendance UI, 1fb30a9 campus-geofence UI). 2026-05-29/30.
**Decisions taken (open questions):** A = prompt-to-pick on overlap; B = batch Present-only + confirm dialog; C = campus geofence in Settings → Location; D = Today rows made tappable; E = skipped timetable pre-seed.
**Verified:** build + lint green; ResolveCurrentClassUseCase unit-tested (4 cases); DB v11→v12 migration runs clean on-device; all UIs render without crash; campus-geofence Settings row renders + handles the no-location-fix case gracefully.
**Not live-verified (environment):** actual campus GPS capture + physical geofence entry (device location services were off / no indoor fix — same limitation as the original Module 9 geofence). Manual "mark current/all" + tappable-row marking are unit-tested at the use-case level + compiled + launch-verified, but not yet exercised with a real today-slot on-device (needs period+subject+slot data setup).
**Motivation:** In MBBS the whole phase-batch attends one fixed, shared timetable in (typically) the **same location**. The current geofence model assumes engineering-style *per-subject* rooms, which makes medical setup redundant and clunky. Three related enhancements below.

> Profile gating: none of these are MEDICAL-*exclusive* (an engineering student with a single campus could use them too), so per rule #8 they should be available to **both profiles** — not gated. The benefit just happens to be biggest for medical.

---

## Current behaviour (baseline)
- `GeofenceLocation(id, subjectId, name, lat, lng, createdAt)` — **one geofence per subject** (FK→subject, ON DELETE CASCADE, unique index `(subjectId, name)`).
- `HandleGeofenceTriggerUseCase(geofenceId)`: on ENTER → resolve the geofence's subject → if today isn't a holiday → find *that subject's* slot whose `startTime` is within `±TRIGGER_WINDOW_MINUTES` (15) of now → `MarkAttendanceUseCase(PRESENT, source=GEOFENCE)`; else `NoSlotInWindow`.
- Manual attendance today = `Record attendance` screen: pick subject + date + slot + status (one subject at a time). Home's "Today" rows are **not** tappable to mark (the "Pending" chip is inert).

**Problem for medical:** student must create the *same* lat/long geofence once per subject; all those overlapping fences fire together on entry (only the in-window one marks, so it's functionally OK but wasteful/fragile).

---

## Feature 1 — Campus (subject-less) geofence
A geofence not bound to a subject; on entry it resolves the **current class across all active-period subjects** from the fixed timetable and marks it.

### Data model
- `GeofenceLocationEntity.subjectId: Long` → **`Long?`** (nullable). `null` = campus geofence.
  - FK to `SubjectEntity` stays `ON DELETE CASCADE` (null rows are unconstrained); unique index becomes effectively per-(subject,name) with campus rows distinct (SQLite treats NULLs as non-equal — acceptable; optionally enforce a single campus fence in the repo).
- `GeofenceLocation.subjectId: Long?` (domain model).
- **DB migration `MIGRATION_11_12`**, `AppDatabase.VERSION 11 → 12`, export schema v12. SQLite can't relax NOT NULL via ALTER → use the **table-recreate pattern**: create `geofence_locations_new` with nullable `subjectId`, `INSERT … SELECT` copy, `DROP`, `ALTER … RENAME`, recreate indices.

### Trigger logic (`HandleGeofenceTriggerUseCase`)
- If `geofence.subjectId != null` → unchanged (current per-subject path).
- If `geofence.subjectId == null` (campus) → call shared `ResolveCurrentClassUseCase` (below) to find the current slot across **all** active-period subjects; mark it PRESENT (source=GEOFENCE, note "Auto-marked at {name}"). Holiday + duplicate + out-of-period handling identical to today.

### UI
- The per-subject geofence screen stays. Add a **single "Campus geofence"** entry point — proposed **Settings → Location → "Campus geofence"** (set name + drop a pin / use current location + radius). One per app. (Alternative: a top-level "Geofences" hub listing campus + per-subject.)
- `GeofenceManager` already registers by numeric `requestId = id`; campus fence registers the same way (no change).

---

## Shared helper — `ResolveCurrentClassUseCase` (new)
Single source of truth for "what class is on right now," reused by campus-geofence, one-tap manual, and (its sibling) the today list. Builds on the already-reactive `ObserveTodayScheduleUseCase` logic.

```
operator fun invoke(now = clock.currentTime(), today = clock.today()): CurrentClassResult
  - if isHoliday(today) -> Holiday
  - slots = all active-period subjects' slots where dayOfWeek == today.dayOfWeek
  - inWindow = slots where |startTime - now| <= TRIGGER_WINDOW_MINUTES
  - 0 -> None
  - 1 -> Single(slot, subject)
  - >1 -> Multiple(list)   // overlapping/back-to-back
```

---

## Feature 2 — One-tap "Mark current class" (manual, timetable-aware)
Manual counterpart to the geofence (for when Android geofencing doesn't fire — it's flaky). `MarkCurrentClassUseCase` uses `ResolveCurrentClassUseCase`:
- `Single` → mark PRESENT (source=MANUAL); return Marked.
- `None` → "No class scheduled right now."
- `Holiday` → "Today is a holiday."
- `Multiple` → **(open question A)** either prompt the user to pick, or mark the nearest. Recommend: prompt to pick.
- Duplicate already-marked → "Already marked."

**UI:** a button in Home's "Today" section header (or a quick action) labelled "Mark current class."

---

## Feature 3 — Batch "Mark all today's classes" (manual)
`MarkAllTodayUseCase`: for every today slot (all active-period subjects, not holiday) not already marked → mark PRESENT (source=MANUAL). Returns count. Since the batch attends together, one tap covers the day.
- **(open question B)** status: mark all **PRESENT** only (recommended, with a confirm dialog + "Marked N classes" + undo), or let the user choose Present/Absent? Recommend Present-only + confirm.
- Skips holidays, skips already-marked, skips out-of-period.

**UI:** a "Mark all present" action in Home's Today section (overflow or button), confirm dialog.

---

## Business rules (all three)
- Holiday → never mark (rule #7).
- No double-marking (reuse `findExisting`/`DuplicateRecord`).
- Outside active period → skip.
- `±15 min` window = existing `GeofenceConstants.TRIGGER_WINDOW_MINUTES` (consider renaming to a neutral `ATTENDANCE_WINDOW_MINUTES` since it's no longer geofence-only).
- `markedSource`: GEOFENCE (auto) vs MANUAL (the two manual actions) — keeps the audit trail honest.
- IST throughout (rule #1); attendance %/DETAINED logic unchanged (rules #3/#4/#5).

## Files touched (estimate)
**New:** `ResolveCurrentClassUseCase`, `MarkCurrentClassUseCase`, `MarkAllTodayUseCase` (+ result types); migration `MIGRATION_11_12`; schema v12 json; campus-geofence UI (Settings→Location or geofence hub).
**Modified:** `GeofenceLocationEntity` (nullable subjectId), `GeofenceLocation` (domain), `GeofenceLocationDao` + repo (campus queries), `HandleGeofenceTriggerUseCase` (null-subject branch), `AppDatabase` (VERSION+MIGRATIONS), Home (two manual actions + wire `ResolveCurrentClassUseCase`), DI for new use cases.

## Open questions (need your call before coding)
- **A.** One-tap when *multiple* classes are in-window → prompt to pick, or mark nearest?
- **B.** Batch mark-all → Present-only (recommended) or choose status per class?
- **C.** Campus-geofence UI location → Settings→Location, or a new top-level Geofences hub (campus + per-subject together)?
- **D.** Also make Home's "Today" rows tappable to mark (the inert "Pending" chip) as part of this, or keep that separate? (Was flagged during verification.)
- **E.** Should the MBBS quick-add also pre-seed a standard *timetable* (slots), or leave slots manual? (Lower confidence — timetables vary by college.)

## Not changing
Package `com.studytrack.india`; the Indian academic functionality (IndianClock/UGC/NMC/holidays); per-subject geofences remain supported alongside the new campus option.
