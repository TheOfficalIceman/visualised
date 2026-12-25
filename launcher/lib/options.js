'use strict';
const fs = require('node:fs/promises');
const path = require('node:path');

const preset = (render, sim, particles, entities, clouds, smooth, blend, mipmap, shadows) => ({
  renderDistance: String(render), simulationDistance: String(sim), particles: String(particles),
  entityDistanceScaling: String(entities), renderClouds: `"${clouds}"`, ao: String(smooth),
  biomeBlendRadius: String(blend), mipmapLevels: String(mipmap), entityShadows: String(shadows),
});
const PRESETS = {
  'Maximum FPS': preset(8, 5, 2, 0.5, 'false', false, 0, 0, false),
  'Balanced': preset(12, 8, 1, 1.0, 'fast', true, 2, 2, true),
  'Potato PC': preset(5, 5, 2, 0.5, 'false', false, 0, 0, false),
  'Visual Quality': preset(20, 12, 0, 1.25, 'true', true, 5, 4, true),
};
const file = (dir) => path.join(dir, 'options.txt');
const backup = (dir) => path.join(dir, 'options.txt.visualised-backup');

async function read(dir) {
  try { return await fs.readFile(file(dir), 'utf8'); }
  catch { throw new Error('options.txt not found. Start Minecraft once with this game folder.'); }
}

function apply(text, values) {
  const left = { ...values };
  const lines = text.split(/\r?\n/).filter(Boolean).map((line) => {
    const key = line.slice(0, line.indexOf(':'));
    if (!(key in left)) return line;
    const value = left[key];
    delete left[key];
    return `${key}:${value}`;
  });
  for (const [k, v] of Object.entries(left)) lines.push(`${k}:${v}`);
  return `${lines.join('\n')}\n`;
}

async function preview(dir, name) {
  if (!Object.hasOwn(PRESETS, name)) throw new Error('Unknown preset');
  const current = Object.fromEntries((await read(dir)).split(/\r?\n/).filter(Boolean)
    .map((l) => [l.slice(0, l.indexOf(':')), l.slice(l.indexOf(':') + 1)]));
  return Object.entries(PRESETS[name]).filter(([k, v]) => current[k] !== v)
    .map(([key, to]) => ({ key, from: current[key] ?? '(unset)', to }));
}

async function optimise(dir, name) {
  if (!Object.hasOwn(PRESETS, name)) throw new Error('Unknown preset');
  const text = await read(dir);
  await fs.writeFile(backup(dir), text);
  await fs.writeFile(file(dir), apply(text, PRESETS[name]));
}

async function undo(dir) {
  await fs.copyFile(backup(dir), file(dir)).catch(() => { throw new Error('No backup to restore'); });
}
module.exports = { PRESETS, apply, preview, optimise, undo };
