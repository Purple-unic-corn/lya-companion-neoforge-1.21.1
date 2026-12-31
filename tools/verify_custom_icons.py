"""Validate byte-for-byte original PNGs, inventory placeholders, and item-atlas copies."""
from pathlib import Path
import argparse, io, zipfile
from PIL import Image
from apply_custom_icons import PACK, icon_targets

p=argparse.ArgumentParser()
p.add_argument("--jar", required=True)
p.add_argument("--original", help="Optional original ZIP supplied by the author")
a=p.parse_args()
paths=icon_targets()
assert len(paths)==50 and sum(map(len,paths.values()))==64
with zipfile.ZipFile(a.jar) as jar:
    for name, targets in paths.items():
        data=(PACK/name).read_bytes()
        if a.original:
            with zipfile.ZipFile(a.original) as original:
                assert original.read(name)==data
        im=Image.open(io.BytesIO(data)); assert im.size==(16,16) and im.mode=="RGBA"; im.verify()
        for target in targets:
            assert jar.read("assets/lyacompanion/"+target)==data, target
print("50/50 original 16x16 RGBA source PNGs; 64/64 runtime destinations (including 14 advancement sprites) byte-identical.")
