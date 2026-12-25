'use strict';
const fs = require('node:fs/promises');
const path = require('node:path');
const { safeName } = require('./mods');

async function list(gameDir) {
  const root = path.join(gameDir, 'saves');
  const entries = await fs.readdir(root, { withFileTypes: true }).catch(() => []);
  const out = [];
  for (const e of entries.filter((x) => x.isDirectory())) {
    const level = await fs.stat(path.join(root, e.name, 'level.dat')).catch(() => null);
    if (level) out.push({ name: e.name, lastPlayed: level.mtimeMs });
  }
  return out.sort((a, b) => b.lastPlayed - a.lastPlayed);
}

async function backup(gameDir, name) {
  safeName(name);
  const stamp = new Date().toISOString().replace(/[:.]/g, '-');
  const target = path.join(gameDir, 'visualised-backups', `${name}-${stamp}`);
  await fs.cp(path.join(gameDir, 'saves', name), target, { recursive: true, errorOnExist: true, force: false });
  return target;
}
module.exports = { list, backup };
