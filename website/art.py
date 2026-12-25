"""Renders the block-style backgrounds and vaults into assets/. Needs numpy and Pillow."""
from pathlib import Path
import numpy as np
from PIL import Image

OUT = Path(__file__).parent / "assets"
rng = np.random.default_rng(7)
TEX = rng.uniform(0.80, 1.12, (64, 8, 8))  # per-block pixel noise

def render(grid, pal, cam, look, size, fov, ambient, lights=(), sky=None, fog=0.0, alpha=False):
    w, h = size
    cam = np.array(cam, float)
    f = np.array(look, float) - cam
    f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0]); r /= np.linalg.norm(r)
    u = np.cross(r, f)
    t = np.tan(np.radians(fov) / 2)
    xs, ys = np.meshgrid((np.arange(w) + .5) / w * 2 - 1, 1 - (np.arange(h) + .5) / h * 2)
    d = (f + r * (xs * t)[..., None] + u * (ys * t * h / w)[..., None]).reshape(-1, 3)
    d /= np.linalg.norm(d, axis=1)[:, None]
    d[np.abs(d) < 1e-6] = 1e-6
    n = len(d)
    cell = np.tile(np.floor(cam).astype(int), (n, 1))
    step = np.sign(d).astype(int)
    delta = np.abs(1 / d)
    side = np.where(d > 0, np.floor(cam) + 1 - cam, cam - np.floor(cam)) * delta
    hit = np.zeros(n, int); axis = np.zeros(n, int); dist = np.zeros(n)
    live = np.arange(n)
    shape = np.array(grid.shape)
    for _ in range(int(sum(grid.shape)) + 120):
        if not len(live): break
        a = np.argmin(side[live], axis=1)
        dist[live] = side[live, a]; axis[live] = a
        side[live, a] += delta[live, a]; cell[live, a] += step[live, a]
        c = cell[live]
        inside = ((c >= 0) & (c < shape)).all(1)
        v = np.zeros(len(live), int)
        v[inside] = grid[tuple(c[inside].T)]
        hit[live[v > 0]] = v[v > 0]
        live = live[v == 0]
    col = np.zeros((n, 3))
    if sky: 
        k = np.clip(d[:, 1] * 2.2 + .15, 0, 1)[:, None]
        col = np.array(sky[0]) * (1 - k) + np.array(sky[1]) * k
    m = hit > 0
    p = cam + d[m] * dist[m][:, None]
    a = axis[m]; i = np.arange(m.sum())
    normal = np.zeros((m.sum(), 3)); normal[i, a] = -step[m][i, a]
    uv = np.stack([p[i, (a + 1) % 3], p[i, (a + 2) % 3]], 1) % 1
    c = cell[m]
    which = (c[:, 0] * 7 + c[:, 1] * 13 + c[:, 2] * 29 + a * 5) % 64
    px = (uv * 8).astype(int) % 8
    tex = TEX[which, px[:, 0], px[:, 1]]
    edge = np.where((uv < .06).any(1), .72, 1.0)
    base = np.array([pal[k][0] for k in sorted(pal)])
    glow = np.array([pal[k][1] for k in sorted(pal)])
    idx = np.searchsorted(sorted(pal), hit[m])
    shade = np.select([a == 1, a == 0], [1.0, .78], .9)
    light = np.array(ambient, float) * shade[:, None]
    for pos, colour, radius in lights:
        to = np.array(pos) - p
        r2 = (to ** 2).sum(1)
        lam = np.clip((to * normal).sum(1) / np.sqrt(r2 + 1e-9), 0, 1) * .7 + .3
        light = light + np.array(colour) * (lam / (1 + r2 / radius ** 2))[:, None]
    out = base[idx] * (tex * edge)[:, None] * np.where(glow[idx][:, None], 1.15, light)
    if fog:
        k = (1 - np.exp(-dist[m] * fog))[:, None]
        out = out * (1 - k) + np.array(sky[0]) * k
    col[m] = out
    img = np.clip(col, 0, 255).astype(np.uint8).reshape(h, w, 3)
    if alpha:
        img = np.dstack([img, (m.reshape(h, w) * 255).astype(np.uint8)])
    return Image.fromarray(img)

def pal(*items):
    return {i + 1: (np.array(c, float), g) for i, (c, g) in enumerate(items)}

def box(g, x, y, z, v):
    g[x[0]:x[1], y[0]:y[1], z[0]:z[1]] = v

