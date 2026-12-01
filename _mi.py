
import os
from PIL import Image
P = r"D:\CLI\dsh workspace\open-pickup-launcher\docs\screenshots"
im = Image.open(os.path.join(P,"launcher-icon.png")).convert("RGB")
b = (353,147,596,315)
c = im.crop(b); W,H = c.size
ic = c.crop((int(W*0.14), 0, int(W*0.86), int(H*0.64)))
side = min(ic.size)
ic = ic.crop(((ic.width-side)//2, 0, (ic.width-side)//2+side, side)).resize((240,240), Image.LANCZOS)
ic.save(os.path.join(P,"icon-120.png"))
print("icon-120.png 已更新:", ic.size)
