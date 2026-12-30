from pathlib import Path
from PIL import Image,ImageDraw
import json

def icon(kind,muted=False):
    im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
    dark='#352d2b'
    def p(coords,fill,outline=dark):d.polygon(coords,fill=fill,outline=outline)
    def r(a,fill):d.rectangle(a,fill=fill)
    def l(a,fill,width=1):d.line(a,fill=fill,width=width)
    def heart(c='#df5562'):
        p([(1,5),(3,2),(6,2),(8,4),(10,2),(13,2),(15,5),(15,8),(8,15),(1,8)],c)
        r((3,4,4,5),'#ffd0c7')
    def shield(c='#7b9ac3'):
        p([(3,2),(13,2),(14,4),(13,10),(8,15),(3,10),(2,4)],c)
        p([(5,4),(11,4),(11,9),(8,12),(5,9)],'#dce5eb',None)
    def sword():
        p([(4,11),(12,1),(15,1),(15,4),(6,13)],'#d3dce2')
        l([(6,10),(13,3)],'#f5f8ee')
        l([(2,9),(8,15)],'#bb8d44',3)
        l([(5,12),(2,15)],'#795139',2)
    if kind=='bite':
        p([(1,3),(15,3),(13,8),(10,11),(8,7),(6,11),(3,8)],'#d49a75')
        p([(2,4),(7,4),(5,11)],'#f9e9cf')
        p([(9,4),(14,4),(11,11)],'#f9e9cf')
    elif kind=='swiftness':
        sword();l([(0,2),(7,2)],'#df8061',2);l([(0,6),(4,6)],'#e5b284',1)
    elif kind=='critical':
        p([(8,0),(10,5),(15,3),(12,8),(15,13),(10,11),(8,15),(6,11),(1,13),(4,8),(1,3),(6,5)],'#f2b34e')
        p([(8,3),(10,8),(8,12),(6,8)],'#fff0ae',None)
    elif kind=='guard':
        shield('#c27658');p([(7,4),(9,4),(9,11),(7,11)],'#543632',None);r((5,7,11,8),'#543632')
    elif kind=='health':heart()
    elif kind=='regen':
        heart('#7fae6b');r((6,4,9,11),'#f8f3d9');r((4,6,11,9),'#f8f3d9')
    elif kind=='armor':shield()
    elif kind=='bed':
        p([(1,5),(14,5),(15,11),(1,11)],'#a86a46')
        r((2,6,6,9),'#f2dfbf');r((7,6,13,9),'#91494c');r((1,12,2,14),'#514134');r((13,12,14,14),'#514134')
    elif kind=='heal':
        heart();r((6,5,9,11),'#fff4e3');r((4,7,11,9),'#fff4e3')
    elif kind=='speed':
        p([(3,1),(8,1),(8,8),(14,9),(15,13),(3,13),(2,10)],'#c6b37a')
        r((4,11,13,12),'#6b5039');l([(1,1),(1,6)],'#f4dfa3',2);l([(0,5),(0,9)],'#f4dfa3')
    elif kind=='luck':
        for box in [(2,1,8,7),(8,1,14,7),(2,7,8,13),(8,7,14,13)]:
            d.ellipse(box,fill='#6eae64',outline=dark)
        l([(8,7),(5,15)],'#41734a',2)
    elif kind=='resist':
        shield('#91bba0');p([(8,4),(9,7),(12,8),(9,9),(8,12),(7,9),(4,8),(7,7)],'#527f59',None)
    elif kind=='range':
        d.ellipse((1,1,11,11),fill='#b8d7dc',outline=dark,width=2)
        d.ellipse((4,4,7,7),fill='#e8f4ec');l([(10,10),(15,15)],dark,4);l([(10,10),(14,14)],'#c39257',2)
    elif kind=='chest':
        p([(1,4),(3,2),(13,2),(15,4),(15,13),(1,13)],'#986236')
        r((2,5,14,7),'#bd8647');r((2,9,14,11),'#c18a4e');r((7,6,9,10),'#e9c66e');r((8,8,8,9),dark)
    elif kind=='gem':
        p([(3,2),(13,2),(15,6),(8,15),(1,6)],'#72c7c4')
        p([(4,3),(7,3),(5,6),(2,6)],'#c9f3ea',None)
        l([(1,6),(15,6),(8,14),(5,6),(8,3),(11,6),(8,14)],'#377f83')
    elif kind=='timer':
        r((3,1,13,2),dark);r((3,13,13,14),dark)
        p([(4,3),(12,3),(11,6),(9,8),(11,10),(12,12),(4,12),(5,10),(7,8),(5,6)],'#dfc68c')
        r((5,4,11,5),'#af8848');p([(8,8),(5,12),(11,12)],'#b78b41',None)
    elif kind=='lock':
        d.rounded_rectangle((4,1,12,10),radius=4,outline='#716960',width=2);r((2,7,13,14),'#716960');r((7,9,8,12),'#d0c8b7')
    if muted:
        from PIL import ImageOps
        g=ImageOps.grayscale(im).convert('RGBA');g.putalpha(im.getchannel('A'));im=Image.blend(im,g,.60)
    return im


