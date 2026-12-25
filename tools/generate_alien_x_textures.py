#!/usr/bin/env python3
"""
Gera todas as texturas procedurais do mod Alien X (Minecraft 1.21.1 NeoForge).
Executar na raiz do projeto:
    python tools/generate_alien_x_textures.py
Requisito:
    pip install pillow
"""

import math
import random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
TEX_DIR = ROOT / "src" / "main" / "resources" / "assets" / "alienxmod" / "textures"
ENTITY_DIR = TEX_DIR / "entity"
ITEM_DIR = TEX_DIR / "item"
PARTICLE_DIR = TEX_DIR / "particle"

for folder in (ENTITY_DIR, ITEM_DIR, PARTICLE_DIR):
    folder.mkdir(parents=True, exist_ok=True)


def make_rect_faces(u: int, v: int, w: int, h: int, d: int) -> dict[str, tuple[int, int, int, int]]:
    return {
        "top": (u + d, v, u + d + w - 1, v + d - 1),
        "bottom": (u + d + w, v, u + d + 2 * w - 1, v + d - 1),
        "right": (u, v + d, u + d - 1, v + d + h - 1),
        "front": (u + d, v + d, u + d + w - 1, v + d + h - 1),
        "left": (u + d + w, v + d, u + 2 * d + w - 1, v + d + h - 1),
        "back": (u + 2 * d + w, v + d, u + 2 * d + 2 * w - 1, v + d + h - 1),
    }


PARTS = {
    "head": (0, 0, 8, 8, 8),
    "body": (16, 16, 8, 12, 4),
    "right_arm": (40, 16, 4, 12, 4),
    "left_arm": (32, 48, 4, 12, 4),
    "right_leg": (0, 16, 4, 12, 4),
    "left_leg": (16, 48, 4, 12, 4),
    "center_horn_base": (32, 0, 2, 5, 2),
    "center_horn_tip": (40, 0, 1, 3, 1),
    "left_horn_base": (32, 8, 2, 4, 2),
    "left_horn_tip": (40, 8, 1, 3, 1),
    "right_horn_base": (46, 0, 2, 4, 2),
    "right_horn_tip": (54, 0, 1, 3, 1),
}

DEEP_BLACK = (4, 4, 10, 255)
RIM_WHITE = (232, 240, 255, 255)
RIM_GLOW = (210, 230, 255, 165)
STAR_PALETTE = [
    (255, 255, 255, 255),
    (210, 232, 255, 255),
    (168, 206, 255, 255),
    (138, 174, 235, 255),
]
GREEN_CORE = (182, 255, 198, 255)
GREEN_MID = (56, 255, 98, 255)
GREEN_DARK = (16, 170, 56, 255)
CLONE_CORE = (255, 255, 255, 255)
CLONE_EDGE = (205, 230, 255, 255)


