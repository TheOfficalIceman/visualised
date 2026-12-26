'use strict';
const { contextBridge, ipcRenderer } = require('electron');

const names = ['info', 'chooseDir', 'listMods', 'toggleMod', 'importMod', 'openModsFolder', 'search',
  'install', 'preview', 'optimise', 'undo', 'listWorlds', 'backupWorld', 'discord', 'textures'];
contextBridge.exposeInMainWorld('api',
  Object.fromEntries(names.map((n) => [n, (...args) => ipcRenderer.invoke(n, ...args)])));
