package com.example.ui.table

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Card
import com.example.domain.model.Rank
import com.example.domain.model.Suit
import com.example.game.GamePhase
import com.example.viewmodel.GameState
import com.example.viewmodel.SeatPosition
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun GameTableScreen(
    viewModel: GameViewModel,
    onNavigateToScoreboard: () -> Unit,
    onNavigateToLobby: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.phase) {
        when (state.phase) {
            GamePhase.ROUND_END -> onNavigateToScoreboard()
            GamePhase.MATCH_OVER -> onNavigateToScoreboard()
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1A3A2A), Color(0xFF0D1F17), Color(0xFF090E0B)),
                    radius = 800f
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: timer + round info
            TopGameBar(state)

            Box(modifier = Modifier.weight(1f)) {
                // Table felt with opponent views
                TableSurface(state, viewModel)
            }

            // Bottom: Player's cards and action buttons
            BottomPlayerArea(state, viewModel)
        }

        // Encouragement message overlay
        state.encouragementMessage?.let { msg ->
            EncouragementToast(msg)
        }

        // Loading overlay
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFFD97706))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("তাস বিতরণ করা হচ্ছে...", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun TopGameBar(state: GameState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.6f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Round info
        Text(
            "রাউন্ড ${state.roundNumber}",
            color = Color(0xFF94A3B8),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        // Timer
        if (state.phase == GamePhase.SORTING) {
            val timerColor = when {
                state.timerSeconds <= 5 -> Color(0xFFEF4444)
                state.timerSeconds <= 10 -> Color(0xFFF59E0B)
                else -> Color(0xFF10B981)
            }
            Box(
                modifier = Modifier
                    .background(timerColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .border(1.dp, timerColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    "⏱ ${state.timerSeconds}s",
                    color = timerColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Phase indicator
        val phaseText = when (state.phase) {
            GamePhase.DEALING -> "তাস বিতরণ..."
            GamePhase.SORTING -> "তাস সাজাও"
            GamePhase.LOCKED -> "লক হয়েছে"
            GamePhase.SHOWDOWN -> "রিভিল"
            GamePhase.SCORING -> "স্কোর গণনা"
            else -> ""
        }
        Text(phaseText, color = Color(0xFFD97706), fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TableSurface(state: GameState, viewModel: GameViewModel) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Table felt background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1B4332), Color(0xFF0D2818)),
                        radius = 600f
                    ),
                    RoundedCornerShape(32.dp)
                )
                .border(3.dp, Color(0xFF2D5A3E), RoundedCornerShape(32.dp))
        )

        // Opponent views
        state.players.filter { it.isBot }.forEach { player ->
            val modifier = when (player.seatPosition) {
                SeatPosition.LEFT -> Modifier.align(Alignment.CenterStart).padding(start = 8.dp)
                SeatPosition.TOP -> Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
                SeatPosition.RIGHT -> Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
                else -> Modifier
            }
            OpponentView(player = player, modifier = modifier)
        }

        // Center: Slots display (when showing slots during sorting)
        if (state.phase == GamePhase.SORTING || state.phase == GamePhase.LOCKED) {
            CenterSlotPreview(state, { viewModel.selectSlot(it) }, Modifier.align(Alignment.Center))
        }

        // Showdown display
        if (state.phase == GamePhase.SHOWDOWN && state.currentSetReveal >= 0) {
            ShowdownOverlay(state, Modifier.align(Alignment.Center))
        }

        // Scoring display
        if (state.phase == GamePhase.SCORING && state.roundResult != null) {
            ScoringOverlay(state, Modifier.align(Alignment.Center))
        }
    }
}

@Composable
private fun CenterSlotPreview(state: GameState, onSlotClick: (Int) -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            if (state.phase == GamePhase.LOCKED) "✅ হাত লক হয়েছে" else "তাস ৪ সেটে সাজাও (৩-৩-৩-৪)",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            state.slots.forEachIndexed { index, slot ->
                val isSelected = index == state.selectedSlotIndex
                val borderColor = when {
                    isSelected -> Color(0xFFD97706)
                    slot.size == listOf(3, 3, 3, 4)[index] -> Color(0xFF10B981)
                    else -> Color(0xFF334155)
                }
                val slotSize = if (index == 3) 4 else 3

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "সেট ${index + 1}",
                        color = if (isSelected) Color(0xFFD97706) else Color(0xFF64748B),
                        fontSize = 9.sp
                    )
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(36.dp)
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                            .border(1.5.dp, borderColor, RoundedCornerShape(6.dp))
                            .clickable { onSlotClick(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${slot.size}/$slotSize",
                            color = if (slot.size == slotSize) Color(0xFF10B981) else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Show card symbols in each slot
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            state.slots.forEach { slot ->
                Column(
                    modifier = Modifier.width(56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    slot.forEach { card ->
                        Text(
                            card.displaySymbol,
                            color = if (card.isRed) Color(0xFFEF4444) else Color.White,
                            fontSize = 8.sp,
                            lineHeight = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowdownOverlay(state: GameState, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "সেট ${state.currentSetReveal + 1} রিভিল",
            color = Color(0xFFFDE68A),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "সবার হাত দেখানো হচ্ছে...",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ScoringOverlay(state: GameState, modifier: Modifier) {
    val result = state.roundResult ?: return
    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("রাউন্ড স্কোর", color = Color(0xFFFDE68A), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        result.setWinners.forEachIndexed { i, winner ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("সেট ${i + 1}", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Text(
                    "${winner.winnerName} (+${winner.pointsWon})",
                    color = Color(0xFF10B981),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(12.dp))

        result.playerScores.toSortedMap(compareByDescending { result.playerScores[it] }).forEach { (id, score) ->
            val name = state.players.firstOrNull { it.id == id }?.displayName ?: id
            val isHuman = id == "human"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    name + if (isHuman) " (আপনি)" else "",
                    color = if (isHuman) Color(0xFFD97706) else Color.White,
                    fontSize = 14.sp,
                    fontWeight = if (isHuman) FontWeight.Bold else FontWeight.Normal
                )
                Text("+$score", color = Color(0xFF10B981), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EncouragementToast(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Card(
            modifier = Modifier
                .padding(top = 80.dp)
                .shadow(8.dp, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                message,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                color = Color(0xFFFDE68A),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BottomPlayerArea(state: GameState, viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.7f))
            .navigationBarsPadding()
            .padding(bottom = 8.dp)
    ) {
        // Action buttons (only during sorting)
        if (state.phase == GamePhase.SORTING) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Auto Arrange
                ActionButton(
                    text = "⚡ অটো সাজাও",
                    onClick = { viewModel.autoArrange() },
                    color = Color(0xFF10B981),
                    enabled = !state.isAutoArranging,
                    modifier = Modifier.weight(1f)
                )
                // Hint
                ActionButton(
                    text = "💡 ইঙ্গিত",
                    onClick = { viewModel.showHint() },
                    color = Color(0xFFF59E0B),
                    enabled = !state.isHintActive,
                    modifier = Modifier.weight(1f)
                )
                // Lock
                val allFilled = state.slots.map { it.size } == listOf(3, 3, 3, 4)
                ActionButton(
                    text = "🔒 লক করো",
                    onClick = { viewModel.lockHand() },
                    color = if (allFilled) Color(0xFFD97706) else Color(0xFF475569),
                    enabled = allFilled,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Cards
        if (state.phase == GamePhase.SORTING) {
            val unplacedCards = state.humanCards.filter { card ->
                card !in state.slots.flatMap { it }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                itemsIndexed(unplacedCards) { _, card ->
                    val isSelected = state.humanCards.indexOf(card) == state.selectedCardIndex
                    val isHinted = state.isHintActive && state.humanCards.indexOf(card) in state.hintCardIndices
                    GameCard(
                        card = card,
                        isSelected = isSelected,
                        isHinted = isHinted,
                        onClick = { viewModel.selectCard(state.humanCards.indexOf(card)) }
                    )
                }
            }
        } else if (state.phase == GamePhase.LOCKED || state.phase == GamePhase.SHOWDOWN || state.phase == GamePhase.SCORING) {
            // Show player's arranged hand
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                state.slots.forEach { slot ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        slot.forEach { card ->
                            MiniCard(card = card)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) color.copy(alpha = 0.2f) else Color(0xFF1E293B),
            disabledContainerColor = Color(0xFF1E293B)
        ),
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            color = if (enabled) color else Color(0xFF475569))
    }
}

@Composable
fun GameCard(
    card: Card,
    isSelected: Boolean,
    isHinted: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isHinted -> Color(0xFFF59E0B)
        isSelected -> Color(0xFFD97706)
        else -> Color.Transparent
    }
    val cardColor = if (card.isRed) Color(0xFFEF4444) else Color.White

    Box(
        modifier = Modifier
            .width(52.dp)
            .height(72.dp)
            .shadow(if (isSelected) 8.dp else 2.dp, RoundedCornerShape(8.dp))
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(2.5.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                card.rank.symbol,
                color = cardColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                card.suit.symbol,
                color = cardColor,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun MiniCard(card: Card) {
    val cardColor = if (card.isRed) Color(0xFFEF4444) else Color.White
    Box(
        modifier = Modifier
            .width(28.dp)
            .height(38.dp)
            .background(Color.White, RoundedCornerShape(4.dp))
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(card.rank.symbol, color = cardColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(card.suit.symbol, color = cardColor, fontSize = 9.sp)
        }
    }
}

@Composable
private fun OpponentView(player: com.example.viewmodel.PlayerUiState, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color(0xFF1E293B), CircleShape)
                .border(2.dp, if (player.isThinking) Color(0xFFF59E0B) else Color(0xFF334155), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                player.displayName.first().toString(),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(player.displayName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Text("${player.cardCount} তাস", color = Color(0xFF94A3B8), fontSize = 8.sp)
        Text("${player.totalScore} পয়েন্ট", color = Color(0xFFD97706), fontSize = 8.sp)

        if (player.isThinking) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("🤔 ভাবছে...", color = Color(0xFFF59E0B), fontSize = 8.sp)
        } else if (player.isLocked) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("✅ লক", color = Color(0xFF10B981), fontSize = 8.sp)
        }
    }
}
