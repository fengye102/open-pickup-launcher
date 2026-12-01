
import os
from PIL import Image
im = Image.open(os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher","docs","screenshots","launcher-icon.png")).convert("RGB")
c = im.crop((353, 147, 596, 315))
W,H=c.size; ic=c.crop((int(W*0.13),0,int(W*0.87),int(H*0.68))).resize((34,34))
ch=" .:-=+*#%@"; L=lambda q:(q[0]*2126+q[1]*7152+q[2]*722)//10000
print("--- 新图标 ---")
for y in range(0,34,2):
    print("".join(ch[min(9,L(ic.getpixel((x,y)))*10//256)] for x in range(34)))
px=ic.load()
g=sum(1 for y in range(34) for x in range(34) if px[x,y][1]>px[x,y][0]+12 and px[x,y][1]>px[x,y][2]+6)
w=sum(1 for y in range(34) for x in range(34) if min(px[x,y])>195)
print("绿底像素:",g,"白包裹像素:",w)
