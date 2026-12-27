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


# Night version of the world: moonlight, warm lanterns along the path, a dark sky.
w = scenes["world"]
w["ambient"] = [0.27, 0.34, 0.58]
w["sun"] = [[-0.45, 0.75, -0.5], [0.16, 0.2, 0.34]]
w["sky"] = [0.055, 0.085, 0.19]
w["lights"] = [[[x, 13.5, z], [1.5, 0.82, 0.34], 3.6] for x, z in
               ((70.5, 17), (80.5, 17), (69.5, 29), (81.5, 29), (72, 43), (79, 43), (58, 50), (93, 52))]
scenes["chamber"]["sky"] = [0.04, 0.05, 0.07]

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
