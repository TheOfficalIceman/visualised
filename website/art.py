"""Renders the world, the trial chamber, the vaults and the sign wood into assets/.
All textures are generated here. Needs numpy and Pillow."""
from pathlib import Path
import numpy as np
from PIL import Image

OUT = Path(__file__).parent / "assets"
rng = np.random.default_rng(11)
TEXTURES, IDS = [], {}


def noise(base, amp=14, blotch=0):
    t = np.array(base, float) + rng.uniform(-amp, amp, (16, 16, 1))
    if blotch:
        t += np.kron(rng.uniform(-blotch, blotch, (4, 4)), np.ones((4, 4)))[..., None]
    return t


def bricks(base, mortar, h=8, w=16):
    t = noise(base, 10, 8)
    for y in range(16):
        off = (y // h % 2) * (w // 2)
        for x in range(16):
            if y % h == h - 1 or (x + off) % w == w - 1:
                t[y, x] = mortar
            elif y % h == 0 or (x + off) % w == 0:
                t[y, x] *= 1.14
    return t


def frame(t, colour, width=2):
    for k in range(width):
        for sl in ((k, slice(None)), (15 - k, slice(None)), (slice(None), k), (slice(None), 15 - k)):
            t[sl] = np.array(colour) * (1.15 if k == 0 else .85)
    return t


def block(name, side, top=None, bottom=None, glow=0.0):
    TEXTURES.append((np.stack([side, side if top is None else top, side if bottom is None else bottom]), glow))
    IDS[name] = len(TEXTURES)


# Row 0 of a texture is its top edge.
dirt = noise((134, 96, 67), 18, 10)
grass_side = dirt.copy()
for x in range(16):
    d = int(rng.integers(3, 6))
    grass_side[:d, x] = noise((104, 172, 66), 14)[:d, x]
block("grass", grass_side, noise((108, 178, 70), 16, 8), dirt)
block("dirt", dirt)
block("path", grass_side * .5 + dirt * .5, noise((170, 134, 82), 20, 10), dirt)
block("stone", noise((128, 128, 128), 10, 12))
log = noise((112, 86, 52), 8)
log[:, ::4] *= .72
block("log", log, frame(noise((176, 142, 88), 10), (112, 86, 52)))
leaf = noise((66, 134, 48), 30, 14)
leaf[rng.random((16, 16)) < .16] *= .55
block("leaf", leaf)
block("water", noise((58, 128, 214), 6, 12))
block("red", noise((214, 62, 54), 18))
block("yellow", noise((244, 206, 60), 18))
block("snow", noise((236, 242, 248), 6))
block("tuff", bricks((108, 112, 104), (68, 70, 66)))
block("tuffd", bricks((82, 86, 84), (50, 52, 52), 8, 8))
block("copper", frame(noise((196, 112, 80), 10, 10), (150, 80, 58), 1))
patina = frame(noise((88, 160, 134), 12, 14), (62, 118, 102), 1)
block("patina", patina)
grate = noise((92, 156, 132), 10)
for k in (3, 4, 7, 8, 11, 12):
    grate[k, 2:14] *= .35
block("grate", frame(grate, (170, 98, 70)))
bulb = noise((255, 214, 140), 14, 10)
block("bulb", frame(bulb.copy(), (168, 96, 66), 3), glow=1.0)
block("soul", frame(noise((214, 140, 255), 14, 10), (86, 70, 112), 3), glow=1.0)
block("dark", bricks((66, 62, 84), (40, 36, 52)))


def vault_textures(name, metal, inner, core):
    front = frame(noise(inner, 8), metal)
    front[3:14, 4:12] = (24, 24, 30)
    front[4:8, 6:10] = core
    front[8:12, 7:9] = core
    for y, x in ((3, 4), (3, 11), (13, 4), (13, 11)):
        front[y, x] = metal
    side = frame(noise(inner, 8), metal)
    for k in (5, 6, 9, 10):
        side[3:13, k] *= .4
    top = frame(noise(inner, 8), metal, 3)
    top[6:10, 6:10] = np.array(core) * .8
    TEXTURES.append((np.stack([side, top, side, front]), 0.0))
    IDS[name] = len(TEXTURES)


vault_textures("vault", (196, 112, 78), (82, 140, 122), (255, 188, 70))
vault_textures("ominous", (112, 98, 148), (58, 66, 86), (222, 130, 255))


def cast(grid, origin, d, steps):
    n = len(d)
    cell = np.floor(origin).astype(int)
    step = np.sign(d).astype(int)
    delta = np.abs(1 / d)
    side = np.where(d > 0, cell + 1 - origin, origin - cell) * delta
    hit = np.zeros(n, int); axis = np.zeros(n, int); dist = np.zeros(n); at = np.zeros((n, 3), int)
    live = np.arange(n)
    shape = np.array(grid.shape)
    for _ in range(steps):
        a = np.argmin(side[live], axis=1)
        dist[live] = side[live, a]; axis[live] = a
        side[live, a] += delta[live, a]; cell[live, a] += step[live, a]
        c = cell[live]
        inside = ((c >= 0) & (c < shape)).all(1)
        v = np.zeros(len(live), int)
        v[inside] = grid[tuple(c[inside].T)]
        found = v > 0
        hit[live[found]] = v[found]; at[live[found]] = c[found]
        live = live[~found]
        if not len(live):
            break
    return hit, axis, dist, at, step


def occlusion(grid, p, at, a, normal):
    """Smooth corner shading from the blocks around each face."""
    n = len(p); i = np.arange(n)
    front = at + normal.astype(int)
    u, v = (a + 1) % 3, (a + 2) % 3
    fu, fv = p[i, u] % 1, p[i, v] % 1

    def solid(du, dv):
        c = front.copy()
        c[i, u] += du; c[i, v] += dv
        ok = ((c >= 0) & (c < np.array(grid.shape))).all(1)
        out = np.zeros(n)
        out[ok] = grid[tuple(c[ok].T)] > 0
        return out

    total = np.zeros(n)
    for su in (-1, 1):
        for sv in (-1, 1):
            s1, s2 = solid(su, 0), solid(0, sv)
            k = np.where(s1 * s2 > 0, 3, s1 + s2 + solid(su, sv))
            total += (1 - .17 * k) * (fu if su > 0 else 1 - fu) * (fv if sv > 0 else 1 - fv)
    return total


def render(grid, cam, look, size, fov, ambient, sun=None, lights=(), sky=False, fog=0.0, alpha=False):
    w, h = size[0] * 2, size[1] * 2  # supersampled
    cam = np.array(cam, float)
    f = np.array(look, float) - cam; f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0]); r /= np.linalg.norm(r)
    u = np.cross(r, f)
    t = np.tan(np.radians(fov) / 2)
    out = np.zeros((h, w, 4))
    for y0 in range(0, h, 270):
        rows = np.arange(y0, min(y0 + 270, h))
        xs, ys = np.meshgrid((np.arange(w) + .5) / w * 2 - 1, 1 - (rows + .5) / h * 2)
        d = (f + r * (xs * t)[..., None] + u * (ys * t * h / w)[..., None]).reshape(-1, 3)
        d /= np.linalg.norm(d, axis=1)[:, None]
        d[np.abs(d) < 1e-6] = 1e-6
        hit, axis, dist, at, step = cast(grid, np.tile(cam, (len(d), 1)), d, int(sum(grid.shape)) + 120)
        col = np.zeros((len(d), 4))
        if sky:
            k = np.clip(d[:, 1] * 2.6, 0, 1)[:, None]
            col[:, :3] = np.array((188, 222, 255)) * (1 - k) + np.array((86, 152, 246)) * k
            up = d[:, 1] > .03
            s = (90 - cam[1]) / d[up, 1]
            q = np.floor((cam[[0, 2]] + d[up][:, [0, 2]] * s[:, None]) / 14).astype(int)
            puff = ((np.sin(q[:, 0] * 12.9898 + q[:, 1] * 78.233) * 43758.5453) % 1 > .68) & (s < 900)
            idx = np.flatnonzero(up)[puff]
            col[idx, :3] = col[idx, :3] * .25 + 255 * .75
            col[:, 3] = 255
        m = hit > 0
        a = axis[m]; i = np.arange(m.sum())
        p = cam + d[m] * dist[m][:, None]
        normal = np.zeros((len(i), 3)); normal[i, a] = -step[m][i, a]
        fx, fy, fz = (p % 1).T
        tu = np.where(a == 0, fz, fx); tv = np.where(a == 1, fz, 1 - fy)
        px = (np.clip(tu, 0, .999) * 16).astype(int); py = (np.clip(tv, 0, .999) * 16).astype(int)
        face = np.where(a == 1, np.where(normal[:, 1] > 0, 1, 2), 0)
        albedo = np.zeros((len(i), 3)); glow = np.zeros(len(i))
        for k in np.unique(hit[m]):
            sel = hit[m] == k
            tex, g = TEXTURES[k - 1]
            ff = face[sel]
            if len(tex) == 4:  # vault: keyhole on the side facing -z
                ff = np.where((a[sel] == 2) & (normal[sel, 2] < 0), 3, ff)
            albedo[sel] = tex[ff, py[sel], px[sel]]
            glow[sel] = g
        shade = np.select([a == 1, a == 2], [1.0, .86], .72)
        light = np.array(ambient, float) * shade[:, None]
        if sun:
            direction, colour = np.array(sun[0], float), np.array(sun[1], float)
            direction /= np.linalg.norm(direction)
            facing = np.clip(normal @ direction, 0, 1)
            blocked = cast(grid, p + normal * 1e-3, np.tile(direction, (len(i), 1)), 90)[0] > 0
            light = light + colour * (facing * ~blocked)[:, None]
        for pos, colour, radius in lights:
            to = np.array(pos) - p
            r2 = (to ** 2).sum(1)
            lam = np.clip((to * normal).sum(1) / np.sqrt(r2 + 1e-9), 0, 1) * .75 + .25
            light = light + np.array(colour) * (lam / (1 + r2 / radius ** 2))[:, None]
        light *= occlusion(grid, p, at[m], a, normal)[:, None]
        rgb = albedo * np.where(glow[:, None] > 0, 1.08, light)
        if fog:
            k = (1 - np.exp(-np.maximum(dist[m] - 30, 0) * fog))[:, None]
            rgb = rgb * (1 - k) + np.array((188, 222, 255)) * k
        col[m, :3] = rgb; col[m, 3] = 255
        out[rows] = col.reshape(len(rows), w, 4)
    img = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), "RGBA").resize(size, Image.LANCZOS)
    return img if alpha else img.convert("RGB")


