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
| Leg press | 2 | in app | 1, 2, 3 | partly supported | 31 Dec 2026 | |
| Dumbbell Romanian deadlifts | 2 | in app | 4, 5, 6, 7 | partly supported | 31 Dec 2026 | |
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
**Proposed on 2 January 2027, needs approval:** both pilots as one plain purple figure without clothing, with different purples for near and far limbs. Joints, path, timing and contact points are the same, and all geometry checks pass. The app keeps the approved look until then.

The approved drawings are in [`media-review/pilots`](../media-review/pilots). Since milestone 3 the app shows the native copies in guided mode. The debug app also lists them behind the "Forme pilots" icon.

**Leg press, 45-degree sled.** The owner confirmed this is the gym's machine. Knees go from 17 to 85 degrees of bend and never lock. Green lines mark what stays in contact: back and hips on the pad, heel to toe on the plate. The orange block is the safety stop, just below the lowest position.

**Dumbbell Romanian deadlift.** Hips move back, knees bend 8 to 25 degrees, elbows stay softly bent and wrists straight. The dumbbells are drawn at an angle so the handle and grip are visible. The depth shown is an example, and the cues say to go only as low as the back stays flat.

Checked by script, on the drawing and the native copy: bone lengths, joint ranges, contact points, grip, timing and a seamless five-second loop. The native copy also has tests for pause, replay, reduced motion and touch targets.

Limits:
- Scripts catch impossible poses, not poor technique. No professional has reviewed either movement.
- The native copy was rendered by tests on a computer. Nobody has run it on a phone yet.
- Only reference 7 was read in full. References 1 to 6 could not be opened, so their points came from search-result excerpts and still need to be read in full.

## Text guidance
Every exercise has written steps in the app (`Guidance.kt`), and an exercise without an approved animation says "No animation yet". The wording is ours. Here is what it rests on:

| Exercise | Sources | Confidence and gaps |
|---|---|---|
| Leg press, Romanian deadlift | 1–7 | Partly supported |
| Dead bugs, plank, Pallof press, machine shoulder press | 8–12 (read in full), 13 | Supported by 8–12. Sources disagree on when to breathe in the dead bug, so the app only says to keep breathing |
| Machine chest press | 14, 15 | Partly supported |
| Pec deck fly | 16, 17 | Partly supported. One other source sets the handles higher, so check the seat on your machine |
| Dumbbell bicep curls, hammer curls, cable tricep pushdowns | 18, 19, 20 | Partly supported |
| Seated leg curls | 21, 22 | Partly supported. The lower pad position differs slightly between machines |
| Hip thrust machine | 23, 24 | Partly supported. No official library covers this machine |
| Standing calf raises | 25, 26 | Partly supported |
| Lat pulldowns | 27, 28 | Partly supported. Sources allow different amounts of leaning back; the app uses the most careful |
| Seated cable rows | 29, 30 | Partly supported |
| Dumbbell lateral raises | 31 | Partly supported, by one source |
| Cable face pulls | 32 | **Uncertain:** one source. Ask your trainer |
| Incline treadmill walking, stationary cycling | 33, 34 | Partly supported |
| Elliptical | 35 | **Uncertain:** one general equipment guide |
| Warm-up and cool-down | None | General advice only |

Sources 14 to 35 were seen only as search excerpts, because their sites can't be opened from the build machine. They still need to be read in full before an animation is based on them.

