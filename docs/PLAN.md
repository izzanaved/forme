# Forme plan

Status: **architecture and plan approved with revisions on 31 December 2026.** The visual direction is not approved yet, so the full UI must not be built. Requirements live in [SPEC.md](SPEC.md).

## Decisions made
| Topic | Decision |
|---|---|
| Pause | Start and end adjustable at any time; the user resumes explicitly |
| Personal dates | Entered in Settings, never stored in this repository |
| Animations | Original, drawn in code, each approved by the owner before it enters the app |
| Android support | 8.0 (API 26) and newer; target Android 17 (API 37) |
| Licence | MIT |
| Phase length | Phases 2 and 3 are 28 days each, counted from the actual resume date |
| Lighter return | Days 1 to 7 from the actual resume date, even midweek |
| Workouts during the pause | Allowed at foundation volume; they count, but never end the pause or advance the programme |
| Self-reported completion | Counts as completed and creates no exercise logs |
| Past prescriptions | Saved with each session, so later date changes cannot alter them |
| After phase 3 | A neutral finished state; workouts continue at phase 3 prescriptions until the user sets a new start date |
| Skipped exercises | The workout is partial, unless the user marks it complete as self-reported |
| Versions | Stable releases that are proven to build together, not the newest available |

## Contradictions resolved
| Conflict | Resolution |
|---|---|
| The earlier plan ended the lighter week on a Sunday; the decision is seven days from resuming | Seven dates from the resume date. Weekly targets still run Monday to Sunday |
| Programme position is frozen during the pause, yet workouts need a prescription | Paused workouts use foundation prescriptions |
| Only the phase was saved with a session, which cannot preserve a prescription if dates or seed content change | Save the prescription itself with the session |
| A self-reported workout has no exercise detail, but history shows exercises | Show the saved prescription as "planned", labelled self-reported, never as done |
| Export and import conflicts with "no backup" and with keeping the MVP scope | Evaluated below and not built. The spec still says no backup |
| "Prefer stable, proven versions" against Room 3 and Navigation 3 | Kept, with reasons below |
| Pilots must exist before approval, yet nothing unapproved may enter the app | Pilots live in `media-review/`. The APK contains none |

## Open decisions
1. **Visual direction:** A or B, from the [design proposals](design/README.md).
2. **Animation pilots:** approve, or say what looks wrong. Which leg press does the owner's gym have: a 45-degree sled or a seated machine?
3. **Export and import:** include it in the MVP or not.
4. **Form reviewer:** can anyone with training or physiotherapy experience check the animations? Until then the register says no qualified review.
5. **No pause set:** the spec assumes a pause between phases 1 and 2. Assumed here: foundation continues until the user pauses or chooses to start phase 2, and the seven lighter days apply only after a pause.

## Architecture
One Gradle module, three layers:

- **Domain:** plain Kotlin with no Android imports. Phase, week, prescription and progress rules are pure functions that take dates and logs. Most tests live here.
- **Data:** Room database and repositories. Seed content is bundled with the app.
- **UI:** Compose screens with one ViewModel per screen, observing the database.

Dependencies are passed through constructors from one application container. A dependency injection framework would add build cost without solving a problem this app has.

| Choice | Version | Why | Trade-off |
|---|---|---|---|
| Kotlin | 2.4.21 | Patched release, preferred over the new 2.5.0 | None significant |
| Compose with Material 3 | BOM 2026.11.01 | Native, good accessibility support, and animations can be drawn in code | Must be built with the Android 37.1 SDK; still runs on Android 8 |
| Room 3 | 3.0.3 | Room 2 is in maintenance mode, so starting there would mean migrating the user's only copy of their data later | Fewer examples than Room 2 |
| Navigation 3 | 1.2.2 | Built for Compose; simple back stack | Newer than Navigation 2 |
| Android Gradle Plugin / Gradle | 9.5.3 / 9.9.4 | A supported pair | None significant |
| KSP | 2.3.16 | Required by Room 3 | None significant |
| `java.time` | Built in from API 26 | Proper local dates with no library | Rules out Android 7 and older |
| Settings in Room | n/a | One store, one transaction boundary | Slightly more code than DataStore |

These versions were built and tested together on 31 December 2026: debug and minified release APKs, a Room 3 database that is closed and reopened, and a Navigation 3 screen. The exact list is in `gradle/libs.versions.toml`. Navigation keys must not be `private`, or restoring them fails.

**Considered and rejected:** Flutter or React Native (no benefit for Android only), DataStore (a second store), Hilt (see above), a charting library (one simple line chart), and video clips (licensing, size, and rights to publish them here).

