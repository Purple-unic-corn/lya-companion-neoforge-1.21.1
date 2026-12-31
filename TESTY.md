# Ověření verze 1.2.1

Java 21, Minecraft 1.21.1, NeoForge 21.1.269. Gradle sestavení prošlo bez chyb. Skutečný NeoForge GameTestServer bez grafického klienta potvrdil všech devět testů:

1. Vajíčko -> přívěsek, přivolání, ukrytí a opětovné přivolání, zachování zdraví a povelu sedni.
2. Zotavení a návrat do registrovaného pelíšku po simulované porážce.
3. Krmení, povely sedni/následuj a pohlazení.
4. Zotavení do přívěsku, pokud pelíšek není dostupný.
5. Nový slot přijímá pouze jeden přívěsek; přesun Shift-kliknutím do/z vyhrazeného slotu bez ztráty nebo duplikace; zachování jména předmětu po uložení a načtení.
6. Ovládání vybaveného přívěsku (serverová obsluha klávesy): přivolání, ochrana proti opakovanému rychlému stisknutí, ukrytí, zákaz použití bez vybaveného přívěsku.

7. Inventář parťačky pouze pro vlastníka s nasazeným přívěskem, přesně 14 vlastních slotů (tlama, brašna, 12 úložných) a 36 hráče, omezení typu a množství předmětů, přenos Shift-kliknutím, zamčení prázdné brašny po sundání a zákaz sundání plné brašny; menu přestane platit po odebrání přívěsku.
8. Brašna, pojmenovaný předmět v posledním úložném slotu, meč v tlamě a postoj přetrvají schování, opětovné přivolání, zotavení po smrti a uložení/načtení hráče; meč přidává poškození.
9. Mírumilovný postoj zakáže útok a vyčistí bojový cíl; normální umožní cíl, pochodeň a dušová pochodeň mají vyšší intenzitu než jiný svítící blok, nesvítící předmět nesvítí, dočasný světelný blok se skutečně umístí a po schování Lyi zmizí.

Serverové mixiny byly skutečně aplikovány. Cíle klientských mixinů byly zkontrolovány proti přesné verzi herního kódu. Grafický klient, vzhled nového inventáře, vykreslení brašny, předmětu a srdíček, skutečné vizuální šíření světla a fyzické stisky kláves nebyly v tomto prostředí spuštěny. Implementace klienta byla přeložena proti Minecraftu 1.21.1; serverové testy nejsou grafickou zkouškou. Doporučen první pokus v testovacím světě, před aktualizací existujícího světa záloha.

## Změny rozhraní 1.2.1

Opakovaně prošlo všech 9 serverových testů. Překlad klientské části prošel; ověřené názvy, typy a signatury cílových metod a polí InventoryScreen proti NeoForge 21.1.269. V JAR jsou obě průhledné ikony 16 × 16, české a anglické nadpisy a tři texty nápovědy. Tlačítko používá stejnou serverovou cestu jako B a polohu odvozuje od slotu přívěsku. Skutečné zobrazení a klikání v grafickém klientu nebylo ověřeno; pokus o spuštění virtuálního displeje nebyl v tomto prostředí úspěšný. Při prvním testu v Minecraftu ověř otevření s přívěskem i bez něj, posun po otevření knihy receptů, prázdné/obsazené sloty a nápovědu každého postoje.

## Změny 1.3.0
NeoForge 21.1.269: všech 10 povinných GameTestů prošlo, včetně nového companionVitals. Test ověřuje výchozí hodnoty pro starší svět, přesunuté hráčovy sloty, úbytek sytosti, krmení hladového psa s plným zdravím, nepřijímání potravy při plné sytosti i zdraví, XP a přechod úrovně nezávisle na hráči, ukládání a obnovu hodnot při schování, smrti a načtení, a bezpečné horní/dolní hranice. Klientský kód se přeložil a používá atlasové HUD sprity Minecraftu, nikoli jejich kopie. Grafický klient nebyl spuštěn; udělování XP přímo při skutečných herních soubojích a průzkumu nebylo samostatně odehráno.

