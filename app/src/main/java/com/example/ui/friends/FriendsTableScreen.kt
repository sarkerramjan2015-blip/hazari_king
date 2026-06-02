package com.example.ui.friends

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.room.PrivateRoom
import com.example.data.room.RoomManager
import com.example.data.room.RoomPlayer
import com.example.data.room.RoomStatus

@Composable
fun FriendsTableScreen(
    currentPlayerId: String,
    currentPlayerName: String,
    onBack: () -> Unit,
    onStartGame: (PrivateRoom) -> Unit
) {
    var currentRoom by remember { mutableStateOf<PrivateRoom?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            IconButton(onClick = {
                currentRoom?.let { room ->
                    RoomManager.leaveRoom(room.roomId, currentPlayerId)
                }
                onBack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color(0xFFD97706))
            }
            Text("Friends Table", color = Color(0xFFFDE68A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (currentRoom == null) {
            // Show create/join options
            FriendsTableLobby(
                onCreateRoom = { showCreateDialog = true },
                onJoinRoom = { showJoinDialog = true }
            )
        } else {
            // Show room
            RoomView(
                room = currentRoom!!,
                currentPlayerId = currentPlayerId,
                onAddBot = {
                    currentRoom = RoomManager.addBot(currentRoom!!.roomId)
                },
                onRemoveBot = {
                    currentRoom = RoomManager.removeBot(currentRoom!!.roomId)
                },
                onToggleReady = {
                    currentRoom = RoomManager.toggleReady(currentRoom!!.roomId, currentPlayerId)
                },
                onStartGame = {
                    val room = RoomManager.startGame(currentRoom!!.roomId)
                    if (room != null) {
                        currentRoom = room
                        onStartGame(room)
                    } else {
                        errorMessage = "All players must be ready"
                    }
                },
                onLeaveRoom = {
                    RoomManager.leaveRoom(currentRoom!!.roomId, currentPlayerId)
                    currentRoom = null
                }
            )
        }

        // Error message
        errorMessage?.let { msg ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, "Error", tint = Color(0xFFEF4444))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(msg, color = Color(0xFFEF4444), fontSize = 14.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { errorMessage = null }) {
                        Icon(Icons.Filled.Close, "Dismiss", tint = Color(0xFFEF4444))
                    }
                }
            }
        }
    }

    // Create Room Dialog
    if (showCreateDialog) {
        CreateRoomDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = {
                val room = RoomManager.createRoom(currentPlayerId, currentPlayerName)
                currentRoom = room
                showCreateDialog = false
            }
        )
    }

    // Join Room Dialog
    if (showJoinDialog) {
        JoinRoomDialog(
            onDismiss = { showJoinDialog = false },
            onJoin = { code ->
                val result = RoomManager.joinRoom(code, currentPlayerId, currentPlayerName)
                result.fold(
                    onSuccess = { room ->
                        currentRoom = room
                        showJoinDialog = false
                        errorMessage = null
                    },
                    onFailure = { error ->
                        errorMessage = error.message
                    }
                )
            }
        )
    }
}

@Composable
private fun FriendsTableLobby(
    onCreateRoom: () -> Unit,
    onJoinRoom: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(Color(0xFF1E293B), CircleShape)
                .border(3.dp, Color(0xFFD97706), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.People,
                "Friends",
                tint = Color(0xFFD97706),
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Play with Friends",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Create a private room or join an existing one",
            color = Color(0xFF94A3B8),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Create Room Button
        Button(
            onClick = onCreateRoom,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.Add, "Create", tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Room", color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Join Room Button
        OutlinedButton(
            onClick = onJoinRoom,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD97706)),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.Login, "Join", tint = Color(0xFFD97706))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Join Room", color = Color(0xFFD97706), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Info card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("How it works", color = Color(0xFFD97706), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                InfoItem("🎮", "Create a room and invite friends with the code")
                InfoItem("🤖", "Fill empty seats with bots if needed")
                InfoItem("🃏", "Play Hazari with your own rules!")
            }
        }
    }
}

