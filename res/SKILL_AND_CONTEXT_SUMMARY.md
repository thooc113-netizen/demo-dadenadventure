# DaDenAdventure — Updated Map Design Skill & Session Handoff Summary

## 1. Engine & TileManager Architecture (`src/`)
- **Tile Size**: `originalTileSize = 32`, `scale = 2` -> `tilesize = 64×64 px` in-game.
- **Map Dimensions**: `width = 200`, `height = 250` (`12800×16000 px`).
- **Tile Array Capacity**: `new Tile[8192]` in `TileManager.java` to support all 8 tilesets (`firstgid` up to `5888`).
- **Player Size Reference**: `width = 70..100 px` (`~1.5` tiles), `height = 120 px` (`~1.88` tiles).

## 2. Tileset Order & `firstgid` Table (Mandatory Exact Order)
`PlayState.changeMap()` loads all 8 tilesets sequentially via `loadTilesetImage(...)` — `<tileset>` order in `.tmx` MUST match:

| `firstgid` | `.tsx` | `.png` (size, grid) | Java Field (`Map.java`) | Purpose |
|---:|---|---|---|---|
| `1` | `NewBg.tsx` | `TX Tileset Ground_DarkForest.png` (`512×512`, `16×16`) | `groundTilesetPath` | Playable `Ground` with collision (Corner Wangset) |
| `257` | `TX Village Props.tsx` | `TX Village Props.png` (`1024×1024`, `32×32`) | `propsTilesetPath` | Village props, hanging chain lantern (`287`), standing lantern (`331`), ancient mossy statue (`407/439`), rocks |
| `1281` | `1.tsx` | `fore_DarkForest.png` (`512×512`, `16×16`) | `foreTilesetPath` | Grass (`1409..1421`), ferns (`1319..1328`, `1367..1372`), pink Azalea-style flowers (`1441..1447`), glowing buds (`1449`), cyan mushrooms (`1521..1522`, `1512..1530`), overhang moss (`1457..1460`), hanging vines (`1381/1382/1397`, `1483..1500`) |
| `1537` | `TX Village Props_2.tsx` | `TX Village Props_2.png` (`1024×1024`, `32×32`) | `props2TilesetPath` | Large buildings (`Lumberjack`, `Inn`, `Blacksmith`, `Oak`) |
| `2561` | `TX Village Props_3.tsx` | `TX Village Props_3.png` (`1024×1024`, `32×32`) | `props3TilesetPath` | Giant cave mushroom tree (`2867..2933`), stacked cave stones (`3077..3110`), warm torch (`3096/3128/3160`), village houses/trees |
| `3585` | `TX Village Props_4.tsx` | `TX Village Props_4.png` (`1024×1024`, `32×32`) | `props4TilesetPath` | Delicate hanging vines (`3618, 3620, 3622, 3624`), vine cluster (`3626..3627/3659`), curved vine garland (`3630..3633/3663..3664`), `PixelBushes` |
| `4609` | `Cave_Background_Tileset.tsx` | `Cave_Background_Tileset.png` (`512×512`, `16×16`) | `props5TilesetPath` | Muted dark cavern back-wall (same Wangset as `NewBg.tsx`, `+4608` offset, NO collision) |
| `4865` | `Cave_Bg_Bushes_Props.tsx` | `Cave_Bg_Bushes_Props.png` (`1024×1024`, `32×32`) | `props6TilesetPath` | Seamlessly merged, muted silhouette bush clusters anchored at bottom rims of cave back-wall openings |

> **Java Sync Status**: `Map.java`, `PlayState.java`, and `TrainingGroundMap.java` now wire `props5TilesetPath` (`4609`) and `props6TilesetPath` (`4865`). Maps that leave these fields `null` (`TheBotaneMap`, `SunsetValleyMap`) are safely skipped by `loadTilesetImage()`.

## 3. 10-Layer Structure & Depth Rules
`mapLayers[2]` (`Ground`) MUST stay at index `2` (hardcoded for entity/projectile collision and `occludeBeamWithGround()`).