## Změny 1.3.1
Sestavení finální verze se světlou chatovou bublinou a všech 11 povinných serverových GameTestů prošlo. Nový test statusWarnings ověřuje hranice normálního, nízkého a kritického stavu zdraví i sytosti, současné varování před oběma problémy, hodnotu sytosti v synchronizovaných datech entity, přivolání po schování a okamžité zmírnění či zmizení stavů při krmení. Ověřeno osm kombinací grafiky bublin v JAR (RGBA, 22 × 20 či 38 × 20 px, průhledné rohy), původní textura Lyi a kód inventáře zůstaly shodné. Klientský renderovací kód se přeložil proti Minecraftu 1.21.1; skutečné zobrazení v grafickém klientu nebylo spuštěno. PNG náhled zobrazuje skutečné sprity zvětšené na ukázku, nikoli screenshot hry.

## Změny 1.4.0
Všech 13 povinných serverových GameTestů na NeoForge 21.1.269 prošlo. Dva nové testy ověřují oba směry odstrkování mezi Lyou a hráči, zachování kolize s jiným mobem a fyziky, imunitu při útoku i střele majitele (bez zrušení povelu sedni), poškození od cizího hráče a prostředí. Test idleRestAndSniff ověřuje přesných 600 neaktivních ticků, reset při rozhlédnutí nebo interakci, registraci idle goalu, přechod z ležení do čmuchání, případnou cestu v okruhu 3 bloků, zrušení navigace a pózy při pohybu majitele nebo bojovém cíli, přednost povelu sedni. Serverová logika je otestována přímým voláním skutečného goalu a trackeru s FakePlayerem; v grafickém klientu nebylo ověřeno vizuální provedení animací ani fyzický průchod hráče.

## Změny 2.0.0
Finální sestavení Minecraft Java 1.21.1 / NeoForge 21.1.269 prošlo, všechny **15 povinných GameTestů** úspěšné. Nové testy skillProgressionAndPrestige a xpCurveAndSupport ověřují:
- Zákaz nákupu bez nasazeného přívěsku nebo bez bodů; strom nemá item sloty. Postupný nákup ranků za 1/2/3 body, nepřekročení třetího stupně a celkovou cenu 96 bodů.
- Správný součet XP 8 271 na level 96, 120 XP na vyšší level, 1 200 XP na první prestiž, žádný cap 1000 a synchronizaci levelu přes čtyři 16bitové části.
- Migraci levelu 50 a poloviny rozpracovaného levelu ze staré křivky (146/292 → 53/107 XP), zachování zdraví a naučených schopností při schování, opětovném přivolání, zotavení po smrti a uložení/načtení hráče.
- Žádné automatické podpůrné efekty před odemčením; odemčené léčení a tři efekty, cooldown léčení, XP za činnost s cooldownem, XP ze 100 bloků chůze a jednorázovou odměnu za pomoc v boji.
- Zvýšení zdraví na 36 HP, základního kousnutí na 8 poškození, dosahu na 24 a šance vzácného pokladu na 20 %, obnovu za 15 s, mistrovského stopaře (32 bloků, 25 %) a Druhou šanci s neznovupoužitelným desetiminutovým cooldownem. Ověření nákupu a uložení prestižních schopností.
- Původních 13 testů ověřuje předchozí funkce, změny maximálního zdraví, stavové indikátory, ochranu a idle chování.

Klientský kód včetně obou záložek, vykreslení aktuálního zdraví/XP, tooltipů a prestižního pohledu se přeložil proti přesné verzi Minecraftu. Skutečné klikání, přepínání záložek, grafická podoba a dlouhé živé hraní nebyly spuštěny v grafickém klientu. Některé efekty (zejména kritické zásahy, rychlejší bojové goal intervaly, částice, větší skutečný průzkum a záchrana při reálném smrtícím útoku) jsou implementovány a přeloženy; testy používají přímo serverové metody a neprocházejí každou herní situaci. Doporučen první pokus v testovacím světě a záloha před aktualizací.

## Změny 2.0.1

