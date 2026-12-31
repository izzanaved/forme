# Design

Status: **direction approved, revised screens awaiting the owner's approval.** Do not build app screens from these yet. All dates and numbers shown are invented.

## Decision
31 December 2026: the owner chose **Soft daylight**, with the larger type of the second proposal (Colour block) in guided workouts. The Colour block screens are only in the git history now.

- Soft pastel panels, rounded cards and faceless figures. Figtree type.
- The demonstration takes about 40% of a guided screen, and less on short phones so the first step stays visible.
- Weight entry appears only when weight tracking is on. It starts empty, with the last weight beside it as a reference.

**Dates use one set of marks everywhere.** None of them relies on colour alone.

| State | Mark |
|---|---|
| Selected | Dark tile |
| Today | Outlined tile |
| Completed | Tick in a filled circle |
| Partial | Half-filled circle |
| Paused | Two bars |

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
