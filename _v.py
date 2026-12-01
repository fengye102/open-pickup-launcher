
import os
from PIL import Image
DIR = os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher", "docs", "screenshots")
def load(n): return Image.open(os.path.join(DIR,n)).convert("RGB")
def avg(im, box, step=12):
    x1,y1,x2,y2=box; px=im.load(); t=[0,0,0]; n=0
    for y in range(y1,y2,step):
        for x in range(x1,x2,step):
            p=px[x,y]; t[0]+=p[0]; t[1]+=p[1]; t[2]+=p[2]; n+=1
    return tuple(round(v/n) for v in t) if n else (0,0,0)
luma=lambda c: round(0.2126*c[0]+0.7152*c[1]+0.0722*c[2],1)
sat=lambda c: 0 if max(c)==0 else round((max(c)-min(c))/max(c),3)

for name,label in [("home-light.png","浅色·柔光"),("home-dark.png","深色·柔光"),("home-plain.png","深色·纯色"),("settings-dark.png","设置页·深色")]:
    im = load(name); w,h = im.size
    bd_box=(20,20,260,140); card_box=(760,380,1240,420)
    b=avg(im,bd_box); c=avg(im,card_box)
    print(f"{label:12s} {im.size}  背景 RGB{b} luma {luma(b):5.1f} sat {sat(b):.3f} | 卡片 luma {luma(c):5.1f} | lift {luma(c)-luma(b):+5.1f}")
