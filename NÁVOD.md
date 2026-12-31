# Lya – parťačka pro Minecraft Java Edition 1.21.1

Samostatný mod pro **NeoForge řady 21.1.x**, bez dalších modů. Testovaný vývojový build: NeoForge 21.1.269.
Lya je australská ovčačka red merle, má hnědé oči, huňatou náprsenku a nemá ocásek. Její model i pixelová textura jsou vlastní.

## Název modu

Nový název: **Lya - Dog Companion**. Nově sestavené JARy mají název `lyadogcompanion-<verze>.jar`. Starší vydání zůstávají pod původními názvy. Interní ID `lyacompanion` je zachováno kvůli kompatibilitě se světy.

## Instalace
1. Použij Minecraft Java 1.21.1 s NeoForge 21.1.x a Java 21.
2. Pokud aktualizuješ starší verzi, zavři Minecraft, zazálohuj svět a odstraň starý JAR z adresáře mods. Vlož soubor `lyadogcompanion-2.5.3.jar` do složky `mods` příslušné instalace/modpacku. V běžném launcheru na Windows je to typicky `%APPDATA%\.minecraft\mods`. Jiný launcher může mít vlastní složku instance.
3. Mod nejprve vyzkoušej v novém světě; před změnou existujícího světa si udělej zálohu.
4. V kreativním inventáři se objeví záložka Lya – parťačka. Vezmi si její vajíčko. V survivalu lze získat vajíčko pomocí povoleného příkazu `/give @s lyacompanion:lya_egg`. Lya se ve světě přirozeně negeneruje.

## Ovládání
- **Vajíčko**: pravým tlačítkem přivoláš Lyu. Vajíčko se promění v přívěsek s tlapkou. Jeden pes na hráče; další vajíčko nevytváří další kopii.
- **Přívěsek**: pravým klikem schováš Lyu. Dalším pravým klikem ji přivoláš; zapamatuje si zdraví a povel sedni.
- **Vyhrazený slot s tlapkou:** v inventáři se nachází nad slotem štítu (v kreativní záložce inventáře pod ním). Přetáhni do něj přívěsek nebo na něj v běžném inventáři klikni se Shiftem. Přívěsek zůstane vybavený, nezabírá ruku ani hotbar a uloží se spolu s hráčem; zůstává i po smrti hráče.
- **R** přivolá/schová Lyu, **Shift + R** zadá povel hledej, pokud máš přívěsek ve vyhrazeném slotu. Klávesy lze změnit v Nastavení → Ovládání → Lya – parťačka. Původní pravé kliknutí přívěskem v ruce stále funguje.
- **Prázdná ruka, pravý klik na Lyu**: pohlazení.
- **Přikrčení a pravý klik na Lyu prázdnou rukou**: sedni / následuj.
- **Maso (vlčí potrava), pravý klik na Lyu**: pokud je zraněná nebo má hlad, vyléčí až 5 bodů zdraví a doplní až 4 body sytosti. Není určena k rozmnožování.
- **Přikrčení a pravý klik přívěskem**: požádej Lyu o hledání. Pokud objeví cestou dostupný zajímavý blok v blízkém okolí, dovede tě k němu. Na krátký průzkum má 90sekundový interval. Hledá např. truhly, spawner, drahé rudy a další zajímavé bloky, ne tajemně vzdálené struktury přes celý svět.
- **Pelíšek**: najdeš v záložce nebo vyrobíš z pěti vln a tří prken (libovolné barvy a typy). Polož jej a klikni pravým tlačítkem prázdnou rukou, aby se uložil jako její domov. Po porážce se za 30 sekund (nebo dříve po vylepšení) vrátí zdravá do tohoto pelíšku, kde čeká vsedě; pokud pelíšek není dostupný, zotaví se v přívěsku. Přivolej ji znovu nebo jí dej povel následuj.

## Povelové kolečko (2.3.0)

