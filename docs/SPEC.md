# Forme MVP specification

This is the public edition of the owner's specification. The owner's own calendar is left out on purpose; the app asks for those dates in Settings.

## Product goal
A personal, beginner-friendly workout companion for a three-phase strength plan. Make it easy to see exercises, learn correct form, complete workouts and mark exercise days. Three strength sessions per week. No spotter-dependent exercises. Android only, fully offline, local storage, no account, cloud or AI.

## Training calendar
- Phase 1: foundation.
- A planned pause.
- Phase 2: strength building, starting after the pause.
- Phase 3: progressive overload.
- The user enters the programme start and pause dates in Settings. No real dates ship with the app.
- Pause dates are always adjustable, and the user resumes explicitly. Paused dates are neutral, never missed workouts. Preserve history. Do not automatically compress missed sessions or force progression. If phase 2 starts late, show the remaining training period honestly and let phase end dates shift rather than silently shortening the programme.
- Phases 2 and 3 last four weeks (28 days) each, counted from the actual resume date.
- The first seven days from the actual resume date are lighter: phase 1 volume and comfortable loads. This is seven dates, not a calendar week, so it can start and end midweek.
- Workouts are allowed during the pause. They use foundation prescriptions and count in history and workout days, but never end the pause or advance the programme.
- After phase 3 the programme is finished. The app says so neutrally, keeps all workouts available at phase 3 prescriptions, and keeps logging and history. Nothing restarts by itself. The user can begin again by setting a new start date; history is kept.
- With no pause set, foundation continues until the user pauses or chooses to start phase 2.
- Weeks run Monday to Sunday, with no fixed workout weekdays. Target three distinct workout templates per week, preferably on separate days. No catch-up pressure.

## Seed workout plan
Perform a 5-minute easy cardio warm-up, then strength, core, finishing cardio and a brief cool-down. All weights in kg. Listed sets are phase 2 and 3 targets; phase 1 uses two sets for each strength or core exercise. Rest 60–90 seconds, up to 2 minutes for demanding lifts. Choose loads leaving 2–3 reps in reserve; no training to failure. Use machine safety stops where applicable. Stop if sharp pain, dizziness or unusual symptoms occur.

### Day 1: chest, biceps and triceps
| Exercise | Muscle/type | Sets | Reps/time |
|---|---|---:|---|
| Machine chest press | Chest, triceps | 3 | 10–12 |
| Pec deck fly | Chest | 2 | 12 |
| Dumbbell bicep curls | Biceps | 2 | 12 |
| Hammer curls | Biceps, forearms | 2 | 12 |
| Cable tricep pushdowns | Triceps | 2 | 12 |
| Dead bugs | Core | 2 | 10 per side |
| Incline treadmill walking | Cardio | 1 | 15–20 min |

### Day 2: legs and glutes
| Exercise | Muscle/type | Sets | Reps/time |
|---|---|---:|---|
| Leg press | Quads, glutes | 3 | 12 |
| Dumbbell Romanian deadlifts | Hamstrings, glutes | 2 | 10 |
| Seated leg curls | Hamstrings | 2 | 12 |
| Hip thrust machine | Glutes | 2 | 12 |
| Standing calf raises | Calves | 2 | 15 |
| Plank | Core | 2 | 30 sec |
| Stationary cycling | Cardio | 1 | 10–15 min |

### Day 3: back and shoulders
| Exercise | Muscle/type | Sets | Reps/time |
|---|---|---:|---|
| Lat pulldowns | Lats, biceps | 3 | 12 |
| Seated cable rows | Mid-back, biceps | 3 | 12 |
| Machine shoulder press | Shoulders, triceps | 2 | 10 |
| Dumbbell lateral raises | Side shoulders | 2 | 12 |
| Cable face pulls | Rear shoulders, upper back | 2 | 12 |
| Pallof press | Core, obliques | 2 | 10 per side |
| Elliptical | Cardio | 1 | 15–20 min |

### Progression
- **Phase 1:** two sets per strength or core movement, comfortable loads, 10–15 minutes finishing cardio.
- **Phase 2:** the first seven days from the actual resume date use phase 1 volume and comfortable loads; then listed sets as tolerated, finishing cardio as listed.
- **Phase 3:** keep exercises and sets. Increase load only when all prescribed reps are comfortable with good form and 2–3 reps in reserve. Optionally extend finishing cardio toward 15–25 minutes as tolerated.

Moderate cardio uses conversational intensity. No automatic weight increases. Aim for roughly 45–60 minutes, without enforcing a timer. Additional walking outside the app can help meet general aerobic activity recommendations.

## Core workflows
### Today and week
Show the current phase, week, completed workouts out of three, and seven selectable dates with Today highlighted by default. Selecting a date displays its recorded sessions or the available Day 1/2/3 templates. Recommend the next unfinished template but allow any order. Start, resume or mark a workout complete directly, with confirmation for bulk completion. Allow backdated logging and correction; no future completion. Persist the selected date on navigation, and return to Today on explicit action. Do not equate Day 1 with Monday. During the pause show a neutral pause state and resume controls.

