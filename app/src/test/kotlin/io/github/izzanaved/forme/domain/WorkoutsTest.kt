package io.github.izzanaved.forme.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutsTest {
    private fun plan(id: String, state: ProgrammeState, lighter: Boolean = false) =
        prescribe(Catalogue.workout(id), Position(state, lighter = lighter)).map {
            val amount = listOfNotNull(it.min, it.max.takeIf { max -> max != it.min }).joinToString("-")
            listOfNotNull(it.sets, Catalogue.exercise(it.exerciseId).name, amount, it.unit).joinToString(" ")
        }

    @Test
    fun `strength building shows the listed sets in order`() {
        assertEquals(
            listOf(
                "Easy cardio 5 Minutes", "3 Machine chest press 10-12 Reps", "2 Pec deck fly 12 Reps",
                "2 Dumbbell bicep curls 12 Reps", "2 Hammer curls 12 Reps", "2 Cable tricep pushdowns 12 Reps",
                "2 Dead bugs 10 RepsPerSide", "Incline treadmill walking 15-20 Minutes", "Easy stretching  Minutes",
            ),
            plan("day-1", ProgrammeState.StrengthBuilding),
        )
        assertEquals(
            listOf(
                "Easy cardio 5 Minutes", "3 Leg press 12 Reps", "2 Dumbbell Romanian deadlifts 10 Reps",
                "2 Seated leg curls 12 Reps", "2 Hip thrust machine 12 Reps", "2 Standing calf raises 15 Reps",
                "2 Plank 30 Seconds", "Stationary cycling 10-15 Minutes", "Easy stretching  Minutes",
            ),
            plan("day-2", ProgrammeState.StrengthBuilding),
        )
        assertEquals(
            listOf(
                "Easy cardio 5 Minutes", "3 Lat pulldowns 12 Reps", "3 Seated cable rows 12 Reps",
                "2 Machine shoulder press 10 Reps", "2 Dumbbell lateral raises 12 Reps", "2 Cable face pulls 12 Reps",
                "2 Pallof press 10 RepsPerSide", "Elliptical 15-20 Minutes", "Easy stretching  Minutes",
            ),
            plan("day-3", ProgrammeState.StrengthBuilding),
        )
    }

    @Test
    fun `foundation, the pause and the lighter return use two sets and shorter cardio`() {
        val foundation = plan("day-3", ProgrammeState.Foundation)
        assertTrue("2 Lat pulldowns 12 Reps" in foundation)
        assertTrue("2 Pallof press 10 RepsPerSide" in foundation)
        assertTrue("Elliptical 10-15 Minutes" in foundation)
        assertEquals(foundation, plan("day-3", ProgrammeState.Paused))
        assertEquals(foundation, plan("day-3", ProgrammeState.NotStarted))
        for (state in listOf(ProgrammeState.StrengthBuilding, ProgrammeState.ProgressiveOverload, ProgrammeState.Finished)) {
            assertEquals(foundation, plan("day-3", state, lighter = true))
        }
    }

    @Test
    fun `progressive overload and the finished state keep the listed sets`() {
        for (id in listOf("day-1", "day-2", "day-3")) {
            assertEquals(plan(id, ProgrammeState.StrengthBuilding), plan(id, ProgrammeState.ProgressiveOverload))
            assertEquals(plan(id, ProgrammeState.StrengthBuilding), plan(id, ProgrammeState.Finished))
        }
    }

    /** These are stored with the user's history, so a rename would orphan it. */
    @Test
    fun `stored identifiers never change`() {
        assertEquals(listOf("day-1", "day-2", "day-3"), Catalogue.workouts.map { it.id })
        assertEquals(
            listOf(
                "warm-up", "machine-chest-press", "pec-deck-fly", "dumbbell-bicep-curl", "hammer-curl",
                "cable-tricep-pushdown", "dead-bug", "incline-treadmill-walk", "leg-press", "dumbbell-romanian-deadlift",
                "seated-leg-curl", "hip-thrust-machine", "standing-calf-raise", "plank", "stationary-cycling",
                "lat-pulldown", "seated-cable-row", "machine-shoulder-press", "dumbbell-lateral-raise", "cable-face-pull",
                "pallof-press", "elliptical", "cool-down",
            ),
            Catalogue.exercises.map { it.id },
        )
    }

    @Test
    fun `strength exercises and the Pallof press take a weight`() {
        val strength = Catalogue.workouts.flatMap { it.plan }.filter { it.section == Section.Strength }.map { it.exerciseId }
        assertEquals(strength.toSet() + "pallof-press", Catalogue.exercises.filter { it.load != Load.None }.map { it.id }.toSet())
        assertEquals(
            setOf("dumbbell-bicep-curl", "hammer-curl", "dumbbell-romanian-deadlift", "dumbbell-lateral-raise"),
            Catalogue.exercises.filter { it.load == Load.PerHand }.map { it.id }.toSet(),
        )
    }
}