![Navržené povelové kolečko](design/Lya-povelove-kolecko-navrh.png)

S platným vybaveným přívěskem a Lyou do 24 bloků podrž **G**. Najeď myší na směr povelu a klávesu uvolni. Střed kolečka nebo Escape volbu zruší. Klávesu můžeš změnit v nastavení ovládání; hra se během volby nezastaví.

| Povel | Chování |
|---|---|
| Následuj | Ukončí dosavadní povel; Lya tě následuje. |
| Zůstaň | Sedne si a čeká. |
| Hlídej | Drží se v oblasti 8 bloků kolem místa vydání povelu. Bojový postoj zůstává platný. |
| Domů | Po dostupné cestě se vrátí ke svému pelíšku v téže dimenzi (nejvýše 64 bloků), kde zůstane sedět. |
| Přines | Vyhledá předmět odhozený tebou do 8 bloků od tebe. Zvedne jeden kus do volné tlamy a přinese jej zpět. |
| Hledej | Otevře cílené hledání, stejný dosah a cooldown. |

Hlídej a Domů se uloží. Pokud Lyu odvoláš přes R a znovu přivoláš, začne tě následovat. Běžné sedni / následuj zůstává dostupné i přes pravý klik. Aport nebere cizí věci ani předměty vyhrazené jinému hráči. Pokud je tvůj inventář plný nebo povel přerušíš po zvednutí, předmět bezpečně zůstane v tlamě a můžeš ho vyjmout přes B. Aport nepřidává XP ani nevytváří další předměty.

## Cílené stopování (2.4.0)

Podrž **G**, vyber **Hledej** a uvolni klávesu. V druhém kolečku klikni na kategorii; podnabídka umožní hledat libovolný odemčený cíl nebo konkrétní typ. Escape se vrátí o krok či zavře nabídku.

| Kategorie | Základní hledání | Konkrétní cíle |
|---|---|---|
| Všechny cíle | Libovolný dostupný odemčený cíl | — |
| Rudy | Běžné rudy | Uhlí, železo, měď, křemen, zlato, lapis, redstone, diamant, smaragd, ancient debris |
| Truhly | Truhly, sudy | Truhla nebo sud |
| Zajímavé bloky | Běžné zajímavé bloky | Obsidián, včelí hnízdo/úl, glowstone, ametyst, spawner |
| Zvířata | Dostupná zvířata | Kráva, ovce, prase, slepice, králík, kůň/osel, vlk, kočka, liška, včela |
| Předměty na zemi | Dostupný spadlý předmět | Podle typu předmětu, který držíš v hlavní ruce |

**Odemykání:** stupeň Hledání 0 zpřístupní běžné kategorie; I konkrétní běžné cíle a vzor předmětu; II zlato, lapis, redstone a ametyst; III diamant, smaragd, ancient debris a spawnery. Ani obecná kategorie nebo Shift+R neobchází zámky. Původní intervaly 90/75/60/45 sekund zůstávají. Dosah určuje dovednost Dosah (12–24 bloků horizontálně, 5–10 svisle; mistrovský stopař 32/12).

Lya vede k nejbližšímu vhodnému dostupnému nálezu v načtené oblasti. Nekope, neprochází zdmi, neotvírá truhly a nepřivolává vzdálené chunky. Při pohybu uvidíš drobné okrové částice. Když se vzdálíš přes 12 bloků, počká; u cíle se ozve a počká, až se přiblížíš do 6 bloků. Pokud cíl zmizí, pohybuje se mimo oblast nebo nejde dosáhnout, ukončí hledání. Volba Následuj jej zruší. Při hledání předměty pouze najde, nepřesouvá; předměty vyhrazené jinému hráči nehledá. Pro návrat vlastního odhozeného předmětu použij samostatný povel Přines.

