---
name: forme-training-rules
description: Forme's rules for training phases, the planned pause, weeks, dates, workout sessions and progress counts. Use when designing, writing, testing or reviewing anything that decides which phase, prescription, week, session state or total the app shows, or that logs, edits, skips or completes a workout.
---

# Forme training rules

`docs/SPEC.md` is the source of truth. This skill lists the rules that are easy to break. If the two disagree, follow the spec and fix this file.

## Dates
- Store workout dates as `LocalDate`, never as an instant. A session belongs to the date the user chose, even if the time zone changes later.
- Get "today" from an injected clock. Never call `LocalDate.now()` inside domain code.
- Weeks run Monday to Sunday. Templates are never tied to a weekday.
- Past and current dates can be logged and edited. Future dates cannot be completed.

## Phases and the pause
- Order: foundation, planned pause, strength building, progressive overload.
- The user enters the programme start and pause dates. Never hard-code real dates in code, seed data, tests or docs: this repository is public. Use obviously invented dates in tests.
- The pause ends only when the user resumes. Reaching the planned end date does not resume it.
- A late resume moves later phases. It never shortens them or squeezes in missed sessions.
- Paused dates are neutral: never "missed", and never part of a missed target.
- The first week after resuming uses foundation volume.
- Editing the pause never deletes or rewrites logged history.
- Never raise a weight automatically.

## Sessions
- Exercise state is one of: not done, done, skipped. Skipped never counts as done.
- Session state is one of: in progress, partial, complete. The user finishes a session explicitly.
- A workout marked complete directly is recorded as self-reported. Do not create exercise logs for it.
- The checklist and guided mode read and write the same session. Neither keeps its own copy.
- Completing the same session twice changes nothing.
- Missing weight means unknown, never zero.

## Counts
Derive every count from logs. Never store a counter.

| Number | Counts |
|---|---|
| Workout days | distinct dates with a completed session |
| Weekly target | distinct completed templates in that Monday to Sunday week, out of three |
| History | every session, separately |

Partial sessions appear in the calendar but do not count towards either total.

## Cases to test
Pick those the change can affect:
- Sunday to Monday, month end, year end and a leap day.
- Midnight passing while a workout is open, and a time zone change.
- Two templates on one date; the same template twice in one week.
- Resuming early, on time and late; editing a pause that contains logged sessions.
- No start date set, and no pause set.
- Undoing the only completed session on a date.
- Process death halfway through a workout.
