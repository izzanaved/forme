# Exercise media register

Every demonstration is an original faceless animation. **Nothing here goes into the release app until it has passed three separate gates:** the owner approves the style, a qualified person reviews the exercise form, and it is checked on an Android phone. The process is in the `forme-exercise-media` skill.

Status: `not started` → `needs review` → `passed` → `in app`. Any later change to the drawing returns it to `needs review` and clears its gates.

| Exercise | Day | Status | Form references | Owner style approval | Qualified form review | Android phone check |
|---|---|---|---|---|---|---|
| Warm-up (easy cardio) | All | not started | | none | none | none |
| Machine chest press | 1 | not started | | none | none | none |
| Pec deck fly | 1 | not started | | none | none | none |
| Dumbbell bicep curls | 1 | not started | | none | none | none |
| Hammer curls | 1 | not started | | none | none | none |
| Cable tricep pushdowns | 1 | not started | | none | none | none |
| Dead bugs | 1 | not started | | none | none | none |
| Incline treadmill walking | 1 | not started | | none | none | none |
| Leg press | 2 | needs review (pilot) | 1, 2, 3 | none | none | none |
| Dumbbell Romanian deadlifts | 2 | needs review (pilot) | 4, 5, 6, 7 | none | none | none |
| Seated leg curls | 2 | not started | | none | none | none |
| Hip thrust machine | 2 | not started | | none | none | none |
| Standing calf raises | 2 | not started | | none | none | none |
| Plank | 2 | not started | | none | none | none |
| Stationary cycling | 2 | not started | | none | none | none |
| Lat pulldowns | 3 | not started | | none | none | none |
| Seated cable rows | 3 | not started | | none | none | none |
| Machine shoulder press | 3 | not started | | none | none | none |
| Dumbbell lateral raises | 3 | not started | | none | none | none |
| Cable face pulls | 3 | not started | | none | none | none |
| Pallof press | 3 | not started | | none | none | none |
| Elliptical | 3 | not started | | none | none | none |
| Cool-down | All | not started | | none | none | none |

## Pilot notes
The reviewed drawings are in [`media-review/pilots`](../media-review/pilots). The debug app has a native copy, behind the "Forme pilots" icon. The release app has neither.

**Leg press, 45-degree sled.** The owner confirmed this is the gym's machine. Knees go from 17 to 85 degrees of bend and never lock. Green lines mark what stays in contact: back and hips on the pad, heel to toe on the plate. The orange block is the safety stop, just below the lowest position.

**Dumbbell Romanian deadlift.** Hips move back, knees bend 8 to 25 degrees, elbows stay softly bent and wrists straight. The dumbbells are drawn at an angle so the handle and grip are visible. The depth shown is an example, and the cues say to go only as low as the back stays flat.

Checked by script, on the drawing and the native copy: bone lengths, joint ranges, contact points, grip, timing and a seamless five-second loop. The native copy also has tests for pause, replay, reduced motion and touch targets.

Limits:
- Scripts catch impossible poses, not poor technique. No qualified person has reviewed either movement.
- The native copy was rendered by tests on a computer. Nobody has run it on a phone yet.
- Only reference 7 was read in full. References 1 to 6 could not be opened, so their points came from search-result excerpts and still need to be read in full.

## References
1. NASM, [Leg press](https://www.nasm.org/resource-center/exercise-library/leg-press)
2. ACE, [Seated leg press](https://www.acefitness.org/resources/everyone/exercise-library/154/seated-leg-press/)
3. WebMD, [How to do seated leg presses](https://www.webmd.com/fitness-exercise/how-to-do-seated-leg-presses)
4. NASM, [Dumbbell Romanian deadlift](https://www.nasm.org/resource-center/exercise-library/dumbbell-romanian-deadlift)
5. Sweat, [How to do a dumbbell Romanian deadlift](https://sweat.com/blogs/fitness/how-to-dumbbell-romanian-deadlift)
6. Peloton, [How to do an RDL](https://www.onepeloton.com/blog/how-to-do-a-rdl)
7. University of Sussex, [Romanian deadlifts (dumbbells)](https://www.sussex.ac.uk/sport/documents/romanian-deadlift-%28dumbbells%29.pdf)