Úspěšné skutečné dovedení k bloku/zvířeti nadále přidává 3 XP dle cooldownu opakovaného cíle; nalezení předmětu na zemi pouze případný dosavadní 1 XP za povel s dvouminutovým cooldownem, aby se nedal opakovaně vydělávat XP odhazováním věcí. Stávající advancement Za čenichem zůstává.

## Inventář Lyi
- Nasaď **Lyin přívěsek s tlapkou** do vyhrazeného slotu. Stiskni **B** (lze přemapovat) nebo klikni na tlačítko s tlapkou vpravo vedle zelené knihy receptů. Bez přívěsku je tlapka viditelná šedě s nápovědou, při skutečně nasazeném přívěsku je aktivní. Když je místo obsazené viditelnými záložkami, widgety či sloty, tlačítko hledá volné umístění vedle knihy, nad inventářem nebo na jeho okraji. Při naprosto zaplněném rozhraní funguje B. Funguje pouze pro vlastníka Lyi s vybaveným přívěskem, také když je Lya schovaná nebo odpočívá. V GUI je živý náhled Lyi, pokud je načtená v aktuální dimenzi. Prázdný slot v tlamě má šedou ikonu otevřené tlamy; slot brašny šedou ikonu brašny. Nadpis je lokalizovaný podle jazyka hry.
- Otevření tlapkou je překryv celého okna Lyi nad ztmaveným neinteraktivním inventářem hráče, i při přepínání Výbava/Schopnosti. Zavři křížkem, Escape nebo klávesou inventáře (obvykle E): vrátíš se do původního hráčova inventáře. B z herního světa se chová jako dřív a zavře se rovnou do hry. Kliknutí mimo překryv neovládá pozadí. Před otevřením polož předmět z kurzoru; při zavření server standardně vrátí nesený předmět do inventáře (případný přesah jako běžný předmět u hráče).
- Levý slot: **tlama**, jeden kus libovolného předmětu. Nese ho viditelně. Meče jí přidávají své základní útočné poškození k jejím 5 bodům poškození; nejde o další nezávislé útoky ani o přenos očarování.
- Pravý slot: **Psí brašna / Dog Saddlebag**. Malá brašna odemkne 4 sloty, střední 8 a velká 12 (4 × 3); věk určuje největší směnitelnou brašnu, ne kapacitu nasazené. Před sundáním je nutné úložné sloty vyprázdnit. Brašny jsou viditelné na těle Lyi. Předměty, brašna i postoj se uloží k vlastníku, takže přetrvají schování, opětovné přivolání, zotavení po smrti i uložení hry.
- Recept brašny: 5 kůží, tyčka a 2 provázky. V crafting tabulce přesně takto:

  | Kůže | Kůže | Kůže |
  |---|---|---|
  | Kůže | Tyčka | Kůže |
  | Provázek | volné | Provázek |

  ID předmětu: `lyacompanion:dog_saddlebag`. Najdeš ho také v kreativní záložce Lya.
- **Pochodeň a pochodeň duší** v tlamě vydávají světlo úrovně 15 (dosah až 14 bloků ve volném prostoru), jiné světelné bloky nejvýše úroveň 10, glowstone dust, glow berries, glow ink sac, blaze rod a magma cream úroveň 7. Nejde o zapalování: světlo tvoří dočasný neviditelný zdroj pouze ve volném vzduchu. Při pohybu starý zdroj zhasne nejpozději po několika tickách v načtené oblasti; v nenačteném chunku po jeho opětovném načtení. Bloky se nenahrazují a zdroj nemá žádné dropy.
- Tlačítko nahoře cyklí postoje: **Normální** (brání sebe a majitele, pomůže při útoku), **Mírumilovná** (neútočí), **Agresivní** (sama hledá vhodné nepřátelské moby v okolí, neútočí na majitele ani spojence). Při najetí na tlačítko se zobrazí vysvětlení právě zvoleného postoje. Povel sedni má přednost před aktivním hledáním nepřátel.
- Přidrž **Shift** a zamiř na Lyu. Nad jménem uvidíš srdíčka pro aktuální maximální zdraví (na začátku 12 srdíček, 24 HP), včetně číselné hodnoty. Zdraví je také v inventáři.
- Pod vybavením jsou stejné stavové ukazatele jako v HUD hráče: 12–18 srdíček (24–36 HP podle vylepšení), 10 ikon jídla (20 bodů sytosti) a zelený pruh XP s úrovní. Najetím myší zobrazíš přesné hodnoty.
- Lya začíná plně sytá, i ve starším uloženém světě. Sytost klesá o bod za 2 minuty aktivního času, když nesedí; v přívěsku neklesá. Hlad nezpůsobuje poškození. Krmení masem doplní 4 body sytosti.
- Lya má vlastní XP, level, body, naučené schopnosti a prestiž. Vše přetrvá schování, smrt, pelíšek i uložení světa. XP hráče se nemění.

