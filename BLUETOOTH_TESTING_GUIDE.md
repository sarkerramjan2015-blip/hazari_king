# Bluetooth Table Feature - Testing Guide & Documentation

## Overview
The Bluetooth Table feature enables local multiplayer gameplay without internet connectivity using Android's Bluetooth RFCOMM (Classic Bluetooth) for peer-to-peer communication.

## Architecture

### Components
1. **BluetoothGameService** (`data/bluetooth/BluetoothGameService.kt`)
   - Manages Bluetooth adapter and connections
   - Handles host/client modes
   - Serializes/deserializes game messages
   - Manages connected players list

2. **BluetoothTableScreen** (`ui/bluetooth/BluetoothTableScreen.kt`)
   - UI for hosting and joining tables
   - Device discovery and connection flow
   - Player list management
   - Start game controls

### Data Flow
```
Host Device                    Client Device
    |                               |
    |--- Start Hosting ------------>|
    |                               |
    |<-- Device Discovery ----------|
    |                               |
    |--- Accept Connection -------->|
    |                               |
    |<-- PlayerJoined Message ------|
    |                               |
    |--- GameStart Message -------->|
    |                               |
    |<-- HandLocked Message --------|
    |                               |
    |--- RoundResult Message ------>|
    |                               |
    |--- GameOver Message --------->|
```

## Features Implemented

### 1. Connection Flow
- **Host Mode**: Device creates a Bluetooth server socket and listens for incoming connections
- **Client Mode**: Device discovers nearby devices and connects to host
- **UUID**: Uses custom UUID `a3e3f7b0-7b1a-4e9c-9c5a-1a2b3c4d5e6f` for game identification

### 2. Join/Create Table
- **Create Table**: Host starts listening, device becomes discoverable
- **Join Table**: Client scans for nearby devices, selects host to connect
- **Auto-reconnect**: Handles connection drops gracefully

### 3. Data Sync Protocol
Messages are serialized in a simple JSON-like format:

```json
// Player joins
{"type":"join","id":"player_id","name":"Player Name"}

// Player leaves
{"type":"leave","id":"player_id"}

// Game starts
{"type":"start","seed":12345,"players":"p1,p2,p3,p4"}

// Hand locked
{"type":"lock","id":"player_id","hand":"card1,card2;card3,card4;..."}

// Round result
{"type":"result","scores":"p1:100,p2:80,p3:60,p4:40"}

// Game over
{"type":"gameover","winner":"player_id","scores":"p1:500,p2:400,..."}

// Heartbeat (keep-alive)
{"type":"heartbeat","ts":1234567890}
```

### 4. Disconnect Handling
- **Host disconnect**: All clients are notified, game ends
- **Client disconnect**: Host removes player, can replace with bot
- **Connection timeout**: 20-second wait before bot takeover
- **Graceful disconnect**: Player can leave voluntarily

### 5. Bot Integration
- Empty seats can be filled with bots
- Bots play using the same AI logic as single-player
- Bots are automatically added when players disconnect

## Testing Scenarios

### Prerequisites
- 2+ Android devices with Bluetooth enabled
- Location permission granted (required for device discovery)
- Bluetooth permission granted

### Test Case 1: Basic Connection
1. **Device A**: Tap "Bluetooth Table" → "Host Table"
2. **Device B**: Tap "Bluetooth Table" → "Join Table"
3. **Device B**: Select Device A from discovered devices
4. **Expected**: Both devices show connected status

### Test Case 2: Multiple Players
1. **Device A**: Host table
2. **Devices B, C, D**: Join table
3. **Expected**: All 4 players visible in player list

### Test Case 3: Start Game
1. Host table with 2+ players
2. All players tap "Ready"
3. Host taps "Start Game"
4. **Expected**: Game starts with cards dealt to all players

### Test Case 4: Game Play Sync
1. During game, each player arranges cards
2. Player taps "Lock" to submit hand
3. **Expected**: All players see the locked hand

### Test Case 5: Disconnect Handling
1. Start game with 3 players
2. One player turns off Bluetooth
3. **Expected**: 
   - Other players see "Player disconnected"
   - Empty seat filled with bot
   - Game continues

### Test Case 6: Host Migration
1. Host starts game
2. Host turns off Bluetooth
3. **Expected**: 
   - All players see "Host disconnected"
   - Game ends
   - Players return to lobby

### Test Case 7: Bot Fill
1. Host table with 2 players
2. Host taps "Add Bot" twice
3. **Expected**: 4 players (2 human + 2 bot) ready to play

## Known Limitations

1. **No Internet Sync**: Bluetooth only works for local multiplayer
2. **Max 4 Players**: Limited by game rules
3. **Range Limitation**: Bluetooth range ~10 meters
4. **No Background Play**: App must be in foreground
5. **Battery Drain**: Bluetooth consumes more battery than WiFi

## Permissions Required

Add to `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.BLUETOOTH" />
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-feature android:name="android.hardware.bluetooth" android:required="true" />
```

## Future Enhancements

1. **BLE Support**: Add Bluetooth Low Energy for better compatibility
2. **WiFi Direct**: Alternative P2P connection method
3. **Spectator Mode**: Allow watching games in progress
4. **Reconnection**: Auto-reconnect after temporary disconnect
5. **Voice Chat**: Local voice communication between players

## Troubleshooting

### "Bluetooth is not enabled"
- Enable Bluetooth in device settings
- Grant Bluetooth permission to app

### "No devices found"
- Ensure host device is discoverable
- Check Location services are enabled
- Move devices closer (within 10m)

### "Connection failed"
- Restart Bluetooth on both devices
- Clear Bluetooth cache
- Try pairing devices first in system settings

### "Game not syncing"
- Check all devices are still connected
- Restart game if sync issues persist
- Ensure no other Bluetooth devices interfering

## Code Examples

### Starting a Host Session
```kotlin
val bluetoothService = BluetoothGameService(context)
bluetoothService.startHosting("Player 1")
```

### Joining a Session
```kotlin
bluetoothService.startDiscovery()
// User selects device from list
bluetoothService.connectToDevice(selectedDevice, "Player 2")
```

### Sending a Game Message
```kotlin
val message = BluetoothMessage.HandLocked(
    playerId = "player_1",
    hand = listOf(
        listOf("ACE_SPADES", "KING_SPADES", "QUEEN_SPADES"),
        listOf("JACK_HEARTS", "10_HEARTS", "9_HEARTS"),
        // ...
    )
)
bluetoothService.sendMessage(message)
```

### Handling Disconnect
```kotlin
// In host mode
bluetoothService.kickPlayer(disconnectedPlayerId)

// Add bot to fill seat
val updatedRoom = RoomManager.addBot(roomId)
```
