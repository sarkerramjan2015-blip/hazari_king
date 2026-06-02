package com.example.ui.arena

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.domain.model.BotDifficulty

@Composable
fun ArenaSetupScreen(
    onStartGame: (BotDifficulty, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(BotDifficulty.MEDIUM) }
    var playerName by remember { mutableStateOf("Player") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B0D11), Color(0xFF0F172A), Color(0xFF0B0D11))
                )
            )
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
            Text("Bot Arena", color = Color(0xFFFDE68A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Player Name
        Text("আপনার নাম", color = Color(0xFF94A3B8), fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = playerName,
            onValueChange = { playerName = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFD97706),
                unfocusedBorderColor = Color(0xFF334155),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Difficulty Selection
        Text("কঠিনতা নির্বাচন", color = Color(0xFF94A3B8), fontSize = 14.sp)
        Spacer(modifier = Modifier.height(12.dp))

        DifficultyCard(
            difficulty = BotDifficulty.EASY,
            title = "সোজা বট (Easy)",
            subtitle = "নতুনদের জন্য — বট সহজে সেট বানায়",
            emoji = "😊",
            isSelected = selectedDifficulty == BotDifficulty.EASY,
            onClick = { selectedDifficulty = BotDifficulty.EASY }
        )
        Spacer(modifier = Modifier.height(10.dp))
        DifficultyCard(
            difficulty = BotDifficulty.MEDIUM,
            title = "মাঝারি বট (Medium)",
            subtitle = "চ্যালেঞ্জিং — বট ভালো কম্বিনেশন খোঁজে",
            emoji = "🎯",
            isSelected = selectedDifficulty == BotDifficulty.MEDIUM,
            onClick = { selectedDifficulty = BotDifficulty.MEDIUM }
        )
        Spacer(modifier = Modifier.height(10.dp))
        DifficultyCard(
            difficulty = BotDifficulty.HARD,
            title = "কঠিন বট (Hard)",
            subtitle = "প্রো লেভেল — বট সবচেয়ে ভালো সেট বানায়",
            emoji = "🔥",
            isSelected = selectedDifficulty == BotDifficulty.HARD,
            onClick = { selectedDifficulty = BotDifficulty.HARD }
        )

        Spacer(modifier = Modifier.weight(1f))

        // Info text
        Text(
            "💡 অ্যাডাপ্টিভ মোড চালু আছে — গেম আপনার স্কিল অনুযায়ী অটো-অ্যাডজাস্ট হবে",
            color = Color(0xFF64748B),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Start Button
        Button(
            onClick = { onStartGame(selectedDifficulty, playerName.ifBlank { "Player" }) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.PlayArrow, "Start", tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("গেম শুরু করো", color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DifficultyCard(
    difficulty: BotDifficulty,
    title: String,
    subtitle: String,
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Color(0xFFD97706) else Color(0xFF1E293B)
    val bgColor = if (isSelected) Color(0xFF1E293B) else Color(0xFF0F172A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(bgColor, RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 28.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color(0xFF94A3B8), fontSize = 12.sp)
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color(0xFFD97706), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
