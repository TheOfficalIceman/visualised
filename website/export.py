"""Writes the voxel scenes and texture atlas used by world3d.js. Run after changing art.py."""
import json
import numpy as np
from PIL import Image
import art

scenes = {}
def capture(grid, cam, look, size, fov, ambient, sun=None, lights=(), **_):
    return dict(grid=grid, cam=cam, look=look, fov=fov, ambient=ambient, sun=sun, lights=list(lights))

art.render = capture
for name, build in (("world", art.world), ("chamber", art.chamber)):
    s = build()
    grid = s.pop("grid")
    (art.OUT / f"{name}.bin").write_bytes(grid.astype(np.uint8).tobytes())
    s["size"] = grid.shape
    scenes[name] = s

atlas = Image.new("RGB", (48, 16 * len(art.TEXTURES)))
glow = []
for row, (tex, g) in enumerate(art.TEXTURES):
    for face in range(3):
        atlas.paste(Image.fromarray(np.clip(tex[face], 0, 255).astype(np.uint8)), (face * 16, row * 16))
    glow.append(g > 0)
atlas.save(art.OUT / "atlas.png")
scenes["glow"] = glow
scenes["names"] = list(art.IDS)
(art.OUT / "scenes.json").write_text(json.dumps(scenes, default=float))
