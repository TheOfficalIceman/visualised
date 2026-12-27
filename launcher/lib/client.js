'use strict';
// Puts the Visualised PvP mod and Fabric API in the mods folder, and can set up the official launcher.
const fs = require('node:fs/promises');
const path = require('node:path');
const { spawn } = require('node:child_process');
const mods = require('./mods');
const modrinth = require('./modrinth');
const game = require('./game');

const OURS = /^visualised-pvp-1\.21\.11-[\d.]+\.jar$/;

/** Only ever replaces older copies of our own jar. Anything else in the folder is left alone. */
async function installClient(gameDir, bundledDir) {
  const dir = path.join(gameDir, 'mods');
  await fs.mkdir(dir, { recursive: true });
  const have = await fs.readdir(dir);
  const jar = (await fs.readdir(bundledDir).catch(() => [])).find((n) => OURS.test(n));
  const switchedOff = have.some((n) => OURS.test(n.replace(/\.disabled$/, '')) && n.endsWith('.disabled'));
  if (jar && !switchedOff && !have.includes(jar)) {
    await fs.copyFile(path.join(bundledDir, jar), path.join(dir, jar));
    for (const old of have.filter((n) => OURS.test(n))) await fs.unlink(path.join(dir, old));
  }
  if (!(await mods.list(gameDir)).some((m) => /^fabric api$/i.test(m.name))) await modrinth.install(gameDir, 'fabric-api', 'mod');
}

/** Adds a "Visualised PvP" installation to the official Minecraft Launcher, keeping a backup. */
async function addProfile(gameDir, fabric) {
  const file = path.join(gameDir, 'launcher_profiles.json');
  const text = await fs.readFile(file, 'utf8')
    .catch(() => { throw new Error('Open the official Minecraft Launcher once first, then try again.'); });
  const data = JSON.parse(text);
  const versionDir = game.inside(path.join(gameDir, 'versions'), fabric.id);
  await fs.mkdir(versionDir, { recursive: true });
  await fs.writeFile(path.join(versionDir, `${fabric.id}.json`), JSON.stringify(fabric, null, 2));
  await fs.writeFile(`${file}.visualised-backup`, text);
  const now = new Date().toISOString();
  data.profiles = data.profiles || {};
  data.profiles['visualised-pvp'] = {
    created: data.profiles['visualised-pvp']?.created || now, lastUsed: now, icon: 'Diamond_Block',
    lastVersionId: fabric.id, name: 'Visualised PvP', type: 'custom',
  };
  await fs.writeFile(file, JSON.stringify(data, null, 2));
}

/** Opens Mojang's launcher if it is in a usual place. */
async function openOfficial() {
  const tries = process.platform === 'darwin' ? [['open', ['-a', 'Minecraft']]] : process.platform === 'win32' ? [
    [path.join(process.env['ProgramFiles(x86)'] || 'C:\\Program Files (x86)', 'Minecraft Launcher', 'MinecraftLauncher.exe'), []],
    ['explorer.exe', ['shell:AppsFolder\\Microsoft.4297127D64EC6_8wekyb3d8bbwe!Minecraft']],
  ] : [['minecraft-launcher', []]];
  for (const [command, args] of tries) {
    const started = await new Promise((ok) => {
      const child = spawn(command, args, { detached: true, stdio: 'ignore' });
      child.once('spawn', () => { child.unref(); ok(true); });
      child.once('error', () => ok(false));
    });
    if (started) return true;
  }
  return false;
}

module.exports = { installClient, addProfile, openOfficial };
