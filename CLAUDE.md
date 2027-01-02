# Forme

Personal, offline-first Android workout app. `docs/SPEC.md` is the source of truth, `docs/PLAN.md` holds decisions and milestones.

**Current state: milestone 3.1, UAT fixes, proposed in `docs/plans/2027-01-02-milestone-3-1.md`.** Change no app code until the owner approves the plan, the new designs and the revised pilots. Milestone 4 (Progress, export and import) starts only after the owner's next UAT round. Milestones 2 (rules and storage) and 3 (Today, Plan, checklist, guided mode, programme settings) are done. The milestone 1 designs, calendar and pilots are approved. The owner does the phone checks. Follow the milestones in `docs/PLAN.md` in order, one small tested step at a time. Update this paragraph when that changes.

## How to work
1. **Look first.** Read the relevant code, spec section and plan before proposing anything.
2. **Match effort to the task.** A typo needs no plan. A schema change needs a plan, tests and a review.
3. **Clarify only what matters.** If the request is underspecified, state how you read it. Ask up to five questions together, only where the answer changes what gets built and the docs don't settle it. Suggest a default for each.
4. **Challenge complexity.** Say so when a requirement is unnecessary or a simpler design would do.
5. **Stay in scope.** Never add a feature, dependency, permission or network call without the owner's approval.
6. **Verify before saying done.** Run the check and read its output. List what was not checked, what was assumed and what failed.

If the owner asks only to refine a prompt, return the refined prompt and stop. Do not start the work.

## Choosing skills
Use the fewest skills that change the outcome: usually none or one, rarely more than three. Name the ones you use in one line.

| Task | Skill |
|---|---|
| Question, typo, small doc edit | none |
| Feature spanning several steps | `writing-plans` |
| Phases, pause, dates, sessions, totals | `forme-training-rules` + `test-driven-development` |
| Entities, DAOs, migrations, seed data, export and import | `forme-room-safety` + `test-driven-development` |
| Building or changing a screen | `forme-ui-accessibility` |
| Animations, pictures, form cues | `forme-exercise-media` |
| Bug or failing test | `systematic-debugging` |
| Navigation structure | `navigation-3` |
| First test setup | `testing-setup` |
| SDK, emulator, installing, screenshots | `android-cli` |
| About to report completion or commit code | `verification-before-completion` |

`sharpen` and `reframe` run only when the owner types them. If one would help, suggest it. Do not imitate it.

For security, use the built-in `/security-review`, and for code quality `/code-review`.

## Where this project overrides its skills
Installed third-party skills are unmodified copies. These rules win over them:
- A `superpowers:name` reference means the local skill `name`. Skills not listed in `SKILLS.md` are deliberately absent: skip that step and do not install them.
- **`writing-plans`:** save to `docs/plans/`. Work through plans in the current session, without subagents unless the owner asks.
- **`test-driven-development`:** mandatory for all behaviour, from the first line: write the test, watch it fail, then write the code. Screens get Compose UI tests as they are built, and drawings get geometry tests. Not needed for build files, docs or theme values.
- **`testing-setup`:** do not install Hilt or any other dependency injection framework. Propose each test library before adding it.
- **`android-cli`:** its installer runs a script downloaded from Google. Ask before installing it.

## Hard rules
- This repository is public. Never commit the owner's real schedule, pause dates, health details, logs, signing keys or passwords.
- No animation enters the app without recorded references, passing geometry checks and the owner's visual approval. Drafts may be in the debug source set only. Nothing is released before the owner's phone check.
- Never claim or imply professional form validation. Flag uncertain movements and use text guidance for them.
- Rest guidance stays visible whatever the tracking mode.
- Commit failing tests before the code that makes them pass, and push them together.
- A milestone is not complete until its tests pass in CI.
- Never use destructive database migration.
- Never commit media whose licence does not allow redistribution.

## Commands
- Everything CI runs: `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease`
- Form checks for the pilots: `node media-review/pilots/check.js`
- After changing `figure.js`: change the native copy in `app/src/main/kotlin/.../motion/`, then run `node media-review/pilots/export-joints.js` so the native tests compare against it
- Designs: `python3 docs/design/proposal.py` (approved screens plus the 3.1 proposals), then `node docs/design/check.js`

One lint warning is expected (`ObsoleteSdkInt` for `mipmap-anydpi-v26`). Don't follow its advice: the build then fails to find the icon. The reason is in `docs/PLAN.md`. Treat any other warning as new.

## Environment
Claude's cloud sessions have had no hardware acceleration, so do not count on an emulator there. Use local tests, and ask the owner to run phone checks. Never report a phone check as done unless someone did it.
