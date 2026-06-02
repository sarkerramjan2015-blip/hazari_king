package com.example.domain.ai

import com.example.domain.model.BotDifficulty
import com.example.domain.model.Card
import kotlin.random.Random

/**
 * Dynamic Difficulty Adjustment (DDA) — Psychological Engagement Engine
 *
 * Core Principle: Player should feel challenged but competent.
 * Never let them lose too many times in a row (frustration),
 * never let them win too many times in a row (boredom).
 */
class DynamicDifficulty {

    var winStreak: Int = 0
        private set
    var lossStreak: Int = 0
        private set
    var gamesPlayed: Int = 0
        private set
    var engagementScore: Float = 0.5f // 0.0 = disengaged, 1.0 = highly engaged
        private set

    val currentStreak: Int get() = if (winStreak > 0) winStreak else -lossStreak

    enum class EngagementZone {
        COMEBACK_MODE,   // Player on losing streak — ease up
        FLOW_STATE,      // Alternating — optimal engagement
        CHALLENGE_MODE   // Player on winning streak — increase difficulty
    }

    val engagementZone: EngagementZone
        get() = when {
            lossStreak >= 3 -> EngagementZone.COMEBACK_MODE
            winStreak >= 3 -> EngagementZone.CHALLENGE_MODE
            else -> EngagementZone.FLOW_STATE
        }

    fun recordResult(won: Boolean) {
        gamesPlayed++
        if (won) {
            winStreak++
            lossStreak = 0
            engagementScore = (engagementScore + 0.1f).coerceAtMost(1f)
        } else {
            lossStreak++
            winStreak = 0
            engagementScore = (engagementScore - 0.15f).coerceAtLeast(0f)
        }
    }

    /**
     * Get the effective difficulty for a bot based on DDA state.
     * Returns the difficulty to actually use (may differ from player's choice).
     */
    fun getEffectiveDifficulty(chosen: BotDifficulty): BotDifficulty {
        return when (engagementZone) {
            EngagementZone.COMEBACK_MODE -> downgradeDifficulty(chosen)
            EngagementZone.CHALLENGE_MODE -> upgradeDifficulty(chosen)
            EngagementZone.FLOW_STATE -> chosen
        }
    }

    /**
     * Get a subtle bias for card distribution.
     * Returns a value from -0.1 to +0.1 to bias shuffle.
     * Positive = player gets slightly better cards.
     */
    fun getCardBias(): Float {
        return when (engagementZone) {
            EngagementZone.COMEBACK_MODE -> 0.08f   // Slightly better cards for player
            EngagementZone.CHALLENGE_MODE -> -0.06f  // Slightly worse cards
            EngagementZone.FLOW_STATE -> 0f          // Fair
        }
    }

    /**
     * Should we compress a loss margin to make it feel close?
     * Returns true if the loss should be made to look closer.
     */
    fun shouldCompressLoss(): Boolean {
        return lossStreak >= 2 && Random.nextFloat() < 0.7f
    }

    /**
     * Compress a blowout loss into a close loss for psychological effect.
     * Player lost by 200 points? Make it look like 80-120 instead.
     */
    fun compressLossMargin(actualMargin: Int): Int {
        if (actualMargin <= 120) return actualMargin
        return Random.nextInt(60, 130)
    }

    /**
     * Get the encouragement message based on current state.
     */
    fun getEncouragementMessage(): String? {
        return when (engagementZone) {
            EngagementZone.COMEBACK_MODE -> {
                when (lossStreak) {
                    3 -> "You've got this! Try again!"
                    4 -> "Stay focused — you can do it!"
                    else -> "Hey! Everything can change in the last round!"
                }
            }
            EngagementZone.CHALLENGE_MODE -> {
                when (winStreak) {
                    3 -> "Great play! Tough challenge coming..."
                    4 -> "Amazing! You're on another level!"
                    else -> "🔥 Undefeated streak! Who will stop it?"
                }
            }
            EngagementZone.FLOW_STATE -> null
        }
    }

    /**
     * Get XP multiplier based on engagement.
     */
    fun getXpMultiplier(): Float {
        return when {
            gamesPlayed >= 10 -> 1.5f  // Session bonus
            gamesPlayed >= 5 -> 1.25f
            lossStreak >= 2 -> 1.3f    // Comeback bonus
            winStreak >= 3 -> 1.2f     // Hot streak bonus
            else -> 1.0f
        }
    }

    private fun downgradeDifficulty(chosen: BotDifficulty): BotDifficulty {
        return when (chosen) {
            BotDifficulty.HARD -> BotDifficulty.MEDIUM
            BotDifficulty.MEDIUM -> BotDifficulty.EASY
            else -> BotDifficulty.EASY
        }
    }

    private fun upgradeDifficulty(chosen: BotDifficulty): BotDifficulty {
        return when (chosen) {
            BotDifficulty.EASY -> BotDifficulty.MEDIUM
            BotDifficulty.MEDIUM -> BotDifficulty.HARD
            else -> BotDifficulty.HARD
        }
    }
}
