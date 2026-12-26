"""Makes the static font files from the open-source (OFL) originals. Run: python3 fonts.py (needs fontTools)."""
import shutil
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

ROOT = Path(__file__).resolve().parent.parent
GOOGLE = Path("/usr/share/fonts/truetype/google-fonts/ofl")
for weight, name in ((500, "sans"), (800, "sans-bold")):
    font = instancer.instantiateVariableFont(TTFont(GOOGLE / "dmsans/DMSans[opsz,wght].ttf"), {"wght": weight, "opsz": 14})
    font.save(ROOT / f"website/assets/{name}.ttf")
    shutil.copy(ROOT / f"website/assets/{name}.ttf", ROOT / f"launcher/renderer/{name}.ttf")
shutil.copy(ROOT / "website/assets/sans.ttf", ROOT / "mod/src/main/resources/assets/visualised_pvp/font/sans.ttf")
for folder in ("website/assets", "launcher/renderer", "mod/src/main/resources/assets/visualised_pvp/font"):
    shutil.copy(GOOGLE / "dmsans/OFL.txt", ROOT / folder / "OFL.txt")