- Před finálním sestavením proběhlo všech 15 povinných serverových GameTests na Minecraft 1.21.1 / NeoForge 21.1.269 (15/15, BUILD SUCCESSFUL). Poslední změna je výhradně klientské zapnutí standardního blend/depth stavu u tlačítka. Serverové třídy a herní funkce jsou beze změny.
- Zkontrolováno všech 48 originálních PNG (32×32 RGBA) proti obsahu JAR po bajtech. Žádné překreslování, změna barev ani ztrátový převod; zobrazení do původních logických rozměrů.
- Obě obrazovky volají společnou funkci pro vykreslení skutečných vanilla XP sprite 182×5 a zelenou úroveň. V náhledu byl shodný celý XP obdélník ověřen proti předchozímu návrhu.
- Skutečné zobrazení v grafickém klientu nebylo ověřeno; ověřen je překlad klientské části a struktura zdrojových prostředků. Náhled je návrh GUI, nikoliv snímek ze spuštěné hry. V testovacím světě zkontrolujte přepnutí záložek, klikání na schopnost, hover tlapky, předměty v tlamě/brašně a zobrazení XP při různých nastaveních GUI scale.


## Změny 2.1.0 – Domov pro Lyu

Sestavení a příkaz `build runGameTestServer -x downloadAssets` na Minecraft 1.21.1 / NeoForge 21.1.269 prošly (20/20 povinných GameTests, BUILD SUCCESSFUL).

- 15 předchozích testů nadále prochází (včetně vajíčka v Creative; nově ověřeno odmítnutí v Survivalu).
- `survivalHome`: odmítnutí bez misek, chybějící/vzdálená voda, zablokovaný pelíšek, přivolání přímo na pelíšku, počáteční level a hlad, vyžadované vlastnictví, zachování naplnění obou misek a vydání platného přívěsku. Aktivace přes skutečný block-use handler.
- `bowlFillAndConsume`: 4 porce, ochrana před přetečením/smícháním, prázdná miska po vyčerpání, vrácení lahvičky, odmítnutí jiného lektvaru.
- `homeBowlHealing`: jídlo +4 hlad a +5 HP, voda +2 HP, zamezení plýtvání při plném zdraví, cooldown a respektování sezení; spuštění idle goal, výběr blízké misky, skutečná spotřeba porce.
- `charmRenewal`: zneplatnění původního přívěsku, zachování UUID aktivní Lyi, levelu, XP a hladu, přístup do inventáře a zákaz použití jiným vlastníkem, uložení a načtení.
- `legacyCharmMigration`: první legitimní použití původního přívěsku jej spáruje a ponechá dosavadní level a XP, další neznačený přívěsek neobchází recept.
- Server načetl 1295 receptů a 1404 advancementů. Oba nové recepty odpovídají schválenému zadání; recept na misku má navíc dřevěnou misku, aby se neshodoval s vanilla kbelíkem.
- Ověřená struktura všech 15 stavových variant misek (empty/water/food × 0–4 porce) a odkazů na jejich blokové modely a textury. Původní grafika včetně 48 ikon je po bajtech zachována proti JAR 2.0.1.
- Klientská část se sestavila, ale vizuální zobrazení modelu, částic, achievement toastu a samotné navigační animace v reálném grafickém klientu zůstává k ověření. Před nasazením do hlavního světa se doporučuje záloha a krátký test v kopii světa.


## Změny 2.1.1 – GNU GPLv3

- Změnila se pouze verze, licence, dokumentace a přibalené licenční soubory.
- Sestavení a všech 20 povinných serverových GameTests na Minecraft 1.21.1 / NeoForge 21.1.269 prošly.
- Všechny zkompilované třídy a herní prostředky pod assets/lyacompanion a data/lyacompanion jsou po bajtech totožné s vydáním 2.1.0. Zobrazení v grafickém klientu zůstává k ověření.
- JAR obsahuje neoforge.mods.toml s verzí 2.1.1 a GPL-3.0-only; META-INF/LICENSE s přesným textem GPLv3, META-INF/NOTICE.txt a META-INF/TEMPLATE_LICENSE.txt (MIT NeoForge).


## Změny 2.2.0 – advancementy

