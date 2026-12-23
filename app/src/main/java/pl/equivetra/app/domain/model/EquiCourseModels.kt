package pl.equivetra.app.domain.model

/**
 * Domain contracts for EquiCourse Studio. These are schemas only: no sample
 * horse, rider, obstacle or training records are created by the application.
 */
enum class ObstacleType {
    VERTICAL,
    OXER,
    TRIPLE_BAR,
    WALL,
    WATER_JUMP,
    CAVALETTI,
    GROUND_POLES,
    CONE,
    OTHER
}

enum class CourseDiscipline {
    SHOW_JUMPING,
    EVENTING,
    DRESSAGE,
    FLATWORK,
    GYMNASTICS,
    GENERAL
}

enum class ExerciseDifficulty {
    INTRODUCTORY,
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
    EXPERT
}

enum class CourseReviewState {
    DRAFT,
    NEEDS_COACH_REVIEW,
    COACH_APPROVED
}

enum class MediaKind {
    IMAGE,
    VIDEO,
    DOCUMENT
}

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
