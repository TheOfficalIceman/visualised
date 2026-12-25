'use strict';
const fs = require('node:fs/promises');
const path = require('node:path');
const { readEntry } = require('./zip');

const MOD_FILE = /\.jar(\.disabled)?$/i;

function safeName(name) {
  if (typeof name !== 'string' || name !== path.basename(name) || /[\\/]/.test(name) || name.startsWith('.')) {
    throw new Error('Unsafe file name');
  }
  return name;
}

function metadata(buf) {
  try {
    const raw = readEntry(buf, 'fabric.mod.json');
    return raw ? JSON.parse(raw.toString('utf8')) : null;
  } catch { return null; }
}

async function list(gameDir) {
  const dir = path.join(gameDir, 'mods');
  const names = await fs.readdir(dir).catch(() => []);
  return Promise.all(names.filter((n) => MOD_FILE.test(n)).sort().map(async (file) => {
    const meta = await fs.readFile(path.join(dir, file)).then(metadata).catch(() => null);
    return {
      file,
      enabled: !file.endsWith('.disabled'),
      name: meta?.name || meta?.id || file,
      version: meta?.version || '?',
      description: meta?.description || '',
      fabric: Boolean(meta),
    };
  }));
}

/** Renames only, so disabling never deletes a mod. */
async function toggle(gameDir, file) {
  safeName(file);
  if (!MOD_FILE.test(file)) throw new Error('Not a mod file');
  const next = file.endsWith('.disabled') ? file.slice(0, -'.disabled'.length) : `${file}.disabled`;
  const dir = path.join(gameDir, 'mods');
  if (await fs.stat(path.join(dir, next)).catch(() => null)) throw new Error(`${next} already exists`);
  await fs.rename(path.join(dir, file), path.join(dir, next));
}

async function importJar(gameDir, source) {
  const name = safeName(path.basename(source));
  if (!name.toLowerCase().endsWith('.jar')) throw new Error('Choose a .jar file');
  if (!metadata(await fs.readFile(source))) throw new Error('Not a Fabric mod (no fabric.mod.json)');
  const dir = path.join(gameDir, 'mods');
  await fs.mkdir(dir, { recursive: true });
  await fs.copyFile(source, path.join(dir, name), fs.constants.COPYFILE_EXCL);
}
module.exports = { list, toggle, importJar, safeName };