- Všech 24 povinných serverových GameTests prošlo (BUILD SUCCESSFUL). Finální balicí sestavení pouze vylučuje také vnitřní testovací třídu, herní kód se po testech nemění.
- Ověřeno 19 nativních definic, existující ID/criterion `home_for_lya/adopted`, rodičovské vazby, 12 vlastních zobrazovacích modelů a pevné umístění všech čtyř větví podle schváleného návrhu.
- Skutečný trigger `minecraft:recipe_crafted` odemkne kořenovou odměnu po výrobě neaktivního přívěsku. Nativní `PlayerAdvancements` je v testu ověřen nezapojeným skutečným ServerPlayerem; NeoForge FakePlayer úmyslně používá no-op advancement manager.
- Péče, skutečný příjem potravy/vody, přirozený odpočinek, návrat do pelíšku, počet ušlých bloků, běžné/vzácné nálezy, dovedení až po příchodu majitele, společný boj a ochrana byly ověřeny serverovými testy. Smrt hospodářského zvířete sama bojový milestone nedává a cizí Lya nemůže připsat úspěch jinému majiteli.
- Ověřeny skutečně odemčené nativní milníky a jejich evidence při migraci dosavadního hráče, včetně zachování levelu, XP a mistrovství. Neprokazatelné historické události se nevymýšlejí.
- Grafický klient nebyl živě spuštěn. Zkontrolovány zdrojové modelové odkazy na existující PNG, komponenty ikon, nativní záznamy serverového advancement tree a schválené souřadnice. Přiložený vizuální náhled je návrh, nikoli screenshot z reálného klienta.

## Změny 2.3.0 – povelové kolečko a osobnost

- Všech 31 povinných serverových GameTests prošlo včetně sedmi nových testů a rozšířeného testu idle. Navíc ověřeny směry kolečka a mrtvá zóna; neplatná čísla či cizí přívěsek jsou serverem odmítnuté.
- Hlídání respektuje osmi­blokový dosah a bojový postoj; zůstává uloženo a nepřivolá psa automaticky k vzdálenému majiteli. Domů kontroluje platný dostupný vlastní pelíšek, příchod a návrat k povelu následuj.
- Aport používá skutečný ItemEntity, který hra připisuje majiteli, a skutečný persistentní slot tlamy. Nevezme předmět připisovaný jinému hráči nebo vyhrazený jinému hráči. Přenáší jeden kus, nepřepíše vybavenou pochodeň, dodá jeden kus bez duplikace a při plném inventáři (včetně kreativního režimu) zachová předmět v tlamě i po přivolání.
- Pohlazení spustí synchronizovanou radost, boj ji přeruší; idle přechází z ležení přes protažení, čmuchání a naklánění hlavy. Hledání z kolečka neobchází cooldown.
- Stávajících 24 testů (včetně advancementů a migrace) stále prochází. Grafické ovládání, kresba a animace v reálném klientu zůstávají k ručnímu ověření; návrh není herní screenshot.

## Změny 2.4.0 – cílené stopování

- Všech 36 povinných serverových GameTests prošlo (31 předchozích + 5 nových).
- Ověřen šesticí kategorií sdílený katalog, stupně 0–III, zamčené diamanty/spawnery i při volbě celé kategorie nebo starého obecného hledání, horizontální a svislý dosah včetně extrémní vzdálenosti.
- Server odmítá chybějící nebo cizí přívěsek, neplatný identifikátor či zamčený cíl; prázdný vzor hledaného předmětu je odmítnut a existující cooldown nelze obejít.
- Skutečný odhalený blok železné rudy je nalezen v herním světě. Lya nepotvrdí dovedení, dokud majitel nedorazí, poté se udělí odpovídající XP a advancement. Použita skutečná herní pozice s prázdným dosažitelným sousedním blokem a pevnou podlahou.
- Ověřeno hledání skutečné krávy a shodného spadlého předmětu podle vzoru v hlavní ruce, odmítnutí předmětu vyhrazeného někomu jinému, žádná změna počtu vzoru ani nalezeného předmětu, ztracený/odstraněný cíl bez odměny. Hledání předmětu nedává běžné 3 XP za dovedení.
- Verzi 2.3.0 majitelka potvrdila funkční přímo ve hře. Nové grafické kolečko, jeho podnabídky, čmuchací póza a částicová stopa v reálném klientu verze 2.4.0 zatím nebyly ručně ověřeny.

