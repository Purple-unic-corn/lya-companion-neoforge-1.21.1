"""Install the author's 50 original 16x16 PNG assets without resampling or recoloring."""
from pathlib import Path
import json
import shutil

PACK = Path(__file__).resolve().parent / "custom_icons"
INVENTORY = {
    "lya_charm.png": "textures/item/lya_charm.png",
    "mouth_placeholder.png": "textures/gui/mouth_slot.png",
    "paw_placeholder.png": "textures/gui/paw_placeholder.png",
    "inventory_paw_glyph.png": "textures/gui/inventory_paw_glyph.png",
    "inventory_button.png": "textures/gui/inventory_button.png",
    "inventory_button_hover.png": "textures/gui/inventory_button_hover.png",
}

def icon_targets():
    """Map every source to all of its runtime texture paths (including item atlas copies)."""
    pngs = sorted(PACK.glob("*.png"))
    assert len(pngs) == 50, "The 16x16 package must contain 50 icons"
    targets = {src.name: [INVENTORY.get(src.name, "textures/gui/skills/" + src.name)] for src in pngs}
    plan = json.loads(PACK.with_name("advancement_plan.json").read_text(encoding="utf-8"))
    for node in plan["nodes"]:
        category, art = node["icon"].split(":", 1)
        if category == "custom":
            targets[art + ".png"].append("textures/item/advancements/" + node["id"] + ".png")
    return targets

def apply_custom_icons(root):
    root = Path(root)
    for name, paths in icon_targets().items():
        for path in paths:
            dest = root / path
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(PACK / name, dest)
    # The 3D pendant uses its separate lya_charm_3d.png material atlas and is not changed.

if __name__ == "__main__":
    apply_custom_icons(Path(__file__).resolve().parent.parent / "src/main/resources/assets/lyacompanion")
