---
name: forme-exercise-media
description: Rules for Forme's exercise animations, illustrations and form instructions, covering originality, licences, the approval gates, qualified form review, Android checks, size and offline use. Use when creating, changing, sourcing, reviewing or bundling any exercise motion, picture, cue or instruction.
---

# Forme exercise media

Exercise motion is original: faceless figures drawn in code. The register is `docs/EXERCISE_MEDIA.md`.

## Three separate gates
**No animation or illustration goes into the release app until all three are recorded in the register.** Passing one never implies another.

| Gate | Who | What counts |
|---|---|---|
| Style | The owner | Their own words about that exercise. Silence, or approval of another exercise, does not count |
| Exercise form | A qualified person, such as a physiotherapist or certified trainer | Their name or role, the date and any corrections. Neither Claude, the owner's style approval nor a passing test counts |
| Android | Whoever ran it on a phone | Smooth loop, pause, replay, reduced motion and airplane mode |

Drafts live in `media-review/` and in the debug source set (`app/src/debug/`), never in `app/src/main/`. Any later change to a pose, path or timing clears all three gates.

Until all three pass, the exercise shows its text guidance and says that no demonstration is available yet. Never describe the motion feature as complete while any exercise is unfinished.

## Pilots first
Until both pilots (dumbbell Romanian deadlift and 45-degree leg press) have passed all three gates, do not start any other animation. After that, work in batches of up to five.

## Style
Every figure uses the shared body in `media-review/pilots/figure.js`: the same proportions, colours and joints. Never redraw the body for one exercise. No facial features. The near limbs are darker than the far ones, and equipment stays grey so it never looks like clothing.

## Form accuracy
Order of priority: anatomy, then equipment, then style.
- Bones never change length. Set joint angles or solve them; never stretch a limb to reach.
- Write the exercise's allowed joint ranges as checks, as in `media-review/pilots/check.js`, and run them. They catch impossible poses, not poor technique, so they never replace the qualified review.
- Body and equipment contact points (feet, hands, back, seat) must touch and must not slide. Zoom in on the start, middle and end frames and look.
- The cue text must match what the figure does.
- Do not present one range of motion as required for everyone. Say what limits the depth, such as a flat back or hips staying on the pad.
- Never present a generated movement as authoritative. Check joint positions, range, tempo and machine setup against at least two reputable sources, and list them in the register.
- Show the start and end positions clearly, plus the equipment and the points of contact.

## Rights
- Do not trace, copy or extract poses from Bend, videos, stock clips or exercise datasets.
- Known unsuitable sources: `hasaneyldrm/exercises-dataset` media (evaluation only) and `yuhonas/free-exercise-db` photos (ownership unclear, faces visible).
- Third-party media needs the owner's agreement plus a licence that allows redistribution in both an app and a public repository. Record the licence and attribution.

## Technical checks
- Works in airplane mode, with nothing fetched at run time.
- Loops in about five seconds, with pause and replay.
- Shows a still image when the system asks for reduced motion.
- Has a text description of the movement for screen readers.
- Report the change in APK size.
