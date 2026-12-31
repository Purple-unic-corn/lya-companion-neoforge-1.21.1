from PIL import Image,ImageDraw
from pathlib import Path
import math,random,json
r=Path('src/main/resources')
a=r/'assets/lyacompanion'
def write_json(p,obj):
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def save(img,p):
    p.parent.mkdir(parents=True,exist_ok=True)
    img.save(p)
atlas=Image.new('RGBA',(128,128),(0,0,0,0))
R=random.Random(3479)
def tint(rgb,v):
    return tuple(min(255,max(0,int(x+v))) for x in rgb)+(255,)
# Fill actual Minecraft cube net UV regions. Individual faces maintain blocks of color,
# with subdued one-pixel fur detail and irregular red/chocolate merle patches.
def face(x,y,w,h,kind,name):
    base={'merle':(235,178,132),'white':(252,231,211),'copper':(212,137,87),'nose':(160,77,65),'ear':(223,157,117)}[kind]
    img=Image.new('RGBA',(w,h))
    centers=[(R.random()*w,R.random()*h, R.uniform(1.0,2.7),R.uniform(1.0,3.8)) for _ in range(max(1,w*h//35))]
    for j in range(h):
        for i in range(w):
            rgb=base
            if kind in ('merle','ear'):
                cov=max((1-((i-cx)/rx)**2-((j-cy)/ry)**2 for cx,cy,rx,ry in centers),default=0)
                if cov>.12: rgb=(155,79,58) if cov>.48 else (198,110,78)
                elif ((i*11+j*7+int(R.random()*4))%19)<2: rgb=(248,207,172)
                if name.startswith('leg') and j>h*.55: rgb=(252,230,207)
                if name=='head_front' and abs(i-(w-1)/2)<1.6: rgb=(254,232,213)
                elif name=='head_front' and j in (2,3,4): rgb=(216,143,89)
                if name=='head_front' and j>=h-2: rgb=(249,226,204)
            v=R.choice([-9,-5,-2,0,0,2,5,8])+(1 if name.endswith('_top') else -2 if name.endswith('_bottom') else 0)
            img.putpixel((i,j),tint(rgb,v))
    if name.startswith('head_'):
        d=ImageDraw.Draw(img)
        if name=='head_front':
            # brown eyes, copper eyebrows, fine cream blaze
            for ex in [1,6]:
                d.point((ex,2), fill=(228,153,95,255))
                d.rectangle((ex,3,ex,4),fill=(66,35,27,255))
                d.point((ex,3),fill=(139,79,42,255))
        if name in ('head_left','head_right'):
            ex=1 if name=='head_left' else w-2
            d.point((ex,2),fill=(221,147,94,255))
            d.rectangle((ex,3,ex,4),fill=(66,35,27,255))
            d.point((ex,3),fill=(143,84,47,255))
    if name=='nose_front':
        ImageDraw.Draw(img).point((1,1),fill=(103,47,39,255))
    if name=='nose_top' and w>1:
        img.putpixel((1,0),(213,125,109,255))
    atlas.paste(img,(x,y))
def cube(u,v,w,h,d,kind,name):
    specs=[(u,v+d,d,h,'left'),(u+d,v+d,w,h,'front'),(u+d+w,v+d,d,h,'right'),(u+d+w+d,v+d,w,h,'back'),(u+d,v,w,d,'top'),(u+d+w,v,w,d,'bottom')]
    for x,y,fw,fh,n in specs:
        face(x,y,fw,fh,kind,name+'_'+n)
cube(0,0,10,9,16,'merle','body')
cube(0,26,11,10,6,'white','ruff')
cube(0,43,8,6,4,'white','chest')
cube(92,0,11,8,7,'merle','hip')
cube(56,0,8,8,8,'merle','head')
cube(56,18,5,4,5,'white','muzzle')
cube(80,18,4,2,2,'nose','nose')
for u,v,w,h,d,k,n in [
    (56,32,3,5,3,'ear','ear_l'),(72,32,3,5,3,'ear','ear_r'),
    (88,32,3,3,3,'copper','tip_l'),(104,32,3,3,3,'copper','tip_r')]:
    cube(u,v,w,h,d,k,n)
for u in (0,20,40,60):
    cube(u,64,4,8,4,'merle','leg'+str(u))
    cube(u,82,4,2,5,'white','paw'+str(u))
save(atlas,a/'textures/entity/lya.png')
# 16 pixel icon: red-merle egg on transparent canvas.
egg=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(egg)
d.polygon([(6,1),(9,1),(12,4),(14,8),(14,12),(12,14),(4,14),(2,12),(2,8),(4,4)],fill='#9d604e',outline='#512e2c')
d.polygon([(6,2),(9,2),(11,4),(12,7),(13,11),(11,13),(5,13),(3,11),(3,8),(5,4)],fill='#e8cab4')
d.rectangle((5,4,6,6),fill='#b2785f'); d.rectangle((10,6,12,8),fill='#865042')
d.rectangle((4,9,6,11),fill='#97604e'); d.rectangle((8,11,10,12),fill='#b17763')
d.point((7,3),fill='#fdf0dc'); save(egg,a/'textures/item/lya_egg.png')
ch=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(ch)
d.rectangle((6,1,9,3),fill='#a87243'); d.point((7,1),fill='#f5cb78')
d.polygon([(4,3),(11,3),(14,7),(14,11),(11,14),(4,14),(1,11),(1,7)],fill='#5a332b')
d.polygon([(4,4),(11,4),(13,7),(13,11),(11,13),(4,13),(2,11),(2,7)],fill='#bd8055')
d.polygon([(5,4),(10,4),(12,7),(12,10),(10,12),(5,12),(3,10),(3,7)],fill='#f3d9b2')
for x,y in [(4,7),(6,5),(9,5),(11,7)]: d.rectangle((x,y,x+1,y+1),fill='#7c4834')
d.rounded_rectangle((5,8,10,11),radius=2,fill='#7c4834')
# The versioned Blockbench charm is authoritative when present.
if not (a/'models/item/lya_charm_3d.json').exists():
    save(ch,a/'textures/item/lya_charm.png')
for name,color in [('bed_border',(153,72,56)),('bed_cushion',(224,190,155)),('bed_base',(105,61,44))]:
    im=Image.new('RGB',(16,16))
    for j in range(16):
        for i in range(16):
            shade=R.choice([-8,-4,0,0,3,6])+(4 if (i+j)%4==0 else 0)
            im.putpixel((i,j),tint(color,shade)[:3])
    save(im,a/f'textures/block/{name}.png')
for name in ['lya_egg','lya_charm']:
    if name=='lya_charm' and (a/'models/item/lya_charm_3d.json').exists():
        continue # preserve the 3D entry point and advancement overrides
    write_json(a/f'models/item/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':f'lyacompanion:item/{name}'}})
write_json(a/'blockstates/pet_bed.json',{'variants':{'':{'model':'lyacompanion:block/pet_bed'}}})
def elem(fr,to,material):
    return {'from':fr,'to':to,'faces':{n:{'texture':'#'+material} for n in ('north','south','east','west','up','down')}}
# The versioned 3D Blockbench bed is authoritative when its texture is present.
if not ((a/'models/block/pet_bed.json').exists() and (a/'textures/block/bed_frame.png').exists()):
    write_json(a/'models/block/pet_bed.json',{'ambientocclusion':False,'textures':{'border':'lyacompanion:block/bed_border','cushion':'lyacompanion:block/bed_cushion','base':'lyacompanion:block/bed_base','particle':'lyacompanion:block/bed_border'},'elements':[
        elem([0,0,0],[16,2,16],'base'),elem([2,2,2],[14,3,14],'cushion'),elem([0,2,0],[2,5,16],'border'),elem([14,2,0],[16,5,16],'border'),elem([2,2,14],[14,5,16],'border'),elem([2,2,0],[14,3,2],'border')
    ]})
write_json(a/'models/item/pet_bed.json',{'parent':'lyacompanion:block/pet_bed'})
write_json(r/'data/lyacompanion/recipe/pet_bed.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['W W','WWW','PPP'],'key':{'W':{'tag':'minecraft:wool'},'P':{'tag':'minecraft:planks'}},'result':{'id':'lyacompanion:pet_bed','count':1}})
write_json(r/'data/lyacompanion/loot_table/blocks/pet_bed.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'lyacompanion:pet_bed'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
labels={
'itemGroup.lyacompanion':('Lya - Dog Companion','Lya - Dog Companion'),
'entity.lyacompanion.lya':('Lya','Lya'),
'item.lyacompanion.lya_egg':('Lya’s spawn egg','Lyino spawnovací vajíčko'),
'item.lyacompanion.lya_charm':('Lya’s paw charm','Lyin přívěsek s tlapkou'),
'block.lyacompanion.pet_bed':('Lya’s cozy bed','Lyin pelíšek'),
'tooltip.lyacompanion.egg':('Use to adopt Lya and receive her charm.','Použij k přivolání Lyi a získání jejího přívěsku.'),
'tooltip.lyacompanion.charm':('Right click: summon / put away Lya.','Pravé kliknutí: přivolat / schovat Lyu.'),
'tooltip.lyacompanion.search':('Sneak + right click: ask Lya to search.','Přikrčení + pravé kliknutí: povel hledej.'),
'message.lyacompanion.summoned':('Lya is here!','Lya je tu!'),
'message.lyacompanion.summon_failed':('There is no room to summon Lya here.','Tady se Lya nemůže objevit.'),
'message.lyacompanion.stored':('Lya is resting in her charm.','Lya odpočívá v přívěsku.'),
'message.lyacompanion.charm_replaced':('Your Lya already exists; here is her charm.','Lyu už máš; tady je její přívěsek.'),
'message.lyacompanion.need_egg':('Use Lya’s spawn egg first.','Nejdřív použij Lyino vajíčko.'),
'message.lyacompanion.bed_set':('Lya’s home is set at %s, %s, %s.','Lyin domov je nastavený na %s, %s, %s.'),
'message.lyacompanion.resting':('Lya was hurt. She will return in 30 seconds.','Lya byla poražena. Za 30 sekund se vrátí.'),
'message.lyacompanion.recovering':('Lya is recovering: %s seconds.','Lya se zotavuje: zbývá %s sekund.'),
'message.lyacompanion.bed_respawn':('Lya has returned to her bed.','Lya se vrátila do pelíšku.'),
'message.lyacompanion.recovered':('No safe bed found. Lya recovered in her charm.','Pelíšek není dostupný. Lya se zotavila v přívěsku.'),
'message.lyacompanion.call_first':('Call Lya nearby before asking her to search.','Nejdřív přivolej Lyu k sobě.'),
'message.lyacompanion.fed':('Lya enjoyed the snack.','Lye chutnalo!'),
'message.lyacompanion.full':('Lya is already healthy and full.','Lya už má plné zdraví i bříško.'),
'message.lyacompanion.sit':('Lya will stay here.','Lya čeká tady.'),
'message.lyacompanion.follow':('Lya will follow you.','Lya tě následuje.'),
'message.lyacompanion.petted':('Lya is happy!','Lya má radost!'),
'message.lyacompanion.treasure':('Lya found %s × %s!','Lya našla %s × %s!'),
'message.lyacompanion.search_busy':('Lya is busy or sitting.','Lya právě bojuje nebo sedí.'),
'message.lyacompanion.search_cooldown':('Lya is resting her nose: %s seconds.','Lya odpočívá po hledání: %s sekund.'),
'message.lyacompanion.no_place':('Lya couldn’t find anything nearby.','Lya v okolí nic zajímavého nenašla.'),
'message.lyacompanion.guide':('Lya sniffed out something! Follow her.','Lya něco vyčmuchala! Následuj ji.'),
'message.lyacompanion.found_place':('Lya found something at %s, %s, %s!','Lya našla něco zajímavého na %s, %s, %s!')
}
labels.update({
'key.categories.lyacompanion':('Lya - Dog Companion','Lya - Dog Companion'),
'key.lyacompanion.charm':('Summon / put away Lya','Přivolat / schovat Lyu'),
'key.lyacompanion.search':('Ask Lya to search','Povel hledej'),
'message.lyacompanion.slot_empty':('Equip Lya’s paw charm in the paw slot first.','Nejdřív vlož Lyin přívěsek do slotu s tlapkou.'),
'tooltip.lyacompanion.equipped':('Equipped: %s to summon / put away, %s to search.','Ve slotu: %s přivolá / schová Lyu, %s dá povel hledej.')
})
write_json(a/'lang/en_us.json',{k:v[0] for k,v in labels.items()})
write_json(a/'lang/cs_cz.json',{k:v[1] for k,v in labels.items()})
# Custom companion saddlebag; leather shared by the wearable model and item icon.
atlas=Image.open(a/'textures/entity/lya.png').convert('RGBA')
d=ImageDraw.Draw(atlas)
for u in (0,24):
    for y in range(96,112):
        for x in range(u,u+24):
            shade=R.choice([-8,-4,0,3,6])
            d.point((x,y),fill=tint((119,73,43),shade))
    d.rectangle((u,105,u+23,106),fill='#b78b56')
    d.rectangle((u+2,107,u+3,109),fill='#d5ad6a')
    d.rectangle((u+14,107,u+15,109),fill='#d5ad6a')
d.rectangle((48,96,76,103),fill='#604026')
d.rectangle((51,98,68,99),fill='#967449')
save(atlas,a/'textures/entity/lya.png')
bag=Image.new('RGBA',(16,16));d=ImageDraw.Draw(bag)
d.rectangle((2,4,13,13),fill='#52311f')
d.rectangle((3,5,12,12),fill='#9a653d')
d.rectangle((4,3,11,5),fill='#694327')
d.rectangle((3,5,12,7),fill='#c18d52')
for x in (4,10):
    d.rectangle((x,5,x+1,12),fill='#704725')
    d.rectangle((x,8,x+1,9),fill='#e2b85f')
save(bag,a/'textures/item/dog_saddlebag.png')
write_json(a/'models/item/dog_saddlebag.json',{'parent':'minecraft:item/generated','textures':{'layer0':'lyacompanion:item/dog_saddlebag'}})
write_json(r/'data/lyacompanion/recipe/dog_saddlebag.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['LLL','LTL','S S'],'key':{'L':{'item':'minecraft:leather'},'T':{'item':'minecraft:stick'},'S':{'item':'minecraft:string'}},'result':{'id':'lyacompanion:dog_saddlebag','count':1}})
write_json(a/'blockstates/pet_light.json',{'variants':{'':{'model':'lyacompanion:block/pet_light'}}})
write_json(a/'models/block/pet_light.json',{'textures':{'particle':'minecraft:block/white_wool'},'elements':[]})
labels.update({
'item.lyacompanion.dog_saddlebag':('Dog Saddlebag','Psí brašna'),
'block.lyacompanion.pet_light':('Companion light','Světlo parťačky'),
'key.lyacompanion.inventory':('Companion inventory','Inventář Lyi'),
'menu.lyacompanion.inventory':('Lya’s inventory','Inventář Lyi'),
'menu.lyacompanion.stance.0':('Normal','Normální'),
'menu.lyacompanion.stance.1':('Peaceful','Mírumilovná'),
'menu.lyacompanion.stance.2':('Aggressive','Agresivní'),
'menu.lyacompanion.stance_help.0':('Normal: Lya defends you and herself, and helps attack your target.','Normální: Lya brání tebe i sebe a pomáhá útočit na tvůj cíl.'),
'menu.lyacompanion.stance_help.1':('Peaceful: Lya follows and supports you, but never attacks.','Mírumilovná: Lya tě následuje a podporuje, ale neútočí.'),
'menu.lyacompanion.stance_help.2':('Aggressive: Lya seeks and attacks nearby hostile mobs; she protects allies.','Agresivní: Lya sama vyhledává a napadá blízké nepřátelské moby; neútočí na spojence.'),
'menu.lyacompanion.mouth':('Mouth','Tlama'),
'menu.lyacompanion.open_inventory':('Open Lya’s inventory','Otevřít inventář Lyi'),
'menu.lyacompanion.equip_hint':('Equip Lya’s pendant to open her inventory.','Nasaď Lyin přívěsek pro otevření jejího inventáře.'),
'menu.lyacompanion.cursor_hint':('Put the carried item down first.','Nejdřív polož předmět z kurzoru.'),
'menu.lyacompanion.overlay_close':('Return to your inventory','Zpět do tvého inventáře'),
'menu.lyacompanion.cargo':('Storage','Úložiště'),
'menu.lyacompanion.bag':('Bag','Brašna'),
'menu.lyacompanion.away':('Away','Pryč'),
'menu.lyacompanion.mouth_hint':('One item held in the mouth','Jeden předmět do tlamy'),
'menu.lyacompanion.bag_hint':('Equip a Dog Saddlebag','Nasaď psí brašnu'),
'menu.lyacompanion.locked':('Equip a saddlebag to unlock storage','Pro úložiště nasaď brašnu'),
'menu.lyacompanion.health_hint':('Lya’s health: %s / %s', 'Zdraví Lyi: %s / %s'),
'menu.lyacompanion.food_hint':('Lya’s food: %s / %s', 'Sytost Lyi: %s / %s'),
'menu.lyacompanion.xp_hint':('Lya’s level: %s • XP: %s / %s', 'Úroveň Lyi: %s • XP: %s / %s'),
'menu.lyacompanion.empty_first':('Empty storage before removing the bag','Nejdřív vyprázdni brašnu'),
})
write_json(a/'lang/en_us.json',{k:v[0] for k,v in labels.items()})
write_json(a/'lang/cs_cz.json',{k:v[1] for k,v in labels.items()})

# Neutral gray empty-slot hints, matching vanilla equipment placeholders.
mouth=Image.new('RGBA',(16,16));d=ImageDraw.Draw(mouth)
# Side-on silhouette, open jaws with a negative space and two teeth.
d.polygon([(2,3),(7,3),(9,5),(13,5),(14,7),(14,8),(9,8),(7,7),(5,8),(4,10),(7,13),(13,13),(14,11),(14,14),(7,15),(3,12),(2,9)],fill='#555555')
d.polygon([(4,4),(7,4),(9,6),(13,6),(13,7),(8,7),(6,6),(5,7),(4,8)],fill='#6f6f6f')
d.point((5,5),fill='#4c4c4c')
d.rectangle((10,8,11,9),fill='#aaaaaa')
d.rectangle((10,11,11,12),fill='#aaaaaa')
d.line([(4,11),(7,14),(13,14)],fill='#666666')
save(mouth,a/'textures/gui/mouth_slot.png')
bag_hint=Image.new('RGBA',(16,16));d=ImageDraw.Draw(bag_hint)
d.rectangle((2,4,13,13),fill='#555555')
d.rectangle((3,5,12,12),fill='#737373')
d.rectangle((4,3,11,5),fill='#555555')
d.rectangle((3,5,12,7),fill='#909090')
for x in (4,10):
    d.rectangle((x,5,x+1,12),fill='#575757')
    d.rectangle((x,8,x+1,9),fill='#aaaaaa')
save(bag_hint,a/'textures/gui/bag_slot.png')

# World-space status emoji.
from make_status_icons import make_status_icons
make_status_icons(a/'textures/gui/status')

# Skill-tree icons and localized descriptions, derived from the approved design.
from make_skill_assets import make_skill_assets
make_skill_assets(a)

# Survival adoption and bowls; runs after custom charm art has been installed.
from make_home_assets import make_home_assets
make_home_assets(r)

# The native advancement tree and display-only models use the final icon assets.
from make_advancement_assets import make_advancement_assets
make_advancement_assets(r)

# Command wheel translations and new pause icon.
from make_order_assets import make_order_assets
make_order_assets(a)

# Targeted search catalog, rank unlock descriptions, and localizations.
from make_tracking_assets import make_tracking_assets
make_tracking_assets(a)
