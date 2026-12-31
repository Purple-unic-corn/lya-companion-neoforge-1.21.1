# Forge 1.20.1 backport — alpha

Based on Lya - Dog Companion 2.5.3 for Minecraft Java 1.21.1 NeoForge; original mod ID `lyacompanion`, assets, and GPL-3.0-only licensing retained. The Forge port is isolated; original NeoForge source and release are unchanged.

## Build and verification

- Minecraft 1.20.1 only; Forge 47.4.32 or newer in 47.x; Java 17 runtime and target bytecode.
- Official Forge MDK with Gradle 9.8.2, ForgeGradle 7.0.42, Renamer 1.1.8. Use a current Java 17 update (tested Temurin 17.0.21.1); Mavenizer also provisions Java 25 for its own build tooling through Foojay. Old JDK 17.0.4 fails compiling vanilla generic records.
- `gradlew build runGameTestServer` (Windows: `gradlew.bat build runGameTestServer`). Builds renamed production JAR, excludes dev-only test classes/fixture, runs 49 gameplay GameTests. On 2026-12-31 all 49 required GameTests passed under actual Forge 47.4.32; build exit 0. First run caught a version-specific Wolf tame-load reset of companion health/max-health; fixed and reran unchanged suite successfully.
- Use the renamed JAR without `-unobfuscated` in its filename. Do not mix Forge and NeoForge binaries. Do not downgrade an existing 1.21.x world to 1.20.1. Test in a new world and back up existing saves.

## Compatibility notes

This backport uses 1.20.1 NBT custom data, Forge player capabilities, Forge SimpleChannel, version-specific data pack formats and registry names, and an item-entity accessor for pickup/thrower IDs. The 1.21.1 native recipe-crafted advancement trigger is implemented via Forge's authoritative crafting event. Minecraft 1.20.1 has no trial spawner, so that target includes standard spawners only.

Alpha limitations: live client GUI, visual appearance, multiplayer and cross-loader world migration have not been independently tested. Server gameplay GameTests passing is not a guarantee of those scenarios. Do not publish as stable before client verification.
