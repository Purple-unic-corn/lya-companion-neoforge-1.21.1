# Lya - Dog Companion – Fabric 1.21.1 (vývojový port)
 
Samostatná vývojová větev původního Lya 2.5.3 (NeoForge 1.21.1). Identifikátor modu zůstává `lyacompanion`; grafika, datové zdroje, modely a herní logika vycházejí z původní verze. Licence GPL-3.0-only.
 
## Spuštění
- Minecraft Java Edition 1.21.1
- Java 21
- Fabric Loader 0.20.1 nebo novější kompatibilní verze
- Fabric API 0.116.19+1.21.1
- Fabric JAR instalovat na klienta i server; nepoužívat spolu s NeoForge nebo Forge verzí.
- Testovat s novým světem či zálohou. Přenos uložených hráčských dat mezi NeoForge a Fabric nebyl ověřen; hráčská NBT a příslušenství jsou ukládány Fabric mixinem místo NeoForge attachment.
 
## Sestavení
```powershell
.\gradlew.bat build
.\gradlew.bat compileGametestJava
.\gradlew.bat runGametest
```
 
GameTest je samostatný vývojový source set. Výsledný hratelný JAR nemá testovací třídy ani testovací struktury. 
 
## Rozdíly loaderu
Fabric používá nativní registry a lifecycle eventy, PayloadTypeRegistry a Server/ClientPlayNetworking, rozšířená menu Fabric API, renderer a keybind registrátory. Původní herní logika, modely, textura, XP, schopnosti, postup jednotlivých etap a předměty byly zachovány jako zdroj. Ochranné XP používá Fabric event po zásahu, s kontrolou resistance efektu, zdroje a aktivního ochranného buffu. Shift+R je vyhodnocen stavem Shift při stisknutí R. Kompatibilita ostatních modů a živý multiplayer vyžadují další test.
 
Stav: vývojová alpha; nepovažovat za stabilní vydání bez ověřených testů a samostatného klientského testu.
 
## Výsledek ověření 31.12.2026
- Java Temurin 21.0.13.1, Gradle 9.2.0, Fabric Loom 1.13.6
- Kompilace hlavního zdrojového kódu a všech testů úspěšná.
- Reálný Fabric GameTest server Minecraft 1.21.1: **49/49 povinných testů prošlo** (3,393 s).
- 91 tříd v remapovaném hratelném JAR, 169 zdrojů lyacompanion, bez testovacích tříd a pet_test.nbt, bez NeoForge metadata.
- Živý klientský test, vizuální GUI, multiplayer a migrace existujícího světa mezi loadery zatím neověřeny.
