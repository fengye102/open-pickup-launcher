
import os
from PIL import Image
im = Image.open(os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher","build","_a.png")).convert("RGB")
px = im.load(); W,H = im.size
blue=green=0
for y in range(0,H,3):
    for x in range(0,W,3):
        r,g,b = px[x,y]
        if b>120 and b>r+50 and b>g+30: blue+=1
        if g>90 and g>r+30 and g>b+20: green+=1
print("蓝色像素:",blue,"| 绿色像素:",green)
