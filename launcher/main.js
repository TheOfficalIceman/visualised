'use strict';
const { app, BrowserWindow, ipcMain, dialog, shell, safeStorage } = require('electron');
const fs = require('node:fs/promises');
const os = require('node:os');
const path = require('node:path');
const mods = require('./lib/mods');
const modrinth = require('./lib/modrinth');
const options = require('./lib/options');
const worlds = require('./lib/worlds');
const textures = require('./lib/textures');
const auth = require('./lib/auth');
const game = require('./lib/game');
const client = require('./lib/client');

const DISCORD = 'https://discord.gg/F9qKKu3wYk';
let gameDir;
let settings = {};
let win;
let session = null;
let flow = null;
let busy = false;

const settingsFile = () => path.join(app.getPath('userData'), 'settings.json');
const defaultGameDir = () => {
  if (process.platform === 'win32') return path.join(app.getPath('appData'), '.minecraft');
  if (process.platform === 'darwin') return path.join(app.getPath('appData'), 'minecraft');
  return path.join(os.homedir(), '.minecraft');
};

const accountFile = () => path.join(app.getPath('userData'), 'account.bin');
const dataDir = () => path.join(app.getPath('userData'), 'minecraft');
const bundledDir = () => (app.isPackaged ? path.join(process.resourcesPath, 'bundled') : path.join(__dirname, 'bundled'));
const clientId = () => settings.clientId || require('./app-config.json').msClientId;
const say = (text) => win?.webContents.send('progress', text);

async function saveSettings(change) {
  settings = { ...settings, ...change };
  await fs.writeFile(settingsFile(), JSON.stringify(settings));
}

/** The refresh token is kept only if the system can encrypt it. */
async function remember(token) {
  if (safeStorage.isEncryptionAvailable()) await fs.writeFile(accountFile(), safeStorage.encryptString(token), { mode: 0o600 });
}

async function restore() {
  const saved = await fs.readFile(accountFile()).catch(() => null);
  if (!saved || !clientId() || !safeStorage.isEncryptionAvailable()) return null;
  const tokens = await auth.refresh(clientId(), safeStorage.decryptString(saved));
  await remember(tokens.refresh_token);
  return auth.minecraft(tokens.access_token);
}

/** Starts the game directly. Never opens a browser or another launcher. */
async function play() {
  if (busy) throw new Error('Already working on it');
  busy = true;
  try {
    say('Installing the client');
    await client.installClient(gameDir, bundledDir());
    session = session || await restore().catch(() => null);
    const offline = !session;
    if (offline) session = game.offlineSession(settings.username || 'Player');
    const prepared = await game.prepare(dataDir(), say);
    say('Starting Minecraft');
    await game.start(prepared, session, { gameDir, memoryGb: settings.memoryGb || 3 }, (code, log) => {
      if (code) say(`Minecraft closed with error ${code}. Log: ${log}`);
    });
    return { started: true, offline };
  } finally {
    busy = false;
  }
}

const handlers = {
  account: async () => {
    session = session || await restore().catch(() => null);
    return { name: session?.name || null, canSignIn: Boolean(clientId()), memoryGb: settings.memoryGb || 3, clientId: settings.clientId || '', username: settings.username || 'Player' };
  },
  signIn: async () => {
    if (!clientId()) throw new Error('Add a Microsoft app client ID in Settings first.');
    flow = await auth.begin(clientId());
    await shell.openExternal('https://www.microsoft.com/link');
    return { code: flow.user_code };
  },
  finishSignIn: async () => {
    if (!flow) throw new Error('Start sign-in first.');
    const tokens = await auth.waitFor(clientId(), flow);
    flow = null;
    session = await auth.minecraft(tokens.access_token);
    await remember(tokens.refresh_token);
    return session.name;
  },
  signOut: async () => {
    session = null;
    await fs.rm(accountFile(), { force: true });
  },
  saveLaunchSettings: async (id, memoryGb, username) => {
    const value = String(id || '').trim();
    if (value && !/^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i.test(value)) throw new Error('A client ID looks like 00000000-0000-0000-0000-000000000000');
    const name = String(username || '').trim();
    if (name && !/^[A-Za-z0-9_]{3,16}$/.test(name)) throw new Error('A player name is 3 to 16 letters, numbers or underscores.');
    await saveSettings({ clientId: value, memoryGb: Math.max(2, Math.min(16, Number(memoryGb) || 3)), username: name || 'Player' });
  },
  play,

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
    await saveSettings({ gameDir });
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
  settings = await fs.readFile(settingsFile(), 'utf8').then(JSON.parse).catch(() => ({}));
  gameDir = settings.gameDir || defaultGameDir();
  for (const [name, fn] of Object.entries(handlers)) {
    ipcMain.handle(name, (_event, ...args) => fn(...args));
  }
  win = new BrowserWindow({
    width: 1180, height: 760, minWidth: 860, minHeight: 600, backgroundColor: '#0d1018', autoHideMenuBar: true,
    icon: path.join(__dirname, 'assets', 'icon.png'),
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, sandbox: true, nodeIntegration: false },
  });
  win.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  win.webContents.on('will-navigate', (e) => e.preventDefault());
  win.loadFile(path.join(__dirname, 'renderer', 'index.html'));
});
app.on('window-all-closed', () => app.quit());
