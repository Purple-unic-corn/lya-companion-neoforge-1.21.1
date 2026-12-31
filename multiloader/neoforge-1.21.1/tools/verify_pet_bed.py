"""Validate the approved native Blockbench export and limit runtime changes to bed art."""
import argparse,io,json,zipfile
from PIL import Image
p=argparse.ArgumentParser();p.add_argument('--jar',required=True);p.add_argument('--previous',required=True);p.add_argument('--original',required=True);args=p.parse_args()
ASSET='assets/lyacompanion/'; model=ASSET+'models/block/pet_bed.json'; textures={ASSET+'textures/block/'+k+'.png' for k in ('bed_frame','bed_quilt','bed_bolster','bed_brass')}
with zipfile.ZipFile(args.jar) as z,zipfile.ZipFile(args.previous) as old,zipfile.ZipFile(args.original) as design:
    names={n for n in z.namelist() if not n.endswith('/')}; prev={n for n in old.namelist() if not n.endswith('/')}
    assert names-prev==textures and prev<=names, (names-prev,prev-names)
    changed={n for n in prev if z.read(n)!=old.read(n)}
    assert changed=={model,'META-INF/neoforge.mods.toml'},changed
    for n in textures|{model}:assert z.read(n)==design.read(n),n
    m=json.loads(z.read(model)); assert len(m['elements'])==23 and m['format_version']=='1.9.0' and m['ambientocclusion'] is False
    assert m['textures']['particle']=='lyacompanion:block/bed_frame'
    assert set(m['textures'].values())=={'lyacompanion:block/'+n.rsplit('/',1)[1][:-4] for n in textures}
    assert len(m['display'])==8 and m['display']['gui']['rotation']==[30,-135,0]
    for i,lim in enumerate((16,5,16)):
        assert min(e['from'][i] for e in m['elements'])==0 and max(e['to'][i] for e in m['elements'])==lim
    for e in m['elements']:
        assert all(0<=a<b<=lim for a,b,lim in zip(e['from'],e['to'],(16,5,16)))
        assert set(e['faces'])=={'north','south','east','west','up','down'}
        for f in e['faces'].values():
            tex=m['textures'][f['texture'].removeprefix('#')];ns,res=tex.split(':',1)
            im=Image.open(io.BytesIO(z.read(f'assets/{ns}/textures/{res}.png'))).convert('RGBA')
            assert im.size==(16,16) and im.getchannel('A').getextrema()==(255,255)
            x1,y1,x2,y2=f['uv'];assert all(0<=v<=16 for v in (x1,y1,x2,y2)) and x1!=x2 and y1!=y2 and f.get('rotation',0) in (0,90,180,270)
    assert json.loads(z.read(ASSET+'models/item/pet_bed.json'))['parent']=='lyacompanion:block/pet_bed'
    assert json.loads(z.read(ASSET+'blockstates/pet_bed.json'))['variants']['']['model']=='lyacompanion:block/pet_bed'
    print('23 cuboids; 138 textured UV faces; 4 opaque 16x16 textures; 8 display transforms; all model and texture bytes match approved design.')
    print('Compared to 2.5.2 the only changes are the bed model, four added textures and version metadata. Gameplay classes, saved-data IDs, recipes, loot and other graphics unchanged.')
