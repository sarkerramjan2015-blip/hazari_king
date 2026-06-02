package com.example.data.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

data class BluetoothPlayer(
    val device: BluetoothDevice?,
    val name: String,
    val id: String,
    val isConnected: Boolean = true,
    val isHost: Boolean = false
)

enum class BluetoothConnectionState {
    IDLE,
    LISTENING,      // Host waiting for connections
    CONNECTING,     // Client connecting to host
    CONNECTED,      // Connected to a game
    DISCONNECTED    // Connection lost
}

sealed class BluetoothMessage {
    data class PlayerJoined(val playerId: String, val playerName: String) : BluetoothMessage()
    data class PlayerLeft(val playerId: String) : BluetoothMessage()
    data class GameStart(val seed: Long, val players: List<String>) : BluetoothMessage()
    data class HandLocked(val playerId: String, val hand: List<List<String>>) : BluetoothMessage()
    data class RoundResult(val scores: Map<String, Int>) : BluetoothMessage()
    data class GameOver(val winnerId: String, val scores: Map<String, Int>) : BluetoothMessage()
    data class ChatMessage(val playerId: String, val message: String) : BluetoothMessage()
    data class Heartbeat(val timestamp: Long) : BluetoothMessage()
    data class Error(val message: String) : BluetoothMessage()
}

class BluetoothGameService(private val context: Context) {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter

    private val _connectionState = MutableStateFlow(BluetoothConnectionState.IDLE)
    val connectionState: StateFlow<BluetoothConnectionState> = _connectionState.asStateFlow()

    private val _connectedPlayers = MutableStateFlow<List<BluetoothPlayer>>(emptyList())
    val connectedPlayers: StateFlow<List<BluetoothPlayer>> = _connectedPlayers.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<BluetoothDevice>> = _discoveredDevices.asStateFlow()

    private val _messages = MutableStateFlow<BluetoothMessage?>(null)
    val messages: StateFlow<BluetoothMessage?> = _messages.asStateFlow()

    private var serverSocket: BluetoothServerSocket? = null
    private var clientSocket: BluetoothSocket? = null
    private val connectedSockets = mutableListOf<BluetoothSocket>()
    private var listenThread: Thread? = null
    private var connectThread: Thread? = null
    private var connectedThread: ConnectedThread? = null

    private val _isHost = MutableStateFlow(false)
    val isHost: StateFlow<Boolean> = _isHost.asStateFlow()

