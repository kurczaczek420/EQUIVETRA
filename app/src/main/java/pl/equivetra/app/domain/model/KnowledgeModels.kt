package pl.equivetra.app.domain.model

enum class HorseHealthReadiness { NOT_ASSESSED, NO_KNOWN_CONCERNS, CONCERN_REPORTED }

data class ExerciseRecommendationContext(
    val discipline: String?,
    val goals: Set<String>,
    val horseFactors: Set<String>,
    val riderFactors: Set<String>,
    val environmentFactors: Set<String>,
    val contraindications: Set<String>,
    /** User-reported screening state, never a veterinary clearance. */
    val horseHealthReadiness: HorseHealthReadiness = HorseHealthReadiness.NOT_ASSESSED
)

data class ExerciseKnowledgeRule(
    val id: String, val title: String, val domain: String, val discipline: String?,
    val goalTags: Set<String>, val horseFactors: Set<String>, val riderFactors: Set<String>,
    val environmentFactors: Set<String>, val contraindicationTags: Set<String>,
    val guidance: String, val sourceIds: Set<String>, val confidenceScore: Double, val reviewState: String
)

data class RankedExerciseGuidance(
    val rule: ExerciseKnowledgeRule, val score: Double,
    val matchedFactors: List<String>, val missingFactors: List<String>
)
