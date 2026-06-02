package com.example.ui.scoreboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GamePhase
import com.example.viewmodel.GameViewModel

@Composable
fun ScoreboardScreen(
    viewModel: GameViewModel,
    onNextRound: () -> Unit,
    onBackToLobby: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val isMatchOver = state.phase == GamePhase.MATCH_OVER
    val matchResult = state.matchResult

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
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Match Over celebration
        if (isMatchOver && matchResult != null) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                if (matchResult.winnerIsHuman) "🏆 বিজয়ী!" else "😢 ম্যাচ শেষ",
                color = if (matchResult.winnerIsHuman) Color(0xFFFDE68A) else Color(0xFF94A3B8),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                if (matchResult.winnerIsHuman) "আপনি জিতেছেন!" else "${matchResult.winnerName} জিতেছে!",
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "${matchResult.totalRounds} রাউন্ড খেলা হয়েছে",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
        } else {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "রাউন্ড ${state.roundNumber} সম্পন্ন",
                color = Color(0xFFFDE68A),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Scoreboard
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("স্কোরবোর্ড", color = Color(0xFFD97706), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                // Progress bars toward 1000
                state.players.sortedByDescending { it.totalScore }.forEach { player ->
                    val isHuman = player.id == "human"
                    val progress = (player.totalScore.toFloat() / 1000f).coerceAtMost(1f)

                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                player.displayName + if (isHuman) " (আপনি)" else "",
                                color = if (isHuman) Color(0xFFD97706) else Color.White,
                                fontSize = 14.sp,
                                fontWeight = if (isHuman) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                "${player.totalScore}/1000",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(Color(0xFF0F172A), RoundedCornerShape(4.dp)),
                            color = when {
                                player.totalScore >= 1000 -> Color(0xFFFDE68A)
                                isHuman -> Color(0xFFD97706)
                                else -> Color(0xFF475569)
                            },
                            trackColor = Color(0xFF0F172A),
                        )

                        if (player.lastRoundScore > 0) {
                            Text(
                                "এই রাউন্ড: +${player.lastRoundScore}",
                                color = Color(0xFF10B981),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Round result details
        state.roundResult?.let { result ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("সেট বিজয়ী", color = Color(0xFFD97706), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    result.setWinners.forEach { winner ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "সেট ${winner.setIndex + 1}",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp
                            )
                            Text(
                                winner.winnerDescription,
                                color = Color(0xFFFDE68A),
                                fontSize = 12.sp
                            )
                            Text(
                                "${winner.winnerName} +${winner.pointsWon}",
                                color = Color(0xFF10B981),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // DDA engagement zone indicator
        if (state.engagementZone.isNotEmpty()) {
            val zoneText = when (state.engagementZone) {
                "COMEBACK_MODE" -> "💪 কামব্যাক মোড — বোনাস XP!"
                "CHALLENGE_MODE" -> "🔥 চ্যালেঞ্জ মোড — কঠিন প্রতিযোগিতা!"
                else -> "⚡ ফ্লো স্টেট — ভারসাম্যপূর্ণ খেলা"
            }
            Text(
                zoneText,
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // XP multiplier
        if (state.xpMultiplier > 1f) {
            Text(
                "✨ ${String.format("%.1f", state.xpMultiplier)}x XP বোনাস!",
                color = Color(0xFFFDE68A),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Action buttons
        if (isMatchOver) {
            Button(
                onClick = onBackToLobby,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Home, "Lobby", tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("লবিতে ফিরে যাও", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = onNextRound,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, "Next", tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("পরবর্তী রাউন্ড", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onBackToLobby,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("লবিতে ফিরে যাও", color = Color(0xFF94A3B8), fontSize = 14.sp)
            }
        }
    }
}