def box(g, x, y, z, name):
    g[x[0]:x[1], y[0]:y[1], z[0]:z[1]] = IDS[name] if name else 0


def world():
    W = 150
    g = np.zeros((W, 56, W), int)
    x, z = np.meshgrid(np.arange(W), np.arange(W), indexing="ij")
    far = np.clip((z - 52) / 40, 0, 1)
    edge = np.clip((np.abs(x - 75) - 14) / 30, 0, 1)
    h = (10 + 1.6 * np.sin(x / 7) * np.cos(z / 9) * edge + 7 * edge * np.clip((z - 20) / 40, 0, 1)
         + far * (6 + 9 * np.abs(np.sin(x / 17 + 1) * np.cos(z / 23)))).astype(int)
    h[(np.abs(x - 75) < 9) & (z < 56)] = 10
    for i in range(W):
        for k in range(W):
            top = h[i, k]
            g[i, :top - 3, k] = IDS["stone"]; g[i, top - 3:top, k] = IDS["dirt"]
            g[i, top - 1, k] = IDS["snow" if top > 23 else "grass"]
            if top > 21: g[i, top - 2, k] = IDS["stone"]
    for k in range(0, 50):
        c = 75 + int(round(1.4 * np.sin(k / 6)))
        g[c - 2:c + 2, 9, k] = IDS["path"]
    box(g, (86, 100), (9, 12), (24, 44), None); box(g, (86, 100), (8, 9), (24, 44), "water")
    # chamber entrance at the end of the path
    box(g, (68, 83), (10, 20), (50, 58), "tuff"); box(g, (70, 81), (20, 22), (51, 57), "tuffd")
    box(g, (68, 83), (17, 18), (49, 50), "copper")
    for i in (68, 72, 78, 82):
        box(g, (i, i + 1), (10, 20), (49, 50), "patina" if i in (72, 78) else "copper")
    box(g, (73, 78), (10, 16), (49, 56), None); box(g, (73, 78), (10, 16), (56, 57), "dark")
    for i in (71, 79):
        g[i, 13, 48] = IDS["bulb"]
    trees = [(64, 24), (90, 50), (58, 38), (94, 18), (62, 56), (52, 22), (103, 44), (44, 46), (110, 62), (56, 70), (92, 68)]
    trees += [(int(i), int(k)) for i, k in rng.integers(6, 144, (150, 2)) if abs(i - 75) > 22 and k > 30]
    for i, k in trees:
        b = h[i, k]; top = b + int(rng.integers(4, 7))
        if top + 3 >= 56: continue
        box(g, (i - 2, i + 3), (top - 2, top), (k - 2, k + 3), "leaf")
        box(g, (i - 1, i + 2), (top, top + 2), (k - 1, k + 2), "leaf")
        box(g, (i, i + 1), (b, top), (k, k + 1), "log")
    return render(g, (75.3, 15.2, 4), (75.3, 13.4, 40), (1920, 1080), 78, (.62, .66, .76),
                  sun=((-.45, .75, -.5), (.62, .56, .42)), sky=True, fog=.0045)


