"""Regression checker: verify the custom advancement icons resolve into the actual Minecraft item atlas.
Usage: python tools/verify_advancement_icons.py --jar build/libs/lyadogcompanion-2.4.1.jar --minecraft-resources build/moddev/artifacts/neoforge-21.1.269-client-extra-aka-minecraft-resources.jar
"""
import argparse
import json
from pathlib import Path
import struct
import zipfile

def verify(jar, minecraft_resources):
    plan=json.loads(Path(__file__).with_name('advancement_plan.json').read_text(encoding='utf-8'))
    with zipfile.ZipFile(minecraft_resources) as vanilla,zipfile.ZipFile(jar) as mod:
        atlas=json.loads(vanilla.read('assets/minecraft/atlases/blocks.json'))
        sources=[(s['source'],s['prefix']) for s in atlas['sources'] if s['type']=='directory']
        # Mirror DirectoryLister: resources under textures/<source> get IDs with <prefix>.
        def atlas_contains(texture):
            ns,sprite=texture.split(':',1)
            for directory,prefix in sources:
                if sprite.startswith(prefix):
                    path=f'assets/{ns}/textures/{directory}/{sprite[len(prefix):]}.png'
                    if path in mod.namelist():return path
            raise AssertionError(f'Item model sprite is absent from blocks atlas: {texture}')
        base=json.loads(mod.read('assets/lyacompanion/models/item/lya_charm.json'))
        assert base['textures']['layer0']=='lyacompanion:item/lya_charm'
        atlas_contains(base['textures']['layer0'])
        overrides={o['predicate']['custom_model_data']:o['model'] for o in base['overrides']}
        checked=0
        for index,node in enumerate(plan['nodes']):
            category,art=node['icon'].split(':',1)
            if category!='custom':continue
            key=node['id']
            adv=json.loads(mod.read(f'data/lyacompanion/advancement/{key}.json'))
            icon=adv['display']['icon']
            assert icon['id']=='lyacompanion:lya_charm'
            assert icon['components']['minecraft:custom_model_data']==22000+index
            ns,model=overrides[22000+index].split(':',1)
            model=json.loads(mod.read(f'assets/{ns}/models/{model}.json'))
            assert model['parent']=='minecraft:item/generated'
            sprite=model['textures']['layer0']
            resolved=atlas_contains(sprite)
            source='gui/inventory_paw_glyph' if art=='inventory_paw_glyph' else f'gui/skills/{art}'
            png=mod.read(resolved)
            assert png==mod.read(f'assets/lyacompanion/textures/{source}.png'),f'Artwork changed: {key}'
            assert png[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',png[16:24])==(32,32)
            checked+=1
        assert checked==len(overrides)==14
        print(f'{checked}/14 custom advancement icons resolve into Minecraft’s blocks/item atlas; original artwork and model IDs preserved.')
if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('--jar',required=True)
    parser.add_argument('--minecraft-resources',required=True)
    args=parser.parse_args()
    verify(args.jar,args.minecraft_resources)