## Změny 2.4.1 – oprava ikon advancementů

- Hlášení ze skutečného klienta: vlastní achievementy zobrazovaly fialovo-černý zástupný obrázek, zatímco běžné Minecraft položky se zobrazovaly správně.
- Příčina potvrzena proti skutečnému `assets/minecraft/atlases/blocks.json` z Minecraft 1.21.1 a implementaci DirectoryLister: textury `gui/skills/...` nebyly součástí atlasu item modelů.
- Regresní skript `tools/verify_advancement_icons.py` reprodukuje chybu se starým JAR 2.4.0 a ověřuje 12/12 opravených modelů ve 2.4.1, včetně původních nezměněných 32×32 obrázků a CustomModelData.
- Všech 36 serverových GameTests prošlo. Java class soubory a data všech advancementů jsou bajtově totožné s 2.4.0. Opravené ikony v reálném grafickém klientu ještě čekají na potvrzení.

## Změny 2.4.2 – adaptivní tlačítko a překryv

- Všech 39 povinných serverových GameTests prošlo (36 předchozích + 3 nové). Regresní kontrola 12/12 advancement ikon a všech existujících modelů, textur, receptů a advancement dat je beze změny.
- Čistá geometrie ověřila hlavní pozici vpravo od knihy, rezervované místo jiného modu, další kolize záložek, volnou horní záložku a zobrazení v úzkém režimu knihy receptů.
- Ověřena serverová autorizace, zákaz otevření při neseném předmětu, přenos příznaku overlay přes síť a oba konstruktory menu, nezávislý režim B a přechod záložek bez předčasného uzavření.
- Skutečné serverové zavření vrací tři kusy z kurzoru, nezmění crafting vstup ani předmět v tlamě, resynchronizuje původní inventář, odmítne neplatný nebo již zavřený identifikátor; ověřen návrat ze schopností.
- Grafický klient v tomto prostředí nemá dostupný displej. Zobrazení, vracení po křížku/Esc/E a případné nestandardní grafické prvky jiných modů musí být potvrzené ve skutečném klientu. Předchozí opravené advancement ikonky 2.4.1 už majitelka potvrdila ve hře.


## Změny 2.4.3 – zotavení offline a ochrana XP

- Všech 43 povinných serverových GameTests prošlo (39 předchozích + 4 nové). Skutečná metoda smrti entity bez dostupného majitele byla vyvolána na serveru. Ověřen záznam po serializaci/načtení, jedno použití, čas smrti, odmítnutí staré/neplatné kopie a cizího majitele, zrušení hlídání, návrat do pelíšku včetně uplynulého času a zachování zdraví, XP a výbavy.
- Tři dosažené skutečné cíle A–B–A (železo, měď, železo) dávají jen 6 XP; návrat na již odměněné místo před přesným koncem cooldownu nedává XP. Ověřena migrace a ukládání cooldownů, rozdílné dimenze a úklid vypršených záznamů.
- 12/12 ikon advancementů prošlo atlasovým ověřením; 167 souborů assets/data shodných s 2.4.2. V reálném klientu byla ověřena předchozí verze 2.4.2; tyto nové serverové změny nebyly samostatně odehrány v živém multiplayeru se dvěma klienty.


## Změny 2.5.0 – Lya's Life Stages

