# Lya - Dog Companion 2.5.3 – Cozy Bed 3D

- New detailed 3D dog bed: walnut wooden frame, stitched crimson cushion, padded side and back bolsters, low entrance and brass paw tag. Four original 16×16 textures, 23 cuboids, 138 UV faces, particle sprite and eight item transforms. The block and inventory item share the same model. Original 16×5×16 block bounds, recipe, ownership, world ID and saved progression remain unchanged.
- Includes 2.5.1's 113-cuboid isometric 3D charm and 2.5.2's 50 original 16×16 icons, including all 14 independent advancement sprites.
- **49/49 required server GameTests passed.** The actual Minecraft 1.21.1 native model parser resolved the bed block and inherited item (23 elements, four materials plus particle sprite), 3D charm (113 elements, 14 override models), and validated display transforms. 50/50 icon originals and 64/64 runtime destinations, 14/14 advancement sprites, six age/equipment atlas combinations and four recipes verified. New artwork is not yet verified in a live graphical client; this is a pre-release for testing.

Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21. Back up your world; use the same mod version on client and server.

---

# Lya - Dog Companion 2.5.2 – Vanilla Icons

- Exact 50 supplied 16×16 RGBA pixel-art PNGs in the inventory, skills, masteries, command wheel and growth art. All 14 custom advancement icons use independent item-atlas copies. Normal, hover and muted variants use the original supplied pixels.
- The 3D activated charm retains the complete isometric model and material atlas; the flat charm image is updated separately. Logical GUI sizes, all model selectors, dormant charm, progression, registry IDs, recipes and network protocol remain unchanged.
- **49/49 server GameTests, 50/50 artwork files and 64/64 texture destinations, 14/14 custom atlas icons, six age/equipment atlas combinations and four recipes verified.** Native Minecraft 1.21.1 parser confirms the 113-cuboid charm and 14 independent override models. Live client rendering of this version remains pending.

Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21. Back up your world; use the same mod version on client and server.

---

# Lya - Dog Companion 2.5.1 – Golden Paw 3D

- Activated charm has a real 3D gold medallion, hollow loop, and detailed paw relief on both sides. A block-style GUI transform (30° X, 225° Y, scale 0.85, side lighting) makes the inventory appearance isometric. All eight item display contexts are retained.
- Includes the matching new 32×32 pixel-art icon and 16×16 material atlas. All 14 custom-model-data advancement overrides remain identical and in their original order; dormant charm, gameplay, saved progression, registry IDs and protocol are unchanged.
- **49/49 required server GameTests, 14/14 custom advancement sprites, 113 cuboids and 678 valid UV faces.** The actual Minecraft 1.21.1 BlockModel parser resolves 113 inherited elements, 14 independent generated overrides, correct GUI transforms and side lighting. Live gameplay rendering of this new model is still pending.

Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21. Back up your world; use the same mod version on client and server.

---

# Lya - Dog Companion 2.5.0 – Life Stages

- New paws grow from Puppy to Teen to Adult using cumulative level, walked blocks and care. Stages are persisted and change safely in place, preserving equipped items, XP, health deficit and learned skills. Existing companions migrate as adult.
- Three craftable bag tiers: basic 4, two small bags for 8, three small or medium + small for 12. Only compatible ages can equip these; unlocked slots match the actual bag tier. Existing large bag identity and cargo stay intact.
- Six body/accessory model configurations, original red-merle fur and dark leather with stage-specific animations, mouth anchors and collision dimensions.
- Native GUI growth tooltip, capacity labels and locked slots; two new advancements with the owner-supplied exact icons. All old advancement IDs and server-side evidence preserved.
- **49/49 required GameTests, 14/14 custom advancement sprite checks, 6/6 model atlas combinations and 4/4 recipes.** Verified in a real single-player client: survival adoption, legacy migration, both automatic growth transitions (accelerated test progress, actual walking), bag restrictions/capacities and crafting, advancement icons, recall and bed recovery with gear retained. Live multiplayer testing remains pending.

Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21. Back up your world and update both sides of multiplayer together.

---

# Lya - Dog Companion 2.4.3 – Offline Recovery & Search XP

- If Lya dies while her owner is disconnected, a server-wide saved-data journal records the authoritative entity and actual death tick. On login the normal recovery period continues, or Lya returns to her bed if it has expired.
- Each physical search result has its own persistent ten-minute reward cooldown. Alternating targets cannot earn repeated XP early; existing cooldowns migrate and expired entries are pruned.
- **43/43 required server GameTests passed; 12/12 advancement sprites pass the atlas check.** All existing IDs, assets, recipes, player data and equipment preserved. New fixes were verified on GameTestServer, not a live multiplayer session.

Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21. Update both client and server.

---

# Lya - Dog Companion 2.4.2 – Inventory Overlay

- The paw button appears beside the recipe book, relocates around discoverable widgets and slots, and is gray with a tooltip without the pendant.
- The full equipment/skills window is layered over a dimmed, inactive player inventory. Close via X, Escape or your inventory key to return; B still opens the standalone inventory.
- Server-validated opening and tab transitions, cursor item conservation, full resync of the original inventory on return.
- All existing progress, recipes, assets and mod ID preserved; includes the 2.4.1 advancement icon fix and new project name.
- **39/39 server GameTests passed; 12/12 advancement sprites pass the atlas regression check.** The 2.4.1 icon repair was verified in game by the owner. The new modal GUI was subsequently verified in game.

Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21. Update both client and server for multiplayer.

---

# Lya - Dog Companion 2.4.1 – Advancement Icon Hotfix

