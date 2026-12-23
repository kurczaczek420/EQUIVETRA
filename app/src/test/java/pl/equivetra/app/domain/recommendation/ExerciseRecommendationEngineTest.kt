package pl.equivetra.app.domain.recommendation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.equivetra.app.domain.model.*

class ExerciseRecommendationEngineTest {
    private val context = ExerciseRecommendationContext("JUMPING", setOf("balance"), setOf("fit"), setOf("intermediate"), emptySet(), emptySet(), HorseHealthReadiness.NO_KNOWN_CONCERNS)
    private fun rule(state: String = "VERIFIED", sources: Set<String> = setOf("bhs"), contraindications: Set<String> = emptySet()) =
        ExerciseKnowledgeRule("r1","Balance exercise","SKILL","JUMPING",setOf("balance"),setOf("fit"),setOf("intermediate"),emptySet(),contraindications,"Guidance",sources,0.9,state)

    @Test fun verifiedSourceBackedRuleIsRanked() { assertEquals(1, ExerciseRecommendationEngine.rank(listOf(rule()), context).size) }
    @Test fun contraindicationExcludesRule() { assertTrue(ExerciseRecommendationEngine.rank(listOf(rule(contraindications=setOf("lameness"))), context.copy(contraindications=setOf("lameness"))).isEmpty()) }
    @Test fun unverifiedRuleIsExcluded() { assertTrue(ExerciseRecommendationEngine.rank(listOf(rule(state="DRAFT")), context).isEmpty()) }
    @Test fun ruleWithoutSourcesIsExcluded() { assertTrue(ExerciseRecommendationEngine.rank(listOf(rule(sources=emptySet())), context).isEmpty()) }
    @Test fun missingFactorsAreReturned() {
        val result = ExerciseRecommendationEngine.rank(listOf(rule()), context.copy(horseFactors=emptySet())).single()
        assertTrue("fit" in result.missingFactors)
    }
    @Test fun unknownHealthStatusFailsClosed() {
        assertTrue(ExerciseRecommendationEngine.rank(listOf(rule()), context.copy(horseHealthReadiness=HorseHealthReadiness.NOT_ASSESSED)).isEmpty())
    }
    @Test fun reportedHealthConcernFailsClosed() {
        assertTrue(ExerciseRecommendationEngine.rank(listOf(rule()), context.copy(horseHealthReadiness=HorseHealthReadiness.CONCERN_REPORTED)).isEmpty())
    }
}
