package com.example.ui.lobby

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HazariLobbyScreen(
    modifier: Modifier = Modifier,
    onBotArenaClick: () -> Unit = {},
    onTournamentClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onBluetoothClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onShopClick: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopProfileBar(onProfileClick = onProfileClick)

        HeroAndModesSection(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            onBotArenaClick = onBotArenaClick,
            onTournamentClick = onTournamentClick,
            onFriendsClick = onFriendsClick,
            onBluetoothClick = onBluetoothClick
        )

        BottomNavigationBar(onProfileClick = onProfileClick, onShopClick = onShopClick)
    }
}

@Composable
private fun TopProfileBar(onProfileClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding()
            .clickable(onClick = onProfileClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .border(2.dp, Color(0xFFD97706), CircleShape)
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFF334155)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, "Avatar", tint = Color.LightGray)
                    }
                }
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = 4.dp)
                        .background(Color(0xFFD97706), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("LV. 1", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
            }
            Column {
                Text("Player", color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("NOVICE", color = Color(0xFFD97706), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .background(Color(0xFF0F172A).copy(alpha = 0.8f), CircleShape)
                    .border(1.dp, Color(0xFF1E293B), CircleShape)
                    .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Color(0xFFD97706), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
                Text("10K", color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0xFF0F172A), CircleShape)
                    .border(1.dp, Color(0xFF1E293B), CircleShape)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Settings, "Settings", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun HeroAndModesSection(
    modifier: Modifier = Modifier,
    onBotArenaClick: () -> Unit,
    onTournamentClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onBluetoothClick: () -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Logo
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(bottom = 24.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("HAZARI", color = Color(0xFFFCD34D), fontSize = 48.sp, fontWeight = FontWeight.Black, lineHeight = 48.sp)
                Text("KING", color = Color(0xFFD97706), fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.offset(y = (-8).dp))
                Text("The Royal Arena", color = Color(0xFFD97706).copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }

        // Daily reward teaser
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("🎁", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Daily Bonus: Collect 100 coins!", color = Color(0xFFFDE68A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Mode cards
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Play Now — Primary action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF1E293B), Color(0xFF2D1F0E))),
                        RoundedCornerShape(24.dp)
                    )
                    .border(2.dp, Color(0xFFD97706), RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onBotArenaClick)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFF59E0B), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, "Arena", tint = Color.Black, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Play Now", color = Color(0xFFFDE68A), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Offline Practice • Easy/Medium/Hard", color = Color(0xFFD97706), fontSize = 11.sp)
                }
                Text("▶", color = Color(0xFFD97706), fontSize = 20.sp)
            }

            // Grand Tournament
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onTournamentClick)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Star, "Tournament", tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Grand Tournament", color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Online Real-time • Coming Soon", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .background(Color(0xFF334155), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("SOON", color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Friends Table
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onFriendsClick)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, "Friends", tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Friends Table", color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Private Room • Coming Soon", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
                Icon(Icons.Filled.PlayArrow, "Go", tint = Color(0xFF475569))
            }

            // Bluetooth Table
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onBluetoothClick)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Bluetooth, "Bluetooth", tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bluetooth Table", color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Local Multiplayer • No Internet", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
                Icon(Icons.Filled.PlayArrow, "Go", tint = Color(0xFF475569))
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(onProfileClick: () -> Unit = {}, onShopClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF05070A))
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem("Home", Icons.Filled.Home, isSelected = true)
        BottomNavItem("Shop", Icons.Filled.ShoppingCart, isSelected = false, onClick = onShopClick)
        BottomNavItem("Rank", Icons.Filled.Star, isSelected = false)
        BottomNavItem("Event", Icons.Filled.Email, isSelected = false)
        BottomNavItem("Profile", Icons.Filled.Person, isSelected = false, onClick = onProfileClick)
    }
}

@Composable
private fun BottomNavItem(label: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit = {}) {
    val color = if (isSelected) Color(0xFFD97706) else Color(0xFF64748B)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(icon, label, tint = color, modifier = Modifier.size(24.dp))
        Text(label, color = color, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}
