
import os
from PIL import Image
im = Image.open(os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher","docs","screenshots","launcher-icon.png")).convert("RGB")
c = im.crop((353, 147, 596, 315)); W,H=c.size
ic = c.crop((int(W*0.14),0,int(W*0.86),int(H*0.64))).resize((28,28))
ch=" .:-=+*#%@"; L=lambda q:(q[0]*2126+q[1]*7152+q[2]*722)//10000
print("--- 蓝色图标 ---")
for y in range(0,28,2):
    print("".join(ch[min(9,L(ic.getpixel((x,y)))*10//256)] for x in range(28)))
px=ic.load()
blue=sum(1 for y in range(28) for x in range(28) if px[x,y][2]>px[x,y][0]+40)
white=sum(1 for y in range(28) for x in range(28) if min(px[x,y])>190)
print("蓝色像素:",blue,"白色像素:",white,"/784")