### Workout checklist
Show ordered warm-up, strength, core, cardio and cool-down with exercise name, muscle/type, prescribed sets/reps/time and completion checkbox. Tap an exercise to open guidance. Allow partial completion, resume after app restart, undo, and skipping an exercise without falsely marking it complete. Finish the workout explicitly; distinguish partial from fully completed. A directly marked complete workout is self-reported: it counts as completed, creates no exercise-level logs, and is labelled as self-reported in history. Exercises really logged before that are kept as they were. Prevent accidental duplicate completion; allow editing history. Count distinct completed dates for workout-day totals and distinct completed templates for the weekly target, and retain session history separately. Each session keeps the prescription it was started with. Later changes to programme dates never rewrite it.

### Guided workout
One exercise at a time, with a prominent looping motion demonstration of about five seconds, exercise name, target muscle, prescribed sets/reps/time, equipment, short step-by-step instructions and form/safety cues. Complete & Next, Previous, Skip, and close or return to checklist. Both views share the same session state. No compulsory timers or automatic advancement. Provide replay/pause and a reduced-motion static fallback.

### Tracking depth
Default: completion only, one tap per exercise. Optional setting: completion plus weight used. In weight mode allow optional kg entry per weighted exercise, show the previous logged weight and permit editing; no mandatory actual set/rep logging. Clearly define dumbbell weight as per hand and machine weight as displayed load. Bodyweight, cardio and core exercises without external load do not require weight. Switching mode never deletes history. Missing weight is unknown, not zero. Weight charts use comparable exercise/equipment units and actual logged values only.

### Progress
Show total distinct completed workout days, weekly three-template progress, a monthly calendar with completed, partial, rest-or-unlogged and paused states (no guilt colours), and per-exercise weight history or chart when data exists. Tap a date for history and corrections. Show an empty state for weight history when tracking is off or no data exists. No streaks, calories, body measurements or attendance scoring.

## Visual design
Soft, minimal, slightly vibrant. Use warm off-white surfaces, soft lavender/peach/mint accents, dark readable text, generous spacing, rounded cards and restrained motion. The exercise layout takes inspiration from guided-stretching apps such as Bend, but is not a clone and copies no media or branding. Use abstract faceless human figures for demonstrations, not photos of faces. Keep a consistent illustration style with clear joint positions and equipment. Exercise detail: large demonstration above concise instructions, close affordance, bottom completion action. Palette and navigation are design defaults, not locked requirements. Support accessible contrast, scalable text, large touch targets and screen-reader labels.

## Exercise content and offline media
Bundle all exercise definitions, instructions, illustrations and motion in the app. No streaming. Demonstrations are original faceless animations. **Each animation must be reviewed and approved by the owner before it is added to the app.** Do not use unverified generated movements as authoritative form guidance; have instructions and demonstrations checked for correct form, machine setup and safety. If approved motion is unavailable, say so clearly in the app and do not claim the motion feature is complete. Any static fallback needs the same approval. Include warm-up and cool-down guidance. Keep media size reasonable and report the estimated install size. Test in airplane mode.

## Technical requirements
Local persistent database, bundled seed content and media, no backend, network requirement, authentication, analytics SDK or AI. Deliver an installable Android APK and build/run instructions, and test on representative device sizes. Local storage may be lost on uninstall or device change; clearly disclose this. No cloud backup in the MVP. A manual export and import file is being evaluated in the plan and needs the owner's approval before it is built. Preserve data across app updates and database migrations. Derive progress from logs, not duplicate counters. Use stable IDs, local calendar dates and transactional updates. Seed content idempotently; no custom workout editor.

## Screens
Today with week selector; Plan (three templates and phase overview); Workout checklist; Exercise detail and guided mode; Progress (calendar and weight history); Settings (tracking depth, programme start and pause dates). Bottom navigation for Today, Plan, Progress and Settings; guided mode is a focused sub-screen.

## Out of scope
Tracking other activities, custom workouts, exercise substitution, editing prescribed sets/reps/cardio, nutrition, wearables, social, notifications, accounts, cloud sync, AI, subscriptions, iOS, web app, advanced analytics and automatic scheduling.

## Acceptance criteria
1. A fresh install shows all three seeded templates with correct muscle labels, sets, reps and cardio order.
2. Phase 1 shows foundation prescriptions, the pause is neutral, phase 2 resumes safely, and phase 3 shows progression guidance and then a neutral finished state. An adjusted pause or late resume never penalises the user.
3. Any past or current weekday can be selected, Today is the default, and templates are not tied to weekdays.
4. Checklist and guided mode stay synchronised. A partial session survives force-close and restart. Completed, skipped and undone states are accurate.
5. Direct completion, historical edits and duplicate prevention work. Changing programme dates leaves past sessions and their prescriptions unchanged. Weekly and monthly totals are consistent, and paused days are excluded from missed-target interpretations.
6. Optional weight tracking works without forcing entry, toggling it preserves history, and charts never invent values.
7. All core functionality and exercise guidance work in airplane mode. Media rights, form review and owner approval are documented, and any gap is explicitly identified.
8. No account or remote service is needed, an app update preserves logs, and the UI is readable and usable on Android phones.