- Renamed the project to Lya - Dog Companion and the artifact to `lyadogcompanion-2.4.1.jar`; the persistent internal mod ID stays `lyacompanion`.
- Fixed all 12 custom advancement icons. Their original 32×32 pixel art is now placed under the item atlas directory and correctly referenced by the display-only item models.
- The previous missing-texture checkerboard was caused by item models referencing GUI textures not stitched in the Minecraft 1.21.1 blocks/item atlas.
- All existing advancement IDs, criteria, display model IDs, progression, inventories, gameplay and GNU GPLv3 remain unchanged.

**36/36 server GameTests passed; 12/12 custom sprites pass the atlas regression checker.** A live graphical-client confirmation of the hotfix remains pending.

Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21. Replace the old JAR after a world backup.

---

# Lya Companion 2.4.0 – Targeted Tracking

## What's new

- Choose **Search** in the G command wheel to open a second wheel: all targets, ores, containers, interesting blocks, animals, and ground items.
- Choose any available target or a specific target. Search rank I unlocks ordinary exact targets and matching a held item; II unlocks gold, lapis, redstone and amethyst; III unlocks diamond, emerald, ancient debris and spawners. Server checks also protect broad searches.
- Existing range and cooldown progression retained. Only targets in loaded regions with a reachable path are considered; no digging or forced chunk loading.
- Gentle owner-only ochre dust along Lya's real route. She waits before finishing, barks at a find, and revalidates moving or disappearing targets. Dropped items are located, not collected.
- Previous equipment, progression, recipes, commands and all 19 advancements retained. English/Czech, GNU GPLv3.

**Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21.** Replace the old JAR after a world backup; update both client and server in multiplayer.

**36/36 required server GameTests passed.** The previous 2.3.0 was confirmed working in a live game by the owner; the new 2.4.0 menu and particles still need a live graphical-client walkthrough.

---

# Lya Companion 2.3.0 – Commands & Personality

## What's new

- Configurable **G** hold-and-release command wheel in classic Minecraft style: Follow, Stay, Guard, Go Home, Fetch, and Search.
- Guard within an eight-block radius, respecting the currently selected combat stance.
- Return to a registered, loaded and reachable bed in the same dimension, up to 64 blocks away.
- Fetch one actual item attributed to your own drop within eight blocks, with an empty mouth slot. No loot creation, no XP farming, and no loss on a full inventory or recall; the carried item stays in the mouth slot if it cannot be delivered.
- Happy reactions when petted or reunited, stretching and head tilting during idle cycles.
- Existing pets, gear, recipes, skills, XP and all 19 vanilla advancements are preserved.
- English and Czech localization. GNU GPLv3 preserved.

**Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21.** Replace the old JAR after backing up your world. Update both client and server in multiplayer.

**31/31 required server GameTests passed.** The live graphical client has not yet been visually verified.

---

# Lya Companion 2.2.0 – Lya's Milestones

## What's new

- A dedicated vanilla Lya Companion Advancements tab with 19 milestones.
- Four approved branches: care, exploration, combat and skill progression, plus the crafting/adoption milestones.
- Native task, goal and challenge frames with custom pixel-art and vanilla item icons.
- Server-validated care, walking, treasure, guide, battle, skill and prestige events.
- Existing owners retain their companion and current progression, and proven skill milestones are backfilled. Historical events with no reliable record are not fabricated.
- The previous **A Home for Lya** advancement retains its ID and existing criterion.
- GNU GPLv3 for the original project, with the original NeoForge MIT notice preserved.

Minecraft Java 1.21.1 • NeoForge 21.1.269 • Java 21.

Back up your world and install `lyacompanion-2.2.0.jar` in place of the older JAR.

**24/24 server GameTests passed**, including genuine native crafting and advancement grants, fixed node positions and existing progression migration. The graphical-client walkthrough is still pending.

---

# Lya Companion 2.1.1 – GNU GPLv3

## License update

- The original Lya Companion code and custom artwork are now licensed under GNU GPLv3 (GPL-3.0-only).
- The complete GPLv3 text, copyright notice and existing NeoForge MDK MIT notice are included in the release JAR.
- No changes to gameplay, progress, recipes, controls or compatibility compared with 2.1.0.

Minecraft Java 1.21.1 • NeoForge 21.1.269 • Java 21.

Download `lyacompanion-2.1.1.jar` and replace the old mod JAR. Existing player data is unchanged.

Source code and license terms are available in this repository at the release tag.

---

# Lya Companion 2.1.0 - A Home for Lya

## What's new

- Craft a dormant pendant using amethyst, string, gold, a diamond and a bone.
- Prepare an owned dog bed and two bowls: one with food and one with water.
- Activate the pendant at the bed to summon Lya immediately in Survival.
- Refillable dog bowls hold four portions and visually reflect their contents.
- Lya can automatically eat and drink while idle near home; food restores hunger and health, water restores health.
- Replace a lost pendant without losing Lya, inventory or skill progression; its previous token is invalidated.
- New achievement, **A Home for Lya**. The Creative spawn egg is unchanged in Creative and cannot bypass Survival adoption.
- All existing 2.0.1 icon artwork and skill-tree design are retained.

## Compatibility

Minecraft Java 1.21.1 • NeoForge 21.1.269 • Java 21

Upgrade with a world backup and one mod JAR. Existing player data and legacy charms are migrated automatically.

## Testing

20/20 server GameTests and the Gradle build passed. Client-side code compiled; direct graphical-client verification remains pending.

## Downloads

- `lyacompanion-2.1.0.jar`: install into your instance's mods directory.
- Source is available in this repository. For exact recipes and controls, see the README and Czech user guide.

## Changes in earlier versions

See [CHANGELOG.md](CHANGELOG.md).