## Stavové emoji ve světě
- Nad Lyou se automaticky zobrazí světlá chatová bublina s pixelovým emoji masa, když má nejvýše 10 z 20 bodů sytosti, a prasklé srdce, když má nejvýše polovinu zdraví (běžně 12 z 24 bodů).
- Kritická sytost (4/20 a méně) a kritické zdraví (čtvrtina maxima a méně, běžně 6/24) mají červenou variantu s vykřičníkem. Obě emoji mohou být vidět současně v jedné bublině s ocáskem směrem k Lye.
- Ikony uvidí majitel do 24 bloků, když Lyu vidí, bez nutnosti držet Shift. Po krmení nebo uzdravení zmizí, jakmile se hodnoty dostanou nad hranici upozornění. Nevyskakují v inventáři a nenarušují jméno ani detail srdíček při Shiftu. Hra nepřidává nový postih za hlad ani nemění dosavadní schopnosti.

## Volný průchod, ochrana a odpočinek
- Hráči mohou projít skrz Lyu bez vzájemného odstrkování. S pevnými bloky a ostatními moby má stále běžné kolize. Stále ji lze hladit, krmit, ovládat a zaměřit.
- Její majitel jí nemůže ublížit přímým útokem, střelou ani jiným poškozením, které hra přímo připíše majiteli. Ostatní hráči, mobové a prostředí ji mohou zranit jako dřív.
- Když se hráč alespoň 30 sekund nehýbe, nerozhlíží ani nedělá herní akce a Lya je bezpečně nablízku, střídá ležení s jemným dýcháním (6–12 s), protažení (2 s), čmuchání s pomalým průzkumem (5–9 s) a naklánění hlavy (2,25 s). Při pohlazení nebo setkání po delším odloučení reaguje srdíčky, zvukem a nakloněním hlavy. Cesty vybírá nejvýše 3 bloky od hráče a přeruší je, pokud se vzdálí. Pohyb, rozhlédnutí, použití předmětu, boj nebo nebezpečí ji probudí. Povel sedni a hledání pokladů mají přednost; idle není povel sedni a neukládá se.
- Ležení a čmuchání mají vlastní vizuální pózy, brašna i předmět v tlamě jsou dále viditelné.

## Automatické schopnosti
- Věrná ochočená parťačka: následuje tě, chrání tě a pomáhá útočit na tvůj cíl.
- V blízkosti hráče a pokud nesedí: Lya nabízí **jen odemčené** podpůrné schopnosti. Všechny čtyři se v nové verzi odemykají za dovednostní bod; jejich úroveň určuje sílu i délku bonusu.
- První možnost najít poklad po 3 minutách, potom náhodně mezi 4 a 8 minutami (s vylepšením až 2–4 minuty), pokud je Lya aktivní nablízku. Může přinést jídlo, suroviny, vzácně smaragd či diamant, případně tě vést k dostupnému zajímavému místu. Má-li plný inventář hráč, předmět se objeví u něj.
- Pokud se hodně vzdálí nebo změníš dimenzi a Lya nesedí, nehlídá a není na cestě domů, přivolá se k tobě. Záznam vlastníka umožní starou kopii odstavit při načtení.

