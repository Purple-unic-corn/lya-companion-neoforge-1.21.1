# Lya – Dog Companion | multi-loader vývoj

Výchozí stav: veřejná verze 2.5.3 pro Minecraft Java 1.21.1 / NeoForge 21.1.269, původní mod ID `lyacompanion`, GPL-3.0-only. Tento vývojový strom je určen pro samostatnou větev `multiloader`, oddělenou od produkční větve `main` a tagu `v2.5.3`. Nejde o nové zveřejněné vydání. Úpravy platformových modulů nemění sestavení v kořeni původního projektu.

## Podporované a plánované cíle

| Projekt | Minecraft | Loader | Java | Stav |
|---|---|---|---|---|
| `neoforge-1.21.1` | 1.21.1 | NeoForge | 21 | vývojová kopie: build a 49/49 GameTests prošly |
| `forge-1.20.1` | 1.20.1 | Forge 47.4.32 | 17 | alpha: build a 49/49 GameTests prošly; vizuální test klienta zbývá |
| `fabric-1.21.1` | 1.21.1 | Fabric 0.20.1 / API 0.116.19 | 21 | alpha.1: build a 49/49 GameTests prošly + doplňkový test persistence (50/50); vizuální test klienta zbývá |
| 26.3 | 26.3 | NeoForge | podle oficiálního toolchainu | pozdější fáze |
| 26.4.1 | 26.4.1 | NeoForge | podle oficiálního toolchainu | až po stabilizaci loaderu |

## Sdílený základ

`common/src/main/resources/assets/lyacompanion` obsahuje 136 původních grafických a jazykových zdrojů: textury, 3D modely, GUI, lokalizaci a blockstates. `common/src/main/java/cz/lyacompanion` obsahuje 5 stabilních částí herních pravidel: pořadí a ceny schopností, povely, mastery, zdravotní výstrahy a umístění tlačítka tlapky. Kód je kompatibilní s Java 17 a má samostatný test bez Minecraftu.

Každý loader má vlastní adapter a vlastní Gradle build. Logika vázaná na Minecraft (skutečné entity, persistence, inventory, síťové zprávy, vstup, renderer, game testy) se musí portovat a testovat vzhledem ke konkrétnímu API. Forge 1.20.1 používá jiné formáty item stacků a datapacku, Fabric má vlastní registraci, networking a lifecycle; nelze je vydávat pouhým přejmenováním JAR.

Před sestavením ověř/synchronizuj společné zdroje, bez přepisování rozdílných platformových souborů:

```bash
python tools/sync_common.py neoforge-1.21.1 forge-1.20.1 fabric-1.21.1
# --apply pouze kopíruje chybějící nebo potvrzené nezměněné soubory.
python tools/sync_common.py --apply neoforge-1.21.1 forge-1.20.1 fabric-1.21.1
```

Skript odmítne nezkontrolované rozdíly; případné loader-specific výjimky je třeba posoudit a zaznamenat. Společný základ je kanonickým zdrojem grafiky a testovaných čistých pravidel, další herní moduly se mají postupně přesouvat do sdíleného zdroje až po prokázání shodného chování. Neprohlašujeme zbytek kódu za plně sjednocený.

## Ověření

1. Sestavit JAR pro správný loader a Javu, zkontrolovat `gradlew build`.
2. Ověřit shodu assetů, metadata a datapack: `python tools/verify_artifact.py <platforma> <cesta k JAR>`.
3. Projít původní scénáře (získání Lyi, růst, péče, 4/8/12 slotů podle věku, přívěsek, návrat/pelíšek, povely, hledání, XP, prestiž, 16 schopností, GUI, advancementy a persistence). U každého portu skutečně spustit dedicated server a klient, otestovat síť a interakce, nikoli jen kompilaci.
4. Zveřejnit až po průchodu relevantními testy a výslovném schválení. Na CurseForge se jednotlivé kombinace přidávají jako samostatné soubory do stejného projektu, s přesnými tagy. MCP Authors je teď nastaven pro NeoForge 1.21.1 – před nahráním dalších loaderů rozšířit jeho pevnou validaci a jednoznačné identifikátory verzí; nezměnit bezpečnostní pojistky.

Vydání JAR pro různé loadery nebo Minecraft verze není důkaz kompatibilní migrace uloženého světa. Stejný mod ID je nutný, ale není dostatečný. U existujících save dat používej zálohu a oddělený testovací svět, zvlášť při downgrade z 1.21.1 na 1.20.1.

## Plán začlenění do repozitáře

Samostatný vývojový strom s verzovanými společnými zdroji, třemi loader-specific moduly a ověřovacími skripty. Původní veřejný repozitář a tag v2.5.3 zůstávají beze změny. Grafické podklady a původní licenční oznámení zůstávají zachovány. Žádné tokeny, lokální build cache ani testovací světy do repozitáře nebo JAR.

## Sestavení z GitHubu

```bash
git clone --branch multiloader https://github.com/Purple-unic-corn/lya-dog-companion-neoforge-1.21.1.git
cd lya-dog-companion-neoforge-1.21.1/multiloader
python tools/build_matrix.py neoforge-1.21.1 fabric-1.21.1 --java21 /path/to/jdk21
python tools/build_matrix.py forge-1.20.1 --java17 /path/to/jdk17
```

Případně otevřete příslušnou platformovou složku a spusťte `./gradlew build` (na Windows `.\gradlew.bat build`) se správným JDK. JAR je v `build/libs` dané platformy. Nepoužívejte JAR jiného loaderu ani současně dva JAR se stejným mod ID. Pro Fabric nainstalujte Fabric API 0.116.19+1.21.1 a Fabric Loader 0.20.1; pro Forge 1.20.1 Forge 47.4.32; pro NeoForge 1.21.1 NeoForge 21.1.269.

Ověřené výsledky, hash původních testovacích JAR a omezení jsou v [verification/RESULTS-CZ.md](verification/RESULTS-CZ.md). Samostatný doplňkový Fabric test je pouze doklad, není součástí produkčního JAR.
