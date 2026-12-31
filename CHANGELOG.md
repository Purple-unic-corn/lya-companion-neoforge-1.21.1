# 2.5.3 – Cozy Bed 3D (testovací vydání)

- Nový pelíšek má 23 prostorových prvků, dřevěný rám, prošívaný červený polštář s tlapkou, měkké boční okraje a mosazný štítek. Čtyři původní 16×16 textury, 138 UV ploch, částicová textura dřeva a osm item display transformací. Zachovává rozměry 16×5×16, jeden blok, stávající recept, vlastnictví a uložený postup. Stejný model se dědí v inventáři s izometrickým zobrazením.
- Součástí vydání jsou i změny z 2.5.1 a 2.5.2: detailní izometrický 3D přívěsek a všech 50 dodaných 16×16 ikon včetně 14 vlastních advancementů.
- Všech 49 serverových GameTests prošlo. Nativní parser Minecraftu 1.21.1 načetl 23 prvků pelíšku v bloku i item modelu a všechny čtyři materiály. 50/50 zdrojových PNG, 64/64 ikonových textur, 14/14 atlasových advancementů, 6/6 věkových atlasů, 4/4 receptů. Vzhled v živém grafickém klientu 2.5.3 ještě nebyl ověřen, proto testovací release.

# 2.5.2 – Vanilla Icons (testovací)

- Všech 50 dodaných PNG 16×16 RGBA je použito beze změny. Tlapka, normální/hover stav tlačítka, placeholdery, schopnosti, mistrovství, zamčené varianty, růst a příslušné povely mají novou jednotnou grafiku; 14 vlastních advancement ikon je správně zkopírováno do atlasu předmětů. Logická velikost GUI a layout se nemění.
- Nový plochý obrázek přívěsku je uložen jako `lya_charm.png`; aktivní přívěsek se dál vykresluje schváleným izometrickým 3D modelem (113 prvků) s vlastní materiálovou texturou. Neaktivní přívěsek, ostatní předměty, hodnoty, recepty, data a modelové override selektory jsou stejné.
- 49/49 serverových GameTests, 50/50 zdrojových PNG, 64/64 cílových textur, 14/14 atlasových ikon, 6/6 věkových atlasů, 4/4 receptů. Nativní parser Minecraftu ověřil 3D model a všechny override modely. Nové grafické rozhraní zatím netestováno v živém klientu.

# 2.5.1 – 3D přívěsek (testovací)

- Aktivní zlatý přívěsek má skutečný 3D model s oboustranným reliéfem podle schválené tlapky, průchozím očkem a 113 krychlemi. V GUI je izometricky natočen (30° X, 225° Y / −135°, měřítko 0,85, boční světlo). V ruce, na zemi a v rámečku používá vlastní transformace.
- Schválená 32×32 pixelová ikona a 16×16 materiálová textura jsou součástí modu. Všech 14 override modelů advancementů zůstalo v původním pořadí a beze změny. Neaktivní přívěsek, postup, recepty, herní ID a síťový protokol jsou stejné.
- 49/49 serverových GameTests, 14/14 atlasová kontrola ikon, 6/6 vizuálních kombinací. Nativní Minecraft 1.21.1 parser načetl všech 113 krychlí, 14 samostatných override modelů a správnou GUI transformaci. Živý grafický klient 2.5.1 dosud neověřen.

# 2.5.0 – Lya's Life Stages (testovací)

