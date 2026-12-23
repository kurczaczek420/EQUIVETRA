package pl.equivetra.app.domain.validation

import pl.equivetra.app.domain.model.CourseLayout
import pl.equivetra.app.domain.model.TrainingExercise

enum class ValidationSeverity { ERROR, WARNING }

data class ValidationIssue(
    val code: String,
    val severity: ValidationSeverity,
    val message: String
)

object EquiCourseValidator {
    fun validateLayout(layout: CourseLayout): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        if (layout.title.isBlank()) issues += error("layout.title", "Nazwa układu jest wymagana.")
        if (!layout.arena.widthMeters.isFinite() || layout.arena.widthMeters <= 0.0) {
            issues += error("arena.width", "Szerokość placu musi być dodatnia.")
        }
        if (!layout.arena.lengthMeters.isFinite() || layout.arena.lengthMeters <= 0.0) {
            issues += error("arena.length", "Długość placu musi być dodatnia.")
        }
        if (layout.obstacles.isEmpty()) {
            issues += warning("layout.empty", "Układ nie zawiera jeszcze przeszkód.")
        }
        if (layout.obstacles.map { it.id }.distinct().size != layout.obstacles.size) {
            issues += error("obstacle.duplicate_id", "Identyfikatory przeszkód muszą być unikalne.")
        }
        layout.obstacles.forEach { obstacle ->
            if (obstacle.id.isBlank()) issues += error("obstacle.empty_id", "Każda przeszkoda musi mieć identyfikator.")
            if (!obstacle.xNormalized.isFinite() || obstacle.xNormalized !in 0.0..1.0 ||
                !obstacle.yNormalized.isFinite() || obstacle.yNormalized !in 0.0..1.0
            ) {
                issues += error("obstacle.position", "Pozycja przeszkody musi mieścić się w granicach placu.")
            }
            if (obstacle.rotationDegrees !in 0..359) {
                issues += error("obstacle.rotation", "Kąt ustawienia musi mieścić się w zakresie 0–359°.")
            }
            if (obstacle.widthCm != null && obstacle.widthCm <= 0) {
                issues += error("obstacle.width", "Szerokość przeszkody musi być dodatnia.")
            }
            if (obstacle.heightCm != null && obstacle.heightCm <= 0) {
                issues += error("obstacle.height", "Wysokość przeszkody musi być dodatnia.")
            }
        }
        val obstacleIds = layout.obstacles.map { it.id }.toSet()
        if (layout.route.map { it.sequence }.distinct().size != layout.route.size) {
            issues += error("route.duplicate_sequence", "Kolejność przejazdu nie może zawierać powtórzonych numerów.")
        }
        layout.route.forEach { step ->
            if (step.sequence < 1) issues += error("route.sequence", "Numer kroku trasy musi być większy od zera.")
            if (step.obstacleId !in obstacleIds) {
                issues += error("route.unknown_obstacle", "Trasa odwołuje się do nieistniejącej przeszkody.")
            }
        }
        if (layout.route.isEmpty() && layout.obstacles.isNotEmpty()) {
            issues += warning("route.empty", "Przeszkody nie mają jeszcze zdefiniowanej kolejności przejazdu.")
        }
        if (layout.media.any { it.localUri.isBlank() || it.displayName.isBlank() }) {
            issues += error("media.reference", "Załącznik musi mieć nazwę i lokalne odwołanie do pliku.")
        }
        return issues
    }

    fun validateExercise(exercise: TrainingExercise): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        if (exercise.title.isBlank()) issues += error("exercise.title", "Nazwa ćwiczenia jest wymagana.")
        if (exercise.objectives.none { it.isNotBlank() }) {
            issues += warning("exercise.objectives", "Warto określić cel ćwiczenia.")
        }
        if (exercise.phases.isEmpty()) {
            issues += warning("exercise.phases", "Ćwiczenie nie zawiera jeszcze etapów.")
        }
        exercise.phases.forEach { phase ->
            if (phase.id.isBlank()) issues += error("phase.id", "Każdy etap musi mieć identyfikator.")
            if (phase.title.isBlank()) issues += error("phase.title", "Każdy etap musi mieć nazwę.")
            if (phase.durationMinutes != null && phase.durationMinutes <= 0) {
                issues += error("phase.duration", "Czas trwania etapu musi być dodatni.")
            }
            if (phase.repetitions != null && phase.repetitions <= 0) {
                issues += error("phase.repetitions", "Liczba powtórzeń musi być dodatnia.")
            }
            if (phase.restSeconds != null && phase.restSeconds < 0) {
                issues += error("phase.rest", "Przerwa nie może być ujemna.")
            }
        }
        return issues
    }

    private fun error(code: String, message: String) =
        ValidationIssue(code, ValidationSeverity.ERROR, message)

    private fun warning(code: String, message: String) =
        ValidationIssue(code, ValidationSeverity.WARNING, message)
}
