package com.example.domain.ai

import com.example.domain.model.BotDifficulty
import com.example.domain.model.Card
import org.junit.Assert.*
import org.junit.Test

class DynamicDifficultyTest {

    @Test
    fun `initial state is FLOW_STATE`() {
        val dda = DynamicDifficulty()
        assertEquals(DynamicDifficulty.EngagementZone.FLOW_STATE, dda.engagementZone)
        assertEquals(0, dda.winStreak)
        assertEquals(0, dda.lossStreak)
        assertEquals(0, dda.gamesPlayed)
    }

    @Test
    fun `win streak increments correctly`() {
        val dda = DynamicDifficulty()
        dda.recordResult(true)
        dda.recordResult(true)
        dda.recordResult(true)
        assertEquals(3, dda.winStreak)
        assertEquals(0, dda.lossStreak)
        assertEquals(3, dda.gamesPlayed)
    }

    @Test
    fun `loss streak increments correctly`() {
        val dda = DynamicDifficulty()
        dda.recordResult(false)
        dda.recordResult(false)
        assertEquals(0, dda.winStreak)
        assertEquals(2, dda.lossStreak)
    }

    @Test
    fun `win resets loss streak`() {
        val dda = DynamicDifficulty()
        dda.recordResult(false)
        dda.recordResult(false)
        dda.recordResult(true)
        assertEquals(1, dda.winStreak)
        assertEquals(0, dda.lossStreak)
    }

    @Test
    fun `loss resets win streak`() {
        val dda = DynamicDifficulty()
        dda.recordResult(true)
        dda.recordResult(true)
        dda.recordResult(false)
        assertEquals(0, dda.winStreak)
        assertEquals(1, dda.lossStreak)
    }

    @Test
    fun `3 losses triggers COMEBACK_MODE`() {
        val dda = DynamicDifficulty()
        dda.recordResult(false)
        dda.recordResult(false)
        dda.recordResult(false)
        assertEquals(DynamicDifficulty.EngagementZone.COMEBACK_MODE, dda.engagementZone)
    }

    @Test
    fun `3 wins triggers CHALLENGE_MODE`() {
        val dda = DynamicDifficulty()
        dda.recordResult(true)
        dda.recordResult(true)
        dda.recordResult(true)
        assertEquals(DynamicDifficulty.EngagementZone.CHALLENGE_MODE, dda.engagementZone)
    }

    @Test
    fun `getEffectiveDifficulty downgrades in COMEBACK_MODE`() {
        val dda = DynamicDifficulty()
        repeat(3) { dda.recordResult(false) }
        assertEquals(BotDifficulty.MEDIUM, dda.getEffectiveDifficulty(BotDifficulty.HARD))
        assertEquals(BotDifficulty.EASY, dda.getEffectiveDifficulty(BotDifficulty.MEDIUM))
        assertEquals(BotDifficulty.EASY, dda.getEffectiveDifficulty(BotDifficulty.EASY))
    }

    @Test
    fun `getEffectiveDifficulty upgrades in CHALLENGE_MODE`() {
        val dda = DynamicDifficulty()
        repeat(3) { dda.recordResult(true) }
        assertEquals(BotDifficulty.MEDIUM, dda.getEffectiveDifficulty(BotDifficulty.EASY))
        assertEquals(BotDifficulty.HARD, dda.getEffectiveDifficulty(BotDifficulty.MEDIUM))
        assertEquals(BotDifficulty.HARD, dda.getEffectiveDifficulty(BotDifficulty.HARD))
    }

    @Test
    fun `getEffectiveDifficulty returns chosen in FLOW_STATE`() {
        val dda = DynamicDifficulty()
        assertEquals(BotDifficulty.EASY, dda.getEffectiveDifficulty(BotDifficulty.EASY))
        assertEquals(BotDifficulty.MEDIUM, dda.getEffectiveDifficulty(BotDifficulty.MEDIUM))
        assertEquals(BotDifficulty.HARD, dda.getEffectiveDifficulty(BotDifficulty.HARD))
    }

    @Test
    fun `card bias is 0 in FLOW_STATE`() {
        val dda = DynamicDifficulty()
        assertEquals(0f, dda.getCardBias())
    }

    @Test
    fun `card bias is positive in COMEBACK_MODE`() {
        val dda = DynamicDifficulty()
        repeat(3) { dda.recordResult(false) }
        assertTrue(dda.getCardBias() > 0f)
    }

    @Test
    fun `card bias is negative in CHALLENGE_MODE`() {
        val dda = DynamicDifficulty()
        repeat(3) { dda.recordResult(true) }
        assertTrue(dda.getCardBias() < 0f)
    }

    @Test
    fun `engagement score stays in 0-1 range`() {
        val dda = DynamicDifficulty()
        repeat(20) { dda.recordResult(true) }
        assertTrue(dda.engagementScore <= 1f)

        val dda2 = DynamicDifficulty()
        repeat(20) { dda2.recordResult(false) }
        assertTrue(dda2.engagementScore >= 0f)
    }

    @Test
    fun `XP multiplier increases with games played`() {
        val dda = DynamicDifficulty()
        assertEquals(1.0f, dda.getXpMultiplier())
        repeat(5) { dda.recordResult(true) }
        assertTrue(dda.getXpMultiplier() > 1.0f)
    }

    @Test
    fun `encouragement message is null in FLOW_STATE`() {
        val dda = DynamicDifficulty()
        assertNull(dda.getEncouragementMessage())
    }

    @Test
    fun `encouragement message exists in COMEBACK_MODE`() {
        val dda = DynamicDifficulty()
        repeat(3) { dda.recordResult(false) }
        assertNotNull(dda.getEncouragementMessage())
    }
}