- Nová Lya začíná jako Puppy (12 HP, základní útok 2), Teen dosáhne na levelu 5 po 250 blocích a 3 péčích (18 HP, útok 3,5) a Adult na levelu 12 po 1 000 blocích a 8 péčích (24 HP, útok 5). Všechny podmínky jsou kumulativní a serverové; platné krmení, pohlazení či použití misky mají společný 120s cooldown. Splnění čeká na bezpečný okamžik poblíž majitele mimo boj.
- Růst probíhá na stejné entitě, s věkově odlišnou geometrií, velikostí kolize, animacemi a texturou Copper Red Merle. Stávající uložený mazlíček bez věkového údaje se migruje jako Adult; zdraví, schopnosti, XP, pelíšek, přívěsek a vybavení zůstávají. Schování, smrt, načtení ani odpojení věk nevrátí zpět.
- Malá brašna má 4 sloty (původní základní recept), střední 8 (2 malé), velká 12 (3 malé nebo střední + malá). Existující `dog_saddlebag` zůstává velká, aby se neztratily uložené předměty. Puppy smí malou, Teen malou/střední a Adult všechny. Růst sám o sobě kapacitu nezvyšuje. Před vyjmutím brašny musí být náklad prázdný.
- Tmavá kožená brašna má šest kombinací velikosti a věku; inventář zachovává 194×239 px, přidává věk s nápovědou růstu, velikost brašny a zamčené sloty. Dva nové advancementy využívají přesné vlastní PNG Kamila bez přečíslování předchozích ikon a kritérií.
- 49/49 povinných serverových GameTests, 14/14 atlasová kontrola ikon, 6/6 vizuálních kombinací a 4/4 výstupy receptů. Grafický klient 2.5.0 ověřen v odděleném singleplayer testovacím světě (adopce, automatický růst po zrychlené přípravě hodnot, batohy, recepty, oba advancementy a respawn). Živý multiplayer dosud neověřen. Před aktualizací udělej zálohu světa; v multiplayeru aktualizuj obě strany.

# 2.4.3 – Zotavení offline a ochrana XP (testovací)

- Při úmrtí Lyi bez připojeného majitele server uloží čas smrti, UUID majitele a UUID konkrétní Lyi. Při dalším přihlášení se přenese do stavu zotavení; pokud už čas uplynul, vrátí se do registrovaného pelíšku. Stará/neplatná kopie nemůže ovlivnit jinou či aktuální Lyu.
- Každý skutečný cíl má vlastní desetiminutový cooldown na XP bez ohledu na kategorii hledání. Střídání A–B–A jej neobejde. Zbylý cooldown z 2.4.0–2.4.2 se migruje, vypršené záznamy se uklízí.
- 43/43 povinných serverových GameTests a kontrola 12/12 advancement ikon. Stejné herní ID, uložený postup, inventář, model, textury a recepty. Aktualizuj klient i server; jde o soukromou testovací verzi.

# 2.4.2 – Překryv inventáře a adaptivní tlačítko (testovací)

- Tlapka je v survivalovém inventáři vpravo vedle knihy receptů. Při kolizi s viditelnými widgety nebo sloty vybere druhé místo, volnou horní záložku či místo na okraji; zohledňuje otevřenou knihu i úzké GUI. Bez přívěsku je šedá s nápovědou.
- Kliknutí otevře celé stávající okno Lyi nad ztmaveným, neinteraktivním inventářem hráče. Překryv si zachová kontext při přepínání Výbava/Schopnosti.
- Křížek, Escape nebo dokonfigurovaná klávesa inventáře vrátí hráče do původního inventáře. Kliknutí mimo okno nepropadá do pozadí a neodhazuje předměty. B dál otevírá samostatné okno.
- Server při otevření kontroluje skutečný přívěsek, aktivní menu i prázdný kurzor. Při návratu proběhne běžná serverová úschova neseného předmětu a úplná synchronizace hráčova inventáře; postup i crafting vstupy se zachovávají.
- 39/39 serverových GameTests, 12/12 kontrola atlasu ikon. Jde o soukromou testovací verzi; grafické rozhraní následně ověřeno ve hře.

# 2.4.1 – Advancement icon hotfix and new name

- Mod přejmenován na Lya - Dog Companion a výstup na lyadogcompanion-<verze>.jar. Interní mod ID lyacompanion a světové identifikátory zachovány.

- Opraveno všech 12 vlastních ikon advancementů: původní 32×32 obrázky jsou beze změny zkopírovány do složky item atlasu a modely nyní odkazují na správná místa. Fialovo-černé zástupné textury již nejsou použity.
- Přidán regresní ověřovač skutečného atlasu Minecraft 1.21.1; původní JAR 2.4.0 reprodukuje chybu a opravený JAR projde.
- Jde pouze o opravu grafických prostředků. Všech 19 advancementů, jejich ID, kritéria a CustomModelData, již splněný postup, herní kód i licence GNU GPLv3 jsou zachovány.

# 2.4.0 – Lya's Tracking

