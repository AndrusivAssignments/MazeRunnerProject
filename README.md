# Maze Runner

A feature-rich exploration and survival game built with [LibGDX](https://libgdx.com/). Navigate through intricate mazes, battle enemies, manage your inventory, and uncover the story or test your endurance in Endless Mode.

## Features

*   **Story Mode**: Progress through levels, uncover the narrative, and reach the end.
*   **Endless Mode**: Survive as long as possible in procedurally generated levels.
*   **Inventory System**: Collect resources like Apples, Teddies, Letters, and Codes.
*   **Skill Tree**: Gain XP and upgrade your character's abilities (Vision, Speed, Invincibility).
*   **Dynamic Atmosphere**: Adaptive music system and fog of war shaders.
*   **Developer Console**: Robust runtime debugging tools.

## Getting Started

### Prerequisites

*   **Java 17** or higher
*   Git

### Installation

1.  Clone the repository:
    ```bash
    git clone <repository-url>
    cd fopws2526projectfop-malatang
    ```

### Running the Game

To launch the desktop version, run the following command in the project root:

```bash
./gradlew desktop:run
```

> **Note for macOS users:** The project is configured to automatically use the `-XstartOnFirstThread` JVM argument required for LWJGL3 applications on macOS.

## Controls

| Action            | Key(s)       | Description                                 |
|:------------------|:-------------|:--------------------------------------------|
| **Move**          | `Arrow Keys` | Up, Down, Left, Right                       |
| **Sprint**        | `Left Shift` | Consumes Stamina                            |
| **Attack**        | `Space`      | Melee attack in facing direction            |
| **Eat**           | `E`          | The Player eats an Apple and reduces Stress |
| **Invincibility** | `Y`          | Activate Invincibility Skill (if unlocked)  |
| **Console**       | `Ctrl + C`   | Open/Close Developer Console (Cmd+C on Mac) |

## Game Mechanics

Beyond simple maze navigation, the game features several RPG-lite mechanics:

### 1. Stress System (Health)
*   **Concept**: Instead of traditional health, you manage **Stress**.
*   **Mechanic**: Stress starts at 0 and caps at 100. Taking damage from enemies or traps increases stress. Reaching 100 results in Game Over.
*   **Recovery**: Eat **Apples** (via Inventory) or collect **Mushrooms** (Powerups) to reduce stress.

### 2. Stamina
*   **Usage**: Required for sprinting (`Shift`).
*   **Regeneration**: Regenerates automatically after a short delay when not sprinting. Managing this is key for escaping enemies.

### 3. Skill Tree & Progression
*   **XP**: Earn XP by collecting items and defeating enemies.
*   **Upgrades**: Spend XP in the Skill Tree screen to unlock:
    *   **Vision**: Increases the radius of the light in the Fog of War.
    *   **Speed**: Permanently increases movement speed.
    *   **Invincibility**: Unlocks the ability to become immune to damage for a short duration (Press `Y`).

### 4. Fog of War
*   The game uses a shader-based lighting system. Areas outside your vision radius are shrouded in darkness, hiding enemies and traps. Upgrade your **Vision** skill to see further.

## Architecture & Class Hierarchy

The project follows a standard LibGDX architecture, separating core logic from platform-specific code.

### High-Level Structure
*   **`MazeRunnerGame`**: The main ApplicationListener. It manages the `ScreenManager`, `SkillManager`, and global assets (Music, Skin).
*   **`ScreenManager`**: Handles transitions between different game states (Menu, Game, Inventory, Skills).
*   **`GameScreen`**: The core gameplay loop. It manages the `Player`, `Map` rendering, and Entity updates.
*   **`GameObject`**: The base class for all entities in the game world.

### Class Diagram

```mermaid
classDiagram
    class Game {
        +create()
        +render()
    }
    class MazeRunnerGame {
        -ScreenManager screenManager
        -SkillManager skillManager
        -AchievementManager achievementManager
        +create()
        +render()
    }
    Game <|-- MazeRunnerGame

    class Screen {
        +show()
        +render(delta)
    }
    class BaseScreen {
        #Stage stage
        #Skin skin
    }
    Screen <|-- BaseScreen
    BaseScreen <|-- GameScreen
    BaseScreen <|-- MenuScreen
    BaseScreen <|-- SkillTreeScreen

    class GameObject {
        #Vector2 position
        #Rectangle bounds
        +update(delta)
        +draw(batch)
    }
    class Player {
        -float currentStamina
        -int stress
        -InventoryItem[] inventory
        +update(delta)
        +attack()
        +activateInvincibility()
    }
    class Enemy {
        +update(delta)
        +takeHit()
    }
    class Collectible {
        -Type type
    }
    
    GameObject <|-- Player
    GameObject <|-- Enemy
    GameObject <|-- Collectible
    Enemy <|-- SpiderEnemy
    Enemy <|-- GhostEnemy

    MazeRunnerGame --> ScreenManager
    MazeRunnerGame --> SkillManager
    GameScreen --> Player
    GameScreen --> "0..*" Enemy
```

## Developer Console Documentation

The Developer Console allows for runtime manipulation of the game state.

**To open/close:** Press `Ctrl + C` (or `Cmd + C`).

### Core Commands

| Command | Description | Example |
| :--- | :--- | :--- |
| `help` | List available commands | `help` |
| `player.set.health <val>` | Set health (inverse of stress) | `player.set.health 100` |
| `player.set.stress <val>` | Set stress level directly | `player.set.stress 50` |
| `game.state.win` | Trigger Victory | `game.state.win` |
| `game.fog.toggle` | Toggle Fog of War | `game.fog.toggle` |
| `inventory.add.key <val>` | Add keys to inventory | `inventory.add.key 1` |
| `score.add.value <val>` | Add score points | `score.add.value 500` |

### Credits
*   **Framework**: LibGDX
*   **Assets**: Inspired by Stardew Valley and other open-source assets.
