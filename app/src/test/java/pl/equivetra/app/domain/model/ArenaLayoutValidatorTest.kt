package pl.equivetra.app.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArenaLayoutValidatorTest {
    private val obstacle = ArenaObstacle("bar-1", ObstacleKind.GROUND_POLE, 0.5, 0.5, 0.0, 300, 10)
    @Test fun acceptsObstacleInsideArena() {
        assertTrue(ArenaLayoutValidator.validate(ArenaLayout("arena-1", "Plac treningowy", 2000, 4000, listOf(obstacle))).valid)
    }
    @Test fun rejectsObstacleOutsideArena() {
        assertFalse(ArenaLayoutValidator.validate(ArenaLayout("arena-1", "Plac treningowy", 2000, 4000, listOf(obstacle.copy(centerXRatio=0.01)))).valid)
    }
    @Test fun rejectsDuplicateIds() {
        assertFalse(ArenaLayoutValidator.validate(ArenaLayout("arena-1", "Plac treningowy", 2000, 4000, listOf(obstacle, obstacle))).valid)
    }
    @Test fun rejectsInvalidArenaDimensions() {
        assertFalse(ArenaLayoutValidator.validate(ArenaLayout("arena-1", "Plac", 0, 4000)).valid)
    }
}
