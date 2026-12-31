# Exercise media register

Every demonstration is an original faceless animation. **No professional has reviewed any exercise form here, and nothing may claim so.** On 31 December 2026 the owner decided to go on without a professional reviewer, and will ask their gym trainer when needed.

Before an animation enters the app it needs reliable references, passing geometry checks and the owner's visual approval. Before release it needs the owner's phone check. The process is in the `forme-exercise-media` skill.

- **Status:** `not started` → `needs approval` → `approved` → `in app`, or `text only`. Any later change to the movement returns it to `needs approval`.
- **Confidence:** `supported` when at least two reliable references, read in full, agree with what is drawn. `partly supported` when some were only seen in part. `uncertain` when they disagree or leave out something the drawing has to show; an uncertain movement stays as text.

| Exercise | Day | Status | Form references | Confidence | Owner visual approval | Owner phone check |
|---|---|---|---|---|---|---|
| Warm-up (easy cardio) | All | not started | | | | |
| Machine chest press | 1 | not started | | | | |
| Pec deck fly | 1 | not started | | | | |
| Dumbbell bicep curls | 1 | not started | | | | |
| Hammer curls | 1 | not started | | | | |
| Cable tricep pushdowns | 1 | not started | | | | |
| Dead bugs | 1 | not started | | | | |
| Incline treadmill walking | 1 | not started | | | | |
| Leg press | 2 | approved | 1, 2, 3 | partly supported | 31 Dec 2026 | |
| Dumbbell Romanian deadlifts | 2 | approved | 4, 5, 6, 7 | partly supported | 31 Dec 2026 | |
| Seated leg curls | 2 | not started | | | | |
| Hip thrust machine | 2 | not started | | | | |
| Standing calf raises | 2 | not started | | | | |
| Plank | 2 | not started | | | | |
| Stationary cycling | 2 | not started | | | | |
| Lat pulldowns | 3 | not started | | | | |
| Seated cable rows | 3 | not started | | | | |
| Machine shoulder press | 3 | not started | | | | |
| Dumbbell lateral raises | 3 | not started | | | | |
| Cable face pulls | 3 | not started | | | | |
| Pallof press | 3 | not started | | | | |
| Elliptical | 3 | not started | | | | |
| Cool-down | All | not started | | | | |

## Pilot notes
The approved drawings are in [`media-review/pilots`](../media-review/pilots). The debug app has a native copy, behind the "Forme pilots" icon. The release app has neither.

**Leg press, 45-degree sled.** The owner confirmed this is the gym's machine. Knees go from 17 to 85 degrees of bend and never lock. Green lines mark what stays in contact: back and hips on the pad, heel to toe on the plate. The orange block is the safety stop, just below the lowest position.

**Dumbbell Romanian deadlift.** Hips move back, knees bend 8 to 25 degrees, elbows stay softly bent and wrists straight. The dumbbells are drawn at an angle so the handle and grip are visible. The depth shown is an example, and the cues say to go only as low as the back stays flat.

Checked by script, on the drawing and the native copy: bone lengths, joint ranges, contact points, grip, timing and a seamless five-second loop. The native copy also has tests for pause, replay, reduced motion and touch targets.

Limits:
- Scripts catch impossible poses, not poor technique. No professional has reviewed either movement.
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
