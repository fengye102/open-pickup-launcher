
import os
from PIL import Image
DIR = os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher", "docs", "screenshots")
def m(name):
    im = Image.open(os.path.join(DIR,name)).convert("RGB"); px = im.load()
    def avg(box):
        t=[0,0,0]; n=0
        for y in range(box[1],box[3],12):
            for x in range(box[0],box[2],12):
                p=px[x,y]; t[0]+=p[0]; t[1]+=p[1]; t[2]+=p[2]; n+=1
        return tuple(round(v/n) for v in t)
    b=avg((20,20,300,180)); c=avg((760,380,1240,420))
    L=lambda q: round(0.2126*q[0]+0.7152*q[1]+0.0722*q[2],1)
    blue=sum(1 for y in range(0,im.size[1],4) for x in range(0,im.size[0],4) if px[x,y][2]>px[x,y][0]+45)
    green=sum(1 for y in range(0,im.size[1],4) for x in range(0,im.size[0],4) if px[x,y][1]>px[x,y][0]+25 and px[x,y][1]>px[x,y][2]+15)
    print(f"{name:22s} bg luma {L(b):6.1f} | card {L(c):6.1f} | 蓝像素 {blue:5d} | 绿像素 {green:4d}")
for f in ["home-light.png","home-dark.png","settings-share.png","icon-120.png"]:
    m(f)
