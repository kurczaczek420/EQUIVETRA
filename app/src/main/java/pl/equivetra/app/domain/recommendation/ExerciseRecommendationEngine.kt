package pl.equivetra.app.domain.recommendation

import pl.equivetra.app.domain.model.ExerciseKnowledgeRule
import pl.equivetra.app.domain.model.ExerciseRecommendationContext
import pl.equivetra.app.domain.model.HorseHealthReadiness
import pl.equivetra.app.domain.model.RankedExerciseGuidance

/** Transparent relevance ranking; never a safety score or professional approval. */
object ExerciseRecommendationEngine {
    fun rank(rules: List<ExerciseKnowledgeRule>, context: ExerciseRecommendationContext): List<RankedExerciseGuidance> {
        // Fail closed: unknown health status is not evidence that exercise is safe.
        // A user report of no known concerns is not veterinary clearance.
        if (context.horseHealthReadiness != HorseHealthReadiness.NO_KNOWN_CONCERNS) return emptyList()
        return rules.asSequence()
            .filter { it.reviewState == "VERIFIED" && it.sourceIds.isNotEmpty() && it.confidenceScore in 0.0..1.0 }
            .filter { it.discipline == null || context.discipline == null || it.discipline.equals(context.discipline, true) }
            .filter { it.contraindicationTags.intersect(context.contraindications).isEmpty() }
            .map { rule ->
                val matched = buildList {
                    addAll(rule.goalTags.intersect(context.goals).map { "cel:$it" })
                    addAll(rule.horseFactors.intersect(context.horseFactors).map { "koń:$it" })
                    addAll(rule.riderFactors.intersect(context.riderFactors).map { "jeździec:$it" })
                    addAll(rule.environmentFactors.intersect(context.environmentFactors).map { "warunki:$it" })
                }
                val required = rule.horseFactors + rule.riderFactors + rule.environmentFactors
                val known = context.horseFactors + context.riderFactors + context.environmentFactors
                val missing = required - known
                val coverage = matched.size.toDouble() / (rule.goalTags.size + required.size).coerceAtLeast(1)
                val completeness = 1.0 - missing.size.toDouble() / required.size.coerceAtLeast(1)
                val score = (0.65 * coverage.coerceIn(0.0, 1.0) + 0.35 * completeness.coerceIn(0.0, 1.0)) * rule.confidenceScore
                RankedExerciseGuidance(rule, score, matched, missing.sorted())
            }
            .sortedByDescending { it.score }
            .toList()
    }
}
