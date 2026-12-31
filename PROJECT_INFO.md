# Project information

| Field | Value |
|---|---|
| Name | Lya - Dog Companion |
| Repository | Purple-unic-corn/lya-dog-companion-neoforge-1.21.1 |
| Mod ID | lyacompanion |
| Project version | 2.5.0 |
| Build filename | lyadogcompanion-&lt;version&gt;.jar |
| Persistent mod ID | lyacompanion |
| Minecraft | Java Edition 1.21.1 |
| Loader | NeoForge 21.1.269 |
| Language | Java 21 |
| Build | Gradle + NeoForge ModDevGradle |
| Localizations | Czech and English |
| Dependencies | None beyond Minecraft and NeoForge |
| License | GPL-3.0-only (NeoForge template: MIT) |

## Scope

A personal red merle Australian Shepherd companion. Server-owned persistent state enforces one Lya per player and a single current activated charm. Client code provides the model and UI; server code validates adoption, gear, abilities, recovery and purchase actions.

## Current release

2.5.0 adds distinct age stages, safe growth, age-gated saddlebag tiers and growth advancements. 2.4.3 fixes offline owner recovery and independent search cooldowns. 2.4.2 adds a modal equipment/skills overlay and collision-aware inventory button. 2.4.1 repaired the custom advancement icons without modifying progression. 2.4.0 added targeted tracking, rank-gated search categories and specific targets, and a visible scent trail. 2.3.0 added a hold-G command wheel, guard/home orders, actual-item fetch and personality animations. 2.2.0 added 19 native advancements, a stable four-branch layout, server-side milestone tracking and legacy progression migration. The 2.1.0 A Home for Lya release introduced a craftable dormant pendant, dog bed and generic refillable bowls. Existing progress stays on the player record. Previous graphics, gameplay functions and stable registry IDs are retained.

Build and 49/49 server GameTests passed, including target rank authorization, actual block, animal and sample searches, lost-target safety, owner arrival and previous progression. The 14 custom advancement icons pass the atlas regression check; the icon hotfix was confirmed in game; the modal UI was verified in game. The 2.5.0 growth and bag features passed server, static geometry/texture checks and a live single-player client walkthrough. Growth transitions were triggered by actual walking after setting near-threshold test progress. Live multiplayer testing remains pending.

## Files

- `src/`: implementation, resources and data pack recipes
- `gradle/`: included Gradle wrapper configuration
- `tools/`: reproducible asset generators and server test helper
- `design/`: skill tree design reference
- `README.md`, `INSTALLATION.md`, `CHANGELOG.md`, `RELEASE_NOTES.md`: documentation
- `NÁVOD.md`, `TESTY.md`: Czech user guide and verification history