def chamber():
    g = np.zeros((33, 18, 30), int)
    for i in range(33):
        for k in range(30):
            g[i, 0, k] = IDS["copper" if (i % 6 == 4 or k % 6 == 3) else "tuffd"]
    box(g, (0, 33), (1, 17), (25, 30), "tuff")
    box(g, (0, 3), (1, 17), (0, 30), "tuff"); box(g, (30, 33), (1, 17), (0, 30), "tuff")
    box(g, (0, 33), (17, 18), (0, 30), "tuffd")
    for y in (1, 7, 13):
        box(g, (3, 30), (y, y + 1), (24, 25), "copper" if y != 7 else "patina")
    for i in (3, 9, 23, 29):
        box(g, (i, i + 1), (1, 17), (23, 25), "copper")
        g[i, 7, 23] = IDS["patina"]
    for i in (5, 6, 7, 25, 26, 27):
        box(g, (i, i + 1), (8, 12), (25, 26), None); box(g, (i, i + 1), (8, 12), (26, 27), "grate")
    box(g, (13, 20), (1, 11), (24, 25), "dark"); box(g, (14, 19), (1, 10), (24, 25), None)
    box(g, (14, 19), (1, 10), (27, 28), "dark")
    for k in (7, 14, 21):
        box(g, (3, 4), (1, 17), (k, k + 1), "copper"); box(g, (29, 30), (1, 17), (k, k + 1), "copper")
    lights = []
    lamps = [(6, 6, 24, "bulb"), (12, 9, 23, "bulb"), (3, 5, 11, "bulb"), (3, 5, 18, "bulb"),
             (26, 6, 24, "soul"), (20, 9, 23, "soul"), (29, 5, 11, "soul"), (29, 5, 18, "soul")]
    for i, y, k, kind in lamps:
        g[i, y, k] = IDS[kind]
        colour = (1.25, .72, .32) if kind == "bulb" else (.82, .34, 1.2)
        lights.append(((i + .5 + (.9 if i < 5 else -.9 if i > 28 else 0), y + .5, k - .7), colour, 4.0))
    lights.append(((16.5, 7, 4), (.35, .33, .32), 14))
    return render(g, (16.5, 6.2, 2.2), (16.5, 5.6, 25), (1920, 1080), 82, (.4, .42, .46), lights=lights)