def night():
    P = pal(((86, 128, 66), 0), ((110, 82, 58), 0), ((108, 112, 122), 0), ((255, 176, 84), 1),
            ((48, 92, 58), 0), ((82, 60, 42), 0), ((235, 240, 255), 1), ((160, 100, 220), 1), ((70, 74, 86), 0))
    g = np.zeros((110, 48, 110), int)
    x, z = np.meshgrid(np.arange(110), np.arange(110), indexing="ij")
    hill = 13 * np.exp(-(((x - 78) / 17) ** 2 + ((z - 68) / 18) ** 2))
    height = (7 + 2 * np.sin(x / 9) * np.cos(z / 11) + hill).astype(int)
    for i in range(110):
        for k in range(110):
            g[i, :height[i, k], k] = 2
            g[i, height[i, k] - 1, k] = 1
    lights = []
    def tower(cx, cz, half, top):
        base = height[cx, cz] - 2
        for y in range(base, top):
            box(g, (cx - half, cx + half + 1), (y, y + 1), (cz - half, cz + half + 1), 9 if y % 5 == 0 else 3)
        for i in range(-half, half + 1, 2):
            box(g, (cx + i, cx + i + 1), (top, top + 1), (cz - half, cz - half + 1), 3)
            box(g, (cx - half, cx - half + 1), (top, top + 1), (cz + i, cz + i + 1), 3)
        for y in range(base + 4, top - 1, 4):
            g[cx - 1, y, cz - half] = 4; g[cx - half, y, cz + 1] = 4
        lights.append(((cx - half - 2, top - 8, cz - half - 2), (.9, .5, .2), 4))
    tower(80, 72, 5, 36); tower(69, 66, 3, 28); tower(90, 62, 3, 30); tower(76, 58, 4, 23)
    for _ in range(170):
        i, k = rng.integers(3, 106, 2)
        if (60 < i < 96 and 52 < k < 82) or (30 < i < 60 and k < 45): continue
        b = height[i, k]; top = b + int(rng.integers(3, 6))
        box(g, (i, i + 1), (b, top), (k, k + 1), 6)
        box(g, (i - 2, i + 3), (top - 1, top + 1), (k - 2, k + 3), 5)
        box(g, (i - 1, i + 2), (top + 1, top + 3), (k - 1, k + 2), 5)
    for _ in range(60):
        i, k = rng.integers(2, 107, 2)
        if g[i, height[i, k], k] == 0: g[i, height[i, k], k] = 8 if rng.random() < .25 else 5
    box(g, (24, 30), (36, 42), (108, 109), 7)
    render(g, P, (46, 19, 2), (56, 19, 60), (960, 540), 76, (.26, .32, .52), lights,
           sky=((62, 76, 130), (12, 16, 40)), fog=.006).save(OUT / "night.jpg", quality=82)

def chamber(name, wall, alt, trim, floor, lamp, glow, ambient, chains=False):
    P = pal((wall, 0), (alt, 0), (trim, 0), (floor, 0), (glow, 1), ((44, 46, 54), 0))
    g = np.zeros((31, 16, 28), int)
    box(g, (0, 31), (0, 1), (0, 28), 4)
    box(g, (0, 31), (1, 16), (24, 28), 1)
    box(g, (0, 2), (1, 16), (0, 28), 1); box(g, (29, 31), (1, 16), (0, 28), 1)
    box(g, (0, 31), (15, 16), (0, 28), 6)
    for i in range(2, 29):
        for y in range(1, 15):
            if (i // 2 + y // 2) % 3 == 0: g[i, y, 24] = 2
            if y in (4, 10): g[i, y, 24] = 3
    for x in (4, 9, 21, 26):
        box(g, (x, x + 1), (1, 15), (23, 24), 3)
    for z in range(5, 24, 6):
        box(g, (2, 3), (1, 15), (z, z + 1), 3); box(g, (28, 29), (1, 15), (z, z + 1), 3)
    box(g, (10, 21), (1, 2), (19, 24), 3); box(g, (12, 19), (2, 3), (21, 24), 2)
    box(g, (11, 12), (2, 11), (23, 24), 3); box(g, (19, 20), (2, 11), (23, 24), 3)
    box(g, (11, 20), (10, 11), (23, 24), 3)
    lights = []
    for x, y, z in ((4, 6, 21), (26, 6, 21), (3, 4, 13), (27, 4, 13), (10, 4, 20), (20, 4, 20)):
        g[x, y, z] = 5
        box(g, (x, x + 1), (y + 1, 15 if chains else y + 2), (z, z + 1), 6)
        lights.append(((x + .5, y + .5, z - .6), lamp, 3.2))
    render(g, P, (15.5, 6.5, 1.5), (15.5, 6, 24), (960, 540), 80, ambient, lights).save(OUT / name, quality=82)

def vault(name, frame, panel, core):
    P = pal((frame, 0), (panel, 0), (core, 1), ((34, 36, 44), 0))
    n = 16
    g = np.zeros((n + 2, n + 2, n + 2), int)
    box(g, (1, 17), (1, 17), (1, 17), 2)
    for a in (1, 2, 15, 16):
        for b in (1, 2, 15, 16):
            box(g, (a, a + 1), (b, b + 1), (1, 17), 1); box(g, (a, a + 1), (1, 17), (b, b + 1), 1)
            box(g, (1, 17), (a, a + 1), (b, b + 1), 1)
    box(g, (5, 13), (4, 14), (1, 2), 0); box(g, (5, 13), (4, 14), (2, 3), 4)
    box(g, (7, 11), (9, 12), (1, 2), 3); box(g, (8, 10), (6, 9), (1, 2), 3)
    render(g, P, (-2, 20, -26), (9, 8.6, 9), (420, 420), 40, (.85, .85, .9),
           [((9, 9, -3), tuple(c / 500 for c in core), 6)], alpha=True).save(OUT / name)

night()
chamber("trial.jpg", (92, 104, 100), (86, 150, 128), (190, 108, 72), (104, 92, 86), (1.5, .8, .35), (255, 180, 90), (.3, .3, .34))
chamber("ominous.jpg", (58, 66, 80), (50, 92, 100), (76, 66, 100), (54, 54, 68), (.95, .35, 1.3), (214, 120, 255), (.27, .28, .4), chains=True)
vault("vault-mod.png", (196, 112, 74), (78, 140, 122), (255, 170, 70))
vault("vault-launcher.png", (92, 84, 120), (52, 58, 78), (210, 110, 255))
