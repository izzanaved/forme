---
name: forme-ui-accessibility
description: Accessibility rules and checks for Forme's Jetpack Compose screens. Use when building, changing or reviewing any screen, component, colour, text style, chart, calendar or motion in the app.
---

# Forme UI accessibility

The app is used mid-workout: one hand, a quick glance, often tired. Accessible choices help every user here.

The visual direction and the date marks are in `docs/design/README.md`. The owner approved them on 31 December 2026: build from them, and ask before departing from them.

## Rules
- **Touch:** targets are at least 48dp. "Complete & Next" and "Skip" must be hard to confuse.
- **Contrast:** at least 4.5:1 for text, and 3:1 for large text, icons and control outlines. Pastel accents are for surfaces, not for text on off-white. Measure the values.
- **Never colour alone:** calendar states (completed, partial, rest or unlogged, paused; a self-reported workout is completed) each need a shape, icon or label too. Keep the large filled date cells in `docs/design/README.md`, the same in Today and Progress, and add cues to them instead of replacing the fill. Do not use red or other guilt colours.
- **Text size:** use `sp`, avoid fixed heights around text, and let content scroll. Check at 200% font scale on a narrow phone.
- **Semantics:** prefer Material components, which already carry roles. For custom ones set role, state and label. Merge each exercise row into one node, such as "Leg press, 3 sets of 12, not done".
- **Headings:** mark section titles as headings.
- **Decorative images:** use a null `contentDescription`.
- **Motion:** respect the system's reduced-motion setting, and always offer pause.
- **Charts and calendar:** give the same information as text.
- **Focus:** after Complete & Next, move focus to the new exercise title.

## Checks
For proposals, run `node docs/design/check.js`. For app screens:
1. Compose UI tests, written with the screen, that find elements by role, state and label rather than test tags.
2. Tests or previews at 100% and 200% font scale on a narrow width.
3. Measured contrast for any new colour pair.
4. On a phone: finish one full workout with TalkBack on, and run Accessibility Scanner.

Step 4 needs a real device. If it was not done, say so and do not claim TalkBack support.
