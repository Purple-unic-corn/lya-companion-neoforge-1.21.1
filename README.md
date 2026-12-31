# Lya - Dog Companion 🐾 - Complete Guide

> **Multi-loader development branch:** see [multiloader/README-CZ.md](multiloader/README-CZ.md) for NeoForge 1.21.1, Fabric 1.21.1 and Forge 1.20.1 alpha source modules, build instructions and test evidence. The original root NeoForge project remains intact; this branch is development source, not a new release.

**A loyal, fluffy red merle Australian Shepherd companion for Minecraft Java Edition 1.21.1 (NeoForge).**

[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62a33d)](https://www.minecraft.net/) [![NeoForge 21.1](https://img.shields.io/badge/NeoForge-21.1-orange)](https://neoforged.net/) [![Version 2.5.3](https://img.shields.io/badge/Version-2.5.3-blue)](https://github.com/Purple-unic-corn/lya-dog-companion-neoforge-1.21.1/releases/latest) [![GPLv3](https://img.shields.io/badge/License-GPLv3-blue)](LICENSE) [![Java 21](https://img.shields.io/badge/Java-21-red)](https://adoptium.net/)

[Download 2.5.3 test release](https://github.com/Purple-unic-corn/lya-dog-companion-neoforge-1.21.1/releases/tag/v2.5.3) • [Installation](INSTALLATION.md) • [Český návod](NÁVOD.md) • [Changelog](CHANGELOG.md)

![Lya red merle model preview](Lya-model-nahled.png)

---

## 🐶 Overview

Lya - Dog Companion adds one personal dog companion per player. Lya follows and protects her owner, learns skills, searches for treasure and can travel inside her pendant. Create a cozy home with a dog bed and two refillable bowls to welcome her in Survival.

### Key features

✅ **A loyal companion** — friendly, protective and configurable combat stance  
✅ **Survival adoption** — craft a dormant pendant and prepare Lya's home  
✅ **3D cozy bed** — walnut frame, stitched crimson cushion, padded bolsters and brass paw tag  
✅ **3D golden charm** — detailed paw relief, block-style isometric inventory view  
✅ **Companion inventory** — mouth slot and age-gated 4/8/12-slot leather saddlebags  
✅ **Skill tree** — 16 skills, three ranks each, uncapped levels and prestige  
✅ **Exploration** — occasional treasure finds and guidance to nearby points of interest  
✅ **Care and recovery** — refillable bowls, hunger, health, home respawn and pendant replacement  
✅ **Vanilla-style interface** — native XP bar, gray inventory panels and 50 original 16×16 pixel-art icons  
✅ **21 native advancements** — home, care, growth, exploration, combat and skill milestones
✅ **Czech and English** — localized names and tooltips

---

## Project name

Formerly Lya Companion; now **Lya - Dog Companion**. New builds use the `lyadogcompanion-<version>.jar` filename. The internal mod ID remains `lyacompanion` so existing worlds, advancements and items stay compatible.

## 🚀 Quick Start

1. Download `lyadogcompanion-2.5.3.jar` from the [2.5.3 test release](https://github.com/Purple-unic-corn/lya-dog-companion-neoforge-1.21.1/releases/tag/v2.5.3).
2. Install Minecraft Java 1.21.1 with NeoForge 21.1.269.
3. Place the JAR in the instance's `mods/` directory.
4. Launch Minecraft and open a world.

```text
<minecraft instance>/
└── mods/
    └── lyadogcompanion-2.5.3.jar
```

**Updating?** Back up your world, close Minecraft and remove the old Lya - Dog Companion JAR before installing the new one. On multiplayer, use the same mod version on the server and each client.

## 🏠 Obtain Lya in Survival

### 1. Craft a dormant pendant

```text
A S A
G D G
G B G
```

| Symbol | Ingredient |
|---|---|
| A | Amethyst shard ×2 |
| S | String ×1 |
| G | Gold ingot ×4 |
| D | Diamond ×1 |
| B | Bone ×1 |

### 2. Make a dog bed and two bowls

**Dog bed** (any wool and planks):

```text
W . W
W W W
P P P
```

**Dog bowl** (3 iron ingots and one ordinary wooden bowl):

```text
I B I
. I .
```

Place the bed and two bowls within two blocks of it. Add a water bottle to one bowl and dog food (such as cooked chicken) to the other. Each bowl holds four portions of one type.

### 3. Welcome Lya

Right-click the bed with the dormant pendant. If there is enough room and both bowls contain supplies, Lya appears immediately, the pendant activates, and **A Home for Lya** is unlocked. The supplies are not consumed by the adoption.

The bed becomes her home. A lost pendant may be replaced by crafting another dormant pendant and activating it at your prepared home; the old pendant stops working, but your companion and progress remain. The spawn egg is available for Creative only. There is no natural Lya spawning.

---

## 🎮 Controls

| Control | Action |
|---|---|
| Equip the activated pendant in its dedicated inventory slot | Enable companion controls |
| **R** | Summon / recall |
| **Shift + R** | Ask Lya to search |
| Hold **G**, point and release | Open the command wheel and issue an order |
| **B** | Open her equipment/skills tabs from the world |
| Paw beside the recipe book | Open Lya’s equipment/skills as a modal overlay of your player inventory |
| Right-click Lya with empty hand | Pet |
| Shift + right-click Lya with empty hand | Sit / follow |
| Right-click with dog food | Feed |
| Hold Shift and aim at Lya | Display health hearts |
| Right-click a bowl with empty hand | Inspect portions |
| Shift + right-click a bowl with empty hand | Empty the bowl |

A small/medium/large saddlebag unlocks 4/8/12 cargo slots, respectively. A Puppy can wear only small, a Teen small or medium, and an Adult any tier. Older bags retain their 12-slot ID. Growth does not upgrade the bag. The mouth slot can visibly carry an item; torches provide temporary lighting and swords provide an attack bonus. Lya naturally rests or sniffs when the owner is idle, can eat and drink near her home, and recovers at her registered bed after defeat.

## Player inventory overlay

The paw moves beside the recipe book in the survival inventory and searches for a non-overlapping free location if standard widgets or slots occupy its preferred position. Without an equipped pendant it remains gray with an explanatory tooltip. Clicking it opens the full companion inventory over the dimmed player inventory. Escape, the inventory key, or the close button returns to the player inventory from either companion tab. Background clicks are inert. B still opens a standalone screen from gameplay.

## 🐾 Command wheel and personality

![Command wheel design preview](design/Lya-povelove-kolecko-navrh.png)

*Approved design concept; in-game interface uses the native Minecraft font and is overlaid on gameplay.*

With the activated pendant equipped and Lya within 24 blocks, hold the configurable **G** key, point toward one of the six orders, and release. The center or Escape cancels. The wheel does not pause the game.

| Order | Effect |
|---|---|
| Follow | Cancel the previous order and follow your player. |
| Stay | Sit and wait. |
| Guard | Stay near an eight-block guard area; the current combat stance still applies. |
| Go home | Walk to the registered, loaded and reachable bed within 64 blocks in the same dimension, then sit. |
| Fetch | Carry one real item attributed to your drop within eight blocks; requires an empty mouth slot. |
| Search | Open the targeted tracking wheel with the existing skill-adjusted cooldown. |

Guard and home orders persist across saves; recalling and resummoning via **R** clears them. Fetch respects item ownership and reservation, returns one item to your inventory, and leaves it safely in Lya's existing mouth slot if your inventory is full or the order is interrupted. There is no generated loot or extra XP from fetch. Petting and reunions trigger a happy reaction; her idle sequence now alternates resting, stretching, sniffing and tilting her head.

## 🔍 Targeted tracking

Hold G, select **Search**, release, and click a category on the second wheel. Select any available target or an exact type in the category list. Escape returns to the category wheel or closes it. Shift+R retains the general block search.

| Search rank | Unlocks |
|---|---|
| 0 | All six broad categories: all, ores, containers, interesting blocks, animals, ground items. Ordinary finds only. |
| I | Specific common ores, blocks, containers and animal types; ground items matching the actual item held in the main hand. |
| II | Gold, lapis, redstone, and amethyst. |
| III | Diamond, emerald, ancient debris, spawners. |

Broad choices and the general search also respect the rare-target locks. Existing range (12–24 horizontal blocks, 5–10 vertical; Tracker mastery 32/12) and cooldown (90/75/60/45 seconds) are unchanged numerically. Lya searches loaded areas only and needs a reachable path; she does not dig, open containers, or collect items while tracking. She leaves gentle ochre dust puffs along her actual walk, slows down/waits when you are far away, barks at the target, and waits until you arrive within six blocks. Moving or disappearing targets are revalidated. Ground-item tracking does not grant ordinary guide XP; the existing shared command cooldown applies. Use the independent Fetch order for an actual retrieval.

## 🌳 Progression

The skill tree has four independent branches: Combat, Defense, Support and Exploration. Every level grants a point; rank upgrades cost 1, 2 and 3 points. All 48 ranks require 96 points. Once the regular tree is complete, prestige points unlock four master abilities and cosmetic milestones. No ordinary skill reset is required.

![Skill tree design preview](design/Lya-strom-vlastni-ikony.png)

*Design preview; in-game text uses the Minecraft font. The actual graphical client has not yet been visually verified.*

## 🏆 Advancements

Lya - Dog Companion has its own native Minecraft Advancements tab. Craft a dormant pendant to open the tab, then welcome Lya and follow four branches.

![Lya advancement design](design/Lya-advancementy-navrh.png)

*Labelled design overview. In the actual vanilla window, the title and description appear on hover, and nodes are revealed as usual by Minecraft.*

| Branch | Milestones |
|---|---|
| Home | First steps; A Home for Lya |
| Care | Bon Appétit!, Cheers!, A Moment of Rest, Always Coming Home |
| Exploration | A Shared Journey (1,000 blocks), What Is This?, Rare Nose, Follow Her Nose |
| Combat | First Victory, A Good Team, Your Protector |
| Skills | Growing Up!, Specialist, Experienced Companion (level 25), Master of Skills, A New Chapter, Legendary Lya |

Achievements award only genuine server-side events. Proven progression is backfilled for existing companions, including already unlocked skill ranks and prestige. Events that were never recorded are not invented. Existing advancement **A Home for Lya** retains its identity and progress. No extra XP or items are granted for milestones.

## 💧 Care

- Each bowl can hold up to four portions of food **or** water.
- Food restores up to 5 HP and 4 hunger points; water restores up to 2 HP.
- When idle near her own bed, Lya seeks available bowls, consumes portions only as needed and pauses for at least five seconds between uses.
- Lya will not interrupt combat, an active search or a sit command to eat.
- Low hunger and health appear as status bubbles above Lya. She does not take hunger damage.

---

## 📋 Requirements

| Component | Version |
|---|---|
| Minecraft Java Edition | 1.21.1 |
| Mod loader | NeoForge 21.1.269 (tested) |
| Java | 21 |
| Additional gameplay dependencies | None |

Not a Forge, Fabric, Bedrock, or KubeJS addon.

## 🐛 Troubleshooting

- **Lya does not appear:** check the bed's ownership, room above it and both filled bowls within two blocks. Use the dormant pendant directly on the bed; the game displays the missing condition.
- **R or B does not work:** check the pendant slot, ownership and keybindings. A replaced pendant is no longer valid.
- **Bowl won't fill:** the bowl may already contain the other type or all four portions. Empty it first if you need to change its contents.
- **Game will not start:** use NeoForge for Minecraft 1.21.1, Java 21 and exactly one Lya - Dog Companion JAR in that instance. Check `logs/latest.log` and the crash report.

## ✅ Verification

The 2.4.1 hotfix restores the 12 custom advancement icons by placing the original art in the Minecraft item atlas. The regression checker reproduces the original missing-sprite error on 2.4.0 and verifies all 12 sprites against the actual 1.21.1 atlas definition on 2.4.1. All **49 required server GameTests passed**, including growth thresholds, legacy adult migration, bag authorization and recipes, entity/owner persistence, offline recovery and prior inventory/cooldown tests. All 14 custom advancement icons resolve into the item atlas and all 6 age/equipment atlas combinations passed static validation. The 2.4.1 icons and 2.4.2 modal GUI were confirmed in a live game. The 2.5.0 age transitions, bag tiers, advancement icons, preservation and respawn were verified in a real single-player client. In 2.5.1 the native Minecraft model parser resolves the 113-cuboid normal charm and all 14 original overrides; the new live graphical rendering remains to be tested. 2.5.2 verifies the 50 supplied PNGs at all 64 texture destinations and passes all 49 server tests; new UI rendering is not yet verified in-game. 2.5.3 verifies the 23-element bed and all 4 material sprites using the native Minecraft parser, with 49/49 server tests; graphical client testing pending. Test in a backup world before updating your primary save. Update both client and server when playing multiplayer.

## 🔧 For Developers

Build using Java 21 and the included Gradle wrapper:

```sh
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

The generated JAR appears in `build/libs/`. Run the GameTests with `python tools/run_headless_tests.py` (see [TESTY.md](TESTY.md)).

```text
src/main/java/cz/lyacompanion/
├── LyaEntity.java          # Companion and AI
├── LyaOrders.java          # Guard, home, and real-item fetch orders
├── LyaTrackTarget.java     # Shared search target catalog and rank gates
├── LyaTracking.java        # Loaded, reachable target search
├── LyaState.java           # Owner-side persistent data
├── LyaHome.java            # Adoption and home requirements
├── LyaCharmBinding.java    # Single current pendant token
├── PetBowlBlock.java       # Bowl content and portions
├── LyaBowlGoal.java        # Care behavior
├── LyaSkills.java          # Skill ranks and prestige
├── LyaAdvancements.java    # Persisted milestones and native grants
├── LyaAdvancementLayout.java # Approved vanilla node coordinates
└── client/                 # Model, renderer, inventory and skills GUI

src/main/resources/         # Models, textures, language files and recipes
tools/custom_icons/         # Original 50 × 16×16 icon artwork
design/                     # GUI design references
```

## 📝 Version History

- **2.5.3** — Native 3D bed model, detailed walnut and wool pixel art, original bed identity and gameplay.
- **2.5.2** — Exact 50 supplied 16×16 icons, including 14 custom advancement icons; 3D charm preserved.
- **2.5.1** — Isometric 3D activated charm and matching pixel icon; all previous override models preserved.
- **2.5.0** — Life stages, age-gated capacity and leather gear, two growth advancements.
- **2.4.3** — Offline-owner death recovery and independent search reward cooldowns.
- **2.4.2** — Adaptive paw and modal player-inventory return.
- **2.4.1** — Fix the 12 custom advancement icon textures in the item atlas.
- **2.4.0** — Targeted tracking, category and exact-target choices, rank locks and scent particles.
- **2.3.0** — Command wheel, guard, return home, fetch and richer idle reactions.
- **2.2.0** — Native Lya - Dog Companion tab and 19 advancements.
- **2.1.1** — GNU GPLv3 licensing for the original mod and artwork (no gameplay changes).
- **2.1.0** — A Home for Lya: Survival adoption, bowls and pendant recovery.
- **2.0.1** — Custom 32px icons and vanilla-style skill tree.
- **2.0.0** — Independent skill progression and prestige.
- **1.4.0** — Idle behaviors and owner-friendly collision/damage rules.
- **1.3.x** — Hunger, XP and status bubbles.
- **1.2.x** — Companion inventory, saddlebag, mouth slot and lighting.
- **1.1.0** — Dedicated pendant slot and keybindings.

See [CHANGELOG.md](CHANGELOG.md) for all changes and [RELEASE_NOTES.md](RELEASE_NOTES.md) for the current release.

---

## 📜 License

The original Lya - Dog Companion code and custom artwork are licensed under the [GNU General Public License version 3](LICENSE) (GPL-3.0-only). Original NeoForge template files retain their separate [MIT license](TEMPLATE_LICENSE.txt). See [NOTICE](NOTICE.txt) for third-party acknowledgements. This independent fan-made mod is not affiliated with Mojang or Microsoft.

## 🤝 Feedback

Report bugs and suggestions in [Issues](https://github.com/Purple-unic-corn/lya-dog-companion-neoforge-1.21.1/issues). Please include your Minecraft, NeoForge and mod versions, steps to reproduce, and any relevant sanitized log excerpt.

**Current development version:** 2.5.3 (pre-release) • **Development status:** Active development

### Cozy bed model

![Cozy bed 3D model](design/lya-bed/Lya-Bed-Preview.png)
