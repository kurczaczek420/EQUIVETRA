package pl.equivetra.app.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.equivetra.app.domain.model.*

class EquiCourseValidatorTest {
    private fun layout(
        obstacles: List<ObstaclePlacement> = emptyList(),
        route: List<CourseRouteStep> = emptyList()
    ) = CourseLayout(
        id = "layout-1",
        title = "Układ",
        arena = ArenaSpec(widthMeters = 30.0, lengthMeters = 60.0),
        obstacles = obstacles,
        route = route
    )

    @Test
    fun emptyLayoutProducesGuidanceWarningsNotErrors() {
        val issues = EquiCourseValidator.validateLayout(layout())
        assertTrue(issues.none { it.severity == ValidationSeverity.ERROR })
        assertTrue(issues.any { it.code == "layout.empty" })
    }

    @Test
    fun normalizedCoordinatesOutsideArenaAreRejected() {
        val obstacle = ObstaclePlacement("o1", ObstacleType.VERTICAL, 1.1, 0.5)
        val issues = EquiCourseValidator.validateLayout(layout(listOf(obstacle)))
        assertTrue(issues.any { it.code == "obstacle.position" && it.severity == ValidationSeverity.ERROR })
    }

    @Test
    fun routeMustReferenceExistingObstacle() {
        val issues = EquiCourseValidator.validateLayout(
            layout(route = listOf(CourseRouteStep("s1", "missing", 1)))
        )
        assertTrue(issues.any { it.code == "route.unknown_obstacle" })
    }

    @Test
    fun duplicateObstacleIdsAreRejected() {
        val obstacles = listOf(
            ObstaclePlacement("same", ObstacleType.VERTICAL, 0.2, 0.2),
            ObstaclePlacement("same", ObstacleType.OXER, 0.8, 0.8)
        )
        assertTrue(EquiCourseValidator.validateLayout(layout(obstacles)).any { it.code == "obstacle.duplicate_id" })
    }

    @Test
    fun validRouteAndPlacementsHaveNoStructuralErrors() {
        val obstacle = ObstaclePlacement("o1", ObstacleType.CAVALETTI, 0.4, 0.6)
        val issues = EquiCourseValidator.validateLayout(
            layout(listOf(obstacle), listOf(CourseRouteStep("s1", "o1", 1)))
        )
        assertTrue(issues.none { it.severity == ValidationSeverity.ERROR })
    }

    @Test
    fun exerciseRejectsNonPositiveDurationAndRepetitions() {
        val exercise = TrainingExercise(
            id = "e1",
            title = "Ćwiczenie",
            discipline = CourseDiscipline.GENERAL,
            difficulty = ExerciseDifficulty.BEGINNER,
            phases = listOf(ExercisePhase("p1", "Etap", "Instrukcja", durationMinutes = 0, repetitions = -1))
        )
        val codes = EquiCourseValidator.validateExercise(exercise).map { it.code }
        assertTrue("phase.duration" in codes)
        assertTrue("phase.repetitions" in codes)
    }
}
