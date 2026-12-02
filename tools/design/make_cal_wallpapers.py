"""Génère 4 fonds d'écran originaux « CAL » (aube, jour, crépuscule, nuit) en 1920x1080.

Aucun élément tiers : dégradés, halos, lignes angulaires et motifs « /// » dessinés ici.
Usage : python -I tools/design/make_cal_wallpapers.py <dossier_sortie>
"""
import math
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

W, H = 1920, 1080
BG = (9, 11, 16)

# (halo principal, halo secondaire, couleur des lignes)
PARTS = {
    "dawn": ((255, 173, 66), (216, 59, 224), (255, 173, 66)),
    "day": ((32, 223, 242), (52, 232, 158), (32, 223, 242)),
    "dusk": ((216, 59, 224), (255, 173, 66), (216, 59, 224)),
    "night": ((60, 70, 200), (32, 223, 242), (32, 223, 242)),
}


def glow(size, color, radius, alpha):
    layer = Image.new("RGBA", size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    cx, cy, r = radius
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=color + (alpha,))
    return layer.filter(ImageFilter.GaussianBlur(r * 0.55))


def neon_frame(c1, c2):
    """Cadre néon en coins biseautés (style de la référence fournie par Yoann), lueur pré-calculée."""
    sharp = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(sharp)
    def bar(pts, col, a=235):
        d.polygon(pts, fill=col + (a,))
    # Haut gauche (c1) et bas droite (c1), haut droite (c2) et bas gauche (c2)
    bar([(0, 108), (240, 108), (340, 0), (318, 0), (232, 96), (0, 96)], c1)
    bar([(0, 250), (128, 116), (140, 116), (0, 262)], c1, 160)
    bar([(W, 972), (W - 240, 972), (W - 340, H), (W - 318, H), (W - 232, 984), (W, 984)], c1)
    bar([(W - 420, 90), (W - 300, 90), (W - 230, 158), (W, 158), (W, 166), (W - 236, 166), (W - 304, 98), (W - 420, 98)], c2)
    bar([(0, 832), (240, 832), (290, 884), (560, 884), (560, 890), (286, 890), (236, 840), (0, 840)], c2)
    # Fines lignes de liaison
    for (x0, y0, x1, y1, col) in [(340, 12, W - 470, 12, c2), (560, 900, W - 600, 900, c1), (26, 280, 26, 800, c1), (W - 26, 200, W - 26, 900, c2)]:
        d.line([(x0, y0), (x1, y1)], fill=col + (70,), width=2)
    # Petites hachures « ////// »
    for k in range(6):
        x = W - 560 + k * 26
        d.polygon([(x, 858), (x + 12, 858), (x - 6, 878), (x - 18, 878)], fill=c1 + (120,))
    glow_layer = sharp.filter(ImageFilter.GaussianBlur(14))
    out = Image.alpha_composite(glow_layer, glow_layer)
    return Image.alpha_composite(out, sharp)


def make(part, out):
    main, second, line = PARTS[part]
    rnd = random.Random(part)
    img = Image.new("RGBA", (W, H), BG + (255,))
    # Halos : en haut à droite (là où le texte n'est pas) et plus discret en bas à gauche
    img = Image.alpha_composite(img, glow((W, H), main, (int(W * 0.78), int(H * 0.22), 520), 95))
    img = Image.alpha_composite(img, glow((W, H), second, (int(W * 0.12), int(H * 0.95), 420), 55))

    lines = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(lines)
    # Grille hexagonale très discrète (écho MAGI) sur la moitié droite
    r = 46
    for row in range(-1, H // int(r * 1.5) + 2):
        for col in range(W // int(r * 1.732) + 2):
            cx = col * r * 1.732 + (r * 0.866 if row % 2 else 0)
            cy = row * r * 1.5
            if cx < W * 0.45:
                continue
            fade = min(1.0, (cx - W * 0.45) / (W * 0.4))
            pts = [(cx + r * math.cos(math.radians(60 * k + 30)), cy + r * math.sin(math.radians(60 * k + 30))) for k in range(6)]
            d.polygon(pts, outline=line + (int(14 * fade),))
    # Lignes angulaires (panneaux CAL)
    for _ in range(6):
        y = rnd.randint(int(H * 0.08), int(H * 0.55))
        x0 = rnd.randint(int(W * 0.5), int(W * 0.7))
        x1 = x0 + rnd.randint(220, 480)
        d.line([(x0, y), (x1, y), (x1 + 40, y + 40)], fill=line + (60,), width=2)
    # Motif « /// »
    bx, by = int(W * 0.86), int(H * 0.62)
    for k in range(3):
        d.polygon([(bx + k * 26, by), (bx + k * 26 + 12, by), (bx + k * 26 - 18, by + 44), (bx + k * 26 - 30, by + 44)],
                  fill=line + (110,))
    img = Image.alpha_composite(img, lines)
    img = Image.alpha_composite(img, neon_frame(main, second))
    img.convert("RGB").save(out / f"wallpaper_{part}.jpg", "JPEG", quality=86, optimize=True, progressive=False)


def main():
    out = Path(sys.argv[1] if len(sys.argv) > 1 else ".")
    out.mkdir(parents=True, exist_ok=True)
    for part in PARTS:
        make(part, out)
        print(out / f"wallpaper_{part}.jpg")


if __name__ == "__main__":
    main()