def pedestal(kind, lamp):
    g = np.zeros((3, 4, 3), int)
    g[1, 1, 1] = IDS["copper" if kind == "vault" else "dark"]
    g[1, 2, 1] = IDS[kind]
    return render(g, (-.1, 4.6, -1.7), (1.5, 1.98, 1.5), (560, 640), 38, (.82, .82, .86),
                  sun=((-.3, .8, -.55), (.34, .3, .26)), lights=[((1.5, 2.6, .2), lamp, .8)], alpha=True)


if __name__ == "__main__":
    OUT.mkdir(exist_ok=True)
    world().save(OUT / "world.jpg", quality=86)
    chamber().save(OUT / "chamber.jpg", quality=86)
    for kind, lamp in (("vault", (.5, .3, .1)), ("ominous", (.35, .15, .5))):
        img = pedestal(kind, lamp)
        img.crop(img.getbbox()).save(OUT / f"{kind}.png")
    wood = noise((176, 134, 80), 9)
    for y in (3, 7, 11, 15):
        wood[y] *= .68
    for y, x in ((0, 5), (4, 12), (8, 2), (12, 9)):
        wood[y:y + 3, x] *= .72
    Image.fromarray(np.clip(wood, 0, 255).astype(np.uint8)).resize((64, 64), Image.NEAREST).save(OUT / "wood.png")
