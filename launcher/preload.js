'use strict';
const { contextBridge, ipcRenderer } = require('electron');

const names = ['info', 'chooseDir', 'listMods', 'toggleMod', 'importMod', 'openModsFolder', 'search',
  'install', 'preview', 'optimise', 'undo', 'listWorlds', 'backupWorld', 'discord', 'textures',
  'account', 'signIn', 'finishSignIn', 'signOut', 'saveLaunchSettings', 'play'];
contextBridge.exposeInMainWorld('api', {
  ...Object.fromEntries(names.map((n) => [n, (...args) => ipcRenderer.invoke(n, ...args)])),
  onProgress: (show) => ipcRenderer.on('progress', (_event, text) => show(String(text))),
});
