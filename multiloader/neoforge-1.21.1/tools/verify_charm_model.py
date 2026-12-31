"""Verify the new activated charm, item atlas, and exact legacy advancement override routing."""
import argparse
import io
import json
from pathlib import Path
import zipfile
from apply_custom_icons import icon_targets
from PIL import Image

parser = argparse.ArgumentParser()
parser.add_argument('--jar', required=True)
parser.add_argument('--previous', required=True, help='previously verified 2.5.0 release JAR')
args = parser.parse_args()
ASSET = 'assets/lyacompanion/'
ROOT = ASSET + 'models/item/lya_charm.json'
PARENT = ASSET + 'models/item/lya_charm_3d.json'
ATLAS = ASSET + 'textures/item/lya_charm_3d.png'
ICON = ASSET + 'textures/item/lya_charm.png'
with zipfile.ZipFile(args.jar) as new, zipfile.ZipFile(args.previous) as old:
    def load(z, path):
        return json.loads(z.read(path))
    root, previous = load(new, ROOT), load(old, ROOT)
    assert root['parent'] == 'lyacompanion:item/lya_charm_3d'
    assert root['overrides'] == previous['overrides'] and len(root['overrides']) == 14
    selectors = [o['predicate']['custom_model_data'] for o in root['overrides']]
    assert selectors == sorted(set(selectors))
    assert root['textures'] == previous['textures']
    # No custom model data means the normal charm inherits the full 3D parent.
    assert all(c > 0 for c in selectors)
    model = load(new, PARENT)
    assert model.get('parent') not in ('minecraft:item/generated', 'item/generated')
    assert model['gui_light'] == 'side' and model['ambientocclusion'] is False
    assert len(model['display']) == 8
    gui = model['display']['gui']
    assert gui['rotation'][0] == 30 and gui['rotation'][1] % 360 == 225 and gui['rotation'][2] == 0
    assert gui.get('translation', [0, 0, 0]) == [0, 0, 0] and gui['scale'] == [0.85] * 3
    assert model['textures'] == {'0': 'lyacompanion:item/lya_charm_3d', 'particle': 'lyacompanion:item/lya_charm_3d'}
    atlas = Image.open(io.BytesIO(new.read(ATLAS))).convert('RGBA')
    icon = Image.open(io.BytesIO(new.read(ICON))).convert('RGBA')
    assert atlas.size == (16, 16) and icon.size == (16, 16) and icon.getchannel('A').getextrema() == (0, 255)
    assert len(model['elements']) == 113
    directions = {'north','south','east','west','up','down'}
    for element in model['elements']:
        start, end = element['from'], element['to']
        assert all(0 <= a < b <= 16 for a,b in zip(start,end))
        assert not any(k in element for k in ('light_emission','shade_direction_override'))
        assert element.get('rotation', {}).get('angle', 0) in (0,-45,-22.5,22.5,45)
        assert set(element['faces']) == directions
        for f in element['faces'].values():
            assert f['texture'] == '#0'
            x1,y1,x2,y2 = f['uv']
            assert 0 <= x1 < x2 <= 16 and 0 <= y1 < y2 <= 16
            assert atlas.crop((x1,y1,x2,y2)).getchannel('A').getextrema() == (255,255)
    # Only the approved icon set and 3D charm can differ from public 2.5.0.
    roots = ('assets/lyacompanion/', 'data/lyacompanion/')
    old_resources = {n for n in old.namelist() if n.startswith(roots) and not n.endswith('/')}
    new_resources = {n for n in new.namelist() if n.startswith(roots) and not n.endswith('/')}
    bed_model = ASSET + 'models/block/pet_bed.json'
    bed_textures = {ASSET+'textures/block/'+k+'.png' for k in ('bed_frame','bed_quilt','bed_bolster','bed_brass')}
    assert new_resources - old_resources == {PARENT, ATLAS} | bed_textures and old_resources <= new_resources
    changed = {n for n in old_resources if old.read(n) != new.read(n)}
    expected = {ASSET + path for paths in icon_targets().values() for path in paths}
    assert changed == {ROOT, bed_model} | expected, (changed - expected - {ROOT, bed_model}, expected - changed)
    for override in root['overrides']:
        ns, model_id = override['model'].split(':',1)
        path = f'assets/{ns}/models/{model_id}.json'
        assert load(new,path)['parent'] == 'minecraft:item/generated'
        assert new.read(path) == old.read(path)
    print('3D charm: 113 cuboids, 678 valid opaque UV faces, 8 display contexts, side lighting and isometric GUI.')
    print('14/14 overrides unchanged in original order; only the supplied icon set, activated 3D charm, and approved 3D bed changed from 2.5.0.')
