"""Generate the approved 19-node native advancement tree and display-only icon models."""
from pathlib import Path
import json

PLAN=Path(__file__).with_name('advancement_plan.json')
EN={
 'root':('Lya - Dog Companion','First steps: craft a dormant pendant.'),
 'home_for_lya':('A Home for Lya','Prepare a bed, food and water and welcome Lya.'),
 'first_feed':('Bon Appétit!','Feed Lya for the first time.'),
 'first_drink':('Cheers!','Lya drinks from a water bowl for the first time.'),
 'first_rest':('A Moment of Rest','Lya voluntarily rests beside her owner.'),
 'returned_home':('Always Coming Home','Lya recovers in her dog bed.'),
 'shared_walk':('A Shared Journey','Walk 1,000 blocks together.'),
 'first_treasure':('What Is This?','Lya brings her first treasure.'),
 'rare_treasure':('Rare Nose','Lya brings a diamond or emerald.'),
 'first_guide':('Follow Her Nose','Follow Lya to an interesting place.'),
 'first_kill':('First Victory','Lya defeats a hostile mob.'),
 'team_kill':('A Good Team','Defeat a hostile mob together with Lya.'),
 'defend_owner':('Your Protector','Lya successfully attacks a mob that recently hurt you.'),
 'first_skill':('Growing Up!','Unlock the first skill.'),
 'max_skill':('Specialist','Upgrade any skill to rank III.'),
 'level_25':('Experienced Companion','Reach level 25.'),
 'full_tree':('Master of Skills','Unlock all 48 ranks of the regular skill tree.'),
 'first_prestige':('A New Chapter','Reach the first prestige.'),
 'all_masteries':('Legendary Lya','Unlock all four master abilities.'),
}
def make_advancement_assets(resources):
    r=Path(resources);a=r/'assets/lyacompanion';d=r/'data/lyacompanion/advancement'
    plan=json.loads(PLAN.read_text(encoding='utf-8'));nodes=plan['nodes'];assert len(nodes)==19
    def write(p,obj):
        p.parent.mkdir(parents=True,exist_ok=True)
        p.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    model=a/'models/item/lya_charm.json'
    charm=json.loads(model.read_text(encoding='utf-8'))
    # Only the display ItemStack has custom_model_data. The ordinary charm stays unchanged.
    overrides=[]
    for i,node in enumerate(nodes):
        key=node['id'];cat,art=node['icon'].split(':',1)
        if cat=='minecraft':icon={'id':'minecraft:'+art,'count':1}
        elif cat=='mod':icon={'id':'lyacompanion:'+art,'count':1}
        else:
            assert cat=='custom'
            source='gui/inventory_paw_glyph' if art=='inventory_paw_glyph' else 'gui/skills/'+art
            # The vanilla blocks atlas stitches textures/item and textures/block, not gui.
            # An item model pointing directly at a GUI texture bakes a missing-texture sprite.
            # Preserve the approved artwork byte-for-byte, in the item atlas directory.
            texture='item/advancements/'+key
            original=a/'textures'/(source+'.png')
            assert original.is_file(),source
            dest=a/'textures'/(texture+'.png')
            dest.parent.mkdir(parents=True,exist_ok=True)
            dest.write_bytes(original.read_bytes())
            selector=22000+i
            icon={'id':'lyacompanion:lya_charm','count':1,'components':{'minecraft:custom_model_data':selector}}
            ref='lyacompanion:item/advancements/'+key
            overrides.append({'predicate':{'custom_model_data':selector},'model':ref})
            write(a/'models/item/advancements'/f'{key}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'lyacompanion:'+texture}})
        title_key='advancement.lyacompanion.'+('home' if key=='home_for_lya' else key)
        display={'icon':icon,'title':{'translate':title_key+'.title'},'description':{'translate':title_key+'.description'},'frame':node['frame'],'show_toast':True,'announce_to_chat':key=='home_for_lya' or node['frame']=='challenge','hidden':False}
        if key=='root':
            display.update(background=plan['background'],show_toast=False,announce_to_chat=False)
            criteria={'crafted':{'trigger':'minecraft:recipe_crafted','conditions':{'recipe_id':'lyacompanion:dormant_charm'}},'earned':{'trigger':'minecraft:impossible'}}
            requirements=[['crafted','earned']]
        elif key=='home_for_lya':
            # Keep the exact existing criterion ID for worlds from 2.1.x.
            criteria={'adopted':{'trigger':'minecraft:impossible'}};requirements=[['adopted']]
        else:
            criteria={'earned':{'trigger':'minecraft:impossible'}};requirements=[['earned']]
        result={'display':display,'criteria':criteria,'requirements':requirements,'sends_telemetry_event':False}
        if node['parent']:result['parent']='lyacompanion:'+node['parent']
        write(d/f'{key}.json',result)
    charm['overrides']=overrides;write(model,charm)
    for lang in ('cs_cz','en_us'):
        p=a/'lang'/f'{lang}.json';obj=json.loads(p.read_text(encoding='utf-8'))
        for node in nodes:
            key=node['id'];tk='advancement.lyacompanion.'+('home' if key=='home_for_lya' else key)
            title,desc=(node['title'],node['description']) if lang=='cs_cz' else EN[key]
            if key=='home_for_lya' and lang=='cs_cz':desc='Připrav pelíšek, vodu a jídlo a získej vlastní Lyu.'
            obj[tk+'.title']=title;obj[tk+'.description']=desc
        write(p,obj)

if __name__=='__main__':make_advancement_assets(Path(__file__).resolve().parent.parent/'src/main/resources')
