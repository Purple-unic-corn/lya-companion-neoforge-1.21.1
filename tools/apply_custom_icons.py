"""Install the original custom 32x32 PNG assets, without resampling or recoloring."""
from pathlib import Path
import shutil

PACK = Path(__file__).resolve().parent / "custom_icons"
def apply_custom_icons(root):
    root = Path(root)
    inventory = {
        "lya_charm.png": "textures/item/lya_charm.png",
        "mouth_placeholder.png": "textures/gui/mouth_slot.png",
        "paw_placeholder.png": "textures/gui/paw_placeholder.png",
        "inventory_paw_glyph.png": "textures/gui/inventory_paw_glyph.png",
        "inventory_button.png": "textures/gui/inventory_button.png",
        "inventory_button_hover.png": "textures/gui/inventory_button_hover.png",
    }
    pngs = sorted(PACK.glob("*.png"))
    assert len(pngs) == 48, "The original package should contain 48 icons"
    for src in pngs:
        dest = root / inventory.get(src.name, "textures/gui/skills/" + src.name)
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(src, dest)

if __name__ == "__main__":
    apply_custom_icons(Path(__file__).resolve().parent.parent / "src/main/resources/assets/lyacompanion")
