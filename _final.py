
import os
from PIL import Image
DIR=os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher","docs","screenshots")
import statistics
for n in ["home-light.png","home-dark.png","settings-share.png","icon-120.png"]:
    im=Image.open(os.path.join(DIR,n)).convert("RGB"); px=im.load()
    W,H=im.size
    blue=sum(1 for y in range(0,H,4) for x in range(0,W,4) if px[x,y][2]>px[x,y][0]+45)
    green=sum(1 for y in range(0,H,4) for x in range(0,W,4) if px[x,y][1]>px[x,y][0]+25 and px[x,y][1]>px[x,y][2]+15)
    l=round(statistics.mean([sum(px[x,y])//3 for y in range(20,min(140,H),8) for x in range(20,min(260,W),8)]),1)
    print(f"{n:20s} {W}x{H} luma {l:6.1f} 蓝 {blue:5d} 绿 {green:4d}")