## Data model
| Entity | Key fields |
|---|---|
| Exercise | stable text ID, name, muscle/type, equipment, load type (per hand, displayed load, none), instructions, cues |
| WorkoutTemplate | ID, name, order |
| TemplateExercise | template, exercise, position, section, sets, reps or time |
| WorkoutSession | ID, local date, template, phase at creation, status, self-reported flag |
| SessionPrescription | session, exercise, position, section, sets, reps or time, as shown when the session was created |
| ExerciseLog | session, exercise, state (done or skipped), optional weight in kg |
| Settings | tracking depth, programme start, pause start, planned pause end, actual resume date |

- One log per exercise per session, enforced by the database.
- One session per template per date, so completing twice cannot create a duplicate.
- Exercises without a log are not done, or unknown if the session is self-reported.
- SessionPrescription is written once, in the same transaction as the session. Date changes and seed updates never touch it.
- A backdated session gets the prescription for its date under the programme dates in force when it is created.
- All totals are calculated from logs.
- Android cloud backup and device transfer are both off.

The detailed date, pause and counting rules are in the [`forme-training-rules`](../.claude/skills/forme-training-rules/SKILL.md) skill.

## Programme states
| State | Dates | Prescription |
|---|---|---|
| Not started | No start date, or before it | Foundation; workouts can be browsed |
| Foundation | From the start date until the pause, or until the user starts phase 2 | Two sets, 10–15 minutes of cardio |
| Paused | From the pause start until the user resumes, even past the planned end | Foundation |
| Strength building, lighter | Days 1–7 from the actual resume date | Foundation |
| Strength building | Days 8–28 | As listed |
| Progressive overload | Days 29–56 | As listed, with progression guidance |
| Finished | Day 57 onwards | Same as progressive overload |

## Export and import: evaluation
**Recommendation: include a small version, if the owner agrees.** The phone holds the only copy of the logs, so a lost phone loses everything.

- One JSON file with a format version. Android's own file picker chooses where it goes, so there is no permission, network access or new dependency.
- Import checks the whole file first, shows what it contains, asks for confirmation, then replaces everything in one transaction. A bad file changes nothing. There is no merging.
- Import brings back logs, saved prescriptions and settings, not exercise content.
- The file is not encrypted, and the user must remember to export. The app says both.
- If approved, it belongs in milestone 4, once the data model has settled.

Alternatives: Android cloud backup breaks the local-only rule. Copying the raw database file is less code, but it ties the file to one schema version and is harder to check safely.

## Screens
Bottom navigation: **Today, Plan, Progress, Settings.** Today opens a workout checklist, which opens guided mode. Both edit the same session. Before a start date is set, Today offers to set one and still lets the user browse the workouts.

Visual direction: two proposals await the owner's decision. See [design/README.md](design/README.md).

## Exercise media
Figures are drawn in Compose from a small set of joint positions per exercise. That keeps them sharp at every size, small, offline and free of third-party rights.

1. Validate two pilots: the dumbbell Romanian deadlift (free weight) and the leg press (machine). Priorities, in order: anatomical accuracy, correct equipment, one consistent faceless style.
2. The owner approves both, or we rethink the approach. No other animation is started before that.
3. Produce the rest in batches of up to five, each with form references.
4. The owner approves each one in [the register](EXERCISE_MEDIA.md).
5. Only approved animations enter the app.

**Main risk:** drawing 21 exercises that show form accurately, especially on machines. If the pilots are not clear enough, commissioned artwork is the alternative. The pilots are prototyped as web drawings; drawing the same shapes in Compose is still to be proven, and is the first step of milestone 5.

## Milestones
Each ends with something the owner can check.

| # | Milestone | Done when |
|---|---|---|
| 0 | Technical setup | The minimal app builds with the versions above, tests run in CI, and an APK installs on the owner's phone |
| 1 | **Design and pilot approval** | The owner has approved the visual direction for Today, workout checklist, guided exercise, Progress and Settings, and both animation pilots |
| 2 | Programme rules and storage | Dates, phases, pause, prescriptions and logging work and are tested, without finished screens |
| 3 | Today, Plan, checklist and guided mode | Both views share one session; partial workouts survive a restart; backdating works |
| 4 | Progress and Settings | Calendar, totals, optional weights and date editing work, plus export and import if approved |
| 5 | Remaining animations | Every animation is approved, or listed as a gap |
| 6 | Release | Signed APK, update test, accessibility pass and airplane-mode check complete |

Nothing from milestone 3 onwards starts before milestone 1 is approved.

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
