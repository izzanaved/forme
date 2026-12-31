# Forme

A calm, beginner-friendly Android workout companion for a three-phase strength plan. It shows what to do, how to do it safely, and what you have done.

Forme works fully offline. It has no account, cloud sync, analytics, notifications or AI.

> **Status: planning.** There is no app code or APK yet.

## What it will do

- Offer three workouts a week, in any order and on any day.
- Show each exercise with sets, reps, form cues and an original faceless animation.
- Log workouts by checklist or one exercise at a time, and pick up where you left off.
- Optionally track the weights you use.
- Handle one planned, adjustable pause without calling it missed workouts.
- Show progress without streaks, scores or guilt.

## Proposed technology

Kotlin, Jetpack Compose with Material 3, Room 3 and Navigation 3, in a single module. It will support Android 8.0 and newer. See the [plan](docs/PLAN.md) for reasons and versions.

## Your data

Logs will stay on your phone. Uninstalling the app or changing phones will erase them, because there is no backup.

## Safety

Forme is not medical advice. Stop if you feel sharp pain, dizziness or anything unusual.

## Documents

| File | Contents |
|---|---|
| [docs/SPEC.md](docs/SPEC.md) | What the app must do. The source of truth. |
| [docs/PLAN.md](docs/PLAN.md) | Architecture, rules, milestones and open decisions |
| [docs/EXERCISE_MEDIA.md](docs/EXERCISE_MEDIA.md) | Review and approval status of every animation |
| [CLAUDE.md](CLAUDE.md) | Instructions for AI-assisted development |
| [SKILLS.md](SKILLS.md) | Installed agent skills, sources and versions |

## Building

Build instructions will arrive with the first milestone.

## Licence

Forme is [MIT licensed](LICENSE). Third-party skills under `.claude/skills/` keep their own licences, listed in [SKILLS.md](SKILLS.md).