    companion object {
        private val APP_UUID = UUID.fromString("a3e3f7b0-7b1a-4e9c-9c5a-1a2b3c4d5e6f")
        private const val APP_NAME = "HazariKing"
    }

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun startHosting(playerName: String): Boolean {
        if (!isBluetoothEnabled()) return false

        _isHost.value = true
        _connectionState.value = BluetoothConnectionState.LISTENING

        listenThread = Thread {
            try {
                serverSocket = bluetoothAdapter?.listenUsingRfcommWithServiceRecord(APP_NAME, APP_UUID)

                while (_connectionState.value == BluetoothConnectionState.LISTENING) {
                    val socket = serverSocket?.accept()
                    socket?.let {
                        connectedSockets.add(it)
                        val deviceName = it.remoteDevice.name ?: "Unknown"
                        val playerId = it.remoteDevice.address

                        val player = BluetoothPlayer(
                            device = it.remoteDevice,
                            name = deviceName,
                            id = playerId,
                            isHost = false
                        )

                        _connectedPlayers.value = _connectedPlayers.value + player

                        // Start listening for messages from this player
                        startListening(it, playerId)

                        // Notify about new player
                        broadcastMessage(
                            BluetoothMessage.PlayerJoined(playerId, deviceName)
                        )
                    }
                }
            } catch (e: IOException) {
                if (_connectionState.value == BluetoothConnectionState.LISTENING) {
                    _connectionState.value = BluetoothConnectionState.DISCONNECTED
                }
            }
        }
        listenThread?.start()

        return true
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery(): Boolean {
        if (!isBluetoothEnabled()) return false

        _discoveredDevices.value = emptyList()

        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: android.content.Intent) {
                when (intent.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }
                        device?.let {
                            if (!_discoveredDevices.value.contains(it)) {
                                _discoveredDevices.value = _discoveredDevices.value + it
                            }
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        // Discovery finished
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        context.registerReceiver(receiver, filter)

        bluetoothAdapter?.startDiscovery()
        return true
    }

    @SuppressLint("MissingPermission")
    fun stopDiscovery() {
        bluetoothAdapter?.cancelDiscovery()
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(device: BluetoothDevice, playerName: String): Boolean {
        if (!isBluetoothEnabled()) return false

        _isHost.value = false
        _connectionState.value = BluetoothConnectionState.CONNECTING

        connectThread = Thread {
            try {
                bluetoothAdapter?.cancelDiscovery()
                val socket = device.createRfcommSocketToServiceRecord(APP_UUID)
                socket.connect()

                clientSocket = socket
                _connectionState.value = BluetoothConnectionState.CONNECTED

                val player = BluetoothPlayer(
                    device = device,
                    name = device.name ?: "Host",
                    id = device.address,
                    isHost = true
                )
                _connectedPlayers.value = listOf(player)

                // Send join message
                sendMessage(BluetoothMessage.PlayerJoined(device.address, playerName))

                // Start listening for messages
                startListening(socket, device.address)

            } catch (e: IOException) {
                _connectionState.value = BluetoothConnectionState.DISCONNECTED
            }
        }
        connectThread?.start()

        return true
    }

    private fun startListening(socket: BluetoothSocket, playerId: String) {
        connectedThread = ConnectedThread(socket, playerId)
        connectedThread?.start()
    }

    fun sendMessage(message: BluetoothMessage) {
        val data = serializeMessage(message)
        if (_isHost.value) {
            // Broadcast to all connected clients
            connectedSockets.forEach { socket ->
                try {
                    socket.outputStream.write(data)
                    socket.outputStream.flush()
                } catch (e: IOException) {
                    // Handle send error
                }
            }
        } else {
            // Send to host
            clientSocket?.let {
                try {
                    it.outputStream.write(data)
                    it.outputStream.flush()
                } catch (e: IOException) {
                    // Handle send error
                }
            }
        }
    }

    private fun broadcastMessage(message: BluetoothMessage) {
        val data = serializeMessage(message)
        connectedSockets.forEach { socket ->
            try {
                socket.outputStream.write(data)
                socket.outputStream.flush()
            } catch (e: IOException) {
                // Handle send error
            }
        }
    }

    fun disconnect() {
        try {
            serverSocket?.close()
            clientSocket?.close()
            connectedSockets.forEach { it.close() }
            connectedSockets.clear()
            listenThread?.interrupt()
            connectThread?.interrupt()
            connectedThread?.cancel()
        } catch (e: IOException) {
            // Ignore close errors
        }

        _connectionState.value = BluetoothConnectionState.DISCONNECTED
        _connectedPlayers.value = emptyList()
        _isHost.value = false
    }

    fun kickPlayer(playerId: String) {
        if (!_isHost.value) return

        val socket = connectedSockets.find { it.remoteDevice.address == playerId }
        socket?.let {
            try {
                it.close()
                connectedSockets.remove(it)
                _connectedPlayers.value = _connectedPlayers.value.filter { p -> p.id != playerId }
                broadcastMessage(BluetoothMessage.PlayerLeft(playerId))
            } catch (e: IOException) {
                // Handle error
            }
        }
    }

    private inner class ConnectedThread(
        private val socket: BluetoothSocket,
        private val playerId: String
    ) : Thread() {

        private val inputStream: InputStream = socket.inputStream
        private val outputStream: OutputStream = socket.outputStream
        private val buffer = ByteArray(4096)

        override fun run() {
            while (_connectionState.value == BluetoothConnectionState.CONNECTED ||
                   _connectionState.value == BluetoothConnectionState.LISTENING) {
                try {
                    val bytes = inputStream.read(buffer)
                    if (bytes > 0) {
                        val message = deserializeMessage(buffer, bytes)
                        message?.let {
                            _messages.value = it
                            handleIncomingMessage(it, playerId)
                        }
                    }
                } catch (e: IOException) {
                    handleDisconnect(playerId)
                    break
                }
            }
        }

        fun write(data: ByteArray) {
            try {
                outputStream.write(data)
                outputStream.flush()
            } catch (e: IOException) {
                // Handle write error
            }
        }

        fun cancel() {
            try {
                socket.close()
            } catch (e: IOException) {
                // Ignore
            }
        }
    }

    private fun handleIncomingMessage(message: BluetoothMessage, senderId: String) {
        when (message) {
            is BluetoothMessage.PlayerJoined -> {
                if (_isHost.value) {
                    // Add player to list
                    val player = BluetoothPlayer(
                        device = null,
                        name = message.playerName,
                        id = message.playerId,
                        isHost = false
                    )
                    _connectedPlayers.value = _connectedPlayers.value + player
                }
            }
            is BluetoothMessage.PlayerLeft -> {
                _connectedPlayers.value = _connectedPlayers.value.filter { it.id != message.playerId }
            }
            is BluetoothMessage.Heartbeat -> {
                // Respond with heartbeat
                sendMessage(BluetoothMessage.Heartbeat(System.currentTimeMillis()))
            }
            else -> {
                // Other messages are handled by the game
            }
        }
    }

    private fun handleDisconnect(playerId: String) {
        if (_isHost.value) {
            // Host: remove disconnected player
            _connectedPlayers.value = _connectedPlayers.value.filter { it.id != playerId }
            connectedSockets.removeAll { it.remoteDevice.address == playerId }
            broadcastMessage(BluetoothMessage.PlayerLeft(playerId))
        } else {
            // Client: disconnected from host
            _connectionState.value = BluetoothConnectionState.DISCONNECTED
            _connectedPlayers.value = emptyList()
        }
    }

    private fun serializeMessage(message: BluetoothMessage): ByteArray {
        // Simple JSON-like serialization
        val json = when (message) {
            is BluetoothMessage.PlayerJoined -> """{"type":"join","id":"${message.playerId}","name":"${message.playerName}"}"""
            is BluetoothMessage.PlayerLeft -> """{"type":"leave","id":"${message.playerId}"}"""
            is BluetoothMessage.GameStart -> """{"type":"start","seed":${message.seed},"players":"${message.players.joinToString(",")}"}"""
            is BluetoothMessage.HandLocked -> """{"type":"lock","id":"${message.playerId}","hand":"${serializeHand(message.hand)}"}"""
            is BluetoothMessage.RoundResult -> """{"type":"result","scores":"${serializeScores(message.scores)}"}"""
            is BluetoothMessage.GameOver -> """{"type":"gameover","winner":"${message.winnerId}","scores":"${serializeScores(message.scores)}"}"""
            is BluetoothMessage.ChatMessage -> """{"type":"chat","id":"${message.playerId}","msg":"${message.message}"}"""
            is BluetoothMessage.Heartbeat -> """{"type":"heartbeat","ts":${message.timestamp}}"""
            is BluetoothMessage.Error -> """{"type":"error","msg":"${message.message}"}"""
        }
        return json.toByteArray()
    }

    private fun deserializeMessage(data: ByteArray, length: Int): BluetoothMessage? {
        val json = String(data, 0, length)
        return try {
            val type = json.substringAfter("\"type\":\"").substringBefore("\"")
            when (type) {
                "join" -> BluetoothMessage.PlayerJoined(
                    json.substringAfter("\"id\":\"").substringBefore("\""),
                    json.substringAfter("\"name\":\"").substringBefore("\"")
                )
                "leave" -> BluetoothMessage.PlayerLeft(
                    json.substringAfter("\"id\":\"").substringBefore("\"")
                )
                "start" -> BluetoothMessage.GameStart(
                    json.substringAfter("\"seed\":").substringBefore(",").toLong(),
                    json.substringAfter("\"players\":\"").substringBefore("\"").split(",")
                )
                "lock" -> BluetoothMessage.HandLocked(
                    json.substringAfter("\"id\":\"").substringBefore("\""),
                    deserializeHand(json.substringAfter("\"hand\":\"").substringBefore("\""))
                )
                "result" -> BluetoothMessage.RoundResult(
                    deserializeScores(json.substringAfter("\"scores\":\"").substringBefore("\""))
                )
                "gameover" -> BluetoothMessage.GameOver(
                    json.substringAfter("\"winner\":\"").substringBefore("\""),
                    deserializeScores(json.substringAfter("\"scores\":\"").substringBefore("\""))
                )
                "chat" -> BluetoothMessage.ChatMessage(
                    json.substringAfter("\"id\":\"").substringBefore("\""),
                    json.substringAfter("\"msg\":\"").substringBefore("\"")
                )
                "heartbeat" -> BluetoothMessage.Heartbeat(
                    json.substringAfter("\"ts\":").substringBefore("}").toLong()
                )
                "error" -> BluetoothMessage.Error(
                    json.substringAfter("\"msg\":\"").substringBefore("\"")
                )
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun serializeHand(hand: List<List<String>>): String {
        return hand.joinToString(";") { set -> set.joinToString(",") }
    }

    private fun deserializeHand(handStr: String): List<List<String>> {
        return handStr.split(";").map { set -> set.split(",") }
    }

    private fun serializeScores(scores: Map<String, Int>): String {
        return scores.entries.joinToString(",") { "${it.key}:${it.value}" }
    }

    private fun deserializeScores(scoresStr: String): Map<String, Int> {
        return scoresStr.split(",").associate {
            val (key, value) = it.split(":")
            key to value.toInt()
        }
    }

    fun getLocalDeviceName(): String {
        @SuppressLint("MissingPermission")
        val name = bluetoothAdapter?.name
        return name ?: "Unknown Device"
    }

    @SuppressLint("MissingPermission")
    fun makeDiscoverable(durationSeconds: Int = 300): Intent {
        val discoverableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, durationSeconds)
        }
        return discoverableIntent
    }
}
