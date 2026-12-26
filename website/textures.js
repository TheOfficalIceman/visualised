'use strict';
// Real Minecraft textures, fetched by the visitor's browser from the community minecraft-assets mirror.
// None of Mojang's files are stored in this project. If the mirror cannot be reached, our own art stays.
(() => {
  const BASE = 'https://raw.githubusercontent.com/InventivetalentDev/minecraft-assets/1.21.11/assets/minecraft/textures/';
  const cache = {};
  function load(path) {
    cache[path] ||= new Promise((ok, no) => {
      const img = new Image();
      const timer = setTimeout(() => no(new Error(path)), 6000);
      img.crossOrigin = 'anonymous';
      img.onload = () => { clearTimeout(timer); ok(img); };
      img.onerror = () => { clearTimeout(timer); console.warn('missing texture', path); no(new Error(path)); };
      img.src = `${BASE}${path}.png`;
    });
    return cache[path];
  }

  // The game stores grass, leaves and water grey and colours them.
  const TINTS = { grass_block_top: '#91bd59', oak_leaves: '#77ab2f', water_still: '#3f76e4' };
  async function tile(name) {
    const img = await load(`block/${name}`);
    const canvas = document.createElement('canvas');
    canvas.width = canvas.height = 16;
    const g = canvas.getContext('2d');
    g.drawImage(img, 0, 0, 16, 16, 0, 0, 16, 16);
    if (TINTS[name]) {
      g.globalCompositeOperation = 'multiply';
      g.fillStyle = TINTS[name];
      g.fillRect(0, 0, 16, 16);
      g.globalCompositeOperation = 'destination-in';
      g.drawImage(img, 0, 0, 16, 16, 0, 0, 16, 16);
    }
    return canvas;
  }

  // side, top, bottom for every block used in the 3D scenes.
  const SCENE = {
    grass: ['grass_block_side', 'grass_block_top', 'dirt'], dirt: ['dirt'], path: ['dirt_path_side', 'dirt_path_top', 'dirt'],
    stone: ['stone'], log: ['oak_log', 'oak_log_top', 'oak_log_top'], leaf: ['oak_leaves'], water: ['water_still'],
    red: ['red_wool'], yellow: ['yellow_wool'], snow: ['snow'], tuff: ['tuff_bricks'], tuffd: ['polished_tuff'],
    copper: ['cut_copper'], patina: ['oxidized_cut_copper'], grate: ['oxidized_copper_grate'], bulb: ['copper_bulb_lit'],
    soul: ['amethyst_block'], dark: ['deepslate_tiles'],
    vault: ['vault_front_off', 'vault_top', 'vault_bottom'],
    ominous: ['vault_front_off_ominous', 'vault_top_ominous', 'vault_bottom_ominous'],
  };

  /** A texture atlas laid out like assets/atlas.png, or null to use that file. */
  window.mcAtlas = async (names) => {
    const atlas = document.createElement('canvas');
    atlas.width = 48;
    atlas.height = 16 * names.length;
    const g = atlas.getContext('2d');
    const fallback = await new Promise((ok) => { const i = new Image(); i.onload = () => ok(i); i.onerror = () => ok(null); i.src = 'assets/atlas.png'; });
    if (!fallback) return null;
    g.drawImage(fallback, 0, 0);
    await Promise.all(names.map(async (name, row) => {
      const faces = SCENE[name];
      if (!faces) return;
      try {
        const [side, top = side, bottom = side] = await Promise.all(faces.map(tile));
        g.fillStyle = '#1d3018'; // behind the holes in leaves and grates
        g.fillRect(0, row * 16, 48, 16);
        [side, top, bottom].forEach((img, column) => g.drawImage(img, column * 16, row * 16));
      } catch { /* keep our own texture for this block */ }
    }));
    return atlas;
  };

  function cube(top, left, right) {
    const canvas = document.createElement('canvas');
    canvas.width = canvas.height = 128;
    const g = canvas.getContext('2d');
    g.imageSmoothingEnabled = false;
    const face = (img, m, shade) => {
      g.setTransform(...m);
      g.drawImage(img, 0, 0);
      g.fillStyle = `rgba(0,0,0,${shade})`;
      g.fillRect(0, 0, 16, 16);
    };
    face(top, [3.5, 1.75, -3.5, 1.75, 64, 4], 0);
    face(left, [3.5, 1.75, 0, 3.75, 8, 32], 0.18);
    face(right, [3.5, -1.75, 0, 3.75, 64, 60], 0.36);
    return canvas.toDataURL();
  }

  // <img data-cube="top,left,right"> and <img data-item="name"> are upgraded when their textures arrive.
  for (const img of document.querySelectorAll('img[data-cube]')) {
    const [top, left = top, right = left] = img.dataset.cube.split(',');
    Promise.all([top, left, right].map(tile)).then((faces) => { img.src = cube(...faces); img.classList.add('mc-real'); }).catch(() => {});
  }
  for (const img of document.querySelectorAll('img[data-item]')) {
    load(`item/${img.dataset.item}`).then((real) => { img.src = real.src; img.classList.add('mc-real', 'mc-item'); }).catch(() => {});
  }

  // Tiling backgrounds used by the style sheet.
  for (const [property, name] of [['--stone', 'deepslate_bricks'], ['--wood', 'oak_planks']]) {
    load(`block/${name}`).then(() => document.documentElement.style.setProperty(property, `url("${BASE}block/${name}.png")`)).catch(() => {});
  }
})();