@Composable
private fun RoomView(
    room: PrivateRoom,
    currentPlayerId: String,
    onAddBot: () -> Unit,
    onRemoveBot: () -> Unit,
    onToggleReady: () -> Unit,
    onStartGame: () -> Unit,
    onLeaveRoom: () -> Unit
) {
    val isHost = room.hostId == currentPlayerId
    val currentPlayer = room.players.find { it.id == currentPlayerId }
    val isReady = currentPlayer?.isReady ?: false

    Column(modifier = Modifier.fillMaxWidth()) {
        // Invite code card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Invite Code", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    room.inviteCode,
                    color = Color(0xFFFDE68A),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 8.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Share this code with friends",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Players list
        Text("Players (${room.players.size}/${room.maxPlayers})", color = Color(0xFFD97706), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(room.maxPlayers) { seatIndex ->
                val player = room.players.find { it.seatIndex == seatIndex }
                SeatView(
                    seatIndex = seatIndex,
                    player = player,
                    isHost = isHost,
                    onAddBot = onAddBot
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Host controls
        if (isHost) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Host Controls", color = Color(0xFFD97706), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Add Bot
                        OutlinedButton(
                            onClick = onAddBot,
                            modifier = Modifier.weight(1f),
                            enabled = room.players.size < room.maxPlayers
                        ) {
                            Icon(Icons.Filled.Add, "Add Bot", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Bot", fontSize = 12.sp)
                        }

                        // Remove Bot
                        OutlinedButton(
                            onClick = onRemoveBot,
                            modifier = Modifier.weight(1f),
                            enabled = room.players.any { it.isBot }
                        ) {
                            Icon(Icons.Filled.Remove, "Remove Bot", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove Bot", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Ready button
            Button(
                onClick = onToggleReady,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isReady) Color(0xFF10B981) else Color(0xFF334155)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    if (isReady) Icons.Filled.Check else Icons.Filled.RadioButtonUnchecked,
                    "Ready",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isReady) "Ready" else "Ready Up", color = Color.White)
            }

            // Start Game (host only)
            if (isHost) {
                val canStart = room.players.size >= 2 && room.players.filter { !it.isBot }.all { it.isReady }
                Button(
                    onClick = onStartGame,
                    modifier = Modifier.weight(1f),
                    enabled = canStart,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, "Start", tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Start Game", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Leave button
        TextButton(
            onClick = onLeaveRoom,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Leave Room", color = Color(0xFFEF4444))
        }
    }
}

@Composable
private fun SeatView(
    seatIndex: Int,
    player: RoomPlayer?,
    isHost: Boolean,
    onAddBot: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (player != null) Color(0xFF1E293B) else Color(0xFF0F172A)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Seat number
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        if (player != null) Color(0xFFD97706).copy(alpha = 0.2f) else Color(0xFF1E293B),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${seatIndex + 1}",
                    color = if (player != null) Color(0xFFD97706) else Color(0xFF64748B),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (player != null) {
                // Player info
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            player.name,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (player.isHost) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Badge(containerColor = Color(0xFFFCD34D), contentColor = Color.Black) {
                                Text("HOST", fontSize = 8.sp)
                            }
                        }
                        if (player.isBot) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Badge(containerColor = Color(0xFF6366F1), contentColor = Color.White) {
                                Text("BOT", fontSize = 8.sp)
                            }
                        }
                    }
                }

                // Ready status
                if (player.isReady) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        "Ready",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        Icons.Filled.RadioButtonUnchecked,
                        "Not Ready",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                // Empty seat
                Text(
                    "Empty Seat",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )

                // Add bot button (host only)
                if (isHost) {
                    IconButton(onClick = onAddBot) {
                        Icon(
                            Icons.Filled.Add,
                            "Add Bot",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoItem(emoji: String, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, color = Color(0xFF94A3B8), fontSize = 13.sp)
    }
}

@Composable
private fun CreateRoomDialog(
    onDismiss: () -> Unit,
    onCreate: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E293B),
        title = {
            Text("Create Private Room", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                "Create a room and invite your friends to play together!",
                color = Color(0xFF94A3B8)
            )
        },
        confirmButton = {
            Button(
                onClick = onCreate,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
            ) {
                Text("Create", color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF94A3B8))
            }
        }
    )
}

@Composable
private fun JoinRoomDialog(
    onDismiss: () -> Unit,
    onJoin: (String) -> Unit
) {
    var inviteCode by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E293B),
        title = {
            Text("Join Room", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                Text(
                    "Enter the invite code from your friend",
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = inviteCode,
                    onValueChange = { inviteCode = it.uppercase() },
                    label = { Text("Invite Code") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD97706),
                        unfocusedBorderColor = Color(0xFF334155)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onJoin(inviteCode) },
                enabled = inviteCode.length == 6,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
            ) {
                Text("Join", color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF94A3B8))
            }
        }
    )
}
