from pathlib import Path
from PIL import Image, ImageDraw

def emoji(kind, critical):
    im=Image.new('RGBA',(14,14));d=ImageDraw.Draw(im)
    if kind=='hurt':
        shape=[(1,3),(3,1),(5,1),(7,3),(9,1),(11,1),(13,3),(13,6),(7,12),(1,6)]
        d.polygon(shape,fill='#743137')
        d.polygon([(2,3),(4,2),(5,2),(7,4),(9,2),(11,2),(12,3),(12,6),(7,11),(2,6)],fill='#ef5867')
        d.line([(7,3),(6,5),(8,6),(6,8),(7,9)],fill='#743137',width=1)
        d.point((3,4),fill='#ffd2cb');d.point((10,3),fill='#ffd2cb')
    else:
        d.polygon([(5,6),(8,8),(4,12),(2,12),(1,10),(3,9),(3,8)],fill='#77634f')
        d.line([(7,7),(3,11)],fill='#fff0c9',width=2)
        d.point((2,9),fill='#fff0c9');d.point((5,12),fill='#fff0c9')
        d.polygon([(5,3),(8,1),(11,1),(13,3),(13,6),(11,9),(8,9),(5,7),(4,5)],fill='#794322')
        d.polygon([(6,3),(8,2),(11,2),(12,3),(12,6),(10,8),(8,8),(5,6),(5,5)],fill='#c47837')
        d.polygon([(6,3),(8,2),(10,2),(11,4),(9,5),(7,5)],fill='#f2ad5c')
        d.point((8,3),fill='#ffe3a1')
    if critical:
        d.rectangle((10,0,13,7),fill='#bc3034')
        d.line((11,1,11,4),fill='#fff7e8');d.point((11,6),fill='#fff7e8')
    return im

def make_status_icons(out):
    out.mkdir(parents=True,exist_ok=True)
    for health in range(3):
        for hunger in range(3):
            icons=[]
            if health: icons.append(emoji('hurt',health==2))
            if hunger: icons.append(emoji('hungry',hunger==2))
            if not icons: continue
            w=38 if len(icons)==2 else 22
            h=20; middle=w//2
            bubble=Image.new('RGBA',(w,h));d=ImageDraw.Draw(bubble)
            outline='#a32932' if max(health,hunger)==2 else '#54463e'
            # One white, rounded chat bubble with a centered tail.
            d.polygon([(3,0),(w-4,0),(w-1,3),(w-1,13),(w-4,16),(middle+3,16),(middle,19),(middle-3,16),(3,16),(0,13),(0,3)],fill=outline)
            d.polygon([(3,1),(w-4,1),(w-2,3),(w-2,13),(w-4,15),(middle+2,15),(middle,18),(middle-2,15),(3,15),(1,13),(1,3)],fill='#fff9ea')
            d.line((3,14,w-4,14),fill='#e8dfd1')
            for i,icon in enumerate(icons):
                bubble.alpha_composite(icon,(4+16*i,1))
            bubble.save(out/f'bubble_{health}_{hunger}.png')

if __name__=='__main__':
    make_status_icons(Path('src/main/resources/assets/lyacompanion/textures/gui/status'))
