"""Orthographic preview of the same original cuboid geometry and textures; not a game screenshot."""
import numpy as np
from PIL import Image,ImageDraw,ImageFont
from pathlib import Path
import math
tex=np.asarray(Image.open('src/main/resources/assets/lyacompanion/textures/entity/lya.png').convert('RGB'))
W,H=1000,700
canvas=np.zeros((H,W,3),dtype=np.uint8)
for y in range(H):
    v=y/H
    canvas[y,:,:]=np.array([247-14*v,238-17*v,223-20*v],dtype=np.uint8)
zbuf=np.full((H,W),-1e9)
cam=np.array([.92,-.55,-1.15]);cam=cam/np.linalg.norm(cam)
right=np.cross(np.array([0.,-1.,0.]),cam);right=right/np.linalg.norm(right)
up=np.cross(cam,right);up=up/np.linalg.norm(up)
target=np.array([0,11,-4]); scale=20
light=np.array([-0.6,-1,-0.8]); light/=np.linalg.norm(light)
def rotation(rx,ry,rz):
    cx,sx=math.cos(rx),math.sin(rx);cy,sy=math.cos(ry),math.sin(ry);cz,sz=math.cos(rz),math.sin(rz)
    return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
def proj(v):
    p=v-target
    return np.stack((W/2+(p@right)*scale,345-(p@up)*scale,p@cam),axis=1)
def tri(pts,uv,shade):
    minx=max(0,int(np.floor(pts[:,0].min())));maxx=min(W-1,int(np.ceil(pts[:,0].max())))
    miny=max(0,int(np.floor(pts[:,1].min())));maxy=min(H-1,int(np.ceil(pts[:,1].max())))
    if minx>maxx or miny>maxy:return
    Y,X=np.mgrid[miny:maxy+1,minx:maxx+1];xp=X+.5;yp=Y+.5
    x0,y0=pts[0,:2];x1,y1=pts[1,:2];x2,y2=pts[2,:2]
    den=(y1-y2)*(x0-x2)+(x2-x1)*(y0-y2)
    if abs(den)<1e-8:return
    A=((y1-y2)*(xp-x2)+(x2-x1)*(yp-y2))/den
    B=((y2-y0)*(xp-x2)+(x0-x2)*(yp-y2))/den;C=1-A-B
    depth=A*pts[0,2]+B*pts[1,2]+C*pts[2,2]
    dest=zbuf[miny:maxy+1,minx:maxx+1];mask=(A>=-1e-5)&(B>=-1e-5)&(C>=-1e-5)&(depth>dest)
    if not mask.any():return
    tx=np.clip((A*uv[0,0]+B*uv[1,0]+C*uv[2,0]).astype(int),0,127)
    ty=np.clip((A*uv[0,1]+B*uv[1,1]+C*uv[2,1]).astype(int),0,127)
    rgb=np.clip(tex[ty,tx].astype(float)*shade,0,255).astype(np.uint8)
    dest[mask]=depth[mask];canvas[miny:maxy+1,minx:maxx+1][mask]=rgb[mask]
def box(pivot,lo,dims,uv,rot=(0,0,0)):
    x,y,z=lo;w,h,d=dims;u,v=uv;R=rotation(*rot)
    vs=np.array([[x,y,z],[x+w,y,z],[x+w,y+h,z],[x,y+h,z],[x,y,z+d],[x+w,y,z+d],[x+w,y+h,z+d],[x,y+h,z+d]])
    verts=vs@R.T+np.asarray(pivot)
    faces=[([0,1,2,3],(0,0,-1),u+d,v+d,w,h),([5,4,7,6],(0,0,1),u+d+w+d,v+d,w,h),([4,0,3,7],(-1,0,0),u,v+d,d,h),([1,5,6,2],(1,0,0),u+d+w,v+d,d,h),([4,5,1,0],(0,-1,0),u+d,v,w,d),([3,2,6,7],(0,1,0),u+d+w,v,w,d)]
    for ids,n,tu,tv,tw,th in faces:
        normal=R@np.asarray(n,float)
        if normal@cam<=0:continue
        shade=.71+.28*max(0,normal@light)+.07*max(0,-normal[1])
        points=proj(verts[ids]); UV=np.array([[tu+.001,tv+.001],[tu+tw-.001,tv+.001],[tu+tw-.001,tv+th-.001],[tu+.001,tv+th-.001]])
        for i in ([0,1,2],[0,2,3]):tri(points[i],UV[i],shade)
# Soft floor shadow, rendered before cuboid faces.
im=Image.fromarray(canvas); dr=ImageDraw.Draw(im,'RGBA')
for k in range(35,0,-1):
    dr.ellipse((269-k*2,515-k*.6,730+k*2,570+k*.7),fill=(83,47,38,2))
canvas[:]=np.asarray(im)
box((0,13,1),(-5,-5,-8),(10,9,16),(0,0))
box((0,12.5,-5),(-5.5,-5,-3),(11,10,6),(0,26))
box((0,16,-6.2),(-4,-2,-2),(8,6,4),(0,43))
box((0,13.25,6),(-5.5,-4,-3.5),(11,8,7),(92,0))
box((0,8,-10),(-4,-5,-4),(8,8,8),(56,0))
box((0,8,-10),(-2.5,-1,-8.5),(5,4,5),(56,18))
box((0,8,-10),(-2,-.7,-9.6),(4,2,2),(80,18))
box((3.1,4,-10),(-1,-4,-1.5),(3,5,3),(56,32),(.07,0,-.30))
box((-3.1,4,-10),(-2,-4,-1.5),(3,5,3),(72,32),(.07,0,.30))
box((4,1,-11),(-1.5,-1.5,-1.5),(3,3,3),(88,32),(.55,0,-.3))
box((-4,1,-11),(-1.5,-1.5,-1.5),(3,3,3),(104,32),(.55,0,.3))
for i,(x,z) in enumerate([(-3.25,-5.8),(3.25,-5.8),(-3.25,6),(3.25,6)]):
    box((x,15,z),(-2,0,-2),(4,8,4),(i*20,64))
    box((x,22,z),(-2,0,-3),(4,2,5),(i*20,82))
im=Image.fromarray(canvas); dr=ImageDraw.Draw(im)
font='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf';bold='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
dr.text((48,34),'LYA',font=ImageFont.truetype(bold,55),fill='#5b382e')
dr.text((52,102),'Australská ovčačka • red merle',font=ImageFont.truetype(font,24),fill='#765649')
dr.text((52,646),'Náhled vlastního modelu a textur  |  Minecraft Java 1.21.1 · NeoForge',font=ImageFont.truetype(font,18),fill='#765649')
im.save('Lya-model-nahled.png')
