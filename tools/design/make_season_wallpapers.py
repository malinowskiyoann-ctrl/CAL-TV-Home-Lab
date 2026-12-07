"""Fonds d'ambiance des thèmes de saison (V0.8.1), 1920x1080, originaux (dégradés, halos, particules dessinés ici).

Fixes pendant un thème de saison : ils remplacent les fonds personnels pour que le décor reste lisible.
Le haut de l'écran (bande du décor) reste sombre et calme. Remplaçables plus tard par des images de Yoann
(mêmes noms dans android/app/src/main/assets/season/).
Usage : python -I tools/design/make_season_wallpapers.py android/app/src/main/assets/season
"""
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

W, H = 1920, 1080


def glow(color, cx, cy, r, alpha):
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(layer).ellipse((cx - r, cy - r, cx + r, cy + r), fill=color + (alpha,))
    return layer.filter(ImageFilter.GaussianBlur(r * 0.55))


def vertical(top, bottom):
    img = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(img)
    for y in range(H):
        t = y / (H - 1)
        d.line([(0, y), (W, y)], fill=tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)))
    return img.convert("RGBA")


def particles(seed, count, color, y_min, size_max, alpha_max):
    rnd = random.Random(seed)
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    for _ in range(count):
        x, y = rnd.uniform(0, W), rnd.uniform(y_min, H)
        r = rnd.uniform(0.8, size_max)
        a = int(rnd.uniform(0.25, 1) * alpha_max * (0.4 + 0.6 * (y - y_min) / (H - y_min)))
        d.ellipse((x - r, y - r, x + r, y + r), fill=color + (a,))
    return layer


def noel():
    img = vertical((8, 12, 24), (14, 24, 40))
    for g in [glow((32, 223, 242), 260, 980, 520, 70), glow((255, 173, 66), 1700, 1000, 460, 60),
              glow((52, 232, 158), 1500, 520, 380, 28), glow((60, 70, 200), 300, 420, 420, 40)]:
        img = Image.alpha_composite(img, g)
    # Neige qui s'épaissit vers le bas, bien en dessous de la bande du décor
    img = Image.alpha_composite(img, particles("neige", 420, (225, 240, 255), 380, 3.2, 150).filter(ImageFilter.GaussianBlur(0.6)))
    # Sol enneigé très doux
    ground = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(ground).ellipse((-300, 960, W + 300, 1500), fill=(200, 225, 245, 46))
    img = Image.alpha_composite(img, ground.filter(ImageFilter.GaussianBlur(40)))
    return img.convert("RGB")


def halloween():
    img = vertical((10, 7, 20), (24, 12, 30))
    for g in [glow((255, 120, 30), 960, 1180, 700, 95), glow((216, 59, 224), 260, 560, 460, 40),
              glow((120, 60, 220), 1660, 420, 420, 38), glow((255, 173, 66), 1500, 1050, 320, 40)]:
        img = Image.alpha_composite(img, g)
    # Brume basse et quelques lucioles orangées
    fog = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(fog)
    for k, y in enumerate((900, 960, 1020)):
        d.rectangle((0, y, W, y + 50), fill=(190, 170, 220, 26 - k * 4))
    img = Image.alpha_composite(img, fog.filter(ImageFilter.GaussianBlur(30)))
    img = Image.alpha_composite(img, particles("lucioles", 70, (255, 170, 70), 420, 2.6, 170).filter(ImageFilter.GaussianBlur(1.2)))
    return img.convert("RGB")


if __name__ == "__main__":
    out = Path(sys.argv[1] if len(sys.argv) > 1 else ".")
    out.mkdir(parents=True, exist_ok=True)
    for name, fn in (("noel", noel), ("halloween", halloween)):
        fn().save(out / f"{name}.jpg", quality=88, optimize=True)
        print(out / f"{name}.jpg")
