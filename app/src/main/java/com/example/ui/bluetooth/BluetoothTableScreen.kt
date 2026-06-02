package com.example.ui.bluetooth

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bluetooth.BluetoothConnectionState
import com.example.data.bluetooth.BluetoothGameService
import com.example.data.bluetooth.BluetoothPlayer

@SuppressLint("MissingPermission")
@Composable
fun BluetoothTableScreen(
    bluetoothService: BluetoothGameService,
    playerName: String,
    onBack: () -> Unit,
    onStartGame: (List<BluetoothPlayer>) -> Unit
) {
    val connectionState by bluetoothService.connectionState.collectAsState()
    val connectedPlayers by bluetoothService.connectedPlayers.collectAsState()
    val discoveredDevices by bluetoothService.discoveredDevices.collectAsState()
    val isHost by bluetoothService.isHost.collectAsState()

    var showHostScreen by remember { mutableStateOf(false) }
    var showJoinScreen by remember { mutableStateOf(false) }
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
                bluetoothService.disconnect()
                onBack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color(0xFFD97706))
            }
            Text("Bluetooth Table", color = Color(0xFFFDE68A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        when {
            showHostScreen -> {
                HostScreen(
                    bluetoothService = bluetoothService,
                    playerName = playerName,
                    connectedPlayers = connectedPlayers,
                    onStartGame = { onStartGame(connectedPlayers) },
                    onBack = {
                        bluetoothService.disconnect()
                        showHostScreen = false
                    }
                )
            }
            showJoinScreen -> {
                JoinScreen(
                    bluetoothService = bluetoothService,
                    discoveredDevices = discoveredDevices,
                    connectionState = connectionState,
                    connectedPlayers = connectedPlayers,
                    onBack = {
                        bluetoothService.disconnect()
                        showJoinScreen = false
                    }
                )
            }
            else -> {
                BluetoothTableLobby(
                    onHostTable = {
                        if (bluetoothService.isBluetoothEnabled()) {
                            bluetoothService.startHosting(playerName)
                            showHostScreen = true
                        } else {
                            errorMessage = "Bluetooth is not enabled"
                        }
                    },
                    onJoinTable = {
                        if (bluetoothService.isBluetoothEnabled()) {
                            bluetoothService.startDiscovery()
                            showJoinScreen = true
                        } else {
                            errorMessage = "Bluetooth is not enabled"
                        }
                    }
                )
            }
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
}

@Composable
private fun BluetoothTableLobby(
    onHostTable: () -> Unit,
    onJoinTable: () -> Unit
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
                Icons.Filled.Bluetooth,
                "Bluetooth",
                tint = Color(0xFFD97706),
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Local Multiplayer",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Play with nearby friends via Bluetooth",
            color = Color(0xFF94A3B8),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Host Table Button
        Button(
            onClick = onHostTable,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.Wifi, "Host", tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Host Table", color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Join Table Button
        OutlinedButton(
            onClick = onJoinTable,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD97706)),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.Search, "Join", tint = Color(0xFFD97706))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Join Table", color = Color(0xFFD97706), fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
                BluetoothInfoItem("📶", "No internet required")
                BluetoothInfoItem("📱", "One player hosts, others join")
                BluetoothInfoItem("🤖", "Empty seats filled with bots")
                BluetoothInfoItem("⚡", "Low latency local play")
            }
        }
    }
}

@Composable
private fun HostScreen(
    bluetoothService: BluetoothGameService,
    playerName: String,
    connectedPlayers: List<BluetoothPlayer>,
    onStartGame: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Status card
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
                Text("Hosting Table", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    bluetoothService.getLocalDeviceName(),
                    color = Color(0xFFFDE68A),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(0xFF10B981), CircleShape)
                    )
                    Text(
                        "Waiting for players...",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Connected players
        Text("Players (${connectedPlayers.size}/4)", color = Color(0xFFD97706), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { index ->
                val player = connectedPlayers.getOrNull(index)
                BluetoothSeatView(
                    seatIndex = index,
                    player = player,
                    isHost = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Start Game
            Button(
                onClick = onStartGame,
                modifier = Modifier.weight(1f),
                enabled = connectedPlayers.size >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, "Start", tint = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Start Game", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            // Add Bot
            OutlinedButton(
                onClick = {
                    // Add bot logic
                },
                modifier = Modifier.weight(1f),
                enabled = connectedPlayers.size < 4
            ) {
                Icon(Icons.Filled.Add, "Add Bot", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Bot", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Cancel button
        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Stop Hosting", color = Color(0xFFEF4444))
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun JoinScreen(
    bluetoothService: BluetoothGameService,
    discoveredDevices: List<android.bluetooth.BluetoothDevice>,
    connectionState: BluetoothConnectionState,
    connectedPlayers: List<BluetoothPlayer>,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Status
        when (connectionState) {
            BluetoothConnectionState.CONNECTING -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFFD97706),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Connecting...", color = Color.White, fontSize = 16.sp)
                    }
                }
            }
            BluetoothConnectionState.CONNECTED -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.CheckCircle, "Connected", tint = Color(0xFF10B981))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connected! Waiting for host to start...", color = Color(0xFF10B981), fontSize = 16.sp)
                    }
                }
            }
            BluetoothConnectionState.DISCONNECTED -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.Error, "Disconnected", tint = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connection lost", color = Color(0xFFEF4444), fontSize = 16.sp)
                    }
                }
            }
            else -> {}
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Discovered devices
        Text("Nearby Tables", color = Color(0xFFD97706), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (discoveredDevices.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFD97706),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Searching for tables...", color = Color(0xFF94A3B8), fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(discoveredDevices) { device ->
                    DeviceCard(
                        device = device,
                        onClick = { bluetoothService.connectToDevice(device, "Player") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cancel button
        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel", color = Color(0xFFEF4444))
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun DeviceCard(
    device: android.bluetooth.BluetoothDevice,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFD97706).copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Bluetooth,
                    "Bluetooth",
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    device.name ?: "Unknown Device",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    device.address,
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }

            Icon(
                Icons.Filled.ChevronRight,
                "Join",
                tint = Color(0xFF94A3B8)
            )
        }
    }
}

@Composable
private fun BluetoothSeatView(
    seatIndex: Int,
    player: BluetoothPlayer?,
    isHost: Boolean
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
                    }
                }

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            if (player.isConnected) Color(0xFF10B981) else Color(0xFFEF4444),
                            CircleShape
                        )
                )
            } else {
                Text(
                    "Waiting...",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BluetoothInfoItem(emoji: String, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, color = Color(0xFF94A3B8), fontSize = 13.sp)
    }
}
