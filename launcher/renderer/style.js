'use strict';
// How the launcher looks. Saved on this computer only.
const THEMES = {
  Copper: ['#c9704f', '#7a3f2c', '#ffc46b'], Ominous: ['#8a6bc9', '#453366', '#d6a6ff'], Patina: ['#4fa58c', '#27594b', '#9cf2d4'],
  Diamond: ['#3fb8c9', '#1f5f6b', '#8cf4ff'], Gold: ['#c9a23f', '#6b541f', '#ffe27a'], Redstone: ['#c94f4f', '#6b2727', '#ff9a8c'],
};
const DEFAULTS = { theme: 'Copper', background: 'Chamber', picture: '', dim: 88, size: 100, hotbar: 'Bottom', panels: 'Solid', motion: true, gameTextures: true };
const look = { ...DEFAULTS };
try { Object.assign(look, JSON.parse(localStorage.getItem('look') || '{}')); } catch { /* keep the defaults */ }

function applyLook() {
  const root = document.documentElement.style;
  const [frame, shade, lamp] = THEMES[look.theme] || THEMES.Copper;
  root.setProperty('--copper', frame);
  root.setProperty('--copper-dark', shade);
  root.setProperty('--lamp', lamp);
  const picture = { Chamber: 'url(hero.jpg)', World: 'url(world.jpg)', Plain: 'none', 'My picture': look.picture ? `url("${look.picture}")` : 'url(hero.jpg)' };
  root.setProperty('--picture', picture[look.background] || picture.Chamber);
  root.setProperty('--dim', String(look.dim / 100));
  root.setProperty('--size', String(look.size / 100));
  document.body.dataset.hotbar = look.hotbar;
  document.body.dataset.panels = look.panels;
  document.body.dataset.motion = look.motion ? 'on' : 'off';
}

function setLook(key, value) {
  look[key] = value;
  try { localStorage.setItem('look', JSON.stringify(look)); } catch { /* too large or unavailable: applies until closed */ }
  applyLook();
}

/** An isometric block drawn from three 16px textures. */
function cube(top, left, right, size = 128) {
  const canvas = document.createElement('canvas');
  canvas.width = canvas.height = size;
  const g = canvas.getContext('2d');
  g.imageSmoothingEnabled = false;
  const s = size / 128;
  const face = (img, a, b, c, d, e, f, shade) => {
    g.setTransform(a * s, b * s, c * s, d * s, e * s, f * s);
    g.drawImage(img, 0, 0, 16, 16, 0, 0, 16, 16);
    g.fillStyle = `rgba(0,0,0,${shade})`;
    g.fillRect(0, 0, 16, 16);
  };
  face(top, 3.5, 1.75, -3.5, 1.75, 64, 4, 0);
  face(left, 3.5, 1.75, 0, 3.75, 8, 32, 0.2);
  face(right, 3.5, -1.75, 0, 3.75, 64, 60, 0.38);
  return canvas.toDataURL();
}

const loadImage = (src) => new Promise((ok, no) => {
  const img = new Image();
  img.onload = () => ok(img);
  img.onerror = no;
  img.src = src;
});

// Grass is stored grey and coloured by the game.
function tinted(img, colour) {
  const canvas = document.createElement('canvas');
  canvas.width = canvas.height = 16;
  const g = canvas.getContext('2d');
  g.drawImage(img, 0, 0);
  g.globalCompositeOperation = 'multiply';
  g.fillStyle = colour;
  g.fillRect(0, 0, 16, 16);
  return canvas;
}

/** Cube pictures made from the player's game, keyed like the built-in icon files. */
async function gameIcons() {
  if (!look.gameTextures) return {};
  try {
    const found = await window.api.textures();
    const get = (name) => (found[`block/${name}`] ? loadImage(found[`block/${name}`]) : Promise.reject(new Error(name)));
    const block = async (top, side) => cube(await get(top), await get(side), await get(side));
    const made = {};
    const add = async (key, build) => { try { made[key] = await build(); } catch { /* keep the built-in picture */ } };
    await add('grass', async () => cube(tinted(await get('grass_block_top'), '#91bd59'), await get('grass_block_side'), await get('grass_block_side')));
    await add('bulb', () => block('copper_bulb_lit', 'copper_bulb_lit'));
    await add('copper', () => block('cut_copper', 'cut_copper'));
    await add('red', () => block('redstone_block', 'redstone_block'));
    await add('log', () => block('oak_log_top', 'oak_log'));
    await add('soul', () => block('amethyst_block', 'amethyst_block'));
    await add('style', () => block('lapis_block', 'lapis_block'));
    await add('vault', async () => cube(await get('vault_top'), await get('vault_front_off'), await get('vault_side_off')));
    return made;
  } catch {
    return {};
  }
}
applyLook();
