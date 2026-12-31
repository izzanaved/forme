# Forme plan

Status: **proposed.** App development has not started and needs the owner's approval of this plan, including the open decisions below. Requirements live in [SPEC.md](SPEC.md).

## Decisions made
| Topic | Decision |
|---|---|
| Pause | Start and end adjustable at any time; the user resumes explicitly |
| Personal dates | Entered in Settings, never stored in this repository |
| Animations | Original, drawn in code, each approved by the owner before it enters the app |
| Android support | 8.0 (API 26) and newer; target Android 17 (API 37) |
| Licence | MIT |

## Open decisions
1. **Length of phases 2 and 3.** Proposed: four weeks each, counted from the day the user resumes. The first week of phase 2 is the lighter return week. If the user resumes midweek, that lighter week runs to the Sunday of the next full week, so it is never shorter than seven days.
2. **Training during the pause.** Proposed: allowed. A session logged on a paused date counts in history and workout days, but does not end the pause.
3. **Finishing with skipped exercises.** Proposed: the workout is partial unless every exercise is done. The user can still mark it complete as self-reported.
4. **Form reviewer.** Who, if anyone, with training or physiotherapy experience can check the animations?

## Architecture
One Gradle module, three layers:

- **Domain:** plain Kotlin with no Android imports. Phase, week, prescription and progress rules are pure functions that take dates and logs. Most tests live here.
- **Data:** Room database and repositories. Seed content is bundled with the app.
- **UI:** Compose screens with one ViewModel per screen, observing the database.

Dependencies are passed through constructors from one application container. A dependency injection framework would add build cost without solving a problem this app has.

| Choice | Version checked | Why | Trade-off |
|---|---|---|---|
| Kotlin and Jetpack Compose, Material 3 | Compose BOM 2026.12.00 | Native, good accessibility support, and animations can be drawn in code | None significant |
| Room 3 | 3.0.3 | Starting on the current major version avoids a later migration | Fewer examples than Room 2 |
| Navigation 3 | 1.2.2 | Built for Compose; simple back stack | Newer than Navigation 2 |
| Android Gradle Plugin | 9.5.3 | Current stable | None significant |
| `java.time` | Built in from API 26 | Proper local dates with no library | Rules out Android 7 and older |
| Settings in Room | n/a | One store, one transaction boundary | Slightly more code than DataStore |

These are the latest stable versions found on 31 December 2026. They have not been built together yet; milestone 0 proves that.

**Considered and rejected:** Flutter or React Native (no benefit for Android only), DataStore (a second store), Hilt (see above), a charting library (one simple line chart), and video clips (licensing, size, and rights to publish them here).

## Data model
| Entity | Key fields |
|---|---|
| Exercise | stable text ID, name, muscle/type, equipment, load type (per hand, displayed load, none), instructions, cues |
| WorkoutTemplate | ID, name, order |
| TemplateExercise | template, exercise, position, section, sets, reps or time |
| WorkoutSession | ID, local date, template, phase at logging, status, self-reported flag |
| ExerciseLog | session, exercise, state (done or skipped), optional weight in kg |
| Settings | tracking depth, programme start, pause start, planned pause end, actual resume date |

- One log per exercise per session, enforced by the database.
- One session per template per date, so completing twice cannot create a duplicate.
- Exercises without a log are not done.
- All totals are calculated from logs.
- Android cloud backup and device transfer are both off.

The detailed date, pause and counting rules are in the [`forme-training-rules`](../.claude/skills/forme-training-rules/SKILL.md) skill.

## Screens
Bottom navigation: **Today, Plan, Progress, Settings.** Today opens a workout checklist, which opens guided mode. Both edit the same session. Before a start date is set, Today offers to set one and still lets the user browse the workouts.

Visual direction: warm off-white surfaces, rounded cards, lavender, peach and mint accents used as backgrounds, dark text, and one clear action at the bottom of each screen.

## Exercise media
Figures are drawn in Compose from a small set of joint positions per exercise. That keeps them sharp at every size, small, offline and free of third-party rights.

1. Build two pilot animations, one simple and one with a machine.
2. The owner approves the style, or we rethink the approach before making more.
3. Produce the rest in batches of up to five, each with form references.
4. The owner approves each one in [the register](EXERCISE_MEDIA.md).
5. Only approved animations enter the app.

**Main risk:** drawing 21 exercises that show form accurately, especially on machines. If the pilots are not clear enough, commissioned artwork is the alternative.

## Milestones
Each ends with something the owner can check.

| # | Milestone | Done when |
|---|---|---|
| 0 | Project setup | An empty app builds with the versions above, tests run in CI, and an APK installs on the owner's phone |
| 1 | Plan and logging | Three workouts, dates, phases and pause work; workouts can be logged and backdated |
| 2 | Checklist and guided mode | Both share one session; partial workouts survive a restart |
| 3 | Progress and settings | Calendar, totals, optional weights and pause editing work |
| 4 | Animations | Every animation is approved, or listed as a gap |
| 5 | Release | Signed APK, update test, accessibility pass and airplane-mode check complete |

The animation pilots can run alongside milestone 1, because approval takes time.

## Testing
| What | How | Where |
|---|---|---|
| Date, phase, pause and count rules | JUnit | Any machine and CI |
| Database, transactions and migrations | Room tests with Robolectric | Any machine and CI |
| Screens, large text and semantics | Compose UI tests with Robolectric | Any machine and CI |
| Database on a real SQLite engine | Instrumented tests | Emulator or phone |
| Force-close, airplane mode, TalkBack, app update | Manual checklist | The owner's phone |

Each acceptance criterion in the spec needs at least one test or a named manual check before release.

## Release checklist
- [ ] All tests pass on the release commit
- [ ] R8 is on and the release build itself was tested
- [ ] The manifest has no internet permission, and backup is off
- [ ] Version code increased
- [ ] Updating from the previous APK keeps logs
- [ ] Airplane-mode walkthrough finished
- [ ] One workout finished with TalkBack
- [ ] Media register complete, with gaps listed in the release notes
- [ ] APK size recorded
- [ ] APK signed with the permanent key, and the key backed up outside this repository

Losing the signing key means future versions cannot update the installed app, and uninstalling to replace it erases the logs.

## Simplifications
- One module, one database, one pause.
- No dependency injection framework, no networking library, no charting library.
- English only and light theme only for the MVP, because the spec asks for neither translation nor dark mode.
