# Forme plan

Status: **milestone 1 approved on 31 December 2026**, apart from the owner's phone check of the pilots. Milestones 2 and 3 are done. **Milestone 3.1 is proposed and waits for the owner's approval:** [root causes, plan and tests](plans/2027-01-02-milestone-3-1.md). Milestone 4 follows after the owner's next round of testing. Requirements live in [SPEC.md](SPEC.md).

## Decisions made
| Topic | Decision |
|---|---|
| Visual direction | Soft daylight, with larger type in guided workouts |
| Pause | Start and end adjustable at any time; the user resumes explicitly |
| Phase 2 start | Its own date, set by the user, independent of the resume date |
| Phase length | Phases 2 and 3 are 28 programme days each; paused dates do not count |
| Lighter return | Seven consecutive dates from the actual resume date, even midweek |
| No pause | Foundation continues until the user starts phase 2; suggested after four weeks, never forced |
| Workouts during the pause | Foundation prescriptions; they count in history but never advance the programme |
| After phase 3 | Workouts and history stay available; a new programme starts only when the user asks |
| Past prescriptions and pauses | Kept as they were, even when dates change or a new programme starts |
| Self-reported completion | Counts as completed, keeps real logs and creates none |
| Skipped exercises | The workout is partial, unless the user marks it complete as self-reported |
| Previous weights | Shown as a reference, never recorded by themselves |
| Export and import | In the MVP: one versioned JSON file, validated, confirmed and restored in one transaction |
| Animations | Original, drawn in code. Each needs reliable references, geometry checks and the owner's visual approval before entering the app, and a phone check before release |
| Form review | No professional review is required or claimed. The owner asks their gym trainer when needed. Movements that cannot be verified well enough stay as text |
| Rest guidance | Always visible, whatever the tracking mode |
| Phone checks | Done by the owner |
| Leg press | The 45-degree sled, confirmed by the owner. No other variant |
| Development | Test-driven from the start |
| Personal dates | Entered in Settings, never stored in this repository |
| Android support | 8.0 (API 26) and newer; target Android 17 (API 37) |
| Versions | Stable Kotlin, Room 3 and Navigation 3, as long as they are proven to build together |
| Licence | MIT |

## Contradictions resolved
| Conflict | Resolution |
|---|---|
| Phases were counted from the resume date, but phase 2 now has its own start date | Count from the phase 2 start date. Resuming only suggests a date |
| The lighter return is tied to resuming, but phase 2 might start later | The seven dates always follow the resume date. If phase 2 starts later, foundation applies until then anyway |
| Phase 2 lasts 28 days, but a pause could fall inside phase 2 or 3 | Paused dates are not programme days, so nothing is shortened |
| One set of date settings cannot keep an old pause once a new programme starts | Programmes and pauses are their own records, one pause per programme |
| "One of three this week" during a pause reads like a missed target | Show the count without a target for any week with a paused date |
| Paused workouts need a prescription although the programme is frozen | They use foundation prescriptions |
| A self-reported workout has no exercise detail, but history shows exercises | Show the saved prescription as "planned", never as done |
| Nothing unapproved may enter the app, yet pilots must be checked on Android first | Pilots are in the debug build only, behind a separate "Forme pilots" icon. The release app contains none |
| The design prefilled last time's weight | The field starts empty, with "Last time" beside it |
| A professional form review was required, but the owner chose to go on without one | References, geometry checks and a confidence note for every movement. Nothing claims professional validation |
| Rest guidance was hidden when weight tracking was on | It has its own line in both modes |
| The spec ruled out backup, but export and import is approved | Cloud backup stays off; the manual file is in the MVP |

## Open items
1. **The owner's phone check of both pilots** in the app: smooth loop, pause, replay, "Remove animations" and airplane mode.
2. **Visual approval of each new animation**, batch by batch. The approval on 31 December covers the shared style and the two pilots.

## Architecture
One Gradle module, three layers:

- **Domain:** plain Kotlin with no Android imports. Phase, week, prescription and progress rules are pure functions that take dates and logs. Most tests live here.
- **Data:** Room database and repositories. The exercises and workouts are fixed content in code.
- **UI:** Compose screens that share one ViewModel, which observes the database. Every screen shows the same programme and sessions, so one per screen would only repeat it.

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

These versions were built and tested together on 31 December 2026: debug and minified release APKs, a Room 3 database that is closed and reopened, and a Navigation 3 screen. The app's own tests now cover both. The exact list is in `gradle/libs.versions.toml`. Navigation keys must not be `private`, or restoring them fails.

**Considered and rejected:** Android cloud backup (breaks the local-only rule), copying the raw database file as a backup (ties it to one schema version), Flutter or React Native (no benefit for Android only), DataStore (a second store), Hilt (see above), a charting library (one simple line chart), and video clips (licensing, size, and rights to publish them here).

