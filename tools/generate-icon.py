"""Generate the pixel-art project icon. Requires Pillow."""
from PIL import Image, ImageDraw
from pathlib import Path

im = Image.new("RGB", (32, 32), "#172338")
d = ImageDraw.Draw(im)
d.rectangle((2, 2, 29, 29), fill="#263951")
d.rectangle((5, 7, 26, 26), fill="#101a2b")
d.rectangle((6, 8, 25, 24), fill="#e1e9ed")
d.rectangle((6, 8, 25, 12), fill="#d9932b")
d.rectangle((6, 8, 25, 9), fill="#ffc85a")
d.rectangle((9, 5, 11, 10), fill="#8b571f")
d.rectangle((20, 5, 22, 10), fill="#8b571f")
d.rectangle((9, 14, 11, 16), fill="#98a9ba")
d.rectangle((14, 14, 16, 16), fill="#98a9ba")
d.rectangle((9, 19, 11, 21), fill="#98a9ba")
d.line([(16, 19), (19, 22), (25, 15)], fill="#217b66", width=3)
Path("assets").mkdir(exist_ok=True)
im.resize((512, 512), Image.Resampling.NEAREST).save("assets/icon.png")
