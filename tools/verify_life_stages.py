"""Static regression check for all age-specific body/gear textures and user-supplied icons."""
import argparse,io,json,hashlib,zipfile
from pathlib import Path
from PIL import Image
def faces(u,v,w,h,d):
    return [(u,v+d,u+d,v+d+h),(u+d,v+d,u+d+w,v+d+h),
      (u+d+w,v+d,u+d+w+d,v+d+h),(u+d+w+d,v+d,u+2*d+2*w,v+d+h),
      (u+d,v,u+d+w,v+d),(u+d+w,v,u+d+2*w,v+d)]
parser=argparse.ArgumentParser()
parser.add_argument('--jar',required=True)
args=parser.parse_args()
mapping=json.loads(Path(__file__).with_name('life_stage_model_mapping.json').read_text())
known={('puppy',4),('teen',4),('teen',8),('adult',4),('adult',8),('adult',12)}
assert {(p['stage'],p['capacity']) for p in mapping['pairs']}==known
with zipfile.ZipFile(args.jar) as z:
    for row in mapping['pairs']:
        stage,cap=row['stage'],row['capacity']
        path=f'assets/lyacompanion/textures/entity/lya_{stage}_{cap}.png'
        im=Image.open(io.BytesIO(z.read(path))).convert('RGBA')
        assert im.size==(256,128)
        body=[p for p in mapping['body'][stage] if '/bag_' not in p['path']]
        assert len(body)==19 and len(row['gear'])==16
        for recs,offset in [(body,0),(row['gear'],128)]:
            for rec in recs:
                u,v=rec['uv'];w,h,d=rec['size']
                for x1,y1,x2,y2 in faces(u+offset,v,w,h,d):
                    assert 0<=x1<x2<=256 and 0<=y1<y2<=128,(stage,cap,rec)
                    assert im.crop((int(x1),int(y1),int(x2),int(y2))).getchannel('A').getextrema()[0]==255,(stage,cap,rec)
        print(f'{stage} / {cap} slots: 35 cuboids with opaque UV faces and correct atlas')
    expected={'grown_teen':'25aa084ca72cc2faefd935166a36ac1bf1e293b56a1209285f2c156787d48d5c','grown_adult':'164c4fe457b9c37dd365b70b43fd9b2894bc4e35ce528c767b83173aaef68619'}
    for key,sha in expected.items():
        data=z.read(f'assets/lyacompanion/textures/item/advancements/{key}.png')
        assert hashlib.sha256(data).hexdigest()==sha
        assert Image.open(io.BytesIO(data)).size==(32,32)
    print('2/2 user-supplied advancement PNG files are byte-for-byte identical.')
    expected_recipes={'dog_saddlebag':'dog_saddlebag_small','dog_saddlebag_medium':'dog_saddlebag_medium','dog_saddlebag_large':'dog_saddlebag','dog_saddlebag_large_upgrade':'dog_saddlebag'}
    for key,result in expected_recipes.items():
        r=json.loads(z.read(f'data/lyacompanion/recipe/{key}.json'))
        assert r['result']['id']=='lyacompanion:'+result
    print('4/4 bag recipe outputs; all six visual combinations verified.')
