# HantedGridV1

## 1. Assignment Description

This project was created for an AP Computer Science A final project. The original assignment idea was to build a 2D grid-based simulation world with intelligent agents. This final version goes beyond the basic requirement by turning the simulation into a playable Java Swing survival-horror game.

The game demonstrates major AP CSA concepts, including:

- Classes and objects
- Encapsulation
- 2D arrays / grid-based maps
- ArrayLists and object management
- Inheritance and polymorphism through an abstract `Agent` superclass
- `Player` and `Ghost` subclasses that extend `Agent`
- Three additional ghost agent subclasses with different behaviors and costumes:
  - `SoundGhost` for Floor 1, drawn as a Cthulhu-inspired sound monster
  - `PatrolGhost` for Floor 2, drawn as a Western demon-style patrol ghost
  - `AggressiveGhost` for Floor 3, drawn as a Chinese female ghost-inspired final hunter
- Polymorphism: the game stores/uses ghosts through the `Ghost`/`Agent` type while each subclass changes behavior and appearance
- `ArrayList<Agent>` to manage the living agents in the current floor
- Loops and conditionals
- Keyboard and mouse input
- Collision detection
- Game states such as menu, instructions, gameplay, pause, win, and lose
- Sound-based AI behavior
- Resource collection and inventory logic

## 2. Game Background / Story

The game takes place inside a poisoned hospital. A dangerous toxic chemical exploded inside the building, spreading poison through the hospital floors. Some people inside the hospital were changed into ghost-like creatures that now hunt by sound.

The player begins at the front entrance of the first floor. The goal is to move through the hospital, collect keys, survive the ghosts, and reach the third floor. On the third floor, the player must find the **Antibody Antidote**, activate the electrical switch to restore elevator power, and escape through the elevator.

The longer the player stays inside the hospital, the higher the Toxic Level becomes. If the Toxic Level reaches the maximum, the player fails to escape.

## 3. Game Objective

Main objective:

1. Start on Floor 1.
2. Collect the required keys to unlock stairwell doors.
3. Reach Floor 3.
4. Find the Antibody Antidote.
5. Unlock and enter the Electrical Switch Room.
6. Pull the electrical switch to restore elevator power.
7. Reach the elevator and escape.

## 4. Game Controls

| Key / Input | Function |
|---|---|
| `W` | Move up |
| `A` | Move left |
| `S` | Move down |
| `D` | Move right |
| Hold `SHIFT` | Silent walk / slower movement with quieter footsteps |
| `F` | Throw a Sonar Device in the direction the player is facing |
| `R` | Restart after winning or losing |
| Mouse click | Click menu, pause, and instruction buttons |

## 5. Gameplay Systems

### Ghost AI

The ghost does not rely on eyesight. It hunts by listening to sound.

- Normal walking creates louder footsteps.
- Silent walking is slower but quieter.
- Sonar Devices create a loud sound that can distract the ghost.
- When the ghost hears sound, it investigates the sound location.
- If the ghost gets a close sound lock, it becomes more dangerous.
- After enough time passes, Stage 2 begins globally, making ghosts more aggressive.

### Player Health

The player starts with 5 HP. If the ghost attacks, the player loses health. If HP reaches 0, the player loses.

### Toxic Level

The Toxic Level slowly increases while the player remains inside the hospital. If the Toxic Level reaches 5, the player loses. Green antidote resources can reduce the Toxic Level.

### Resources

| Resource | Function |
|---|---|
| Healing Potion | Restores HP, up to a maximum of 5 |
| Antidote / Green Potion | Reduces Toxic Level |
| Adrenaline Potion | Temporarily increases player speed |
| Sonar Device | Stored in the backpack and thrown with `F` to distract the ghost |
| Colored Keys | Used to unlock stairwell doors and special rooms |
| Antibody Antidote | Required for final escape |

### Flashlight

The player has a directional flashlight. It points in the direction the player is facing. The flashlight can flicker randomly to increase horror atmosphere.

### Hospital Floors

