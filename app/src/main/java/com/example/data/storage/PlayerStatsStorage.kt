package com.example.data.storage

import android.content.Context
import android.content.SharedPreferences

data class PlayerStats(
    val displayName: String = "Player",
    val mmr: Int = 0,
    val rank: String = "Novice",
    val totalMatches: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val currentWinStreak: Int = 0,
    val highestWinStreak: Int = 0,
    val highestScore: Int = 0,
    val totalPoints: Long = 0,
    val coins: Long = 10000,
    val gems: Int = 50,
    val level: Int = 1,
    val xp: Int = 0,
    val avatarIndex: Int = 0,
    val gamesPlayed: Int = 0
) {
    val winRate: Float get() = if (totalMatches > 0) wins.toFloat() / totalMatches else 0f
    val xpForNextLevel: Int get() = level * 100
    val xpProgress: Float get() = xp.toFloat() / xpForNextLevel
}

class PlayerStatsStorage(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getStats(): PlayerStats {
        return PlayerStats(
            displayName = prefs.getString(KEY_DISPLAY_NAME, "Player") ?: "Player",
            mmr = prefs.getInt(KEY_MMR, 0),
            rank = prefs.getString(KEY_RANK, "Novice") ?: "Novice",
            totalMatches = prefs.getInt(KEY_TOTAL_MATCHES, 0),
            wins = prefs.getInt(KEY_WINS, 0),
            losses = prefs.getInt(KEY_LOSSES, 0),
            currentWinStreak = prefs.getInt(KEY_WIN_STREAK, 0),
            highestWinStreak = prefs.getInt(KEY_HIGHEST_WIN_STREAK, 0),
            highestScore = prefs.getInt(KEY_HIGHEST_SCORE, 0),
            totalPoints = prefs.getLong(KEY_TOTAL_POINTS, 0),
            coins = prefs.getLong(KEY_COINS, 10000),
            gems = prefs.getInt(KEY_GEMS, 50),
            level = prefs.getInt(KEY_LEVEL, 1),
            xp = prefs.getInt(KEY_XP, 0),
            avatarIndex = prefs.getInt(KEY_AVATAR, 0),
            gamesPlayed = prefs.getInt(KEY_GAMES_PLAYED, 0)
        )
    }

    fun updateStats(won: Boolean, score: Int, pointsEarned: Int) {
        val current = getStats()
        val mmrChange = calculateMMRChange(current.mmr, won)
        val xpEarned = calculateXP(won, score)
        val newXP = current.xp + xpEarned
        val (newLevel, remainingXP) = levelUpCheck(current.level, newXP)

        prefs.edit().apply {
            // Update match stats
            putInt(KEY_TOTAL_MATCHES, current.totalMatches + 1)
            putInt(KEY_GAMES_PLAYED, current.gamesPlayed + 1)
            putLong(KEY_TOTAL_POINTS, current.totalPoints + pointsEarned)

            if (won) {
                putInt(KEY_WINS, current.wins + 1)
                val newStreak = current.currentWinStreak + 1
                putInt(KEY_WIN_STREAK, newStreak)
                if (newStreak > current.highestWinStreak) {
                    putInt(KEY_HIGHEST_WIN_STREAK, newStreak)
                }
            } else {
                putInt(KEY_LOSSES, current.losses + 1)
                putInt(KEY_WIN_STREAK, 0)
            }

            // Update MMR
            val newMMR = (current.mmr + mmrChange).coerceAtLeast(0)
            putInt(KEY_MMR, newMMR)
            putString(KEY_RANK, getRankFromMMR(newMMR))

            // Update highest score
            if (score > current.highestScore) {
                putInt(KEY_HIGHEST_SCORE, score)
            }

            // Update XP and level
            putInt(KEY_XP, remainingXP)
            putInt(KEY_LEVEL, newLevel)

            // Coins reward
            val coinReward = if (won) 500 else 100
            putLong(KEY_COINS, current.coins + coinReward)

            apply()
        }
    }

    fun updateDisplayName(name: String) {
        prefs.edit().putString(KEY_DISPLAY_NAME, name).apply()
    }

    fun updateAvatar(index: Int) {
        prefs.edit().putInt(KEY_AVATAR, index).apply()
    }

    fun addCoins(amount: Long) {
        val current = prefs.getLong(KEY_COINS, 10000)
        prefs.edit().putLong(KEY_COINS, current + amount).apply()
    }

    fun addGems(amount: Int) {
        val current = prefs.getInt(KEY_GEMS, 50)
        prefs.edit().putInt(KEY_GEMS, current + amount).apply()
    }

    private fun calculateMMRChange(currentMMR: Int, won: Boolean): Int {
        // Simple ELO-like calculation
        val baseChange = 25
        return if (won) {
            when {
                currentMMR < 500 -> baseChange + 10  // Bonus for low ranks
                currentMMR < 1200 -> baseChange
                currentMMR < 2500 -> baseChange - 5
                else -> baseChange - 10
            }
        } else {
            when {
                currentMMR < 500 -> -(baseChange - 15).coerceAtLeast(5)  // Less loss for beginners
                currentMMR < 1200 -> -baseChange
                currentMMR < 2500 -> -(baseChange + 5)
                else -> -(baseChange + 10)
            }
        }
    }

    private fun calculateXP(won: Boolean, score: Int): Int {
        val baseXP = if (won) 50 else 20
        val scoreBonus = score / 100
        return baseXP + scoreBonus
    }

    private fun levelUpCheck(currentLevel: Int, totalXP: Int): Pair<Int, Int> {
        var level = currentLevel
        var xp = totalXP
        val xpForLevel = level * 100

        while (xp >= xpForLevel) {
            xp -= xpForLevel
            level++
        }

        return Pair(level, xp)
    }

    companion object {
        private const val PREFS_NAME = "hazari_king_stats"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_MMR = "mmr"
        private const val KEY_RANK = "rank"
        private const val KEY_TOTAL_MATCHES = "total_matches"
        private const val KEY_WINS = "wins"
        private const val KEY_LOSSES = "losses"
        private const val KEY_WIN_STREAK = "win_streak"
        private const val KEY_HIGHEST_WIN_STREAK = "highest_win_streak"
        private const val KEY_HIGHEST_SCORE = "highest_score"
        private const val KEY_TOTAL_POINTS = "total_points"
        private const val KEY_COINS = "coins"
        private const val KEY_GEMS = "gems"
        private const val KEY_LEVEL = "level"
        private const val KEY_XP = "xp"
        private const val KEY_AVATAR = "avatar"
        private const val KEY_GAMES_PLAYED = "games_played"

        fun getRankFromMMR(mmr: Int): String = when {
            mmr >= 5000 -> "Hazari King"
            mmr >= 2501 -> "Grandmaster"
            mmr >= 1201 -> "Master"
            mmr >= 501 -> "Card Shark"
            else -> "Novice"
        }
    }
}
