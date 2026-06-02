package com.example.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.storage.PlayerStats
import com.example.data.storage.PlayerStatsStorage

@Composable
fun ProfileScreen(
    stats: PlayerStats,
    onBack: () -> Unit,
    onEditProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B0D11), Color(0xFF0F172A), Color(0xFF0B0D11))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color(0xFFD97706))
            }
            Text("Profile", color = Color(0xFFFDE68A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onEditProfile) {
                Icon(Icons.Filled.Edit, "Edit", tint = Color(0xFF94A3B8))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Avatar and name section
        ProfileHeader(stats)

        Spacer(modifier = Modifier.height(24.dp))

        // Rank and MMR section
        RankSection(stats)

        Spacer(modifier = Modifier.height(16.dp))

        // XP Progress
        XPProgressBar(stats)

        Spacer(modifier = Modifier.height(24.dp))

        // Stats grid
        StatsGrid(stats)

        Spacer(modifier = Modifier.height(24.dp))

        // Achievements section
        AchievementsSection(stats)

        Spacer(modifier = Modifier.height(24.dp))

        // Match History
        MatchHistorySection(stats)
    }
}

@Composable
private fun ProfileHeader(stats: PlayerStats) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(0xFF1E293B), CircleShape)
                .border(3.dp, Color(0xFFD97706), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Person,
                "Avatar",
                tint = Color(0xFFD97706),
                modifier = Modifier.size(48.dp)
            )
            // Level badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(Color(0xFFD97706), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "LV ${stats.level}",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Name
        Text(
            stats.displayName,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        // Rank title
        Text(
            stats.rank,
            color = Color(0xFFD97706),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun RankSection(stats: PlayerStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Competitive Rating",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "${stats.mmr}",
                color = Color(0xFFFDE68A),
                fontSize = 48.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "MMR",
                color = Color(0xFFD97706),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Rank progress
            val nextRank = getNextRank(stats.mmr)
            val progress = getRankProgress(stats.mmr)

            if (nextRank != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stats.rank, color = Color(0xFFD97706), fontSize = 12.sp)
                    Text(nextRank, color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color(0xFFD97706),
                    trackColor = Color(0xFF0F172A)
                )
            }
        }
    }
}

@Composable
private fun XPProgressBar(stats: PlayerStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Level ${stats.level}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("${stats.xp}/${stats.xpForNextLevel} XP", color = Color(0xFF94A3B8), fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { stats.xpProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = Color(0xFF10B981),
                trackColor = Color(0xFF0F172A)
            )
        }
    }
}

@Composable
private fun StatsGrid(stats: PlayerStats) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("Matches", "${stats.totalMatches}", Icons.Filled.Star, Modifier.weight(1f))
            StatCard("Wins", "${stats.wins}", Icons.Filled.ThumbUp, Modifier.weight(1f))
            StatCard("Win Rate", "${String.format("%.1f", stats.winRate * 100)}%", Icons.Filled.TrendingUp, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("Best Streak", "${stats.highestWinStreak}", Icons.Filled.LocalFireDepartment, Modifier.weight(1f))
            StatCard("High Score", "${stats.highestScore}", Icons.Filled.EmojiEvents, Modifier.weight(1f))
            StatCard("Total Pts", "${stats.totalPoints}", Icons.Filled.Score, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, label, tint = Color(0xFFD97706), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color(0xFF94A3B8), fontSize = 10.sp)
        }
    }
}

@Composable
private fun AchievementsSection(stats: PlayerStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Achievements",
                color = Color(0xFFD97706),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            val achievements = getAchievements(stats)
            achievements.forEach { achievement ->
                AchievementItem(achievement)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AchievementItem(achievement: Achievement) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (achievement.unlocked) Color(0xFFD97706).copy(alpha = 0.2f) else Color(0xFF0F172A),
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(achievement.emoji, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                achievement.name,
                color = if (achievement.unlocked) Color.White else Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                achievement.description,
                color = Color(0xFF64748B),
                fontSize = 11.sp
            )
        }
        if (achievement.unlocked) {
            Icon(
                Icons.Filled.CheckCircle,
                "Unlocked",
                tint = Color(0xFF10B981),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MatchHistorySection(stats: PlayerStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Match History",
                color = Color(0xFFD97706),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (stats.totalMatches == 0) {
                Text(
                    "No matches played yet. Start playing to see your history!",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Summary stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HistoryStatItem("Played", "${stats.totalMatches}")
                    HistoryStatItem("Won", "${stats.wins}")
                    HistoryStatItem("Lost", "${stats.losses}")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Win/Loss bar
                val winRatio = if (stats.totalMatches > 0) stats.wins.toFloat() / stats.totalMatches else 0f
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(winRatio)
                            .fillMaxHeight()
                            .background(Color(0xFF10B981), RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f - winRatio)
                            .fillMaxHeight()
                            .background(Color(0xFFEF4444), RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color(0xFF94A3B8), fontSize = 12.sp)
    }
}

// Helper functions
private fun getNextRank(mmr: Int): String? = when {
    mmr < 501 -> "Card Shark"
    mmr < 1201 -> "Master"
    mmr < 2501 -> "Grandmaster"
    mmr < 5001 -> "Hazari King"
    else -> null
}

private fun getRankProgress(mmr: Int): Float = when {
    mmr < 501 -> mmr.toFloat() / 501f
    mmr < 1201 -> (mmr - 501).toFloat() / 700f
    mmr < 2501 -> (mmr - 1201).toFloat() / 1300f
    mmr < 5001 -> (mmr - 2501).toFloat() / 2500f
    else -> 1f
}

data class Achievement(
    val name: String,
    val description: String,
    val emoji: String,
    val unlocked: Boolean
)

private fun getAchievements(stats: PlayerStats): List<Achievement> {
    return listOf(
        Achievement("First Win", "Win your first match", "🏆", stats.wins >= 1),
        Achievement("Getting Started", "Play 10 matches", "🎮", stats.totalMatches >= 10),
        Achievement("Winning Streak", "Win 3 matches in a row", "🔥", stats.highestWinStreak >= 3),
        Achievement("Unstoppable", "Win 5 matches in a row", "⚡", stats.highestWinStreak >= 5),
        Achievement("Century", "Score 100+ points in a match", "💯", stats.highestScore >= 100),
        Achievement("High Roller", "Score 200+ points in a match", "🎯", stats.highestScore >= 200),
        Achievement("Card Shark", "Reach Card Shark rank", "🦈", stats.mmr >= 501),
        Achievement("Master Player", "Reach Master rank", "👑", stats.mmr >= 1201),
        Achievement("Veteran", "Play 50 matches", "⭐", stats.totalMatches >= 50),
        Achievement("Rich Player", "Accumulate 50,000 coins", "💰", stats.coins >= 50000)
    )
}
