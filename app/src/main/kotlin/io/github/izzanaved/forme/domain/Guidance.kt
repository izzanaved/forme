package io.github.izzanaved.forme.domain

/** How to do an exercise. The sources, and how sure we are, are in docs/EXERCISE_MEDIA.md. */
data class Guidance(val equipment: String, val steps: List<String>, val safety: String)

private fun guide(equipment: String, safety: String, vararg steps: String) = Guidance(equipment, steps.toList(), safety)

private const val LAST_REPS = "Finish with 2–3 reps still in you."

private val guidance = mapOf(
    "warm-up" to guide(
        "Any cardio machine",
        "Start slower if you feel stiff.",
        "Walk, cycle or use the elliptical at an easy pace.",
        "Speed up a little over five minutes, until you feel warm.",
        "You should still be able to talk comfortably.",
    ),
    "machine-chest-press" to guide(
        "Chest press machine",
        "$LAST_REPS Don’t let the handles pull your arms far behind your chest.",
        "Set the seat so the handles are level with the middle of your chest.",
        "Sit with your back on the pad and both feet flat. Keep your wrists straight.",
        "Press the handles forward until your arms are almost straight. Don’t lock your elbows.",
        "Bring them back slowly, as far as your shoulders feel comfortable.",
    ),
    "pec-deck-fly" to guide(
        "Pec deck machine",
        "$LAST_REPS Don’t start with the handles behind your shoulders.",
        "Set the seat so the handles are at chest height, and level with your shoulders at the start.",
        "Sit with your back on the pad and keep a soft bend in your elbows.",
        "Bring the handles together in front of your chest.",
        "Open your arms slowly and stop when the handles are back in line with your shoulders.",
    ),
    "dumbbell-bicep-curl" to guide(
        "Two dumbbells",
        "$LAST_REPS If you have to swing, choose a lighter pair.",
        "Stand tall with your arms down and your palms facing forward.",
        "Keep your elbows by your sides and curl the weights towards your shoulders.",
        "Lower them slowly until your arms are long again.",
    ),
    "hammer-curl" to guide(
        "Two dumbbells",
        "$LAST_REPS If you have to swing, choose a lighter pair.",
        "Stand tall with your arms down and your palms facing each other.",
        "Keep your elbows by your sides and lift the weights towards the front of your shoulders.",
        "Lower them slowly, with your palms still facing each other.",
    ),
    "cable-tricep-pushdown" to guide(
        "Cable machine with a rope or bar set above your head",
        "$LAST_REPS Keep your shoulders still.",
        "Stand facing the cable and hold the handle with straight wrists.",
        "Keep your elbows by your sides for the whole set.",
        "Press down until your arms are almost straight.",
        "Let the handle come back up slowly without moving your elbows forward.",
    ),
    "dead-bug" to guide(
        "Mat",
        "If your lower back lifts, make the movement smaller.",
        "Lie on your back with your arms up and your knees bent above your hips.",
        "Gently press your lower back into the floor.",
        "Slowly lower one arm behind you and stretch out the opposite leg, only as far as your back stays down.",
        "Come back and switch sides. Keep breathing.",
    ),
    "incline-treadmill-walk" to guide(
        "Treadmill",
        "Clip the safety key to your clothes. Slow down and lower the slope before you stop.",
        "Hold the rails to get on, and start slow and flat.",
        "Add a gentle slope before you add speed.",
        "Walk tall and let your arms swing. If you need the rails, slow down or lower the slope.",
        "Keep a pace at which you can still talk.",
    ),
    "leg-press" to guide(
        "45-degree leg press",
        "$LAST_REPS Set the safety stops just below your lowest position.",
        "Sit with your back and hips on the pad and your whole feet on the plate.",
        "Press up a little and release the safety handles.",
        "Bend your knees and lower the sled slowly. Stop before your hips lift.",
        "Press through your whole foot. Keep your knees slightly bent at the top.",
        "Lock the safety handles again before you get out.",
    ),
    "dumbbell-romanian-deadlift" to guide(
        "Two dumbbells",
        LAST_REPS,
        "Stand tall with a dumbbell in each hand, knees soft.",
        "Push your hips back. Keep your back flat, your head in line with it, and the weights close to your legs.",
        "Go only as low as you can with a flat back. The right depth is different for everyone.",
        "Push through your whole foot and squeeze your glutes to stand.",
    ),
    "seated-leg-curl" to guide(
        "Seated leg curl machine",
        "$LAST_REPS Keep your hips on the seat.",
        "Set the back pad so your knees line up with the machine’s turning point.",
        "Set the lower pad just above your ankles and lower the thigh pad until it’s snug.",
        "Bend your knees and pull the pad down and back.",
        "Let your legs straighten slowly. Don’t let the weights drop.",
    ),
    "hip-thrust-machine" to guide(
        "Hip thrust machine",
        "$LAST_REPS Don’t arch your lower back at the top.",
        "Sit with your upper back on the pad. Put the belt or pad across your hip bones, not your stomach.",
        "Put your feet flat, about shoulder width apart.",
        "Push through your feet and lift your hips until your body is level from shoulders to knees.",
        "Lower your hips slowly. Don’t bounce.",
    ),
    "standing-calf-raise" to guide(
        "Standing calf raise machine",
        "$LAST_REPS Keep your back straight under the pads.",
        "Set the shoulder pads so you can stand up straight under them.",
        "Put the balls of your feet on the step, with your knees straight but not locked.",
        "Rise onto your toes and pause.",
        "Lower your heels slowly until you feel a gentle stretch.",
    ),
    "plank" to guide(
        "Mat",
        "Stop early if your hips sag or your lower back hurts.",
        "Put your forearms on the floor with your elbows under your shoulders.",
        "Step your feet back and make a straight line from head to heels.",
        "Tighten your stomach and glutes, and keep breathing.",
    ),
    "stationary-cycling" to guide(
        "Exercise bike",
        "Check that the seat is locked before you start.",
        "Set the seat so your knee is slightly bent when the pedal is at the bottom.",
        "If your hips rock from side to side, lower the seat.",
        "Pedal smoothly at a pace at which you can still talk.",
    ),
    "lat-pulldown" to guide(
        "Lat pulldown machine",
        "$LAST_REPS Never pull the bar behind your neck.",
        "Set the thigh pad so it’s snug, and hold the bar a little wider than your shoulders.",
        "Sit tall or lean back very slightly, and stay there.",
        "Pull your elbows down until the bar is near your upper chest.",
        "Let the bar rise slowly until your arms are long.",
    ),
    "seated-cable-row" to guide(
        "Seated cable row machine",
        "$LAST_REPS If you have to rock back and forth, use less weight.",
        "Sit tall with your feet on the plate and your knees slightly bent.",
        "Pull the handle towards your stomach and squeeze your shoulder blades together.",
        "Let it go forward slowly until your arms are long. Keep your back straight.",
    ),
    "machine-shoulder-press" to guide(
        "Shoulder press machine",
        "$LAST_REPS Keep your hips back on the seat and don’t arch your back.",
        "Set the seat so the handles are just below shoulder height.",
        "Sit with your back on the pad and both feet flat. Keep your wrists straight.",
        "Press up until your arms are almost straight. Don’t lock your elbows.",
        "Lower the handles slowly to shoulder height.",
    ),
    "dumbbell-lateral-raise" to guide(
        "Two dumbbells",
        "$LAST_REPS If you have to swing or shrug, choose a lighter pair.",
        "Stand tall with the weights by your sides and a soft bend in your elbows.",
        "Lift your arms out to the sides, to about shoulder height.",
        "Lower them slowly.",
    ),
    "cable-face-pull" to guide(
        "Cable machine with a rope",
        "$LAST_REPS Use a light weight and stay steady.",
        "Set the rope at about face height. Hold one end in each hand and step back.",
        "Pull the rope towards your face, with your elbows out to the sides.",
        "Squeeze your shoulder blades together.",
        "Let your arms go long again slowly.",
    ),
    "pallof-press" to guide(
        "Cable machine with one handle",
        "Use a light weight. Your hips and shoulders should not turn.",
        "Set the handle at chest height. Stand side-on to the machine and take a few steps away.",
        "Hold the handle at your chest with both hands, feet shoulder width apart.",
        "Press straight out in front of you. Don’t let the cable turn you.",
        "Bring it back slowly. Finish the reps, then face the other way.",
    ),
    "elliptical" to guide(
        "Elliptical",
        "Let the pedals stop before you step off.",
        "Hold the handles, step on and start slowly.",
        "Stand tall with relaxed shoulders and your feet flat on the pedals.",
        "Keep a smooth pace at which you can still talk.",
    ),
    "cool-down" to guide(
        "Mat, if you like",
        "A stretch should feel mild, never painful.",
        "Walk slowly until your breathing settles.",
        "Gently stretch the muscles you used today.",
        "Hold each stretch still, without bouncing, and keep breathing.",
    ),
)

fun guidance(exerciseId: String): Guidance = guidance.getValue(exerciseId)

private val demanding = setOf("leg-press", "dumbbell-romanian-deadlift", "hip-thrust-machine")

/** Always shown for strength and core exercises, whatever the user tracks. Null for warm-up, cardio and cool-down. */
fun restGuidance(planned: Planned): String? = when {
    planned.section != Section.Strength && planned.section != Section.Core -> null
    planned.exerciseId in demanding -> "Rest 60–90 sec between sets, up to 2 min"
    else -> "Rest 60–90 sec between sets"
}