## Data model
| Table | Key fields |
|---|---|
| programme | ID, start date (unique), optional phase 2 start, its one pause (start, planned end, actual resume date), whether the phase 2 suggestion was dismissed |
| session | ID, local date, workout, programme if any, programme state and lighter flag at creation, status, self-reported flag |
| session_exercise | session, exercise, position, section, sets, amount and unit as planned, then state (not done, done, skipped) and optional weight in kg |
| settings | tracking depth |

- One row per exercise per session, and one session per workout per date, both enforced by the database. Completing twice cannot create a duplicate.
- The planned columns are written once, in the same transaction as the session. No query can change them; only the state and weight can.
- A self-reported workout keeps its exercises as "not done" unless they were really logged.
- A date belongs to the programme with the latest start on or before it. A new programme therefore ends an open pause without rewriting it.
- A backdated session gets the plan for its date under the programme dates in force when it is created.
- Removing a tick keeps the weight, so a wrong tap loses nothing. Only done exercises count in the weight history.
- All totals are calculated from logs. Android cloud backup and device transfer are both off.

**Simpler than first planned, with the same behaviour:** exercises and workouts are fixed content, so they live in code (`Catalogue`) instead of seeded tables, and there is nothing to seed twice or duplicate. The pause sits in its programme's row because each has only one. The plan and the log of an exercise share a row because they always exist together. Stored exercise and workout IDs are pinned by a test and must never change.

The detailed date, pause and counting rules are in the [`forme-training-rules`](../.claude/skills/forme-training-rules/SKILL.md) skill.

## Programme states
Checked in this order. A **programme day** is a date from the phase 2 start onwards that is not paused, counted from 1.

| State | When | Prescription |
|---|---|---|
| Not started | No start date, or before it | Foundation; workouts can be browsed and logged |
| Paused | From the pause start until the user resumes, even past the planned end | Foundation |
| Finished | After programme day 56 | Same as progressive overload |
| Foundation | No phase 2 start date, or before it | Two sets, 10–15 minutes of cardio |
| Strength building | Programme days 1–28 | As listed |
| Progressive overload | Programme days 29–56 | As listed, with progression guidance |

The seven dates from the actual resume date use the foundation prescription in every phase, and the phase name stays the same.

## Export and import
- One JSON file with a format version, saved and opened with Android's own file picker. No permission, network access or new dependency.
- It holds programmes, pauses, sessions, saved prescriptions, exercise logs and settings, not exercise content.
- Import checks the whole file, shows what it contains, asks for confirmation, then replaces everything in one transaction. There is no merging. A damaged file, an unknown exercise or a newer format version changes nothing.
- The app says that the file is not encrypted.

## Screens
Bottom navigation: **Today, Plan, Progress, Settings.** Today opens a workout checklist, which opens guided mode. Both edit the same session. Before a start date is set, Today offers to set one and still lets the user browse the workouts.

The approved direction and its rules are in [design/README.md](design/README.md).

## Exercise media
Figures are drawn in Compose from a small set of joint positions per exercise. That keeps them sharp at every size, small, offline and free of third-party rights.

1. Validate two pilots: the dumbbell Romanian deadlift (free weight) and the 45-degree leg press (machine). Priorities, in order: anatomical accuracy, correct equipment, one consistent faceless style.
2. The owner approved both pilots and the shared style on 31 December 2026.
3. Produce the rest in batches of up to five. For each one: find reliable references, write its joint ranges and contact points as checks, draw it, and record how sure we are in [the register](EXERCISE_MEDIA.md).
4. A movement that the references do not settle, or that cannot be drawn clearly, is marked uncertain and stays as text guidance.
5. The owner approves each batch visually before it enters the app, and checks it on a phone before release. Any question about form goes to the owner, who can ask their gym trainer.

Nothing here is professional form validation. Automated checks catch impossible poses, not poor technique.

**Main risk:** drawing 21 exercises that show form accurately, especially on machines. If the pilots are not clear enough, commissioned artwork is the alternative. Drawing them natively is no longer a risk: both pilots already run in Compose, and tests keep them matched to the drawings under review.

## Milestones
Each ends with something the owner can check. A milestone is complete only when its tests were written first and pass in CI, together with everything before it.