- Povel Hledej v kolečku G otevírá druhé kolečko kategorií: všechny cíle, rudy, truhly, zajímavé bloky, zvířata a předměty na zemi.
- Kategorie hledají libovolný odemčený cíl; podnabídky vybírají konkrétní typ. Stupeň Hledání I zpřístupňuje běžné přesné cíle a hledání spadlého předmětu podle vzoru v hlavní ruce; II zlato, lapis, redstone a ametyst; III diamanty, smaragdy, ancient debris a spawnery. Server kontroluje zámky i u obecných kategorií.
- Dosah a cooldown nadále z existujících dovedností. Lya hledá jen v načtené oblasti s dosažitelnou cestou, žádné kopání, čtení truhel ani sbírání cizích předmětů.
- Při vedení zanechává diskrétní okrovou částicovou stopu viditelnou majiteli; vyčká na něj, ozve se u cíle, rozpozná jeho zmizení. Předměty při hledání nepřesouvá.
- Dosavadní inventář, dovednosti, postup, recepty, advancementy i licence GNU GPLv3 zachovány. Shift+R ponechává obecné blokové hledání s novými zámky.

# 2.3.0 – Lya's Commands & Personality

- Nastavitelné povelové kolečko na G: následuj, zůstaň, hlídej, domů, přines a hledej. Uvolnění klávesy provede vybraný povel, střed či Escape jej zruší.
- Hlídání v okruhu osmi bloků respektuje bojový postoj; návrat k dostupnému pelíšku v téže dimenzi do 64 bloků. Hlídání a domov přetrvají uložení; přivolání přívěskem je ukončí.
- Aport jednoho skutečného předmětu odhozeného majitelem do osmi bloků. Prázdná tlama je nutná, nebere cizí předměty. Při plném inventáři zůstane předmět v tlamě, včetně při schování.
- Vítání a radost při pohlazení, protažení a naklánění hlavy při nečinnosti. Nebezpečí přeruší odpočinek a aport.
- Zachovány entity, inventář, dovednosti, 19 advancementů, recepty, model a GNU GPLv3. V multiplayeru aktualizuj obě strany.

# 2.2.0 – Lya's Milestones

- Nativní záložka „Lya Companion“ ve vanilla Advancements s 19 milníky a čtyřmi větvemi: péče, dobrodružství, boj a dovednosti.
- První neaktivní přívěsek (crafting) a původní achievement Domov pro Lyu; dosavadní ID a kritérium zůstávají.
- Přidány vlastní ikony na základě existujícího 32px pixel artu; klasické task/goal/challenge rámečky, lokalizované názvy a popisy.
- Milníky jsou serverové a odpovídají skutečným událostem: péče, odpočinek, návrat do pelíšku, 1 000 bloků chůze, nálezy, skutečné dovedení, poražení nepřítele, obrana a společný boj, schopnosti a prestiž.
- Starým hráčům se doplní bezpečně prokazatelné milníky. Historické počty, které se neukládaly, nezačínáme odhadovat. Žádné změny stávajících XP, cen, levelování ani jiných herních funkcí.
- GNU GPLv3 (GPL-3.0-only) a samostatná licence MIT původní NeoForge šablony zachovány.

# 2.1.1 – GNU GPLv3

- Lya Companion (vlastní zdrojový kód, modely, textury a ikony) je nyní pod GNU GPLv3 (GPL-3.0-only).
- Licence a samostatné původní MIT oznámení NeoForge jsou součástí distribuovaného JAR souboru.
- Žádné herní změny proti 2.1.0. Uložený postup a stávající kompatibilita zůstávají beze změny.

# 2.1.0 – Domov pro Lyu

- Získání Lyi v survivalu: neaktivní přívěsek, vlastní pelíšek, samostatná naplněná miska s jídlem a miska s vodou v dosahu dvou bloků; kliknutí přívěskem na pelíšek Lyu okamžitě přivolá a udělí achievement. Stačí alespoň jedna porce v každé ze dvou misek.
- Univerzální umístitelná psí miska: čtyři porce krmiva nebo vody; viditelný druh a hladina. Jídlo zvyšuje hlad o 4 a zdraví až o 5 HP, voda léčí až 2 HP. Při nečinnosti u vlastního pelíšku, nejvýše po pěti sekundách na porci a bez plýtvání.
- Miska má vlastní recept (3 železné ingoty + dřevěná miska), který nekoliduje s receptem na kbelík.
- Každý skutečně aktivovaný přívěsek má serverově ověřovaného vlastníka a unikátní současný token. Obnova zneplatní starý, ale nijak nemění úroveň, XP, inventář, schopnosti ani aktivní entitu.
- Existující Lya a původní přívěsek z předchozí verze zůstávají použitelné; první použití starého přívěsku jej automaticky spáruje. Vajíčko funguje jen v Creative.
- Zachováno rozhraní i všech 48 dodaných ikon z 2.0.1.