## Levelování a strom schopností (2.0.0)
Otevři inventář Lyi klávesou **B** a zvol druhou záložku **Schopnosti**. Čtyři barevné větve obsahují 16 nezávislých schopností; jednotlivé stupně se učí postupně, bez povinné specializace. Kliknutím na kartu utratíš body, pokud jich máš dost. Nápověda ukazuje aktuální bonus, další stupeň a cenu. Po přechodu na Výbavu zůstávají všechny předměty v příslušných slotech. Dovedností se nelze učit v menu bez přívěsku.

### XP a cena
- Úroveň 0 začíná se 7 XP do další úrovně. Každý level potřebuje `min(120, 7 + 2 × aktuální level)` XP. Po dosažení levelu 57 je cena vždy 120 XP, bez herního limitu levelu. Každý dosažený level se započítá do volných bodů.
- První stupeň za 1 bod, druhý za 2, třetí za 3. Jedna plná schopnost za 6 bodů, všech 48 stupňů za 96. Celý strom můžeš dokončit nejdříve na levelu 96 (8 271 XP).
- XP: 5 za vlastní smrtící útok na moba, 2 za pomoc v boji (majitel porazí cíl, který Lya právě zasáhla), 2 za poklad, 3 za úspěšné dovedení k místu (stejné místo má 10minutový cooldown), 1 za každých 100 bloků společné chůze bez teleportů, 1 za užitečné krmení nebo povel (120 s cooldown pro každou kategorii), 1 za skutečné vyléčení hráče nebo 2 za ochranu/pomoc v obraně (60 s cooldown). Mistrovská pomoc může přinést 2 XP. Samotné čekání XP nedává.
- Starší uložené levely zůstávají, rozpracovaný level se poměrně převede na novou křivku; všechny dosažené levely lze využít jako body, maximum běžných investic je 96.

### Stupně I / II / III
| Větev | Schopnost | Účinky stupňů |
|---|---|---|
| Boj | Kousnutí | +1 / +2 / +3 poškození k základu 5 a případnému meči |
| Boj | Rychlost útoku | přibližně +10 / +20 / +30 % |
| Boj | Kritický zásah | 5 / 10 / 15 % šance, +50 % poškození |
| Boj | Obranný instinkt | +1 / +2 / +3 poškození mobovi, který právě zranil majitele |
| Ochrana | Zdraví | 28 / 32 / 36 HP |
| Ochrana | Regenerace | 1 HP každých 30 / 20 / 12 s mimo boj při sytosti ≥10 |
| Ochrana | Odolnost | 5 / 10 / 15 % méně poškození (mimo zdroje obcházející nezranitelnost) |
| Ochrana | Zotavení | 25 / 20 / 15 sekund |
| Podpora | Léčení hráče | 1 / 1,5 / 2 srdíčka každých 35 / 30 / 25 s |
| Podpora | Rychlost | I na 8 s / I na 14 s / II na 14 s každých 20 s |
| Podpora | Štěstí | I na 8 s / I na 14 s / II na 14 s každých 20 s |
| Podpora | Odolnost hráče | I na 5 s / I na 8 s / II na 8 s každých 20 s |
| Průzkum | Dosah | 16 / 20 / 24 bloků horizontálně, 6 / 8 / 10 svisle |
| Průzkum | Poklady | 3–6 / 2–5 / 2–4 minut |
| Průzkum | Vzácnost | 12 / 15 / 20 % za smaragd či diamant |
| Průzkum | Hledání | 75 / 60 / 45 s cooldown a postupné odemykání konkrétních i vzácných cílů |

