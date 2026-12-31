# Forme

A calm, beginner-friendly Android workout companion for a three-phase strength plan. It shows what to do, how to do it safely, and what you have done.

Forme works fully offline. It has no account, cloud sync, analytics, notifications or AI.

> **Status: usable, not finished.** You can set a programme, follow and log workouts, and pause and resume. The calendar, weight history, and export and import come next. Two of 23 exercise entries have an animation; the rest have written steps. No professional has reviewed the exercise form.

## What it will do

- Offer three workouts a week, in any order and on any day.
- Show each exercise with sets, reps, form cues and an original faceless animation.
- Log workouts by checklist or one exercise at a time, and pick up where you left off.
- Optionally track the weights you use.
- Handle one planned, adjustable pause without calling it missed workouts.
- Show progress without streaks, scores or guilt.
- Export your data to a file and import it again.

## Technology

Kotlin, Jetpack Compose with Material 3, Room 3 and Navigation 3, in a single module. It supports Android 8.0 and newer. See the [plan](docs/PLAN.md) for reasons and versions.

## Your data

Logs will stay on your phone. Uninstalling the app or changing phones will erase them, unless you export them to a file first. That file is not encrypted.

## Safety

Forme is not medical advice, and no professional has reviewed its exercise demonstrations. They are based on published exercise guides. If you are unsure about a movement, ask a trainer. Stop if you feel sharp pain, dizziness or anything unusual.

## Documents

| File | Contents |
|---|---|
| [docs/SPEC.md](docs/SPEC.md) | What the app must do. The source of truth. |
| [docs/PLAN.md](docs/PLAN.md) | Architecture, rules, milestones and open decisions |
| [docs/design](docs/design/README.md) | Design proposals and how to rebuild them |
| [docs/EXERCISE_MEDIA.md](docs/EXERCISE_MEDIA.md) | Review and approval status of every animation |
| [CLAUDE.md](CLAUDE.md) | Instructions for AI-assisted development |
| [SKILLS.md](SKILLS.md) | Installed agent skills, sources and versions |

## Building

You need JDK 17 or newer and the Android SDK with platform 37.1. Android Studio can install both.

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The debug app also adds a "Forme pilots" icon, which shows animations before they are part of the app. To run the tests:

```bash
./gradlew testDebugUnitTest
```

## Licence

Forme is [MIT licensed](LICENSE). The Figtree font is under the [SIL Open Font License](app/src/main/assets/figtree-licence.txt). Third-party skills under `.claude/skills/` keep their own licences, listed in [SKILLS.md](SKILLS.md).
