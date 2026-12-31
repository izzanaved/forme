---
name: forme-exercise-media
description: Rules for Forme's exercise animations, illustrations and form instructions, covering originality, licences, references, geometry checks, owner approval, phone checks, size and offline use. Use when creating, changing, sourcing, reviewing or bundling any exercise motion, picture, cue or instruction.
---

# Forme exercise media

Exercise motion is original: faceless figures drawn in code. The register is `docs/EXERCISE_MEDIA.md`.

## What each animation needs
There is no professional form reviewer. The owner decided that on 31 December 2026, so accuracy rests on references, checks and honesty about doubt.

| Step | Who | What counts |
|---|---|---|
| References and geometry checks | Claude | Reliable sources that agree, and passing checks for joint ranges and contact points |
| Confidence | Claude | `supported`, `partly supported` or `uncertain`, as defined in the register |
| Visual approval | The owner | Their own words about that exercise. Approving the style or another exercise does not count |
| Phone check, before release | The owner | Smooth loop, pause, replay, reduced motion and airplane mode |

- **Never claim or imply professional validation**, in the app, documents, commits or chat.
- An uncertain movement stays as text guidance. Say what is unclear, so the owner can ask their gym trainer. Record a trainer's comment as what it is, with the date.
- Drafts live in `media-review/` and `app/src/debug/`. They move to `app/src/main/` only after visual approval.
- A later change to a pose, path or timing needs approval again.
- Without an approved animation, the exercise shows its text guidance and says that no demonstration is available. Never describe the motion feature as complete while any exercise lacks one.
- Work in batches of up to five.

## Style
Every figure uses the shared body in `media-review/pilots/figure.js`: the same proportions, colours and joints. Never redraw the body for one exercise. No facial features. The near limbs are darker than the far ones, and equipment stays grey so it never looks like clothing.

## Form accuracy
Order of priority: anatomy, then equipment, then style.
- Bones never change length. Set joint angles or solve them; never stretch a limb to reach.
- Write the exercise's allowed joint ranges as checks, as in `media-review/pilots/check.js`, and run them. They catch impossible poses, not poor technique, so never call them form validation.
- Body and equipment contact points (feet, hands, back, seat) must touch and must not slide. Zoom in on the start, middle and end frames and look.
- The cue text must match what the figure does.
- Do not present one range of motion as required for everyone. Say what limits the depth, such as a flat back or hips staying on the pad.
- Never present a generated movement as authoritative. Check joint positions, range, tempo and machine setup against at least two reliable sources, such as professional bodies, universities or health services, and list them in the register with what was read in full.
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
