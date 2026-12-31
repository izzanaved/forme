package io.github.izzanaved.forme.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidanceTest {
    @Test
    fun `every exercise has equipment, short steps and a safety cue`() {
        for (exercise in Catalogue.exercises) {
            val guidance = guidance(exercise.id)
            assertTrue(exercise.id, guidance.equipment.isNotBlank() && guidance.safety.isNotBlank())
            assertTrue(exercise.id, guidance.steps.size in 3..5)
            assertTrue(exercise.id, guidance.steps.all { it.length <= 130 && it.endsWith(".") })
        }
    }

    @Test
    fun `rest is given for every strength and core exercise and nothing else`() {
        val plan = Catalogue.workouts.flatMap { it.plan }
        val resting = plan.filter { restGuidance(it) != null }
        assertEquals(plan.filter { it.section == Section.Strength || it.section == Section.Core }, resting)
        assertEquals(
            setOf("leg-press", "dumbbell-romanian-deadlift", "hip-thrust-machine"),
            resting.filter { restGuidance(it) == "Rest 60–90 sec between sets, up to 2 min" }.map { it.exerciseId }.toSet(),
        )
        assertEquals("Rest 60–90 sec between sets", restGuidance(plan.first { it.exerciseId == "plank" }))
    }
}
