
import os
from PIL import Image
DIR=os.path.join(r"D:\CLI\dsh workspace\open-pickup-launcher","docs","screenshots")
for n in ["home-light.png","home-dark.png"]:
    im=Image.open(os.path.join(DIR,n)).convert("RGB"); px=im.load()
    import statistics
    vals=[sum(px[x,y])//3 for y in range(20,140,8) for x in range(20,260,8)]
    print(n, "luma", round(statistics.mean(vals),1))
