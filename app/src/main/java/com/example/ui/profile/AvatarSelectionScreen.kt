package com.example.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AvatarOption(
    val icon: ImageVector,
    val name: String,
    val backgroundColor: Color
)

val avatarOptions = listOf(
    AvatarOption(Icons.Filled.Person, "Default", Color(0xFF334155)),
    AvatarOption(Icons.Filled.EmojiEmotions, "Happy", Color(0xFFF59E0B)),
    AvatarOption(Icons.Filled.Star, "Star", Color(0xFFD97706)),
    AvatarOption(Icons.Filled.LocalFireDepartment, "Fire", Color(0xFFEF4444)),
    AvatarOption(Icons.Filled.Bolt, "Lightning", Color(0xFF3B82F6)),
    AvatarOption(Icons.Filled.Casino, "Dice", Color(0xFF8B5CF6)),
    AvatarOption(Icons.Filled.CardGiftcard, "Gift", Color(0xFFEC4899)),
    AvatarOption(Icons.Filled.EmojiEvents, "Trophy", Color(0xFFFCD34D)),
    AvatarOption(Icons.Filled.ThumbUp, "Cool", Color(0xFF10B981)),
    AvatarOption(Icons.Filled.Psychology, "Brain", Color(0xFF6366F1)),
    AvatarOption(Icons.Filled.SportsEsports, "Gamer", Color(0xFF14B8A6)),
    AvatarOption(Icons.Filled.AutoAwesome, "Magic", Color(0xFFF97316))
)

@Composable
fun AvatarSelectionScreen(
    currentAvatarIndex: Int,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit
) {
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
            Text("Choose Avatar", color = Color(0xFFFDE68A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Select your avatar",
            color = Color(0xFF94A3B8),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Avatar grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(avatarOptions) { index, avatar ->
                val isSelected = index == currentAvatarIndex
                AvatarItem(
                    avatar = avatar,
                    isSelected = isSelected,
                    onClick = { onSelect(index) }
                )
            }
        }
    }
}

@Composable
private fun AvatarItem(
    avatar: AvatarOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Color(0xFFD97706) else Color.Transparent

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(avatar.backgroundColor, CircleShape)
                .border(3.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                avatar.icon,
                avatar.name,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            avatar.name,
            color = if (isSelected) Color(0xFFD97706) else Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun getAvatarIcon(index: Int): ImageVector {
    return avatarOptions.getOrNull(index)?.icon ?: Icons.Filled.Person
}

@Composable
fun getAvatarColor(index: Int): Color {
    return avatarOptions.getOrNull(index)?.backgroundColor ?: Color(0xFF334155)
}
