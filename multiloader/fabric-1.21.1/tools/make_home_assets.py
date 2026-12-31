"""Generate the new home-quest-only data, models and small vanilla-like bowl textures."""
from pathlib import Path
import json
from PIL import Image,ImageOps

def make_home_assets(resources):
    r=Path(resources); a=r/'assets/lyacompanion'; data=r/'data/lyacompanion'
    def write(path,obj):
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    def item(name):return {'item':'minecraft:'+name}
    def recipe(name,pattern,keys):
        write(data/'recipe'/f'{name}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pattern,'key':{k:item(v) for k,v in keys.items()},'result':{'id':f'lyacompanion:{name}','count':1}})
    recipe('dormant_charm',['ASA','GDG','GBG'],{'A':'amethyst_shard','S':'string','G':'gold_ingot','D':'diamond','B':'bone'})
    # The wooden bowl in the middle prevents a collision with the vanilla bucket recipe.
    recipe('pet_bowl',['IBI',' I '],{'I':'iron_ingot','B':'bowl'})
    # Discover the new recipes in the recipe book after finding relevant material.
    for name,ingredient in (('dormant_charm','diamond'),('pet_bowl','iron_ingot'),('pet_bed','white_wool')):
        recipe_id='lyacompanion:'+name
        write(data/'advancement/recipes'/f'{name}.json',{
            'parent':'minecraft:recipes/root',
            'criteria':{'material':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':'minecraft:'+ingredient}]}},
                        'recipe':{'trigger':'minecraft:recipe_unlocked','conditions':{'recipe':recipe_id}}},
            'requirements':[['material','recipe']],'rewards':{'recipes':[recipe_id]}
        })
    write(data/'advancement/home_for_lya.json',{
        'display':{'icon':{'id':'lyacompanion:lya_charm'},'title':{'translate':'advancement.lyacompanion.home.title'},
                   'description':{'translate':'advancement.lyacompanion.home.description'},
                   'background':'minecraft:textures/gui/advancements/backgrounds/adventure.png',
                   'frame':'task','show_toast':True,'announce_to_chat':True,'hidden':False},
        'criteria':{'adopted':{'trigger':'minecraft:impossible'}},'requirements':[['adopted']]
    })
    write(data/'loot_table/blocks/pet_bowl.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'lyacompanion:pet_bowl'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
    def tex(name,base,variations):
        im=Image.new('RGB',(16,16))
        for y in range(16):
            for x in range(16):
                d=variations[(x*17+y*11+x*y*3)%len(variations)]
                im.putpixel((x,y),tuple(max(0,min(255,c+d)) for c in base))
        path=a/'textures/block'/f'{name}.png';path.parent.mkdir(parents=True,exist_ok=True);im.save(path)
    tex('bowl_metal',(168,174,181),[-22,-9,0,9,16,3,4,0])
    tex('bowl_water',(61,126,204),[-18,0,15,2,-5,9])
    tex('bowl_food',(121,73,43),[-22,16,6,-3,19,0,-12])
    # Preserve the supplied 32 px artwork for active charm. Dormant is a distinct, muted asset.
    # Once the active charm has its own 3D design, the existing dormant art is independent.
    if not ((a/'models/item/lya_charm_3d.json').exists() and (a/'textures/item/dormant_charm.png').exists()):
        charm=Image.open(a/'textures/item/lya_charm.png').convert('RGBA')
        gray=ImageOps.grayscale(charm)
        muted=ImageOps.colorize(gray,'#272d39','#b9bec9').convert('RGBA')
        muted.putalpha(charm.getchannel('A'));muted.save(a/'textures/item/dormant_charm.png')
    write(a/'models/item/dormant_charm.json',{'parent':'minecraft:item/generated','textures':{'layer0':'lyacompanion:item/dormant_charm'}})
    write(a/'models/item/pet_bowl.json',{'parent':'lyacompanion:block/pet_bowl_empty'})
    def elem(fr,to,material):
        return {'from':fr,'to':to,'faces':{n:{'texture':'#'+material} for n in ('north','south','east','west','up','down')}}
    def bowl_model(content,amount):
        el=[
            elem([3,0,3],[13,1,13],'metal'),
            elem([2,1,2],[4,4,14],'metal'),elem([12,1,2],[14,4,14],'metal'),
            elem([4,1,2],[12,4,4],'metal'),elem([4,1,12],[12,4,14],'metal'),
        ]
        if content!='empty' and amount:
            el.append(elem([4,1,4],[12,1+amount*.65,12],content))
        return {'ambientocclusion':False,'textures':{'metal':'lyacompanion:block/bowl_metal','water':'lyacompanion:block/bowl_water','food':'lyacompanion:block/bowl_food','particle':'lyacompanion:block/bowl_metal'},'elements':el}
    write(a/'models/block/pet_bowl_empty.json',bowl_model('empty',0))
    variants={}
    for content in ['empty','water','food']:
        for amount in range(5):
            name='pet_bowl_empty' if content=='empty' or amount==0 else f'pet_bowl_{content}_{amount}'
            if name!='pet_bowl_empty':write(a/'models/block'/f'{name}.json',bowl_model(content,amount))
            variants[f'content={content},portions={amount}']={'model':'lyacompanion:block/'+name}
    write(a/'blockstates/pet_bowl.json',{'variants':variants})
    labels={
        'item.lyacompanion.dormant_charm':('Neaktivní Lyin přívěsek','Dormant Lya charm'),
        'block.lyacompanion.pet_bowl':('Psí miska','Dog bowl'),
        'message.lyacompanion.need_egg':('Vyrob neaktivní přívěsek a připrav psí pelíšek se dvěma miskami.','Craft a dormant charm and prepare a dog bed with two bowls.'),
        'message.lyacompanion.charm_invalid':('Tento přívěsek už není platný nebo patří jinému hráči.','This charm is obsolete or belongs to another player.'),
        'message.lyacompanion.egg_creative_only':('Lyino vajíčko lze použít pouze v kreativním režimu.','Lya’s spawn egg works only in Creative mode.'),
        'message.lyacompanion.home_need_bed':('Klikni neaktivním přívěskem na psí pelíšek.','Use the dormant charm on a dog bed.'),
        'message.lyacompanion.home_not_yours':('Tento pelíšek patří jinému hráči.','This dog bed belongs to another player.'),
        'message.lyacompanion.home_need_food':('Do 2 bloků od pelíšku chybí miska s jídlem.','A filled food bowl is missing within 2 blocks of the bed.'),
        'message.lyacompanion.home_need_water':('Do 2 bloků od pelíšku chybí miska s vodou.','A filled water bowl is missing within 2 blocks of the bed.'),
        'message.lyacompanion.home_need_both':('Do 2 bloků od pelíšku chybí naplněná miska s vodou i jídlem.','Place filled food and water bowls within 2 blocks of the bed.'),
        'message.lyacompanion.home_blocked':('Nad pelíškem není pro Lyu dost místa.','Make space above the bed for Lya.'),
        'message.lyacompanion.home_adopted':('Lya našla svůj domov!','Lya has found her home!'),
        'message.lyacompanion.home_replaced':('Přívěsek obnoven, Lyin postup zůstal zachován.','Charm renewed; Lya’s progress was preserved.'),
        'message.lyacompanion.bowl_water':('Voda: %s / %s porce','Water: %s / %s servings'),
        'message.lyacompanion.bowl_food':('Jídlo: %s / %s porce','Food: %s / %s servings'),
        'message.lyacompanion.bowl_full':('Miska je plná.','The bowl is full.'),
        'message.lyacompanion.bowl_mixed':('Miska má jiný obsah. Nejdřív ji vyprázdni (Shift + pravé tlačítko).','The bowl contains something else. Empty it first (Shift + right-click).'),
        'message.lyacompanion.bowl_empty':('Prázdná miska – vlož krmivo nebo lahvičku vody.','Empty bowl – add dog food or a water bottle.'),
        'message.lyacompanion.bowl_emptied':('Miska je vyprázdněná.','Bowl emptied.'),
        'tooltip.lyacompanion.dormant_charm':('Připrav pelíšek a do 2 bloků misku s vodou a jídlem. Kliknutím na pelíšek aktivuješ přívěsek.','Prepare a dog bed with food and water bowls within 2 blocks. Use on the bed to activate.'),
        'tooltip.lyacompanion.egg':('Pouze pro Creative. V survivalu vyrob neaktivní přívěsek.','Creative only. In survival, craft a dormant charm.'),
        'advancement.lyacompanion.home.title':('Domov pro Lyu','A Home for Lya'),
        'advancement.lyacompanion.home.description':('Připrav pelíšek, vodu a jídlo a aktivuj Lyin přívěsek.','Prepare a bed, food and water and activate Lya’s charm.')
    }
    for i,lang in enumerate(('cs_cz','en_us')):
        p=a/'lang'/f'{lang}.json';obj=json.loads(p.read_text(encoding='utf-8'))
        obj.update({k:v[i] for k,v in labels.items()});write(p,obj)
if __name__=='__main__':make_home_assets(Path(__file__).resolve().parent.parent/'src/main/resources')
