# Forme MVP specification

This is the public edition of the owner's specification. The owner's own calendar is left out on purpose; the app asks for those dates in Settings.

## Product goal
A personal, beginner-friendly workout companion for a three-phase strength plan. Make it easy to see exercises, learn correct form, complete workouts and mark exercise days. Three strength sessions per week. No spotter-dependent exercises. Android only, fully offline, local storage, no account, cloud or AI.

## Training calendar
- Phase 1: foundation. Then a planned pause, then phase 2: strength building, then phase 3: progressive overload.
- The user enters the programme start, pause and phase 2 start dates in Settings. No real dates ship with the app.
- Pause dates are always adjustable, and the user resumes explicitly. Paused dates are neutral and never produce missed workouts. Never compress missed sessions or force progression.
- **Phase 2 start date.** This is its own date, separate from the resume date. Resuming suggests the resume date as the phase 2 start; the user can change it or leave it empty. Without it, foundation continues. Setting it never ends a pause.
- Phases 2 and 3 last 28 programme days each, counted from the phase 2 start date. Paused dates are not programme days, so a pause moves later dates and never shortens a phase.
- **Lighter return.** The seven consecutive dates from the actual resume date use phase 1 volume and comfortable loads. This can start and end midweek. It does not depend on when phase 2 starts, and it does not lengthen phase 2.
- Workouts are allowed during the pause. They use foundation prescriptions and count in history and workout days, but never end the pause or advance the programme.
- With no pause, foundation continues until the user starts phase 2. After four weeks of foundation the app suggests it once in a calm, dismissible message, and never forces it.
- After phase 3 the programme is finished. The app says so neutrally, keeps all workouts available at phase 3 prescriptions, and keeps logging and history. Nothing restarts by itself. "Start a new programme" is a separate action from editing dates, and it keeps earlier programmes, their pauses and all history. A new programme may start on a later date. Until then the current one stays in charge and can still be paused, resumed and edited, and the next one can be moved or cancelled.
- Weeks run Monday to Sunday, with no fixed workout weekdays. Target three distinct workout templates per week, preferably on separate days. No catch-up pressure.

## Seed workout plan
Perform a 5-minute easy cardio warm-up, then strength, core, finishing cardio and a brief cool-down. All weights in kg. Listed sets are phase 2 and 3 targets; phase 1, the pause and the lighter return use two sets for each strength or core exercise. Rest 60–90 seconds, up to 2 minutes for demanding lifts. Choose loads leaving 2–3 reps in reserve; no training to failure. Use machine safety stops where applicable. Stop if sharp pain, dizziness or unusual symptoms occur.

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
- **Phase 2:** listed sets as tolerated, finishing cardio as listed. The lighter return takes priority where the two overlap.
- **Phase 3:** keep exercises and sets. Increase load only when all prescribed reps are comfortable with good form and 2–3 reps in reserve. Optionally extend finishing cardio toward 15–25 minutes as tolerated.

Moderate cardio uses conversational intensity. No automatic weight increases. Aim for roughly 45–60 minutes, without enforcing a timer. Additional walking outside the app can help meet general aerobic activity recommendations.

## Core workflows
### Today and week
Show the current phase, week, completed workouts out of three, and seven selectable dates with Today highlighted by default. Selecting a date displays its recorded sessions or the available Day 1/2/3 templates. Recommend the next unfinished template but allow any order. Start, resume or mark a workout complete directly, with confirmation for bulk completion. Allow backdated logging and correction; no future completion. Earlier weeks can be reached week by week, without limit; later weeks cannot, because nothing can be logged there. An unfinished workout from another day is listed with its day and opens that session. A new one on the selected date is offered separately. Persist the selected date on navigation, and return to Today on explicit action. Do not equate Day 1 with Monday. During the pause show a neutral pause state and resume controls, and show the week's workout count without a target of three. Do the same for any week that contains a paused date. Clearly distinguish today, the selected date, and completed, partial and paused dates.

### Workout checklist
Show ordered warm-up, strength, core, cardio and cool-down with exercise name, muscle/type, prescribed sets/reps/time and completion checkbox. Tap an exercise to open guidance. Allow partial completion, resume after app restart, undo, and skipping an exercise without falsely marking it complete. Finish the workout explicitly; distinguish partial from fully completed. A directly marked complete workout is self-reported: it counts as completed, creates no exercise-level logs, and is labelled as self-reported in history, where its exercises are shown as planned. Exercises really logged before that are kept as they were. A workout with nothing ticked can be discarded after confirmation. Prevent accidental duplicate completion; allow editing history. Count distinct completed dates for workout-day totals and distinct completed templates for the weekly target, and retain session history separately. Each session keeps the prescription it was started with. Later changes to programme dates never rewrite it.

### Guided workout
One exercise at a time, with a prominent looping motion demonstration of about five seconds, exercise name, target muscle, prescribed sets/reps/time, equipment, short step-by-step instructions and form/safety cues. Complete & Next, Previous, Skip, and close or return to checklist. Both views share the same session state. No compulsory timers or automatic advancement. Rest guidance is always visible for strength and core exercises, whether weight tracking is on or off. Provide replay/pause and a reduced-motion static fallback. The demonstration is large, and the exercise name and sets × reps use larger type than the rest of the app.

