# Developer Console Documentation

## Overview

The **Developer Console** is an in-game debugging and testing tool that allows developers to modify game state and trigger game events **at runtime**.  
It is intended for **development, testing, and debugging only**, and is not exposed to regular players.

The console accepts **text-based commands** following a **systematic, hierarchical naming convention** to ensure clarity, scalability, and ease of parsing.

---

## Command Structure

All commands follow this general format:
<system>.<action>.<target> [arguments]



- **system** – the game subsystem being accessed (e.g. `player`, `world`, `game`)
- **action** – what operation to perform (e.g. `set`, `add`, `remove`)
- **target** – the specific variable or entity
- **arguments** – optional values required by the command

### Example
player.set.health 100


---

## Player Commands

Commands that modify the player’s state.

### Set Player Health
player.set.health <value>
Sets the player’s health to an absolute value.

**Example**
player.set.health 100

---

### Modify Player Health
player.modify.health <value>
Adds or subtracts health from the player.

**Example**
player.modify.health -20

---

### Set Player Stamina
player.set.stamina <value>
Sets the player’s stamina to an absolute value.

**Example**
player.set.stamina 999

---

### Kill Player
player.state.kill
Immediately sets the player’s state to dead.

---

## Inventory Commands

Commands that affect the player’s inventory.

### Add Keys
Adds keys to the player’s inventory.

**Example**

inventory.add.key 1


---

### Remove Keys
inventory.remove.key <amount>
Removes keys from the player’s inventory.

**Example**

---

## Score and Time Commands

Commands related to scoring and time tracking.

### Set Score
score.set.value <value>
Sets the current score to an absolute value.

**Example**
score.set.value 5000

---

### Add Score
score.add.value <value>
Adds points to the current score.

**Example**
score.add.value 1000

---

### Set Elapsed Time
time.set.elapsed <seconds>
Sets the elapsed game time in seconds.

**Example**
time.set.elapsed 30

---

### Reset Elapsed Time
time.reset.elapsed

Resets the elapsed time to zero.

---

## Enemy and World Commands

Commands that manipulate enemies in the game world.

### Spawn Enemy
world.enemies.spawn
Spawns a new enemy at a predefined spawn location.

---

### Remove All Enemies
world.enemies.remove.all
Removes all active enemies from the level.

---

### Count Enemies
world.enemies.count
Outputs the number of currently active enemies.

---

## Game Flow Commands

Commands that control overall game state and screen transitions.

### Trigger Victory

game.state.win
Immediately transitions the game to the victory screen.

---

### Trigger Game Over
Immediately transitions the game to the victory screen.

---

### Trigger Game Over
Immediately transitions the game to the game over screen.

---

### Reload Level
game.level.reload
Reloads the current level.

---

### Pause Game
game.state.pause
Pauses the game.

---

### Resume Game
game.state.resume
Resumes the game from a paused state.

---

## Design Notes

- Commands are **hierarchical and self-descriptive**
- Parsing is done by splitting on:
    - `.` for command hierarchy
    - spaces for arguments
- All commands operate on **existing game systems**, such as:
    - `Player`
    - `GameState`
    - `ScoreManager`
    - `ScreenManager`
- No external scripting language or reflection is required

---

## Intended Use

The developer console is intended for:
- Debugging gameplay
- Testing edge cases
- Rapid iteration during development
- Demonstrating runtime state manipulation

It is **not intended for production gameplay**.

---

## Future Extensions (Optional)

The command system can be extended naturally, for example:

achievement.unlock one_breath
player.teleport 10 5
world.traps.disable

The hierarchical structure ensures future scalability without breaking existing commands.