def generate_entity_textures() -> None:
    rng = random.Random(202612)
    base = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    emissive = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    clone_emissive = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    bp, ep, cp = base.load(), emissive.load(), clone_emissive.load()

    for name, (u, v, w, h, d) in PARTS.items():
        is_horn = "horn" in name
        for face, (x0, y0, x1, y1) in make_rect_faces(u, v, w, h, d).items():
            for y in range(y0, y1 + 1):
                for x in range(x0, x1 + 1):
                    bp[x, y] = DEEP_BLACK
                    on_border = x == x0 or x == x1 or y == y0 or y == y1
                    if not is_horn and face in ("front", "back"):
                        if name in ("head", "body") and on_border:
                            bp[x, y] = RIM_WHITE
                            ep[x, y] = RIM_GLOW
                            cp[x, y] = RIM_GLOW
                        elif name in ("right_arm", "left_arm") and (x == x0 or x == x1):
                            bp[x, y] = (208, 224, 248, 255)
                            ep[x, y] = (195, 218, 250, 140)
                            cp[x, y] = (195, 218, 250, 140)
                        elif name in ("right_leg", "left_leg") and (x == x0 or x == x1 or y == y1):
                            bp[x, y] = (200, 218, 245, 255)
                            ep[x, y] = (190, 212, 245, 130)
                            cp[x, y] = (190, 212, 245, 130)
                    elif is_horn and "tip" in name and (y == y0 or x == x0):
                        bp[x, y] = (208, 225, 255, 255)
                        ep[x, y] = (195, 220, 255, 120)
                        cp[x, y] = (195, 220, 255, 120)

                    if not is_horn and not on_border and rng.random() < 0.14:
                        col = rng.choice(STAR_PALETTE)
                        bp[x, y] = col
                        if rng.random() < 0.55:
                            ep[x, y] = (col[0], col[1], col[2], 200)
                            cp[x, y] = (col[0], col[1], col[2], 200)

    eyes = [
        (9, 11, GREEN_MID, CLONE_EDGE), (10, 11, GREEN_CORE, CLONE_CORE),
        (9, 12, GREEN_DARK, CLONE_EDGE), (10, 12, GREEN_MID, CLONE_CORE),
        (14, 11, GREEN_MID, CLONE_EDGE), (13, 11, GREEN_CORE, CLONE_CORE),
        (14, 12, GREEN_DARK, CLONE_EDGE), (13, 12, GREEN_MID, CLONE_CORE),
    ]
    for x, y, green_col, clone_col in eyes:
        bp[x, y] = green_col
        ep[x, y] = green_col
        cp[x, y] = clone_col

    for x in range(22, 26):
        bp[x, 22] = bp[x, 25] = RIM_WHITE
        ep[x, 22] = ep[x, 25] = (225, 245, 235, 220)
        cp[x, 22] = cp[x, 25] = (225, 245, 255, 220)
    for y in (23, 24):
        bp[22, y] = bp[25, y] = (10, 18, 12, 255)
        ep[22, y] = ep[25, y] = (0, 0, 0, 0)
        cp[22, y] = cp[25, y] = (0, 0, 0, 0)
        bp[23, y] = bp[24, y] = GREEN_CORE
        ep[23, y] = ep[24, y] = GREEN_MID
        cp[23, y] = cp[24, y] = CLONE_CORE

    base.save(ENTITY_DIR / "alien_x.png")
    emissive.save(ENTITY_DIR / "alien_x_emissive.png")
    clone_emissive.save(ENTITY_DIR / "alien_x_clone_emissive.png")


def generate_starfield_swirl() -> None:
    rng = random.Random(4242)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 255))
    px = img.load()
    palette = [
        (255, 255, 255, 255),
        (190, 220, 255, 255),
        (120, 175, 255, 255),
        (105, 255, 165, 255),
    ]
    for _ in range(95):
        sx, sy = rng.randrange(64), rng.randrange(64)
        col = rng.choice(palette)
        px[sx, sy] = col
        if rng.random() < 0.25:
            dim = (col[0] // 2, col[1] // 2, col[2] // 2, 255)
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                px[(sx + dx) % 64, (sy + dy) % 64] = dim
    img.save(ENTITY_DIR / "alien_x_starfield.png")


def generate_item_and_particles() -> None:
    item = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(item)
    draw.ellipse((2, 2, 13, 13), fill=(18, 22, 30, 255), outline=(210, 225, 245, 255))
    draw.ellipse((4, 4, 11, 11), fill=(4, 4, 10, 255), outline=(56, 255, 98, 255))
    draw.polygon([(6, 5), (9, 5), (7.5, 7.5)], fill=(182, 255, 198, 255))
    draw.polygon([(6, 10), (9, 10), (7.5, 7.5)], fill=(56, 255, 98, 255))
    item.putpixel((7, 7), (255, 255, 255, 255))
    item.putpixel((8, 7), (255, 255, 255, 255))
    item.save(ITEM_DIR / "celestial_core.png")

    star_mote = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    sm = star_mote.load()
    for y in range(16):
        for x in range(16):
            dx, dy = abs(x - 7.5), abs(y - 7.5)
            cross = math.exp(-(dx * 0.9 + dy * 2.2)) + math.exp(-(dy * 0.9 + dx * 2.2))
            glow = math.exp(-(dx * dx + dy * dy) / 7.5)
            alpha = min(255, int(max(cross * 185, glow * 255)))
            if alpha > 8:
                sm[x, y] = (235, 245, 255, alpha)
    star_mote.save(PARTICLE_DIR / "star_mote.png")

    void_ring = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    vr = void_ring.load()
    for y in range(32):
        for x in range(32):
            r = math.hypot(x - 15.5, y - 15.5)
            band = math.exp(-((r - 11.5) ** 2) / 3.2)
            if band > 0.05:
                vr[x, y] = (175, 255, 200, int(band * 255))
    void_ring.save(PARTICLE_DIR / "void_ring.png")


if __name__ == "__main__":
    generate_entity_textures()
    generate_starfield_swirl()
    generate_item_and_particles()
    print(f"Texturas geradas com sucesso em: {TEX_DIR}")
