'use strict';
const { app, BrowserWindow, ipcMain, dialog, shell } = require('electron');
const fs = require('node:fs/promises');
const os = require('node:os');
const path = require('node:path');
const mods = require('./lib/mods');
const modrinth = require('./lib/modrinth');
const options = require('./lib/options');
const worlds = require('./lib/worlds');
const textures = require('./lib/textures');

const DISCORD = 'https://discord.gg/F9qKKu3wYk';
let gameDir;

const settingsFile = () => path.join(app.getPath('userData'), 'settings.json');
const defaultGameDir = () => {
  if (process.platform === 'win32') return path.join(app.getPath('appData'), '.minecraft');
  if (process.platform === 'darwin') return path.join(app.getPath('appData'), 'minecraft');
  return path.join(os.homedir(), '.minecraft');
};

const handlers = {
  info: async () => ({
    gameDir,
    version: app.getVersion(),
    cpu: os.cpus()[0]?.model || 'Unknown',
    cores: os.cpus().length,
    ramGb: Math.round(os.totalmem() / 2 ** 30),
    system: `${os.type()} ${os.release()} (${process.arch})`,
    mods: (await mods.list(gameDir)).length,
    presets: Object.keys(options.PRESETS),
  }),
  chooseDir: async () => {
    const r = await dialog.showOpenDialog({ properties: ['openDirectory', 'createDirectory'] });
    if (r.canceled) return gameDir;
    gameDir = r.filePaths[0];
    await fs.writeFile(settingsFile(), JSON.stringify({ gameDir }));
    return gameDir;
  },
  listMods: () => mods.list(gameDir),
  toggleMod: (file) => mods.toggle(gameDir, file),
  importMod: async () => {
    const r = await dialog.showOpenDialog({ properties: ['openFile'], filters: [{ name: 'Fabric mod', extensions: ['jar'] }] });
    if (!r.canceled) await mods.importJar(gameDir, r.filePaths[0]);
  },
  openModsFolder: async () => {
    const dir = path.join(gameDir, 'mods');
    await fs.mkdir(dir, { recursive: true });
    await shell.openPath(dir);
  },
  search: (query, type) => modrinth.search(String(query).slice(0, 100), type),
  install: (project, type) => modrinth.install(gameDir, project, type),
  preview: (name) => options.preview(gameDir, name),
  optimise: (name) => options.optimise(gameDir, name),
  undo: () => options.undo(gameDir),
  listWorlds: () => worlds.list(gameDir),
  backupWorld: (name) => worlds.backup(gameDir, name),
  textures: () => textures.load(gameDir),
  discord: () => shell.openExternal(DISCORD),
};

app.whenReady().then(async () => {
  gameDir = await fs.readFile(settingsFile(), 'utf8').then((t) => JSON.parse(t).gameDir).catch(() => null) || defaultGameDir();
  for (const [name, fn] of Object.entries(handlers)) {
    ipcMain.handle(name, (_event, ...args) => fn(...args));
  }
  const win = new BrowserWindow({
    width: 1100, height: 720, minWidth: 800, minHeight: 560, backgroundColor: '#111318', autoHideMenuBar: true,
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, sandbox: true, nodeIntegration: false },
  });
  win.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  win.webContents.on('will-navigate', (e) => e.preventDefault());
  win.loadFile(path.join(__dirname, 'renderer', 'index.html'));
});
app.on('window-all-closed', () => app.quit());
