#!/usr/bin/env python3
"""Static parity checks for an actual Lya platform JAR; no game launch claims."""
from __future__ import annotations
import argparse, collections, hashlib, json, sys, tomllib, zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT/'neoforge-1.21.1'/'src'/'main'/'resources'
COMMON=ROOT/'common'/'src'/'main'/'resources'
PLATFORMS={
 'neoforge-1.21.1':('META-INF/neoforge.mods.toml','1.21.1',False),
 'forge-1.20.1':('META-INF/mods.toml','1.20.1',True),
 'fabric-1.21.1':('fabric.mod.json','1.21.1',False),
}
MANDATORY_CLASSES=['LyaEntity','LyaState','LyaProgress','LyaSkills','LyaGrowth','LyaInventoryMenu','LyaOrders','LyaTracking','PetBedBlock','PetBowlBlock','LyaSkill','LyaOrder','LyaMastery','LyaPawLayout','LyaWarnings']

def sha(data): return hashlib.sha256(data).hexdigest()

def check(platform,path):
    metadata,mc,plural=PLATFORMS[platform]
    errors=[]; notices=[]; info={}
    with zipfile.ZipFile(path) as jar:
        names=jar.namelist(); name_set=set(names)
        duplicates=[x for x,c in collections.Counter(names).items() if c>1 and not x.endswith('/')]
        if duplicates: errors.append('Duplicate archive entries: '+', '.join(duplicates[:10]))
        if metadata not in name_set: errors.append('Missing '+metadata)
        else:
            if platform.startswith('fabric'):
                m=json.loads(jar.read(metadata)); modid=m.get('id'); ver=str(m.get('version','')); deps=m.get('depends',{})
                mc_decl=str(deps.get('minecraft',''))
                if 'fabricloader' not in deps: errors.append('Missing Fabric Loader dependency')
            else:
                m=tomllib.loads(jar.read(metadata).decode('utf-8')); mods=m.get('mods',[])
                modid=mods[0].get('modId') if len(mods)==1 else None; ver=str(mods[0].get('version','')) if modid else ''
                deps=m.get('dependencies',{}).get('lyacompanion',[])
                mc_decl=' '.join(str(d.get('versionRange','')) for d in deps if d.get('modId')=='minecraft')
            info.update(mod_id=modid,mod_version=ver,declared_minecraft=mc_decl)
            if modid!='lyacompanion': errors.append('Persistent namespace changed')
            if not ver.startswith('2.5.3'): errors.append('Unexpected mod version: '+ver)
            if mc not in mc_decl: errors.append('Expected Minecraft '+mc+' absent from metadata')
            if m.get('license') not in ('GPL-3.0-only','GPL-3.0'): notices.append('Verify declared GPLv3 license: '+str(m.get('license')))
        common_assets=list(p for p in (COMMON/'assets').rglob('*') if p.is_file())
        changed=[]; missing=[]
        for source in common_assets:
            rel=source.relative_to(COMMON).as_posix()
            if rel not in name_set: missing.append(rel)
            elif sha(jar.read(rel))!=sha(source.read_bytes()): changed.append(rel)
        if missing: errors.append(f'{len(missing)} shared assets missing: '+', '.join(missing[:8]))
        if changed: notices.append(f'{len(changed)} shared assets changed, verify platform reason: '+', '.join(changed[:8]))
        info['common_asset_count']=len(common_assets); info['common_asset_identical']=len(common_assets)-len(changed)-len(missing)
        missing_data=[]; checked_data=0
        for f in (BASE/'data'/'lyacompanion').rglob('*'):
            if not f.is_file() or f.name=='pet_test.nbt': continue  # intentionally excluded dev-only GameTest structure
            rel=f.relative_to(BASE).parts
            if plural:
                folder={'recipe':'recipes','advancement':'advancements','loot_table':'loot_tables','structure':'structures'}.get(rel[2],rel[2])
                rel=(*rel[:2],folder,*rel[3:])
            dest='/'.join(rel); checked_data+=1
            if dest not in name_set: missing_data.append(dest)
            elif dest.endswith('.json'):
                try: json.loads(jar.read(dest))
                except ValueError: errors.append('Invalid JSON '+dest)
        if missing_data: errors.append(f'{len(missing_data)} datapack resources missing: '+', '.join(missing_data[:8]))
        info['datapack_resources_present']=checked_data-len(missing_data)
        missing_classes=[c for c in MANDATORY_CLASSES if f'cz/lyacompanion/{c}.class' not in name_set]
        if missing_classes: errors.append('Core classes missing: '+', '.join(missing_classes))
        info['core_classes_present']=len(MANDATORY_CLASSES)-len(missing_classes)
        if 'cz/lyacompanion/LyaGameTests.class' in name_set or any(n.endswith('/pet_test.nbt') for n in names):
            notices.append('Dev-only GameTest content in playable JAR; review exclusion before release')
    return {'platform':platform,'jar':path.name,'bytes':path.stat().st_size,'sha256':sha(path.read_bytes()),'metadata_and_assets_ok':not errors,**info,'errors':errors,'notices':notices,'scope':'Static JAR checks only; separate server/client validation required.'}

def main():
    p=argparse.ArgumentParser(description=__doc__); p.add_argument('platform',choices=PLATFORMS); p.add_argument('jar',type=Path); args=p.parse_args()
    r=check(args.platform,args.jar); print(json.dumps(r,indent=2,ensure_ascii=False)); return int(not r['metadata_and_assets_ok'])
if __name__=='__main__': sys.exit(main())