### Prestiž
Po naučení všech 48 stupňů se v druhé záložce odemkne pohled Prestiž. Za každých dalších 10 levelů nad level 96 (106, 116, 126, 136…) získáš 1 prestižní bod a číslovaný odznak. Všechny dovednosti zůstávají. Každá mistrovská schopnost stojí 1 prestižní bod:
- **Strážný anděl** – při zdraví majitele ≤25 % vyléčí 2 srdce a dá odolnost II na 10 sekund; cooldown 5 minut.
- **Mistrovský stopař** – dosah 32 bloků horizontálně / 12 svisle, 25% šance na vzácné poklady.
- **Bojová souhra** – +2 poškození cíli, kterého majitel zasáhl v uplynulých 8 s.
- **Druhá šance** – přežije smrtící zásah s jedním srdcem, dostane 3 s odolnosti II; cooldown 10 minut. Poškození obcházející nezranitelnost neblokuje.
Prestiž se nezastaví po naučení mistrovských schopností: v rozhraní jsou tituly, nad jménem Lyi odznak a při zvýšení prestiže částice. Po naučení všech čtyř mistrovských schopností se u aktivní Lyi občas objeví jemný kosmetický efekt; od prestiže 10 má jinou podobu. Žádné nekonečné zvyšování poškození.

## Pro vývoj
Zdrojový projekt používá Java 21, oficiální NeoForge ModDevGradle MDK a Gradle wrapper. Sestavení: `gradlew.bat build` (Windows) nebo `./gradlew build` (Linux). První sestavení potřebuje internet. Výsledný JAR najdeš v `build/libs`. Automatické serverové testy bez grafických a zvukových podkladů klienta: `python tools/run_headless_tests.py`. Generátor vlastních textur a herních JSON souborů je `tools/make_assets.py` (Python s Pillow).

## Vzhled 2.0.1

Strom zachovává čtyři sloupce a všechny původní karty. Obě záložky používají úplně stejný vanilla XP bar. Aktuální sada má 50 souborů 16×16 px s původní průhledností; ve hře se vykreslují do stejných logických slotů. Dodanou grafiku lze upravit v `tools/custom_icons/` a přenést do prostředků spuštěním `python tools/apply_custom_icons.py`. Tím se všech 50 PNG přenese beze změny do 64 cílových textur, včetně kopií advancementů v atlasu předmětů. Materiálová textura 3D přívěsku zůstává samostatná.


## Domov pro Lyu (2.1.0) – získání v survivalu

1. Vyrob **neaktivní Lyin přívěsek** (`lyacompanion:dormant_charm`):

   ```
   A S A
   G D G
   G K G
   ```

   A = úlomek ametystu, S = provázek, G = zlatý ingot, D = diamant, K = kost. Celkem 2 ametysty, 1 provázek, 4 zlaté ingoty, 1 diamant a 1 kost.

2. Vyrob a polož stávající psí pelíšek (5 vlny + 3 prkna). Kdo pelíšek položí, je jeho vlastníkem.
3. Vyrob dvě univerzální psí misky (`lyacompanion:pet_bowl`). Každá:

   ```
   I B I
     I
   ```

   I = železný ingot, B = běžná dřevěná miska. Středová dřevěná miska zabraňuje kolizi s vanilla receptem na kbelík.
4. Polož je nejvýše 2 bloky od pelíšku (včetně rovin nad/pod; eukleidovská vzdálenost). Naplň jednu alespoň jednou lahvičkou čisté vody, druhou alespoň jedním předmětem z běžného psího krmiva (Minecraft `wolf_food`, například vařené kuře). Voda vrátí prázdnou skleněnou lahvičku.
5. Pravým tlačítkem s neaktivním přívěskem klikni přímo na pelíšek. Musí být dost místa pro Lyu. Přívěsek se přemění na aktivovaný, Lya se objeví okamžitě na pelíšku se srdíčky a zaštěknutím, odemkne se achievement „Domov pro Lyu“. Obsah misek se tím nespotřebuje.
6. Aktivovaný přívěsek vlož do vyhrazeného slotu; fungují dosavadní R, Shift+R, B a tlačítko tlapky. Mazlíček začne na levelu 0; leveluje jako dříve.