1. `Props_Back` (index `0`): Deepest background props (or grounded silhouette bushes tucked strictly at the bottom rim of `Props_Back_2` cave windows — NEVER floating mid-air).
2. `Props_Back_2` (index `5`): **Cave Back-Wall** (`Cave_Background_Tileset`) OR secondary background structures.
3. `Props_Back_3` (index `6`): Hanging vines & curved garlands (`TX Village Props_4`: `3618..3664`) draping over cave walls and skylight arches.
4. `Ground` (index `2`): Solid collision terrain generated via **Vertex-Grid Corner Wangset**.
5. `Props_Mid` (index `1`): Ground-level cave/village props (giant mushrooms, mossy statues, warm torches, standing lanterns `331`, stacked stones, mossy rocks) — keep spawn/NPC hub clear.
6. `Props_Mid_2` (index `7`): Secondary props overlapping `Props_Mid` OR ceiling-mounted chain lanterns (`287` only — never hang standing lantern `331` on ceilings).
7. `Props_Mid_3` (index `8`): Fine tabletop/ground accents.
8. `Fore_Plants` (index `3`): Lush floor carpet at `r_surface - 1` (grass, ferns, pink flowers, glowing buds, cyan/brown mushrooms, low DarkForest shrubs `1365/1366`, pebbles) — strictly on flat grass tops, avoiding `Props_Mid*`.
9. `Fore_Overlay` (index `4`): Overhanging moss tendrils (`1457..1460`) strictly on **flat** top-surface `Ground` tiles `(0,0,1,1)` (never on 45°-sloped corners), plus multi-length ceiling hanging vines (`1381/1382/1397`, `1483..1500`).
10. `Props_Fore` (index `9`): Sparse foreground hanging vines at cave arches/corners drawn over the player for 4-plane depth framing.

## 4. Organic Cave & Lush Cave Design Rules (Lessons Learned)
### A. Vertex-Grid Corner Wangset & Rounded 45° Rock Corners
- **Always autotile on the Vertex Grid `V[H+1, W+1]`**, NOT tile centers: each tile `(r, c)` reads `(TL, TR, BR, BL) = (V[r,c], V[r,c+1], V[r+1,c+1], V[r+1,c])`. Eliminate diagonal checkerboard saddles (`(1,0,1,0)` / `(0,1,0,1)`), 1-tile spikes, and 1-tile floor notches before tile lookup.
- **ALWAYS prefer the 45° beveled/rounded corner & curved wall tiles** in `NewBg.tsx` (and `+4608` in `Cave_Background_Tileset.tsx`) so caves look organic instead of boxy 90° staircases:
  - Top-Left rounded corner `(0,0,1,0)`: prefer `13, 87` (over boxy `1, 5`).
  - Top-Right rounded corner `(0,0,0,1)`: prefer `14, 224` (over boxy `3, 6`).
  - Bottom-Left ceiling arch `(0,1,0,0)`: prefer `29` (plus `254, 33`).
  - Bottom-Right ceiling arch `(1,0,0,0)`: prefer `30` (plus `35, 256`).
  - Curved vertical walls: include `165` (left wall) and `112` (right wall) heavily.
- **Exclude ONLY genuinely misplaced-grass wall/ceiling tiles**: `96` (right wall with grass speck), `247` (ceiling with grass speck), `249` (bottom-right ceiling with grass speck).
- **NEVER erase `Props_Back_2` behind semi-transparent `Ground` edge/corner tiles**: Rounded 45° corners (`13, 14, 29, 30, 224`, etc.) have transparent outer triangles. Only clear `Props_Back_2` on **100% opaque solid interior** `Ground` tiles `(1,1,1,1)` (`18, 76, 77, 104, 108, 239`); keep `Props_Back_2` intact behind all edge/corner tiles so zero bright green sky pinholes leak through cave corners.

### B. Cramped Lush Cave Proportions, Color & Flora (Minecraft Lush Caves / Hollow Knight Greenpath Vibe)
- **Intimate, Slightly Cramped Proportions**: For a `~1.5×1.88`-tile player, sculpt tight corridors **4–6 tiles tall** (so hanging vines brush overhead) and vaulted focal chambers **7–10 tiles tall** (avoid giant 16–22 tile empty boxes or straight rectangular shafts).
- **Organic Curves Over Boxes**: Sculpt chambers, skylights, rock shelves, and central mossy mounds using ellipses/capsules fused smoothly into cavern walls — avoid rectangular `add_rock_ledge` blocks and sawtooth 5-tile battlement bumps.
- **3-Layer Color Contrast**:
  1. Cool dark slate/charcoal stone (`NewBg` + `Cave_Background_Tileset`) framing deep teal parallax mist.
  2. Vibrant emerald/teal moss carpets, ferns, overhanging moss tendrils, and multi-layer draped vines.
  3. Small high-contrast accent pops: **pink Azalea-like blossoms** (`1441..1447`), **warm amber torches & hanging lanterns** (`3096/3128/3160`, `287`, `331` — Glow-Berry warmth), and **luminous cyan cave mushrooms** (`1521..1522`, `1512..1530`).
