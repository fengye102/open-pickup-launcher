
import os
from PIL import Image
P = os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher","docs","screenshots")
im = Image.open(os.path.join(P,"launcher-icon.png")).convert("RGB")
c = im.crop((353, 147, 596, 315)); W,H=c.size
ic = c.crop((int(W*0.14),0,int(W*0.86),int(H*0.64)))
s = min(ic.size)
ic = ic.crop(((ic.width-s)//2,0,(ic.width-s)//2+s,s)).resize((240,240), Image.LANCZOS)
ic.save(os.path.join(P,"icon-120.png")); print("icon-120.png:", ic.size)