The game has three hospital floors. Each floor has its own layout, decorations, resources, and ghost. Only the ghost on the current floor is active.

The ghost type changes by floor:

Stage 2 is a global hospital event. Once Stage 2 begins, it applies to the active ghost on every floor. The game keeps this visible by changing the ghost's state colors and adding purple/red danger accents, while each ghost still keeps its own costume style.


| Floor | Agent Type | Behavior | Costume Style |
|---|---|---|---|
| 1F | `SoundGhost` | Standard sound-hunting ghost that teaches the basic AI system | Cthulhu-inspired sound monster with tentacles and multiple eyes |
| 2F | `PatrolGhost` | Patrols hospital areas more deliberately when it has not heard the player | Western demon-style ghost with horns, claws, and shadow wings |
| 3F | `AggressiveGhost` | Faster final-floor ghost with stronger close hearing and pursuit | Chinese female ghost-inspired final hunter with long hair and white robe |

## 6. How to Run the Game

This project uses standard Java Swing and Java2D. No external game engine is required.

### Requirements

You need a Java JDK installed, not just a Java runtime.

Check by running:

```bash
java -version
javac -version
```

If both commands show version numbers, you should be ready to run the game.

### Mac Instructions

1. Download and unzip the project folder.
2. Open Terminal.
3. Go into the project folder:

```bash
cd HantedGridV1
```

4. Compile the Java files:

```bash
javac *.java
```

5. Run the game:

```bash
java GameRunner
```

### Windows Instructions

1. Download and unzip the project folder.
2. Open Command Prompt or PowerShell.
3. Use `cd` to enter the project folder.
4. Compile:

```bash
javac *.java
```

5. Run:

```bash
java GameRunner
```

### Chromebook / Linux Instructions

The game may work on Chromebook only if Linux mode is enabled and a Java JDK is installed.

In Linux terminal:

```bash
cd HantedGridV1
javac *.java
java GameRunner
```

### GitHub Codespaces Note

GitHub Codespaces can compile the code, but it usually cannot open the game window because this is a Java Swing GUI game. It is better to run the game locally on Mac, Windows, or Linux.

## 7. Project File Structure

Important files:

| File / Folder | Purpose |
|---|---|
| `GameRunner.java` | Starts the game window |
| `Agent.java` | Abstract superclass for intelligent agents |
| `GamePanel.java` | Main game loop, drawing, UI, input, and gameplay control |
| `World.java` | Stores map/floor data and tile logic |
| `Player.java` | Player/Survivor agent; extends `Agent` and stores position, health, toxic level, inventory, and status |
| `Ghost.java` | Sound-hunting ghost agent; extends `Agent` and controls ghost movement and sound-based AI |
| `SoundManager.java` | Loads and plays sound effects and BGM |
| `SonarDevice.java` | Controls thrown sonar behavior |
| `Footstep.java` | Represents sound sources from footsteps |
| `FloatingText.java` | Creates pop-up visual text effects |
| `sounds/` | Sound effects |
| `bgm/` | Menu and gameplay background music |

## 8. Notes for Grading / Presentation

This project is more than a basic console simulation. It includes a full graphical Java window, menu system, sound effects, BGM, multiple floors, horror visual effects, resource management, and an intelligent ghost agent that reacts to sound.

The main “agentic” part of the project is the ghost. The ghost senses sound, remembers sound locations, investigates, changes speed based on danger level, reacts to sonar distractions, and becomes more aggressive in Stage 2.

## 9. AP CSA Requirement Checklist

