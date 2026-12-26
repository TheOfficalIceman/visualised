'use strict';
// Block and item pictures read from the player's own copy of the game. Nothing is bundled or downloaded.
const fs = require('node:fs/promises');
const path = require('node:path');
const { readEntry } = require('./zip');

const NAMES = ['block/grass_block_side', 'block/grass_block_top', 'block/copper_bulb_lit', 'block/cut_copper',
  'block/redstone_block', 'block/oak_log', 'block/oak_log_top', 'block/amethyst_block', 'block/lapis_block',
  'block/vault_top', 'block/vault_front_off', 'block/vault_side_off', 'block/tuff_bricks'];

/** Returns { name: dataUrl } for the textures found, or {} when 1.21.11 is not installed. */
async function load(gameDir) {
  const versions = path.join(gameDir, 'versions');
  const folders = await fs.readdir(versions).catch(() => []);
  // The plain game jar first; Fabric's own version folders hold no textures.
  for (const folder of ['1.21.11', ...folders.filter((f) => f.includes('1.21.11'))]) {
    const jar = await fs.readFile(path.join(versions, folder, `${folder}.jar`)).catch(() => null);
    if (!jar) continue;
    const found = {};
    for (const name of NAMES) {
      const data = readEntry(jar, `assets/minecraft/textures/${name}.png`);
      if (data) found[name] = `data:image/png;base64,${data.toString('base64')}`;
    }
    if (Object.keys(found).length) return found;
  }
  return {};
}
module.exports = { load, NAMES };
