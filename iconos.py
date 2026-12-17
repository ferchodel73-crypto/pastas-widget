# Genera el icono y la vista previa a partir del yorkshire de Arte.java
import os, re
from PIL import Image
s = open("src/main/java/cl/pastas/widget/Arte.java", encoding="utf8").read()
filas = re.findall(r'"([.A-Z]{12})"', s.split("LETRAS")[0])
col = dict(zip(re.search(r'LETRAS = "(\w+)"', s)[1], [c[2:] for c in re.search(r'COLOR = \{(.*?)\}', s)[1].replace("0x", "").split(", ")]))
g = [f + f[::-1] for f in filas]
assert len(g) == 29
for x in (6, 16): g[12] = g[12][:x] + "KW" + g[12][x + 2:]
def dibujo(lado, px, fondo):
    im = Image.new("RGBA", (lado, lado), fondo)
    ox, oy = (lado - 24 * px) // 2, (lado - 29 * px) // 2
    for y, f in enumerate(g):
        for x, c in enumerate(f):
            if c != ".": im.paste("#" + col[c], (ox + x * px, oy + y * px, ox + (x + 1) * px, oy + (y + 1) * px))
    return im
d = "src/main/res/drawable-xxxhdpi"
os.makedirs(d, exist_ok=True)
dibujo(432, 8, (0, 0, 0, 0)).save(d + "/icono_frente.png")
dibujo(432, 11, (22, 35, 92, 255)).save(d + "/vista.png")
