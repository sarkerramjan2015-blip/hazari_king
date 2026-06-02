package com.example.data.room

import java.util.UUID

private fun generateInviteCode(): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    return (1..6).map { chars.random() }.joinToString("")
}

data class PrivateRoom(
    val roomId: String = UUID.randomUUID().toString().take(12),
    val inviteCode: String = generateInviteCode(),
    val hostId: String = "",
    val hostName: String = "Host",
    val players: List<RoomPlayer> = emptyList(),
    val maxPlayers: Int = 4,
    val status: RoomStatus = RoomStatus.WAITING,
    val createdAt: Long = System.currentTimeMillis(),
    val settings: RoomSettings = RoomSettings()
)

data class RoomPlayer(
    val id: String,
    val name: String,
    val isHost: Boolean = false,
    val isBot: Boolean = false,
    val isReady: Boolean = false,
    val seatIndex: Int = 0,
    val avatarIndex: Int = 0
)

enum class RoomStatus {
    WAITING,    // Waiting for players
    STARTING,   // Game about to start
    IN_PROGRESS,// Game in progress
    FINISHED    // Game finished
}

data class RoomSettings(
    val enableDDA: Boolean = true,
    val turnTimeSeconds: Int = 20,
    val targetScore: Int = 1000,
    val allowSpectators: Boolean = false
)

object RoomManager {

    private val activeRooms = mutableMapOf<String, PrivateRoom>()

    fun createRoom(hostId: String, hostName: String): PrivateRoom {
        val room = PrivateRoom(
            hostId = hostId,
            hostName = hostName,
            players = listOf(
                RoomPlayer(
                    id = hostId,
                    name = hostName,
                    isHost = true,
                    seatIndex = 0
                )
            )
        )
        activeRooms[room.roomId] = room
        return room
    }

    fun joinRoom(inviteCode: String, playerId: String, playerName: String): Result<PrivateRoom> {
        val room = activeRooms.values.find { it.inviteCode == inviteCode }
            ?: return Result.failure(Exception("Room not found"))

        if (room.status != RoomStatus.WAITING) {
            return Result.failure(Exception("Room is not accepting players"))
        }

        if (room.players.size >= room.maxPlayers) {
            return Result.failure(Exception("Room is full"))
        }

        if (room.players.any { it.id == playerId }) {
            return Result.failure(Exception("Already in this room"))
        }

        val nextSeat = findNextAvailableSeat(room)
        val updatedRoom = room.copy(
            players = room.players + RoomPlayer(
                id = playerId,
                name = playerName,
                seatIndex = nextSeat
            )
        )

        activeRooms[room.roomId] = updatedRoom
        return Result.success(updatedRoom)
    }

    fun leaveRoom(roomId: String, playerId: String): PrivateRoom? {
        val room = activeRooms[roomId] ?: return null

        val updatedPlayers = room.players.filter { it.id != playerId }

        if (updatedPlayers.isEmpty()) {
            activeRooms.remove(roomId)
            return null
        }

        // If host left, assign new host
        val updatedRoom = if (room.hostId == playerId) {
            val newHost = updatedPlayers.first { !it.isBot }
            room.copy(
                hostId = newHost.id,
                hostName = newHost.name,
                players = updatedPlayers.map {
                    if (it.id == newHost.id) it.copy(isHost = true) else it
                }
            )
        } else {
            room.copy(players = updatedPlayers)
        }

        activeRooms[roomId] = updatedRoom
        return updatedRoom
    }

    fun addBot(roomId: String): PrivateRoom? {
        val room = activeRooms[roomId] ?: return null

        if (room.players.size >= room.maxPlayers) return null

        val botNames = listOf("Bot Rashed", "Bot Tanvir", "Bot Nadim", "Bot Kamal")
        val existingBots = room.players.count { it.isBot }
        val botName = botNames.getOrNull(existingBots) ?: "Bot ${existingBots + 1}"
        val nextSeat = findNextAvailableSeat(room)

        val bot = RoomPlayer(
            id = "bot_${UUID.randomUUID().toString().take(8)}",
            name = botName,
            isBot = true,
            isReady = true,
            seatIndex = nextSeat
        )

        val updatedRoom = room.copy(players = room.players + bot)
        activeRooms[roomId] = updatedRoom
        return updatedRoom
    }

    fun removeBot(roomId: String): PrivateRoom? {
        val room = activeRooms[roomId] ?: return null

        val lastBot = room.players.lastOrNull { it.isBot } ?: return null
        val updatedRoom = room.copy(players = room.players.filter { it.id != lastBot.id })
        activeRooms[roomId] = updatedRoom
        return updatedRoom
    }

    fun toggleReady(roomId: String, playerId: String): PrivateRoom? {
        val room = activeRooms[roomId] ?: return null

        val updatedRoom = room.copy(
            players = room.players.map {
                if (it.id == playerId) it.copy(isReady = !it.isReady) else it
            }
        )

        activeRooms[roomId] = updatedRoom
        return updatedRoom
    }

    fun startGame(roomId: String): PrivateRoom? {
        val room = activeRooms[roomId] ?: return null

        // Check if all human players are ready
        val allReady = room.players.filter { !it.isBot }.all { it.isReady }
        if (!allReady) return null

        // Need at least 2 players total
        if (room.players.size < 2) return null

        val updatedRoom = room.copy(status = RoomStatus.STARTING)
        activeRooms[roomId] = updatedRoom
        return updatedRoom
    }

    fun getRoom(roomId: String): PrivateRoom? = activeRooms[roomId]

    fun getRoomByInviteCode(inviteCode: String): PrivateRoom? {
        return activeRooms.values.find { it.inviteCode == inviteCode }
    }

    private fun findNextAvailableSeat(room: PrivateRoom): Int {
        val takenSeats = room.players.map { it.seatIndex }.toSet()
        return (0 until room.maxPlayers).first { it !in takenSeats }
    }
}
