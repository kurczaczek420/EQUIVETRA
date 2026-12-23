package pl.equivetra.app.domain.model

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Domain contracts for EquiCourse Studio. Schemas only: no sample user records.
 */
enum class ObstacleType {
    VERTICAL, OXER, TRIPLE_BAR, WALL, WATER_JUMP, CAVALETTI, GROUND_POLES, CONE, OTHER
}
enum class CourseDiscipline { SHOW_JUMPING, EVENTING, DRESSAGE, FLATWORK, GYMNASTICS, GENERAL }
enum class ExerciseDifficulty { INTRODUCTORY, BEGINNER, INTERMEDIATE, ADVANCED, EXPERT }
enum class CourseReviewState { DRAFT, NEEDS_COACH_REVIEW, COACH_APPROVED }
enum class MediaKind { IMAGE, VIDEO, DOCUMENT }

data class ArenaSpec(
    val widthMeters: Double,
    val lengthMeters: Double,
    val surfaceLabel: String? = null,
    val setupNotes: String? = null
)

data class ObstaclePlacement(
    val id: String,
    val type: ObstacleType,
    val xNormalized: Double,
    val yNormalized: Double,
    val rotationDegrees: Int = 0,
    val label: String? = null,
    val widthCm: Int? = null,
    val heightCm: Int? = null,
    val notes: String? = null
)

data class CourseRouteStep(
    val id: String,
    val obstacleId: String,
    val sequence: Int,
    val approachNote: String? = null
)

data class ExercisePhase(
    val id: String,
    val title: String,
    val instruction: String,
    val durationMinutes: Int? = null,
    val repetitions: Int? = null,
    val restSeconds: Int? = null,
    val completionCriteria: String? = null
)

data class TrainingExercise(
    val id: String,
    val title: String,
    val discipline: CourseDiscipline,
    val difficulty: ExerciseDifficulty,
    val objectives: List<String> = emptyList(),
    val requiredEquipment: List<String> = emptyList(),
    val phases: List<ExercisePhase> = emptyList(),
    val coachNotes: String? = null,
    val reviewState: CourseReviewState = CourseReviewState.DRAFT
)

data class MediaAttachment(
    val id: String,
    val kind: MediaKind,
    val displayName: String,
    /** App-managed content URI; never a public URL by default. */
    val localUri: String,
    val description: String? = null,
    val addedAtEpochMillis: Long
)

data class CourseLayout(
    val id: String,
    val title: String,
    val arena: ArenaSpec,
    val obstacles: List<ObstaclePlacement> = emptyList(),
    val route: List<CourseRouteStep> = emptyList(),
    val media: List<MediaAttachment> = emptyList(),
    val reviewState: CourseReviewState = CourseReviewState.DRAFT,
    val sourceLayoutId: String? = null
)

/** Metric arena geometry. Obstacle centers use normalized coordinates (0..1). */
data class ArenaLayout(
    val id: String,
    val name: String,
    val widthCm: Int,
    val lengthCm: Int,
    val obstacles: List<ArenaObstacle> = emptyList()
)

enum class ObstacleKind {
    GROUND_POLE, CAVALETTI, CROSS_RAIL, VERTICAL, OXER, COMBINATION,
    DRESSAGE_MARKER, CONE, OTHER
}

data class ArenaObstacle(
    val id: String,
    val kind: ObstacleKind,
    val centerXRatio: Double,
    val centerYRatio: Double,
    val rotationDegrees: Double,
    val widthCm: Int,
    val depthCm: Int,
    val heightCm: Int? = null,
    val label: String = ""
)

data class ArenaLayoutValidation(val valid: Boolean, val errors: List<String>)

object ArenaLayoutValidator {
    fun validate(layout: ArenaLayout): ArenaLayoutValidation {
        val errors = mutableListOf<String>()
        if (layout.id.isBlank()) errors += "Brak identyfikatora planu."
        if (layout.name.isBlank()) errors += "Brak nazwy planu."
        if (layout.widthCm <= 0 || layout.lengthCm <= 0) errors += "Wymiary placu muszą być dodatnie."
        if (layout.widthCm <= 0 || layout.lengthCm <= 0) return ArenaLayoutValidation(false, errors)
        if (layout.obstacles.map { it.id }.toSet().size != layout.obstacles.size) {
            errors += "Identyfikatory elementów muszą być unikalne."
        }
        layout.obstacles.forEachIndexed { index, obstacle ->
            val prefix = "Element " + (index + 1) + ": "
            if (obstacle.id.isBlank()) errors += prefix + "brak identyfikatora."
            if (obstacle.centerXRatio !in 0.0..1.0 || obstacle.centerYRatio !in 0.0..1.0) {
                errors += prefix + "pozycja musi mieścić się w granicach placu."
            }
            if (!obstacle.rotationDegrees.isFinite() || obstacle.rotationDegrees !in 0.0..360.0) {
                errors += prefix + "kąt obrotu musi mieścić się w zakresie 0–360°."
            }
            if (obstacle.widthCm <= 0 || obstacle.depthCm <= 0) {
                errors += prefix + "wymiary muszą być dodatnie."
            }
            if (obstacle.heightCm != null && obstacle.heightCm < 0) {
                errors += prefix + "wysokość nie może być ujemna."
            }
            if (obstacle.widthCm > 0 && obstacle.depthCm > 0 && obstacle.rotationDegrees.isFinite()) {
                val radians = Math.toRadians(obstacle.rotationDegrees)
                val halfWidth = (abs(cos(radians)) * obstacle.widthCm + abs(sin(radians)) * obstacle.depthCm) / 2.0
                val halfDepth = (abs(sin(radians)) * obstacle.widthCm + abs(cos(radians)) * obstacle.depthCm) / 2.0
                val x = obstacle.centerXRatio * layout.widthCm
                val y = obstacle.centerYRatio * layout.lengthCm
                if (x - halfWidth < 0 || x + halfWidth > layout.widthCm ||
                    y - halfDepth < 0 || y + halfDepth > layout.lengthCm
                ) errors += prefix + "element wykracza poza granice placu."
            }
        }
        return ArenaLayoutValidation(errors.isEmpty(), errors)
    }
}