- **Grounded Background Bushes**: Never float giant `Cave_Bg_Bushes_Props` blobs behind straight wall cuts; anchor small silhouette bushes strictly at the bottom rim of organic cave windows, and use pack-scaled low shrubs (`1365, 1366`) on ground ledges.

## 5. Art & Asset Processing Rules
- **Exterior-Only Fringe Cleaning**: Flood-fill BFS strictly from exterior `alpha == 0` to strip halos without eroding interior whites.
- **Root Sinking & `0 px` Bottom Trim**: Crop ground-standing sprites to tightest `getbbox()` and sink uneven roots (`6..20 px`) so trunks/bases plant firmly into grass.
- **Per-Sprite Foliage `(H, S, V)` Normalization**: Match target biome hue (`TrainingGround` emerald-teal `144°`, `TheBotane` lush botanical `124°`, `SunsetValley` warm golden-olive `76°`).

## 6. 3-Map Obelisk Progression (`src/Map/`)
- `TrainingGroundMap` (`Hodos Prota`): Spawn `(2548, 13880)` (`col ~40, row 217`), Campfire `(2736, 13888)`, BlackSmith `(2887, 13893)`, Jeweler `(3187, 13893)`, Obelisk `(3750, 13825)` -> `TheBotaneMap`. Keep `cols 38..60, row 219` cleanly flat and unobstructed.
- `TheBotaneMap` (`The botane`): Return Obelisk `(1152, 13825)` -> `TrainingGroundMap`; Forward Obelisk `(11776, 13121)` -> `SunsetValleyMap`.
- `SunsetValleyMap` (`Sunset Valley`): Return Obelisks `(1216, 13569)` and `(11712, 13121)` -> `TrainingGroundMap`.

## 7. Mandatory 6-Point Audit Before Export
1. Zero `Props_Back` / `Props_Back_3` / `Props_Mid*` / `Fore_Plants` / `Props_Fore` overlapping `Ground != 0` (while `Props_Back_2` is cleared on opaque interior `(1,1,1,1)` `Ground` tiles and intentionally retained behind semi-transparent `Ground` edge/corner tiles to prevent sky pinholes).
2. Zero same-layer overwrites (`assert ly[rr, cc] == 0`).
3. Zero `Props_Mid*` overlapping `Fore_Plants`.
4. Zero floating ground props (`ground[r+1][c]` flat solid grass top, `1`-tile clearance from step walls) and zero misplaced overhang moss on sloped 45° corners.
5. **2×2 BFS Playability Check**: Verify a `2×2`-tile player bounding box can reach every chamber, ledge, vertical crevice, and exit from spawn.
6. **Visual PNG Inspection**: Render full cave + 2× zoomed crops over parallax backdrop and inspect every corner/arch before packaging.

## 8. Compact Enclosed Cave & Encapsulated Lighting (v3 Update)
- **Compact Map Bounds (`112×228`)**: Trimmed unused exterior right-side columns (`cols 112..199`) and closed the east cave wall (`col 96+`) while keeping top-left origin `(0, 0)` intact so 100% of world `(x, y)` coordinates (spawn, NPCs, Obelisk, light points) stay unchanged.
- **Full 3-Tile Goddess Statue**: `TX Village Props.png` statue spans `r=3..5, c=22` (`GIDs 375 / 407 / 439`) — always place `h_t=3` so her hooded head is never cropped.
- **Clean Ground & Ceiling Polish**: Removed `Fore_Overlay` overhang moss (`1457..1460`) on ground floors, removed detached blocky ceiling moss (`3626/3627/3659`) and gapped brown U-vines (`1483..1500`); attach crisp vines strictly under flat horizontal ceilings (`FLAT_CEIL_GIDS`).
- **Uneven Organic Stairs**: East ascent uses non-uniform rock steps (2–4 tiles wide, 2-tile rises) fused solidly into bedrock with 4+ tiles of headroom.
- **Encapsulated Cave Lighting (`TrainingGroundMap.java` only)**: Overrides `initLights()` (soft teal-slate cave veil `alpha 105..148`), `punchLightHoleAddition()` & `drawColorTintAddition()` (9 exact world light points + 5 cave opening glows + dais beam contact), and `drawFantasyAtmosphere()` (4-layer diagonal Polygon Sunbeam + ground-surface sunlight pool on the Goddess Statue dais) without altering `Map.java` lighting code.