## References
1. NASM, [Leg press](https://www.nasm.org/resource-center/exercise-library/leg-press)
2. ACE, [Seated leg press](https://www.acefitness.org/resources/everyone/exercise-library/154/seated-leg-press/)
3. WebMD, [How to do seated leg presses](https://www.webmd.com/fitness-exercise/how-to-do-seated-leg-presses)
4. NASM, [Dumbbell Romanian deadlift](https://www.nasm.org/resource-center/exercise-library/dumbbell-romanian-deadlift)
5. Sweat, [How to do a dumbbell Romanian deadlift](https://sweat.com/blogs/fitness/how-to-dumbbell-romanian-deadlift)
6. Peloton, [How to do an RDL](https://www.onepeloton.com/blog/how-to-do-a-rdl)
7. University of Sussex, [Romanian deadlifts (dumbbells)](https://www.sussex.ac.uk/sport/documents/romanian-deadlift-%28dumbbells%29.pdf)
8. University of Sussex, [Dead bug](https://www.sussex.ac.uk/sport/documents/dead-bug.pdf)
9. University of Sussex, [Plank](https://www.sussex.ac.uk/sport/documents/plank.pdf)
10. University of Sussex, [Anti-rotations and Pallof press](https://www.sussex.ac.uk/sport/documents/anti-rotations-pallof-press.pdf)
11. University of Sussex, [Signature shoulder press](https://www.sussex.ac.uk/sport/documents/signature-shoulder-press.pdf)
12. University of Sussex, [MTS shoulder press](https://www.sussex.ac.uk/sport/documents/mts-shoulder-press.pdf)
13. ACE, [Front plank](https://www.acefitness.org/resources/everyone/exercise-library/32/front-plank/)
14. ACE, [Seated chest press](https://www.acefitness.org/resources/everyone/exercise-library/188/seated-chest-press/)
15. NASM, [Chest press machine](https://www.nasm.org/resource-center/exercise-library/chest-press-machine)
16. PureGym, [Machine chest fly](https://www.puregym.com/exercises/chest/chest-fly/machine-fly/)
17. ACE, [Top three chest exercises](https://www.acefitness.org/certifiednewsarticle/3003/what-are-the-top-3-most-effective-chest-exercises/)
18. ACE, [Hammer curl](https://www.acefitness.org/resources/everyone/exercise-library/10/hammer-curl/)
19. ACE, [Triceps pushdowns](https://www.acefitness.org/resources/everyone/exercise-library/185/triceps-pushdowns/)
20. Mayo Clinic, [Strength training for adults](https://cancereducation.mayoclinic.org/wp-content/uploads/2019/10/mc2972.pdf)
21. NASM, [Seated leg curl](https://www.nasm.org/resource-center/exercise-library/seated-leg-curl)
22. REP Fitness, [Seated leg curls](https://repfitness.com/blogs/training/seated-leg-curls)
23. Asphalt Green, [The hip thrust machine](https://asphaltgreen.org/blog/the-beginners-guide-to-the-hip-thrust-machine)
24. Select Fitness, [Hip thrust belt placement](https://selectfitness.com/blogs/hip-thrust/hip-thrust-belt-placement)
25. Fitbod, [Standing machine calf raise](https://fitbod.me/exercises/standing-machine-calf-raise)
26. Muscle & Strength, [Standing machine calf raise](https://www.muscleandstrength.com/exercises/standing-machine-calf-raise)
27. ACE, [Seated lat pulldown](https://www.acefitness.org/resources/everyone/exercise-library/158/seated-lat-pulldown/)
28. NASM, [The biomechanics of the lat pulldown](https://blog.nasm.org/biomechanics-of-the-lat-pulldown)
29. University of Nebraska Medical Center, [Cable row transcript](https://www.unmc.edu/cfhl/_documents/cable_row_video_transcript.txt)
30. PureGym, [Seated cable row](https://www.puregym.com/exercises/back/rows/seated-cable-row/)
31. Nautilus, [Dumbbell manual](https://marine.manualsonline.com/manuals/mfg/nautilus/552.html?p=33)
32. Coach, [Face pull](https://www.coachweb.com/exercises/shoulder-exercises/3274/move-week-face-pull)
33. PureGym, [Beginner's guide to the treadmill](https://www.puregym.com/blog/the-beginners-guide-to-the-treadmill/)
34. HSS, [How to set up an exercise bike](https://www.hss.edu/health-library/move-better/set-up-exercise-bike)
35. Garage Gym Reviews, [How to use an elliptical](https://garagegymreviews.com/how-to-use-an-elliptical)