### Tracking depth
Default: completion only, one tap per exercise. Optional setting: completion plus weight used. In weight mode allow optional kg entry per weighted exercise, show the previous logged weight as a reference and permit editing. The entry starts empty: a previous weight is never recorded as today's weight unless the user enters it. Show no weight entry when tracking is off; no mandatory actual set/rep logging. Clearly define dumbbell weight as per hand and machine weight as displayed load. Bodyweight, cardio and core exercises without external load do not require weight. Switching mode never deletes history. Missing weight is unknown, not zero. Weight charts use comparable exercise/equipment units and actual logged values only.

### Progress
Show total distinct completed workout days, weekly three-template progress, a monthly calendar with completed, partial, rest-or-unlogged and paused states (no guilt colours), and per-exercise weight history or chart when data exists. Tap a date for history and corrections. Show an empty state for weight history when tracking is off or no data exists. No streaks, calories, body measurements or attendance scoring.

## Visual design
Soft, minimal, slightly vibrant. Use warm off-white surfaces, soft lavender/peach/mint accents, dark readable text, generous spacing, rounded cards and restrained motion. The exercise layout takes inspiration from guided-stretching apps such as Bend, but is not a clone and copies no media or branding. Use abstract faceless human figures for demonstrations, not photos of faces. Keep a consistent illustration style with clear joint positions and equipment. Exercise detail: large demonstration above concise instructions, close affordance, bottom completion action. The owner chose the "Soft daylight" direction with larger type in guided workouts; see `docs/design/README.md`. Support accessible contrast, scalable text, large touch targets and screen-reader labels.

## Exercise content and offline media
Bundle all exercise definitions, instructions, illustrations and motion in the app. No streaming. Demonstrations are original faceless animations. **Each animation needs reliable exercise references, passing geometry checks and the owner's visual approval before it is added to the app, and the owner's phone check before release.** No professional has reviewed the exercise form, and neither the app nor its documents may claim otherwise. The owner asks their gym trainer when needed. Where a movement cannot be verified well enough, the app uses text guidance. Do not use unverified generated movements as authoritative form guidance, and do not present one range of motion as required for everyone; have instructions and demonstrations checked for correct form, machine setup and safety. If approved motion is unavailable, say so clearly in the app and do not claim the motion feature is complete. Until then the exercise keeps its text guidance. Any static fallback needs the same checks. Include warm-up and cool-down guidance. Keep media size reasonable and report the estimated install size. Test in airplane mode.

## Technical requirements
Local persistent database, bundled seed content and media, no backend, network requirement, authentication, analytics SDK or AI. Deliver an installable Android APK and build/run instructions, and test on representative device sizes. Local storage may be lost on uninstall or device change; clearly disclose this. No cloud backup. Provide manual offline export and import of one JSON file with a format version: the app validates the whole file, shows what it holds, asks for explicit confirmation before replacing anything, and restores it in one transaction. A bad file changes nothing. The file is not encrypted, and the app says so. Preserve data across app updates and database migrations. Derive progress from logs, not duplicate counters. Use stable IDs, local calendar dates and transactional updates. Exercises and workouts are fixed content that ships in the app and can never be duplicated; no custom workout editor.

## Screens
Today with week selector; Plan (three templates and phase overview); Workout checklist; Exercise detail and guided mode; Progress (calendar and weight history); Settings (tracking depth, programme, pause and phase 2 dates, start a new programme, export and import). Bottom navigation for Today, Plan, Progress and Settings; guided mode is a focused sub-screen.

## Out of scope
Tracking other activities, custom workouts, exercise substitution, editing prescribed sets/reps/cardio, nutrition, wearables, social, notifications, accounts, cloud sync, AI, subscriptions, iOS, web app, advanced analytics and automatic scheduling.

## Acceptance criteria
1. A fresh install shows all three seeded templates with correct muscle labels, sets, reps and cardio order.
2. Phase 1 shows foundation prescriptions, the pause is neutral, phase 2 starts only on the user's chosen date, the seven dates after resuming are lighter, and phase 3 shows progression guidance and then a neutral finished state. An adjusted pause or late resume never penalises the user.
3. Any past or current weekday can be selected, Today is the default, and templates are not tied to weekdays.
4. Checklist and guided mode stay synchronised. A partial session survives force-close and restart. Completed, skipped and undone states are accurate.
5. Direct completion, historical edits and duplicate prevention work. Changing programme dates or starting a new programme leaves past sessions, prescriptions and pauses unchanged. Weekly and monthly totals are consistent, and paused days are excluded from missed-target interpretations.
6. Optional weight tracking works without forcing entry, toggling it preserves history, a previous weight is never recorded by itself, and charts never invent values.
7. All core functionality and exercise guidance work in airplane mode. Media rights, form references, geometry checks and owner approval are documented separately, no professional form validation is claimed, and any gap is explicitly identified.
8. No account or remote service is needed, an app update preserves logs, an export followed by an import gives identical data, an invalid file changes nothing, and the UI is readable and usable on Android phones.
