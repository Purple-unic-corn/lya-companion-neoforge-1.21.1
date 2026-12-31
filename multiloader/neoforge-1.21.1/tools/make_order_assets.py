"""Generate the command wheel's original pause icon and translations."""
from pathlib import Path
import json
from PIL import Image, ImageDraw

def make_order_assets(a):
    a=Path(a)
    for lang, additions in json.loads(Path(__file__).with_name('order_text.json').read_text(encoding='utf-8')).items():
        p=a/'lang'/f'{lang}.json'
        data=json.loads(p.read_text(encoding='utf-8'))
        data.update(additions)
        p.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    path=a/'textures/gui/commands'
    path.mkdir(parents=True,exist_ok=True)
    im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
    d.rectangle((2,2,13,13),fill='#482c22')
    d.rectangle((3,3,12,12),fill='#bd5445')
    d.line((3,3,12,3),fill='#e08d75',width=1)
    d.rectangle((5,5,6,10),fill='#fff5df');d.rectangle((9,5,10,10),fill='#fff5df')
    im.resize((32,32),Image.Resampling.NEAREST).save(path/'stay.png')