| Core Requirement | How This Project Meets It |
|---|---|
| Working `World` class using a 2D grid | `World.java` stores three hospital floors as 2D grid maps and controls tile collision, doors, stairs, items, and floor transitions. |
| `Agent` abstract superclass | `Agent.java` is an abstract superclass for intelligent agents. |
| At least two different `Agent` subclasses | `Player.java` and `Ghost.java` both extend `Agent`. The player is the survivor agent; the ghost is the sound-hunting enemy agent. |
| Unique agent behaviors | The player moves, collects resources, uses sonar, unlocks doors, and escapes. The ghost listens for footsteps/sonar, investigates sound, chases, attacks, and changes behavior in Stage 2. |
| `ArrayList` to manage living agents | `GamePanel.java` uses `ArrayList<Agent> livingAgents` to store the current floor's living agents. |
| Simulation runs for multiple turns | The game runs through a real-time timer loop, updating movement, ghost decisions, toxic level, sounds, items, and screen drawing many times per second. |
| Clear grid display showing agent positions | The game displays the grid graphically through Java Swing/Java2D with the player, ghost, rooms, resources, walls, and decorations shown on screen. |
| Creative features / polish | Menus, story intro, multiple floors, flashlight, BGM, sound effects, resources, toxic level, sonar distractions, flickering lights, pixel-art UI, and final escape sequence. |

## 10. Planning Worksheet Summary

### World Design

| Task | Details | Completed |
|---|---|---|
| World Size | Three hospital floors, each stored as a large 2D grid map | Yes |
| World Features | Walls, rooms, doors, locked stairwells, keys, potions, sonar devices, antidotes, elevator, electrical switch, flickering lights, bloodstains, hospital decorations, and ghosts | Yes |
| Simulation Length | Real-time simulation until the player escapes, is caught by a ghost, or reaches maximum Toxic Level | Yes |

### Agent Designs

| Agent | Name / Type | Symbol / Visual | Main Behavior |
|---|---|---|---|
| Agent 1 | Player / Survivor Agent | Player pixel sprite | Controlled by keyboard input; explores the hospital, collects resources, unlocks doors, uses sonar devices, manages HP/Toxic Level, and tries to escape. |
| Agent 2 | Ghost / Sound-Hunting Agent | Ghost pixel sprite | Acts autonomously; listens for footsteps and sonar, investigates sound locations, chases the player when close, attacks, and becomes stronger in Stage 2. |

### Project Checklist

| Task | Completed |
|---|---|
| `World.java` is complete and working | Yes |
| `Agent.java` is complete | Yes |
| Agent 1 subclass completed | Yes, `Player extends Agent` |
| Agent 2 subclass completed | Yes, `Ghost extends Agent` |
| Simulation runs successfully | Yes |
| Creative features / polish added | Yes |
| Reflection completed | See section below |

## 11. Reflection

This project started from the idea of a 2D grid-based simulation with intelligent agents, but I expanded it into a playable survival horror game. I used a 2D grid to represent the hospital floors and created an object-oriented structure with classes such as `World`, `Agent`, `Player`, `Ghost`, `SoundManager`, `Footstep`, and `SonarDevice`. The most important agent is the ghost, which makes decisions based on sound instead of simple random movement. It can hear footsteps, investigate sound locations, react to sonar devices, and become more aggressive during Stage 2.

A major AP CSA concept in this project is inheritance. `Agent` is an abstract superclass, while `Player` and `Ghost` are subclasses with different responsibilities. The project also uses encapsulation through private fields and public methods, 2D arrays for maps, ArrayLists for game objects and living agents, loops for continuous updates, and conditionals for movement, collision, item collection, locked doors, HP, toxic level, and win/lose conditions.

The most challenging part was balancing the ghost AI so it felt scary but still fair. I had to adjust sound detection, silent walking, sonar distractions, ghost speed, attack cooldowns, and the toxic level system. Another challenge was making the game feel polished with menus, BGM, sound effects, pixel-art visuals, multiple floors, and objective pop-ups. Overall, this project helped me understand how object-oriented programming can be used to build a more complex interactive simulation.

## 12. Troubleshooting

### The game window does not open

Make sure you are running locally, not inside GitHub Codespaces.

### `javac` command not found

Install a Java JDK.

### Sound does not play

The game should still run without sound, but make sure the `sounds/` and `bgm/` folders remain inside the project folder.

### Files do not compile

Make sure all `.java` files are in the same folder and run:

```bash
javac *.java
```
