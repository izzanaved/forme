package io.github.izzanaved.forme.domain

enum class Section { WarmUp, Strength, Core, Cardio, CoolDown }

/** What a logged weight means. */
enum class Load { None, PerHand, Machine }

enum class Amount { Reps, RepsPerSide, Seconds, Minutes }

/** [id] is stored with the user's history. Never change or remove one. */
data class Exercise(val id: String, val name: String, val muscles: String, val load: Load = Load.None)

/** Sets and amount for one exercise. [min] and [max] are null where the plan gives no number. */
data class Planned(
    val exerciseId: String,
    val section: Section,
    val sets: Int?,
    val min: Int?,
    val max: Int?,
    val unit: Amount,
)

/** [id] is stored with the user's history. Never change or remove one. */
data class Workout(val id: String, val day: Int, val name: String, val plan: List<Planned>)

private fun reps(id: String, sets: Int, min: Int, max: Int = min) = Planned(id, Section.Strength, sets, min, max, Amount.Reps)
private fun core(id: String, amount: Int, unit: Amount) = Planned(id, Section.Core, 2, amount, amount, unit)
private fun cardio(id: String, min: Int, max: Int) = Planned(id, Section.Cardio, null, min, max, Amount.Minutes)

private fun workout(id: String, day: Int, name: String, vararg plan: Planned) = Workout(
    id, day, name,
    listOf(Planned("warm-up", Section.WarmUp, null, 5, 5, Amount.Minutes)) + plan +
        Planned("cool-down", Section.CoolDown, null, null, null, Amount.Minutes),
)

/** The fixed plan from docs/SPEC.md. It ships as code, so there is nothing to seed or duplicate. */
object Catalogue {
    val exercises = listOf(
        Exercise("warm-up", "Easy cardio", "Warm-up"),
        Exercise("machine-chest-press", "Machine chest press", "Chest, triceps", Load.Machine),
        Exercise("pec-deck-fly", "Pec deck fly", "Chest", Load.Machine),
        Exercise("dumbbell-bicep-curl", "Dumbbell bicep curls", "Biceps", Load.PerHand),
        Exercise("hammer-curl", "Hammer curls", "Biceps, forearms", Load.PerHand),
        Exercise("cable-tricep-pushdown", "Cable tricep pushdowns", "Triceps", Load.Machine),
        Exercise("dead-bug", "Dead bugs", "Core"),
        Exercise("incline-treadmill-walk", "Incline treadmill walking", "Cardio"),
        Exercise("leg-press", "Leg press", "Quads, glutes", Load.Machine),
        Exercise("dumbbell-romanian-deadlift", "Dumbbell Romanian deadlifts", "Hamstrings, glutes", Load.PerHand),
        Exercise("seated-leg-curl", "Seated leg curls", "Hamstrings", Load.Machine),
        Exercise("hip-thrust-machine", "Hip thrust machine", "Glutes", Load.Machine),
        Exercise("standing-calf-raise", "Standing calf raises", "Calves", Load.Machine),
        Exercise("plank", "Plank", "Core"),
        Exercise("stationary-cycling", "Stationary cycling", "Cardio"),
        Exercise("lat-pulldown", "Lat pulldowns", "Lats, biceps", Load.Machine),
        Exercise("seated-cable-row", "Seated cable rows", "Mid-back, biceps", Load.Machine),
        Exercise("machine-shoulder-press", "Machine shoulder press", "Shoulders, triceps", Load.Machine),
        Exercise("dumbbell-lateral-raise", "Dumbbell lateral raises", "Side shoulders", Load.PerHand),
        Exercise("cable-face-pull", "Cable face pulls", "Rear shoulders, upper back", Load.Machine),
        Exercise("pallof-press", "Pallof press", "Core, obliques", Load.Machine),
        Exercise("elliptical", "Elliptical", "Cardio"),
        Exercise("cool-down", "Easy stretching", "Cool-down"),
    )

    val workouts = listOf(
        workout(
            "day-1", 1, "Chest, biceps and triceps",
            reps("machine-chest-press", 3, 10, 12), reps("pec-deck-fly", 2, 12), reps("dumbbell-bicep-curl", 2, 12),
            reps("hammer-curl", 2, 12), reps("cable-tricep-pushdown", 2, 12), core("dead-bug", 10, Amount.RepsPerSide),
            cardio("incline-treadmill-walk", 15, 20),
        ),
        workout(
            "day-2", 2, "Legs and glutes",
            reps("leg-press", 3, 12), reps("dumbbell-romanian-deadlift", 2, 10), reps("seated-leg-curl", 2, 12),
            reps("hip-thrust-machine", 2, 12), reps("standing-calf-raise", 2, 15), core("plank", 30, Amount.Seconds),
            cardio("stationary-cycling", 10, 15),
        ),
        workout(
            "day-3", 3, "Back and shoulders",
            reps("lat-pulldown", 3, 12), reps("seated-cable-row", 3, 12), reps("machine-shoulder-press", 2, 10),
            reps("dumbbell-lateral-raise", 2, 12), reps("cable-face-pull", 2, 12), core("pallof-press", 10, Amount.RepsPerSide),
            cardio("elliptical", 15, 20),
        ),
    )

    private val exercisesById = exercises.associateBy { it.id }
    private val workoutsById = workouts.associateBy { it.id }

    fun exercise(id: String): Exercise = exercisesById.getValue(id)
    fun workout(id: String): Workout = workoutsById.getValue(id)
}

private val listedVolume = setOf(ProgrammeState.StrengthBuilding, ProgrammeState.ProgressiveOverload, ProgrammeState.Finished)

/** What to do for [workout] at [position]. */
fun prescribe(workout: Workout, position: Position): List<Planned> {
    if (position.state in listedVolume && !position.lighter) return workout.plan
    return workout.plan.map {
        when (it.section) {
            Section.Strength, Section.Core -> it.copy(sets = 2)
            Section.Cardio -> it.copy(min = 10, max = 15)
            Section.WarmUp, Section.CoolDown -> it
        }
    }
}
