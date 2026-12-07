# DaDenAdventure

A 2D Action RPG Platformer built from scratch in **Java (Swing / Java2D)** featuring hierarchical state-machine combat, dual-channel elemental status reactions, multi-biome progression, dynamic lighting & weather, RPG gear crafting, and persistent auto-saving.

---

## Table of Contents

- [Key Features](#key-features)
- [Controls](#controls)
- [World & Progression](#world--progression)
- [Status Effects & Elemental Reactions](#status-effects--elemental-reactions)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
  - [Run in VS Code](#1-run-in-vs-code)
  - [Run from Command Line (Windows PowerShell)](#2-run-from-command-line-windows-powershell)
  - [Build Standalone Windows `.exe`](#3-build-standalone-windows-exe)
- [Project Structure](#project-structure)
- [Architecture & OOP Design](#architecture--oop-design)
- [Save System](#save-system)
- [Troubleshooting](#troubleshooting)

---

## Key Features

- **State-Machine Combat & Movement** — Responsive 60 FPS platforming with Coyote Time, Double Jump, Air Dash, Ground Slide, Back Dodge (with dodge follow-up attacks), Air Slam, multi-hit ground/air melee combos, hitstop, and camera shake.
- **Soul Gauge & 10 Active Skills** — Recharge Soul Energy through melee combat and cast up to 8 equipped active skills (`[1]–[6], [R], [E]`):
  - *Soul Arts:* **Soul Release**, **Soul Barret (Light Blaster)**
  - *Arcane, Elemental & Ultimate Arts:* **Fire Fist**, **Ice Lance**, **Thunder Bolt**, **Vine Whip**, **Dark Blister**, **Necro Ball**, **Ethereal Whip**, **Enuma Elish**
- **Passive Skill Tree & 9 Keystones** — Invest Passive Skill Points into stat nodes and build-defining Keystones: *Abyssal Pact*, *Blood Frenzy*, *Emergency Shield*, *Executioner*, *Phantom Step*, *Soul Crit*, *Spellweaver*, *Tempest Rhythm*, and *Thorns Bastion*.
- **Dual-Channel Elemental Reactions** — Combine 13 status effects across 6 elements (*Fire, Ice, Lightning, Poison, Dark, Holy*) to trigger burst AoE detonations, executions, cleanses, and amplified hit reactions.
- **Full RPG Gear, Economy & Companion Pet**:
  - **8 equipment slots** (Weapon, Armor, Helmet, Shield, Gloves, Boots, Ring, Artifact) plus **3 quick-use consumable slots** (`Z / X / C`).
  - **6 item rarity tiers**: *Common, Uncommon, Rare, Epic, Legendary, Mythic*.
  - **Blacksmith, Jeweler, Apothecary & Scholar shops** for upgrading, reforging, biome crafting, salvaging, gem fusion/socketing, potions, and skill scrolls.
  - **Pet Cooper**: Rescuable flying companion in *Sunset Valley* that periodically casts a 20-second healing aura.
- **Dynamic Atmosphere & Audio** — 12-layer TMX tilemaps, multi-layer parallax backgrounds, real-time darkness & additive glow lighting, volumetric sunbeams, biome weather (fireflies, rain with splashes, falling leaves, embers, snow, void spores), MP3 background music via `JLayer`, and a polyphonic WAV SFX engine.

---

## Controls

| Input | Action |
| :--- | :--- |
| `A` / `D` | Move Left / Move Right |
| `Shift` + `A` / `D` | Sprint |
| `Space` | Jump / Double Jump (with Coyote Time) |
| `Ctrl` | Air Dash (mid-air) / Ground Slide |
| `Q` | Back Dodge |
| `N` *(mid-air)* | Air Slam downward strike |
| `Left Click` | Melee Combo (Ground, Air, and Dodge attacks) |
| `1` – `6` | Cast Active Skill Slots 1–6 |
| `R` / `E` | Cast Active Skill Slots 7 & 8 |
| `E` *(near NPC / Door / Portal / Obelisk)* | Interact |
| `Z` / `X` / `C` | Use Quick Potion Slots 1, 2, 3 |
| `B` | Open Inventory, Equipment, Active Skills & Passive Skill Tree |
| `W` / `S` / `Enter` | Navigate Menus & Dialogue Choices |
| `Esc` | Open Pause / System Menu, or close active UI / shop windows |
| `F11` | Toggle Borderless Fullscreen / Windowed (`1280×720`) |

---

## World & Progression

### Sanctuary Hub — *Hodos Prota*
Your starting hub and safe respawn point, featuring:
- **Orik (Blacksmith — *Orik's Forge*)**: Upgrade, Reforge, Biome Craft, Repair & Salvage gear.
- **Elara (Jeweler — *Elara's Atelier*)**: Fuse Gems to higher tiers and socket them into equipment.
- **Lyra (Potion Sage — *Apothecary's Cottage*)**: Buy HP, Stamina, and combat potions for slots `Z / X / C`.
- **Vaelen (Fox Scholar)**: Sells Skill Scrolls for Soul, Arcane, and Ultimate Arts.
- **Sanctuary Codex (Tutorial NPC)**: In-game reference for controls, status reactions, skills, and world mechanics.
- **Training Room**: Accessible via the upper-ledge door for testing combos and builds on infinite-HP Dummies.
- **Obelisk Portal**: Travel directly into the combat biomes.

### 4 Biomes & Boss Progression
Each biome progresses through multiple combat stages (**Spawn / Stage 1 → Stage 2 → Stage 3 → Boss Arena**):

| # | Biome | Boss | Highlights |
| :-: | :--- | :--- | :--- |
| 1 | **The Botane** | **Broco** | Ancient overgrown forest, melee/ranged enemies, plasma-cannon boss |
| 2 | **Sunset Valley** | **Silver Wolf** | Dusk valley; find **Marek** in Sunset Valley Spawn to rescue **Pet Cooper** *(2,500 Coin + 5 Solar Ember Shard + 3 Magic Dust)* |
| 3 | **Rocky Pass** | **Shadow Demon** | High-altitude crags and dark enemies |
| 4 | **Sporewood Valley** | **Djuac2** | Bioluminescent spore cavern culminating in a two-phase shielded boss fight |

---

## Status Effects & Elemental Reactions

### Channel 1: Dual-Status Detonations
Applying a second compatible status on a target triggers an immediate reaction:

| Reaction | Combination | Effect |
| :--- | :--- | :--- |
| **Thermal Shock** | `Burn` + `Frozen` | Fire burst + 120px AoE damage + applies `Debuff` |
| **Venom Detonate** | `Poison` + `Burn` | Detonates remaining Poison ticks + 160px AoE Poison spread |
| **Overload** | `Stun` + (`Burn` or `Judgment`) | Extends Stun + 150px Lightning AoE shockwave |
| **Divine Execution** | `Judgment` + `Curse` | True Holy execute damage (crits when target is below 25% HP) |
| **Sanctuary** | (`Nature` + `Heal`) or (`Shield` + `Buff`) | Cleanses a debuff + restores HP and Energy Shield |

### Channel 2: Hit-Trigger Reactions
| Reaction | Trigger | Effect |
| :--- | :--- | :--- |
| **Shatter** | Heavy hit (≥130% DMG) on `Frozen` | 1.6× damage + applies `Debuff` |
| **Nightmare** | Any hit on `Sleep` or `Charm` | 2.0× damage + applies `Curse` |

---

## Requirements

- **Java Development Kit (JDK) 17 or newer** (tested on OpenJDK Temurin 25; `jpackage` is required only if building the standalone `.exe`).
- **Included Library**: `lib/jlayer-1.0.1.jar` (already bundled in the repository — no Maven/Gradle download needed).
- **OS**: Windows (primary target; uses standard Swing/Java2D, so the JAR also runs on other OSes with JDK 17+).

---

## Getting Started

### 1. Run in VS Code

1. Open the project folder in **VS Code** with the *Extension Pack for Java* installed.
2. Open the **Run and Debug** panel (`Ctrl+Shift+D`).
3. Select the **`initiator`** launch configuration (defined in [`.vscode/launch.json`](.vscode/launch.json), which includes `res/` on the runtime classpath and displays `splash.png`).
4. Press **`Ctrl+F5`** (*Run Without Debugging* — recommended for best frame rate) or **`F5`** (*Start Debugging*).

> **Note:** Use the **`initiator`** launch configuration rather than the editor's top-right `▶ Run Java` button, which can bypass `.vscode/launch.json` and omit the `res/` folder from the classpath.

### 2. Run from Command Line (Windows PowerShell)

```powershell
# 1. Compile all Java sources into out_classes/
New-Item -ItemType Directory -Force -Path out_classes | Out-Null
$sources = Get-ChildItem -Recurse -Path src -Filter "*.java" | ForEach-Object { '"' + ($_.FullName -replace '\\','/') + '"' }
[System.IO.File]::WriteAllLines((Join-Path (Get-Location) "out_classes\_sources.txt"), $sources, (New-Object System.Text.UTF8Encoding $false))
javac -encoding UTF8 -cp "lib\*" -d out_classes "@out_classes\_sources.txt"

# 2. Launch the game with res/ and lib/ on the classpath
java -splash:splash.png -cp "out_classes;res;lib\*" main.initiator
```

### 3. Build Standalone Windows `.exe`

Double-click [`build_release.bat`](build_release.bat) or run the PowerShell script directly:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build_release.ps1
```

This compiles the source code, bundles classes and assets into `DaDenAdventure.jar`, and uses `jpackage` to output a self-contained app image at:

```text
release\DaDenAdventure\DaDenAdventure.exe
```

> **Startup Loading Time:** On launch, the game synchronously preloads its WAV SFX pool and sprite sheets before opening the main menu. Expect `splash.png` to display for roughly **20–35 seconds** depending on your disk and CPU speed.

---

## Project Structure

```text
demo-dadenadventure/
├── .vscode/                # VS Code Java settings & launch configurations
├── lib/
│   └── jlayer-1.0.1.jar    # MP3 audio decoding library for BGM playback
├── res/                    # Game assets (sprites, tilesets, TMX maps, VFX, UI, fonts, SFX, music)
├── src/                    # 246 Java source files across 14 packages
│   ├── main/               # Entry point (initiator), 60 FPS gamepanel loop, MP3Player, MusicManager, audit tools
│   ├── GameStates/         # StateManager, PlayState, MenuState, IntroState, Inventory, Shops, Codex/Tutorial UI
│   ├── entities/           # Entity hierarchy, Playertest, enemies, bosses, projectiles, Soul, DamageCal, GetImageClass
│   ├── states/             # 52 entity/player/enemy finite-state-machine states
│   ├── Map/                # Base Map renderer (parallax, lighting, weather) & 24 biome/hub/boss map classes
│   ├── tiles/              # TMX parser & 12-layer TileManager
│   ├── Skill/              # ActiveSkillManager, 10 active skills, PassiveSkillManager & 9 Keystones
│   ├── StatusEffect/       # StatusManager, 13 status effects & StatusReaction engine
│   ├── items/              # ItemRegistry, Equipment, Consumable, Gem, Material, SkillBook, SkillScroll, Rarity
│   ├── NPC/                # Hub NPCs, doors, portals, Obelisks, Marek (SlaveMerchant)
│   ├── pet/                # Pet framework, PetManager & Cooper companion
│   ├── dialogue/           # Branching DialogueManager, DialogueNode & DialogueBox
│   ├── save/               # SaveData & atomic SaveManager
│   └── font/               # Custom bitmap/TTF font loader
├── build_release.bat       # One-click Windows release build launcher
├── build_release.ps1       # Full compile + JAR + jpackage .exe build script
└── splash.png              # Startup splash screen
```

---

## Architecture & OOP Design

- **State Pattern (Two Levels):**
  - *Application states* managed by `GameStates.StateManager` (`MenuState`, `IntroState`, `PlayState`, `InventoryState`, `BlackSmithState`, `JeweryState`, `PotionSellingState`, `ScrollSellingState`, `TutorialState`) with smooth fade transitions.
  - *Entity behavior FSM* (`states.State`) cleanly separating grounded, airborne, combo, dodge, cast, hit, and death states across players and enemies.
- **Inheritance & Polymorphism:**
  - `Entity` → `Playertest`, `Enemy`, `FlyingEnemy`, and specialized bosses (`Broco`, `SilverWolf`, `ShadowDemon`, `Djuac2`).
  - `Item` → `Equipment`, `Consumable`, `Gem`, `Material`, `SkillBook`, `SkillScroll`.
  - `Map` → 24 concrete map subclasses overriding tilesets, parallax layers, lighting points, weather, NPCs, and enemy spawns.
  - `StatusEffect` & `KeyStone` → modular polymorphic hooks invoked by `StatusManager`, `StatusReaction`, and `PassiveSkillManager`.
- **Caching & Pooling:**
  - Centralized sprite-sheet caching (`GetImageClass`), tinted light-mask caching (`lightTintCache`), pre-baked sunbeam occlusion (`beamCache`), polyphonic `Clip[][]` SFX pools, and pooled rain-splash VFX.

---

## Save System

Progress is serialized via Java Object Serialization (`save.SaveManager`) using atomic write-and-replace to prevent save corruption:

- **Location:** `~/.daden_adventure/save_slot1.dat` (on Windows: `C:\Users\<YourUser>\.daden_adventure\save_slot1.dat`)
- **What is saved:** Current map & position (safely respawns in Sanctuary if dead), level/EXP/stats, Active & Passive skill points, unlocked skills & passives, inventory, equipped gear & quick potions, currencies, tutorial/intro progress, and Cooper unlock state.
- **Auto-Save triggers:** Every 30 seconds during active gameplay, on map transitions, level-ups, closing shops, opening the pause menu, and closing the game window.

---

## Troubleshooting

- **`IllegalArgumentException: input == null!` on startup:** `res/` is not on the classpath. Launch using the **`initiator`** configuration in `.vscode/launch.json` or include `res` in `-cp "out_classes;res;lib\*"`.
- **No window appears immediately after launching:** The game preloads audio and sprite sheets before showing the main menu (~20–35s). Ensure `-splash:splash.png` is passed so the splash screen indicates loading progress.
- **Low FPS on laptops / integrated GPUs:**
  - Launch with **`Ctrl+F5`** (*Run Without Debugging*) instead of `F5` to avoid Java debugger overhead.
  - Press **`F11`** to switch to native `1280×720` windowed mode, which avoids fullscreen HiDPI software scaling on Intel integrated GPUs.
- **Stale compile errors in VS Code:** Run **Java: Clean Java Language Server Workspace** from the Command Palette (`Ctrl+Shift+P`).
