"""Tiling textures and block icons for the page, made from the textures in art.py."""
from PIL import Image, ImageEnhance
import numpy as np
import art

OUT = art.OUT


def face(name, i=0):
    tex = art.TEXTURES[art.IDS[name] - 1][0][i]
    return Image.fromarray(np.clip(tex, 0, 255).astype(np.uint8)).convert("RGBA")


def tile(img, name, brightness=1.0):
    img = ImageEnhance.Brightness(img).enhance(brightness)
    img.resize((64, 64), Image.NEAREST).convert("RGB").save(OUT / name)


def icon(name, block):
    """An isometric cube, 128 x 128."""
    out = Image.new("RGBA", (128, 128))
    # Each face is a parallelogram given by its top-left corner and two edge vectors.
    faces = ((face(block, 1), (64, 4), (56, 28), (-56, 28), 1.1),
             (face(block, 0), (8, 32), (56, 28), (0, 60), .82),
             (face(block, 0), (64, 60), (56, -28), (0, 60), .62))
    for tex, o, u, v, shade in faces:
        tex = ImageEnhance.Brightness(tex.resize((64, 64), Image.NEAREST)).enhance(shade)
        m = np.array([[u[0] / 64, v[0] / 64, o[0]], [u[1] / 64, v[1] / 64, o[1]], [0, 0, 1]])
        inverse = np.linalg.inv(m)[:2].ravel()
        out.alpha_composite(tex.transform((128, 128), Image.AFFINE, tuple(inverse), Image.NEAREST))
    out.save(OUT / name)


tile(face("dirt"), "dirt.png", .42)
tile(face("tuffd"), "deepslate.png", .5)
tile(face("grass"), "grass_edge.png")
for block in ("grass", "bulb", "soul", "copper", "patina", "grate", "log", "leaf", "tuff", "stone", "water", "red", "yellow", "snow"):
    icon(f"ic_{block}.png", block)
