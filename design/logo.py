"""Cuts the V out of logo.jpg and writes every icon the three products use. Run: python3 logo.py (needs Pillow, numpy)."""
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
src = Image.open(ROOT / "design/logo.jpg").convert("RGB")

# The background is near black; anything bright inside the letter's bounds is the letter.
rgb = np.asarray(src).astype(float)
lum = rgb @ [0.299, 0.587, 0.114]
core = Image.fromarray(((lum > 95) * 255).astype("uint8"))
core = core.filter(ImageFilter.MinFilter(5)).filter(ImageFilter.MaxFilter(5))  # drop stars and grid lines
near = np.asarray(core.filter(ImageFilter.MaxFilter(9))) > 0
alpha = np.where(near, np.clip((lum - 45) / 75, 0, 1), 0)
cut = Image.fromarray(np.dstack([rgb, alpha * 255]).astype("uint8"), "RGBA")
cut = cut.crop(core.getbbox())
side = max(cut.size) + 16
logo = Image.new("RGBA", (side, side))
logo.paste(cut, ((side - cut.width) // 2, (side - cut.height) // 2))


def rounded(size, radius=0.22):
    """The original picture with rounded corners, for app icons and favicons."""
    img = src.resize((size, size), Image.LANCZOS).convert("RGBA")
    mask = Image.new("L", (size * 4, size * 4))
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size * 4 - 1, size * 4 - 1), int(size * 4 * radius), fill=255)
    img.putalpha(mask.resize((size, size), Image.LANCZOS))
    return img


def save(img, path, size=None):
    path = ROOT / path
    path.parent.mkdir(parents=True, exist_ok=True)
    (img.resize((size, size), Image.LANCZOS) if size else img).save(path, optimize=True)


save(logo, "website/assets/logo.png", 512)
save(logo, "launcher/renderer/logo.png", 256)
save(logo, "mod/src/main/resources/assets/visualised_pvp/textures/logo.png", 96)
save(rounded(1024), "launcher/assets/icon.png")
save(rounded(256), "mod/src/main/resources/assets/visualised_pvp/icon.png")
save(rounded(64), "website/assets/favicon.png")
