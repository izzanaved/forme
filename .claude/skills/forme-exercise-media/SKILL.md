---
name: forme-exercise-media
description: Rules for Forme's exercise animations, illustrations and form instructions, covering originality, licences, owner approval, form review, size and offline use. Use when creating, changing, sourcing, reviewing or bundling any exercise motion, picture, cue or instruction.
---

# Forme exercise media

Exercise motion is original: faceless figures drawn in code. The register is `docs/EXERCISE_MEDIA.md`.

## Approval gate
**No animation or illustration goes into the app until the owner has approved it.**

1. Create the draft outside the app's shipped sources, in `media-review/`.
2. Show the owner the moving draft next to its cues, and name the references used to check the form.
3. Record the owner's decision and its date in the register. Only the owner's own words count as approval; silence or approval of a different exercise does not.
4. Only then add it to the app.
5. Any later change to a pose, path or timing sets the status back to "needs review".

Until approved, the exercise shows its text guidance and says that no demonstration is available yet. Never describe the motion feature as complete while any exercise is unapproved.

## Form accuracy
- Never present a generated movement as authoritative. Check joint positions, range, tempo and machine setup against at least two reputable sources, and list them in the register.
- Record a qualified person's review separately from the owner's approval. If there was none, say so.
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