# Localized effect descriptions match the implemented rank values.
SKILLS=[
('bite','bite','Kousnutí','Bite','Kousnutí','Bite',
 ['Základní útok','+1 bod poškození','+2 body poškození','+3 body poškození'],
 ['Base attack','+1 attack damage','+2 attack damage','+3 attack damage']),
('attack_speed','swiftness','Rychlost útoku','Attack speed','Rychlost\nútoku','Attack\nspeed',
 ['Útok každých 20 ticků','Útok přibližně o 10 % rychleji','Útok přibližně o 20 % rychleji','Útok přibližně o 30 % rychleji'],
 ['Attack every 20 ticks','About 10% faster attacks','About 20% faster attacks','About 30% faster attacks']),
('critical','critical','Kritický zásah','Critical hit','Kritický\n zásah','Critical\nhit',
 ['Bez bonusového kritického zásahu','5 % šance, +50 % poškození','10 % šance, +50 % poškození','15 % šance, +50 % poškození'],
 ['No bonus critical hit','5% chance, +50% damage','10% chance, +50% damage','15% chance, +50% damage']),
('guard','guard','Obranný instinkt','Protective instinct','Obranný\ninstinkt','Protective\ninstinct',
 ['Běžná obrana majitele','+1 poškození útočníkovi na majitele','+2 poškození útočníkovi na majitele','+3 poškození útočníkovi na majitele'],
 ['Normal owner defense','+1 damage to owner’s attacker','+2 damage to owner’s attacker','+3 damage to owner’s attacker']),
('health','health','Zdraví','Health','Zdraví','Health',
 ['24 HP','28 HP','32 HP','36 HP'],['24 HP','28 HP','32 HP','36 HP']),
('regen','regen','Regenerace Lyi','Lya’s regeneration','Regenerace','Regen',
 ['Bez samoléčení','1 HP / 30 s při sytosti ≥ 10 mimo boj','1 HP / 20 s při sytosti ≥ 10 mimo boj','1 HP / 12 s při sytosti ≥ 10 mimo boj'],
 ['No self-healing','1 HP / 30 s when food ≥ 10 outside combat','1 HP / 20 s when food ≥ 10 outside combat','1 HP / 12 s when food ≥ 10 outside combat']),
('armor','armor','Odolnost Lyi','Lya’s durability','Odolnost','Durability',
 ['Běžné poškození','−5 % poškození','−10 % poškození','−15 % poškození'],
 ['Normal damage','−5% damage taken','−10% damage taken','−15% damage taken']),
('recovery','bed','Zotavení','Recovery','Zotavení','Recovery',
 ['30 sekund','25 sekund','20 sekund','15 sekund'],['30 seconds','25 seconds','20 seconds','15 seconds']),
('heal','heal','Léčení hráče','Player healing','Léčení','Healing',
 ['Neodemčeno','1 ♥ každých 35 s','1,5 ♥ každých 30 s','2 ♥ každých 25 s'],
 ['Locked','1 heart every 35 s','1.5 hearts every 30 s','2 hearts every 25 s']),
('speed','speed','Rychlost hráče','Player speed','Rychlost','Speed',
 ['Neodemčeno','Rychlost I na 8 s každých 20 s','Rychlost I na 14 s každých 20 s','Rychlost II na 14 s každých 20 s'],
 ['Locked','Speed I for 8 s every 20 s','Speed I for 14 s every 20 s','Speed II for 14 s every 20 s']),
('luck','luck','Štěstí hráče','Player luck','Štěstí','Luck',
 ['Neodemčeno','Štěstí I na 8 s každých 20 s','Štěstí I na 14 s každých 20 s','Štěstí II na 14 s každých 20 s'],
 ['Locked','Luck I for 8 s every 20 s','Luck I for 14 s every 20 s','Luck II for 14 s every 20 s']),
('resist','resist','Ochrana hráče','Player resistance','Ochrana\nhráče','Player\nresistance',
 ['Neodemčeno','Odolnost I na 5 s každých 20 s','Odolnost I na 8 s každých 20 s','Odolnost II na 8 s každých 20 s'],
 ['Locked','Resistance I for 5 s every 20 s','Resistance I for 8 s every 20 s','Resistance II for 8 s every 20 s']),
('range','range','Dosah průzkumu','Search radius','Dosah','Range',
 ['12 bloků horizontálně, 5 svisle','16 bloků horizontálně, 6 svisle','20 bloků horizontálně, 8 svisle','24 bloků horizontálně, 10 svisle'],
 ['12 horizontal blocks, 5 vertical','16 horizontal blocks, 6 vertical','20 horizontal blocks, 8 vertical','24 horizontal blocks, 10 vertical']),
('treasure','chest','Četnost pokladů','Treasure frequency','Poklady','Treasure',
 ['4–8 minut','3–6 minut','2–5 minut','2–4 minuty'],['4–8 minutes','3–6 minutes','2–5 minutes','2–4 minutes']),
('rarity','gem','Vzácnost pokladů','Rare treasures','Vzácnost','Rarity',
 ['10 % vzácných pokladů','12 % vzácných pokladů','15 % vzácných pokladů','20 % vzácných pokladů'],
 ['10% rare treasures','12% rare treasures','15% rare treasures','20% rare treasures']),
('search','timer','Povel hledej','Search command','Hledání','Search',
 ['Cooldown 90 s','Cooldown 75 s','Cooldown 60 s','Cooldown 45 s'],
 ['90 s cooldown','75 s cooldown','60 s cooldown','45 s cooldown']),
]
MASTERS=[
 ('angel','Strážný anděl','Guardian angel','Chrání hráče při\nkritickém zdraví','Protects owner at\ncritical health','Při ≤25 % zdraví hráče vyléčí 2 srdce a dá odolnost II na 10 s. Jednou za 5 minut.','At ≤25% owner health, heals 2 hearts and gives Resistance II for 10 s. Once every 5 minutes.'),
 ('tracker','Mistrovský stopař','Master tracker','Větší dosah,\nvzácnější nálezy','Wider range,\nrarer finds','Dosah 32 bloků horizontálně, 12 svisle; vzácné poklady 25 %.','32 horizontal blocks, 12 vertical; 25% rare treasures.'),
 ('teamwork','Bojová souhra','Teamwork','Silnější zásah\nspolečného cíle','Stronger hits\non owner’s target','+2 poškození při útoku na stejný cíl, který majitel zasáhl v posledních 8 s.','+2 attack damage against a target hit by the owner in the last 8 s.'),
 ('second_chance','Druhá šance','Second chance','Přežije jeden\nsmrtící zásah','Survives one\nlethal hit','Přežije smrtící zásah s 1 srdcem, odolnost II na 3 s. Jednou za 10 minut.','Survives lethal damage with 1 heart and Resistance II for 3 s. Once every 10 minutes.'),
]
UI={
 'equipment':('Výbava','Gear'),'tab':('Schopnosti','Skills'),'level':('Lya • LVL %s','Lya • LVL %s'),'xp':('XP %s / %s','XP %s / %s'),'points':('VOLNÉ BODY: %s','FREE POINTS: %s'),
 'prestige_points':('PRESTIŽNÍ BODY: %s','PRESTIGE POINTS: %s'),
 'branch.0':('BOJ','COMBAT'),'branch.1':('OCHRANA','DEFENSE'),'branch.2':('PODPORA','SUPPORT'),'branch.3':('PRŮZKUM','EXPLORATION'),
 'prestige_locked':('Prestiž %s / 96 b.','Prestige %s / 96 pts'),'open_prestige':('Prestiž %s ›','Prestige %s ›'),
 'costs':('Cena I 1 • II 2 • III 3','Cost I 1 • II 2 • III 3'),
 'master_title':('PRESTIŽ %s • Mistrovské schopnosti','PRESTIGE %s • Masteries'),
 'title.0':('Strom dokončen','Tree complete'),'title.1':('Věrná parťačka','Loyal companion'),'title.5':('Veteránka','Veteran'),'title.10':('Legenda','Legend'),'title.25':('Strážkyně','Guardian'),'title.50':('Mistryně','Grandmaster'),'title.100':('Nesmrtelný duch','Eternal spirit'),
 'learned':('NAUČENO','LEARNED'),'cost':('Cena: %s b.','Cost: %s pt.'),'next_prestige':('Další prestiž • LVL %s','Next prestige • LVL %s'),
 'back_tree':('‹ Zpět na strom','‹ Back to tree'),'keep_skills':('Běžné schopnosti zůstávají','Regular skills are retained'),
 'current':('Aktuálně: %s','Current: %s'),'next':('Další stupeň: %s','Next rank: %s'),
 'click_upgrade':('Klikni pro vylepšení','Click to upgrade'),'not_enough':('Nedostatek bodů','Not enough points'),'maxed':('Maximální stupeň','Maximum rank'),
 'prestige_hint':('Odemkni všech 48 stupňů za 96 bodů. První prestiž na 106. levelu, další po 10 levelech.','Unlock all 48 ranks for 96 points. First prestige at level 106, then every 10 levels.'),
}
MESSAGES={
 'skill_learned':('Lya se naučila: %s (stupeň %s).','Lya learned %s (rank %s).'),
 'master_learned':('Lya získala mistrovskou schopnost: %s!','Lya unlocked mastery: %s!'),
 'prestige_up':('Lya dosáhla prestiže %s!','Lya reached prestige %s!'),
 'level_up':('Lya dosáhla úrovně %s!','Lya reached level %s!'),
 'second_chance':('Lya využila Druhou šanci!','Lya used Second Chance!'),
 'guardian_angel':('Lya tě chrání jako strážný anděl!','Lya protects you as Guardian Angel!'),
 'resting':('Lya byla poražena. Za %s sekund se vrátí.','Lya was hurt. She will return in %s seconds.')
}
def make_skill_assets(root):
    folder=root/'textures/gui/skills';folder.mkdir(parents=True,exist_ok=True)
    from apply_custom_icons import apply_custom_icons
    apply_custom_icons(root)
    for i,lang in enumerate(('cs_cz','en_us')):
        path=root/'lang'/f'{lang}.json';d=json.loads(path.read_text())
        d['menu.lyacompanion.skills']=('Schopnosti Lyi','Lya’s skills')[i]
        for key,pair in UI.items():d['skills.lyacompanion.'+key]=pair[i]
        for key,pair in MESSAGES.items():d['message.lyacompanion.'+key]=pair[i]
        for key,_,cs,en,cs_short,en_short,cs_rank,en_rank in SKILLS:
            prefix='skill.lyacompanion.'+key
            d[prefix]=(cs,en)[i];d[prefix+'.short']=(cs_short,en_short)[i].replace('\n ','\n')
            for n,value in enumerate((cs_rank,en_rank)[i]):d[prefix+'.rank.'+str(n)]=value
        for key,cs,en,cs_short,en_short,cs_desc,en_desc in MASTERS:
            prefix='master.lyacompanion.'+key
            d[prefix]=(cs,en)[i];d[prefix+'.short']=(cs_short,en_short)[i];d[prefix+'.description']=(cs_desc,en_desc)[i]
        path.write_text(json.dumps(d,ensure_ascii=False,indent=2)+'\n')
if __name__=='__main__':make_skill_assets(Path('src/main/resources/assets/lyacompanion'))