# 2.0.1

- Původní rozložení 4×4 karet v klasické šedé paletě Minecraft inventáře, včetně prestiže.
- Obě obrazovky sdílejí původní 182×5 vanilla ukazatel XP a zelenou úroveň s černým obrysem.
- Dodaných 48 PNG ikon je zachováno v originálním 32×32 px rozlišení: přívěsek, tlapka, tlačítko (normální a hover), tlama, 16 běžných a 4 mistrovské schopnosti, zámek a utlumené varianty.
- Ovládání, recepty, souboj, levelování, ceny, uložený postup a identifikátory modu beze změny.

# 2.0.0

- Volný strom 16 schopností ve čtyřech větvích, 3 stupně za 1/2/3 body a všech 96 bodů do prestiže.
- Druhá záložka Schopnosti s živým XP, body, ikonami, stupni a nápovědou; server ověřuje každou koupi.
- Nová omezená XP cena dalšího levelu bez herního limitu, XP za společné aktivity, zachování starých úrovní a přepočet rozpracovaného XP.
- Čtyři mistrovské schopnosti, titul a prestižní odznak.
- Veškerá dřívější výbava, stavové bubliny i chování Lyi zachovány. Podpora hráče se nově odemyká ve stromu.

# 1.4.0

- Hráči a Lya se vzájemně neodstrkují; interakce se psem a kolize s okolním světem zůstávají.
- Lya je chráněná před poškozením připsaným jejímu majiteli.
- Po 30 sekundách nečinnosti hráče odpočívá nebo čmuchá nablízku, s animacemi a okamžitým přerušením při pohybu, akci či boji.

# 1.3.1

- Světlá chatová bublinka s pixelovými emoji masa a prasklého srdce nad Lyou při sytosti či zdraví nejvýše na polovině. Kritické hodnoty označuje červená varianta s vykřičníkem.
- Živé upozornění se synchronizuje s majitelem a zmizí po zotavení; obě ikony lze vidět současně v jedné bublině.

# 1.3.0

- Skutečné herní ikony zdraví a sytosti, zelený pruh XP s úrovní a přehled hodnot při najetí myší.
- Vlastní ukládané hodnoty hladu a XP, krmení i při plném zdraví; XP za boj a poklady.

# 1.2.1

- Tlačítko s tlapkou v běžném inventáři hráče nad nasazeným přívěskem; původní klávesa B zůstává.
- Šedé zástupné ikony otevřené tlamy a brašny v prázdných slotech.
- Opravený popisek Bag bez stínu; anglicky Lya’s inventory, česky Inventář Lyi.
- Nápověda u tlačítka postoje vysvětluje pouze aktuální volbu.

# 1.2.0

- Inventář Lyi na B s 12 úložnými sloty, jedním slotem v tlamě a slotem na brašnu.
- Recept na brašnu a vlastní model viditelných brašen.
- Zobrazení drženého předmětu, dočasné světlo a bonus za meč.
- Normální, mírumilovný a agresivní postoj; zdraví v menu a nad jménem.
- Vybavení a obsah přetrvávají schování, zotavení i uložení světa.

# Lya Companion 1.1.0
- Vyhrazený slot s tlapkou vedle nositelného vybavení. Přijímá jen jeden Lyin přívěsek.
- Přívěsek zůstane ve slotu při uložení světa i při smrti hráče. Lze jej opět vyjmout nebo přesunout Shift-kliknutím.
- R: přivolat/schovat vybavenou Lyu. Shift+R: povel hledej. Obě klávesy lze přenastavit.
- Původní způsob ovládání přívěskem v ruce a všechny schopnosti, barvy a identifikátory Lyi zachovány.
- Samostatný mod, bez dalších závislostí mimo NeoForge a Minecraft.
