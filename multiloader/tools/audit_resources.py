#!/usr/bin/env python3
"""Validate local data/asset references and version-specific layout, not Minecraft codec/runtime."""
from __future__ import annotations
import argparse,json,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
TARGETS=('neoforge-1.21.1','forge-1.20.1','fabric-1.21.1')

def check(target):
    root=ROOT/target/'src'/'main'/'resources'; asset=root/'assets'/'lyacompanion'; data=root/'data'/'lyacompanion'
    old=target=='forge-1.20.1'; errors=[]; notices=[]; num=0; advancement_count=0; recipe_count=0
    def obj(p):
        nonlocal num
        try: d=json.loads(p.read_text(encoding='utf-8')); num+=1; return d
        except (ValueError,OSError) as exc: errors.append(f'{p.relative_to(root)}: {exc}');return {}
    def local_asset(ref,kind,ext):
        if isinstance(ref,str) and ref.startswith('lyacompanion:'):
            path=asset/kind/(ref.split(':',1)[1]+ext)
            if not path.is_file():errors.append(f'Missing local {kind} ref {ref}')
    for p in (asset/'models').rglob('*.json'):
        d=obj(p)
        local_asset(d.get('parent'),'models','.json')
        for v in d.get('textures',{}).values(): local_asset(v,'textures','.png')
        for v in d.get('overrides',[]):local_asset(v.get('model'),'models','.json')
    def check_model_nodes(nodes):
        if isinstance(nodes,dict):
            if 'model' in nodes:local_asset(nodes['model'],'models','.json')
            for v in nodes.values():check_model_nodes(v)
        elif isinstance(nodes,list):
            for v in nodes:check_model_nodes(v)
    for p in (asset/'blockstates').rglob('*.json'):check_model_nodes(obj(p))
    langs={p.stem:obj(p) for p in (asset/'lang').glob('*.json')}
    if set(langs)!= {'en_us','cs_cz'}: errors.append('Expected en_us and cs_cz localization')
    elif set(langs['en_us'])!=set(langs['cs_cz']): errors.append('Localization key parity mismatch')
    for folder in ('recipes','advancements','loot_tables') if old else ('recipe','advancement','loot_table'):
        if not (data/folder).is_dir():errors.append('Missing '+folder);continue
        for p in (data/folder).rglob('*.json'):
            d=obj(p); rel=p.relative_to(data).as_posix()
            if folder in ('recipes','recipe'):
                recipe_count+=1; result=d.get('result',{})
                field='item' if old else 'id'
                if not isinstance(result,dict) or not result.get(field):errors.append(rel+': missing '+field+' result')
            if folder in ('advancements','advancement'):
                advancement_count+=1
                icon=(d.get('display') or {}).get('icon')
                if icon and not icon.get('item' if old else 'id'):errors.append(rel+': incompatible advancement icon schema')
                parent=d.get('parent','')
                if parent.startswith('lyacompanion:') and not (data/folder/(parent.split(':',1)[1]+'.json')).is_file():errors.append(rel+': missing parent')
                for criterion in (d.get('criteria') or {}).values():
                    if old and criterion.get('trigger')=='minecraft:inventory_changed':
                        for pred in criterion.get('conditions',{}).get('items',[]):
                            if isinstance(pred,dict) and isinstance(pred.get('items'),str): notices.append(rel+': review 1.20.1 item predicate list syntax')
    if recipe_count!=7: errors.append(f'Expected 7 recipes; found {recipe_count}')
    if advancement_count!=24: errors.append(f'Expected 24 advancement records including 3 recipe unlocks; found {advancement_count}')
    return {'platform':target,'json_parsed':num,'recipes':recipe_count,'advancement_records':advancement_count,'errors':errors,'notices':notices,'scope':'Static validation; runtime codec checks still required.'}

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('targets',nargs='+',choices=TARGETS);a=p.parse_args();rows=[check(t) for t in a.targets];print(json.dumps(rows,indent=2,ensure_ascii=False));return int(any(x['errors'] for x in rows))
if __name__=='__main__':sys.exit(main())