- Úspěšné sestavení a 49/49 povinných NeoForge GameTests (43 předchozích + 6 nových). Předchozí dospělé scénáře využívají odpovídající migrační fixture; survival adopce a creative egg ověřují nové Puppy.
- Růst: průchod všemi podmínkami, zákaz přechodu bez levelu/chůze/péče, v boji, na dálku nebo v blokovaném prostoru; změna kolizních rozměrů, základních HP/útoku při zachování naučených bonusů a chybějících HP, stejné UUID, neměnný obsah/kapacita batohu, XP, permanentní etapový postup a dva skutečné advancementy.
- Zákaz větší brašny v Puppy i Teen včetně Shift-kliknutí, simulovaného vložení přes slot a zamčených řádků; 4/8/12 skutečně přístupných míst, výměna jen prázdné brašny, růst bez automatického zvětšení. Reálný RecipeManager potvrdil všechny čtyři recepty.
- Existující kompletní 12slotová brašna, položka v posledním slotu a 17 HP zůstaly při migraci dospělé Lyi. Žádné vymyšlené růstové milníky. Ověřeno entity NBT Puppy, návrat do pelíšku, péče z jídla/vody/pohlazení se společným cooldownem.
- Kontrola `tools/verify_life_stages.py`: šest 256×128 atlasů, 35 krychlí s platnými neprůhlednými UV v každé kombinaci, přesné původní dva soubory ikon dodané Kamilou, recepty. Kontrola `tools/verify_advancement_icons.py`: 14/14 custom sprite ikon správně v item atlasu.
- Přesný JAR 2.5.0 byl ověřen v reálném singleplayer klientu: migrace starší Lyi, adopce na pelíšku s oběma miskami, skutečná chůze a péče, 12/18/24 HP, odmítnutí nadměrného batohu, 4/8/12 slotů, zachování předmětů při růstu i odvolání a respawnu, recepty 2 malé / 3 malé / střední + malý a obě ikony advancementů ve hře. Pro zrychlený test růstu byly v samostatném zálohovaném testovacím světě nastaveny hodnoty těsně před hranicemi (249 a 999 bloků); věk se neměnil ručně, obě etapy nastaly automaticky při chůzi. Živý multiplayer nebyl testován.

## Změny 2.5.1 – Golden Paw 3D

- Gradle build a skutečný NeoForge GameTestServer: 49/49 povinných testů prošlo. Java herní kód a všechny předchozí prostředky kromě modelu/ikony aktivního přívěsku jsou beze změny.
- tools/verify_charm_model.py porovnal nový a vydaný JAR 2.5.0: 113 krychlí, 678 neprůhledných UV ploch, 8 transformací; 14/14 override položek ve stejném pořadí, ostatní zabalené herní resources byte-identical.
- tools/VerifyLyaCharmNative.java spustil skutečný Minecraft 1.21.1 BlockModel parser pomocí lokálního NeoForge merged JARu a závislostí. Normal charm zdědí 113 prvků z nového rodiče, všechny override modely jsou samostatné item/generated, GUI rotace (30, −135, 0), měřítko (0,85, 0,85, 0,85), side lighting.
- 14/14 advancement sprite lookup, 6/6 věkových atlasů, 2/2 vlastních PNG, 4/4 receptů prošlo. Živý grafický test nové verze 2.5.1 zbývá, grafiku před nasazením ověř v kopii světa.

## Změny 2.5.2 – Vanilla Icons

- `python tools/verify_custom_icons.py --jar build/libs/lyadogcompanion-2.5.2.jar --original <ZIP>` ověřuje přesných 50 dodaných PNG 16×16 a 64 cílových textur včetně 14 advancementů. Všech 64 souborů je totožných s příslušným originálem.
- Všechny 49 povinné serverové GameTests prošly; 14/14 atlasových ikon, 6/6 věkových atlasů, 4/4 receptů a Minecraft 1.21.1 native model parser (113 prvků, 14 override modelů) prošly.
- Oproti verzi 2.5.1 se v JAR změnilo pouze 64 ikon, 6 odpovídajících klientských tříd se změněnými UV rozměry textur a metadata verze. Živý grafický klient 2.5.2 zatím neověřen.

## Změny 2.5.3 – Cozy Bed 3D

- 49/49 povinných serverových GameTests, 23/23 prvků, 138/138 UV ploch, 4 textury 16×16 a 8 display transformací. Nativní parser Minecraft 1.21.1 ověřil blok i zděděný item model a částicovou texturu. `tools/verify_pet_bed.py` porovná model a textury s původním ZIP a JAR 2.5.2; mění se výhradně model, nové textury a verze v metadatech.
- 50/50 původních ikon, 64/64 cílových textur, 14/14 advancementů, 113 prvků přívěsku, 6/6 atlasů věku, 4/4 receptů prošlo. Živý grafický klient 2.5.3 dosud neověřen.