### Misky
- Každá miska pojme 4 porce jediného druhu. Prázdná miska přijme vodu nebo krmivo; naplněnou lze přidávat jen stejný druh. Pravý klik s prázdnou rukou ukáže počet porcí. Shift + pravý klik s prázdnou rukou obsah vylije/vyprázdní. Po zničení misky obsah propadne, prázdný blok lze sebrat.
- Lya využívá dostupné misky u svého pelíšku při nečinnosti majitele, mimo boj, bez explicitního sednutí a pokud je poblíž. Cena je jedna porce za nejméně 5 sekund: jídlo +4 hlad a až +5 HP, voda až +2 HP. Nepotřebuje samostatný ukazatel žízně. Je-li hladová, hledá nejdřív jídlo; zdravá a sytá misek neubývá.
- Při návratu k aktivitě hráče nebo boji se hledání misky přeruší. Nelze využívat vzdálené misky či misky u cizího pelíšku.

### Obnova přívěsku a staré světy
- Pokud ztratíš aktivovaný přívěsek, vyrob další neaktivní a použij ho na vlastní připravený pelíšek. Misky musí být opět naplněné. Původní přívěsek přestane fungovat; nová Lya nevznikne a aktivní zůstane stejná. Úroveň, XP, prestiž, inventář i zdraví jsou uloženy u hráče jako dříve.
- Pokud je starý pelíšek zničen, můžeš položit nový svůj pelíšek a misky. Kliknutím prázdnou rukou také nastavíš nový domov stávající Lyi.
- Existující hráči mají stále svoji Lyu a dosavadní přívěsek. Prvním použitím/otevřením jejího inventáře se původní neznačený přívěsek spáruje s vlastníkem, bez resetu dovedností. Misky jsou povinné jen pro první aktivaci nebo obnovu, nikoli pro běžné přivolávání.
- Vajíčko pro přivolání Lyi je stále v Creative; v Survivalu ho nelze použít jako zkratku.

## Licence (2.1.1)

Vlastní mod včetně kódu a vlastní grafiky je nyní pod GNU GPLv3 (GPL-3.0-only). Plné znění je v souboru LICENSE; původní šablona NeoForge má samostatné oznámení TEMPLATE_LICENSE.txt. Verze 2.1.1 nemění herní funkce.


## Advancementy Lyi (2.2.0)

Ve verzi 2.4.1 jsou opravené vlastní ikonky (chybné fialovo-černé textury). Dříve dosažené advancementy se nemění.

V Minecraft Advancements (obvykle klávesa L) se objeví vlastní záložka **Lya - Dog Companion** po vyrobení neaktivního přívěsku nebo získání Lyi. Klasické ikony a rámečky ukazují odemčené a dosud neodemčené milníky; název a popis zobrazí najetí na ikonu. Další uzly se odhalují podle standardního chování vanilla advancementů.

| Větev | Milník | Podmínka |
|---|---|---|
| Domov | První krok | První krok: vyrob neaktivní přívěsek. |
| Domov | Domov pro Lyu | Připrav pelíšek, vodu a jídlo a aktivuj Lyin přívěsek. |
| Péče | Dobrou chuť! | Poprvé nakrm Lyu. |
| Péče | Na zdraví! | Lya se poprvé napije z misky. |
| Péče | Chvilka odpočinku | Lya si dobrovolně odpočine u svého majitele. |
| Péče | Vždy se vrátím | Lya se zotaví ve svém pelíšku. |
| Dobrodružství | Společná cesta | Ujděte společně 1 000 bloků. |
| Dobrodružství | Co to tu je? | Lya přinese první poklad. |
| Dobrodružství | Vzácný čmuchal | Lya přinese diamant nebo emerald. |
| Dobrodružství | Za čenichem | Lya tě dovede k zajímavému místu. |
| Boj | První vítězství | Lya porazí nepřítele. |
| Boj | Dobrý tým | Společně s Lyou porazíte označeného nepřítele. |
| Boj | Tvá ochránkyně | Lya poprvé úspěšně brání hráče. |
| Dovednosti | Rosteš! | Odemkni první schopnost. |
| Dovednosti | Specialistka | Vylepši libovolnou schopnost na stupeň III. |
| Dovednosti | Zkušená parťačka | Dosáhni levelu 25. |
| Dovednosti | Mistryně | Odemkni všech 48 stupňů běžného stromu. |
| Dovednosti | Nová kapitola | Dosáhni první prestiže. |
| Dovednosti | Legendární Lya | Odemkni všechny čtyři mistrovské schopnosti. |


