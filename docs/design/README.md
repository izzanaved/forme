# Design

Status: **approved by the owner on 31 December 2026**: the Soft daylight screens, the calendar, the illustration style and both animation pilots. Build the app screens from these. All dates and numbers shown are invented.

**Milestone 3.1 proposals, not yet approved:** the files starting with `New`, built by `proposal.py`. They cover Today, collapsed workout cards, date choice, Plan, Settings, guided mode and both pilots in a plain purple figure. The app keeps the approved look until the owner says yes.

## Decision
31 December 2026: the owner chose **Soft daylight**, with the larger type of the second proposal (Colour block) in guided workouts. The Colour block screens are only in the git history now.

- Soft pastel panels, rounded cards and faceless figures. Figtree type.
- The demonstration takes about 40% of a guided screen, and less on short phones so the first step stays visible.
- Rest guidance is always shown under the sets and reps, whether or not weight tracking is on.
- Weight entry appears only when weight tracking is on. It starts empty, with the last weight beside it as a reference.

**Dates use one cell design in Today and Progress.** The owner kept the original calendar with large filled date cells (31 December 2026). Icons and outlines are added to those cells and never replace the fill, so no state relies on colour alone.

| State | Cell | Added cue |
|---|---|---|
| Completed | Solid dark circle | Tick on its edge |
| Partial | Lavender circle, dark outline | Half-filled circle on its edge |
| Paused | Striped circle, thin outline | Two bars on its edge |
| Today | Dashed ring, around any fill | |
| Selected | Dark tile behind the whole date; a completed circle turns white | |

At 200% text, date numbers stop growing at 150% so a full week still fits a 360-wide phone. The selected date is also written out in full, or as "Today", in the page title.

Figtree would be bundled with the app, because the app is offline. It is published under the SIL Open Font License, to be confirmed when the file is added.

## Files
`screens/` is generated. The pages open in the owner's private Claude design canvas, not on their own.

```bash
python3 docs/design/build.py
```

The check measures contrast, touch targets and overflow for every screen, and for the main ones on a 360 × 640 phone at normal and 200% text. It needs Playwright. It checks mockups, so the real screens need the same checks again.

```bash
node docs/design/check.js
```
