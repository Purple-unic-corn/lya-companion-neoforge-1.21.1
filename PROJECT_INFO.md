# Project information

| Field | Value |
|---|---|
| Name | Lya Companion |
| Repository | Purple-unic-corn/lya-companion-neoforge-1.21.1 |
| Mod ID | lyacompanion |
| Project version | 2.3.0 |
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

2.3.0 adds a hold-G command wheel, guard/home orders, actual-item fetch and personality animations. 2.2.0 added 19 native advancements, a stable four-branch layout, server-side milestone tracking and legacy progression migration. The 2.1.0 A Home for Lya release introduced a craftable dormant pendant, dog bed and generic refillable bowls. Existing progress stays on the player record. Previous graphics, gameplay functions and stable registry IDs are retained.

Build and 31/31 server GameTests passed, including order authorization, fetch conservation, guard persistence, native advancement grants, layout and legacy migration. Live graphical-client verification remains pending.

## Files

- `src/`: implementation, resources and data pack recipes
- `gradle/`: included Gradle wrapper configuration
- `tools/`: reproducible asset generators and server test helper
- `design/`: skill tree design reference
- `README.md`, `INSTALLATION.md`, `CHANGELOG.md`, `RELEASE_NOTES.md`: documentation
- `NÁVOD.md`, `TESTY.md`: Czech user guide and verification history