- Vlastní záložka má standardní rozměry a čtyři větve, uspořádané podle schváleného návrhu. Zlaté rámečky označují splnění. Úkoly, cíle a výzvy poznáš podle tvaru rámečku.
- Poklad se počítá pouze skutečně nalezeným předmětem od Lyi; vzácný poklad je diamant nebo emerald. Dovedení vyžaduje, aby majitel došel do šesti bloků od místa (nejdéle do 60 sekund po příchodu Lyi). Chůze se sčítá od této verze, bez teleportování, mountů nebo létání.
- Bojové milníky se neodemknou za bezbranná hospodářská zvířata. Společný boj vyžaduje skutečné zásahy obou parťáků do stejného nepřítele. Obrana vyžaduje úspěšný úder proti nepříteli, který nedávno zranil majitele.
- Aktualizace existujícího světa zachovává starý advancement Domov pro Lyu, level, zkušenosti a schopnosti. Pokud už Lyu vlastníš, dostaneš úvodní milníky a odměny za prokazatelně dosažené úrovně, schopnosti a mistrovství. Staré události, které nebyly zaznamenány (například počet ušlých bloků a vzácný nález), se začnou počítat od nové verze.
- Advancementy nemění ekonomiku XP; jsou odměnou za hraní bez dodatečných předmětů a zkušeností.


## 3D přívěsek (2.5.1)

Aktivní Lyin přívěsek je prostorový model s izometrickou rotací jako vanilla bloky. Závěsné očko je průchozí a reliéf tlapky je z obou stran. Neaktivní přívěsek, způsob aktivace, inventář, postup a advancementy fungují stejně jako dříve. Během testování používej dodaný JAR a zálohu světa.

## Životní etapy (2.5.0)

| Věk | Podmínky | Základní životy / poškození | Povolené brašny |
|---|---|---|---|
| Puppy | nová adopce | 12 / 2 | 4 |
| Teen | level 5, 250 bloků, 3 péče | 18 / 3,5 | 4, 8 |
| Adult | level 12, 1000 bloků, 8 péčí | 24 / 5 | 4, 8, 12 |

Péče: platné krmení, pohlazení nebo použití misky, nejvýše jednou za 120 sekund pro všechny typy dohromady. V inventáři najeď na věk: tooltip ukáže všechny tři podmínky. Automatický růst vyžaduje bezpečné okolí a blízkost živého majitele. Růst zachovává naučené bonusy, poškození, brašnu, postup i pelíšek.

Brašny: základní crafting = 4 sloty; 2 malé = 8; 3 malé nebo střední + malá = 12. Větší typ nasadíš až v daném věku, včetně ověření Shift+kliknutí. Existující brašny ze starší verze zůstávají velké. Vždy před výměnou vyprázdni náklad. Nově vzniklá Lya je štěně, dříve uložená Lya zůstává dospělá.

## Nový 3D pelíšek (2.5.3)

Pelíšek je detailní prostorový model, včetně izometrického zobrazení v inventáři. Recept, registrace, aktivace přívěsku, vlastnictví a respawn jsou beze změny. Tato verze zahrnuje i 3D přívěsek a novou sadu ikon. Jde o testovací vydání; před instalací zálohuj svět.