| # | Milestone | Done when | Tests first |
|---|---|---|---|
| 0 | Technical setup | The minimal app builds with the versions above, tests run in CI, and an APK installs on the owner's phone | Room 3 and Navigation 3 compatibility |
| 1 | **Design and pilot approval** | Approved by the owner on 31 December 2026. Still open: the owner's phone check of both pilots in the debug app | Native pilots: geometry, timing, pause, replay, reduced motion, accessibility |
| 2 | Programme rules and storage | Dates, phases, pause, prescriptions and logging work without finished screens | Phases and dates; pause and resume; completion and session state; totals; weights; database rules and migrations |
| 3 | Today, Plan, checklist and guided mode | Both views share one session; partial workouts survive a restart; backdating works. The tracking choice and programme dates in Settings moved here from milestone 4, because Today depends on them | Screen tests with each screen; duplicate completion; process death; missing weight |
| 3.1 | UAT fixes, clearer screens and speed | The criteria in [its plan](plans/2027-01-02-milestone-3-1.md) are met and the owner has finished another round of UAT | Saves during navigation; the December and January scenario; date choice; collapsed cards; saved screen pictures |
| 4 | Progress, export and import | Calendar, totals, weight history and restore work | Changing dates with history present; invalid, damaged and newer files; export then import gives identical data |
| 5 | Remaining animations | Every animation has references, passing checks and the owner's approval, or is listed as text only | Joint ranges and contact points for each exercise |
| 6 | Release | Signed APK, update test, accessibility pass and airplane-mode check complete | Update from the previous version keeps every row |

Milestones 2 to 4 come first, so animations have a finished screen to live in. The phone check of the pilots does not hold up other work, but is needed before release.

## Testing
Commit failing tests separately, before the code that makes them pass, so the order can be checked in the history. Push them together, so `main` stays green.

Work in small red, green, refactor steps: write a failing test, see it fail for the right reason, make it pass with the simplest code, then tidy. Not needed for build files, docs and theme values.

| What | How | Where |
|---|---|---|
| Date, phase, pause and count rules | JUnit | Any machine and CI |
| Database, transactions, migrations, export and import | Room tests with Robolectric | Any machine and CI |
| Screens, large text and semantics | Compose UI tests with Robolectric | Any machine and CI |
| How screens look | `ScreenshotTest` draws every screen at normal, small and 200% text into `app/build/screens`; a person looks at them. Nothing compares them automatically, so a changed look is only noticed by looking | Any machine |
| Pilot geometry | `media-review/pilots/check.js` and native tests | Any machine and CI |
| Mockup contrast, touch targets and overflow | `docs/design/check.js` | Any machine with Playwright |
| App update, killed process and force-stop | `scripts/device-check.py`, which installs the first usable version, logs an exercise and updates it | Emulator in the Device workflow |
| Force-close, airplane mode, TalkBack, app update | Manual checklist | The owner's phone |
| Exercise form | References and geometry checks; the owner may ask their gym trainer | Recorded in the media register |

The edge cases to cover are listed in the [`forme-training-rules`](../.claude/skills/forme-training-rules/SKILL.md) and [`forme-room-safety`](../.claude/skills/forme-room-safety/SKILL.md) skills. Each acceptance criterion in the spec needs at least one test or a named manual check before release.

## The key for test builds
Android only installs one build over another when both have the same key. CI signs `forme-debug-apk` with the key in the repository secret `TEST_KEYSTORE`. A pull request from a fork has no access to it, so CI warns and uses a throwaway key; such a build can't update another one, and uninstalling erases the workouts.

- The owner makes the key once with `scripts/make-test-key.sh` and keeps a copy in a password manager. GitHub never shows a secret again, and a lost key means uninstalling once more.
- CI on `main` fails if the build is not signed with this key. Its public fingerprint is in `scripts/check-test-key.sh`.
- The key is only for test builds. The release gets its own key in milestone 6, and is a separate app on the phone.

## Known lint warning
`./gradlew lintDebug` reports one warning, `ObsoleteSdkInt`: the folder `mipmap-anydpi-v26` is unnecessary because the app needs Android 8 (API 26) anyway.

It is left alone on purpose. Renaming the folder as suggested was tried, and the build then failed to find the launcher icon. The folder name has no effect on users. The warning is not suppressed, so it stays visible if a later Android Gradle Plugin fixes the cause. Any other warning is new and needs attention.

## Release checklist
- [ ] Lint reports nothing beyond the known warning
- [ ] All tests pass on the release commit
- [ ] R8 is on and the release build itself was tested
- [ ] The manifest has no internet permission, and cloud backup is off
- [ ] The release APK has no unapproved animation, and nothing claims professional form validation
- [ ] Exporting, reinstalling and importing on a phone brings everything back
- [ ] Version code increased
- [ ] Updating from the previous APK keeps logs
- [ ] Airplane-mode walkthrough finished
- [ ] One workout finished with TalkBack
- [ ] Media register complete, with gaps listed in the release notes
- [ ] APK size recorded
- [ ] APK signed with the permanent key, and the key backed up outside this repository

Losing the signing key means future versions cannot update the installed app, and uninstalling to replace it erases any logs that were not exported.

## Simplifications
- One module, one database, one pause per programme.
- No dependency injection framework, no networking library, no charting library.
- English only and light theme only for the MVP, because the spec asks for neither translation nor dark mode.
