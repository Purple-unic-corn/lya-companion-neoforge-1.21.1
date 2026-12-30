"""Generate localized targeted-search UI and skill unlock descriptions."""
from pathlib import Path
import json

def make_tracking_assets(a):
    for lang, additions in json.loads(Path(__file__).with_name('tracking_text.json').read_text(encoding='utf-8')).items():
        p=Path(a)/'lang'/f'{lang}.json'
        data=json.loads(p.read_text(encoding='utf-8'));data.update(additions)
        p.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
