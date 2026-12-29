'use strict';
// Downloads Minecraft, its Java runtime and Fabric from their official servers, checks every hash
// that is published, and starts the game. Needs a signed-in account that owns Minecraft.
const fs = require('node:fs/promises');
const fsSync = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');
const { spawn } = require('node:child_process');

const MC = '1.21.11';
const VERSIONS = 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json';
const RUNTIMES = 'https://piston-meta.mojang.com/v1/products/java-runtime/2ec0cc96c44e5a76b9c8b7c39df7210883d12871/all.json';
const FABRIC = 'https://meta.fabricmc.net/v2/versions/loader';
const RESOURCES = 'https://resources.download.minecraft.net';
const HOSTS = new Set(['piston-meta.mojang.com', 'piston-data.mojang.com', 'launchermeta.mojang.com', 'launcher.mojang.com',
  'libraries.minecraft.net', 'resources.download.minecraft.net', 'meta.fabricmc.net', 'maven.fabricmc.net']);

async function get(url) {
  const u = new URL(url);
  if (u.protocol !== 'https:' || !HOSTS.has(u.hostname)) throw new Error(`Unexpected download host: ${u.hostname}`);
  const res = await fetch(url, { signal: AbortSignal.timeout(300000) });
  if (!res.ok) throw new Error(`${u.hostname} returned ${res.status}`);
  return res;
}
const getJson = async (url) => (await get(url)).json();

/** A path below root; refuses anything that would escape it. */
function inside(root, ...parts) {
  const target = path.resolve(root, ...parts);
  if (!target.startsWith(path.resolve(root) + path.sep)) throw new Error('Unsafe path in download list');
  return target;
}

const sha1 = (data) => crypto.createHash('sha1').update(data).digest('hex');

async function download(url, target, hash) {
  const have = await fs.readFile(target).catch(() => null);
  if (have && (!hash || sha1(have) === hash)) return;
  const data = Buffer.from(await (await get(url)).arrayBuffer());
  if (hash && sha1(data) !== hash) throw new Error(`Checksum mismatch for ${path.basename(target)}`);
  await fs.mkdir(path.dirname(target), { recursive: true });
  await fs.writeFile(`${target}.part`, data);
  await fs.rename(`${target}.part`, target);
}

async function pool(items, work, onDone, size = 16) {
  let next = 0;
  let done = 0;
  await Promise.all(Array.from({ length: Math.min(size, items.length) }, async () => {
    while (next < items.length) {
      await work(items[next++]);
      onDone?.(++done, items.length);
    }
  }));
}

const OS_NAME = { win32: 'windows', darwin: 'osx', linux: 'linux' };

/** Mojang's library and argument rules. Optional features (demo mode, custom window size) stay off. */
function allowed(rules, platform = process.platform, arch = process.arch) {
  if (!rules) return true;
  let ok = false;
  for (const rule of rules) {
    const os = rule.os || {};
    const matches = !rule.features && (!os.name || os.name === OS_NAME[platform])
      && (!os.arch || os.arch === (arch === 'ia32' ? 'x86' : arch));
    if (matches) ok = rule.action === 'allow';
  }
  return ok;
}

function mavenPath(name) {
  const [group, artifact, version, classifier] = name.split(':');
  return `${group.replaceAll('.', '/')}/${artifact}/${version}/${artifact}-${version}${classifier ? `-${classifier}` : ''}.jar`;
}

/** Fabric's libraries come first and replace Mojang's copy of the same artifact. */
function libraries(vanilla, fabric, platform = process.platform, arch = process.arch) {
  const seen = new Set();
  const list = [];
  const key = (name) => { const [g, a, , c] = name.split(':'); return `${g}:${a}:${c || ''}`; };
  for (const lib of fabric.libraries) {
    seen.add(key(lib.name));
    const file = mavenPath(lib.name);
    list.push({ path: file, url: new URL(file, lib.url).href, sha1: lib.sha1 });
  }
  for (const lib of vanilla.libraries) {
    const artifact = lib.downloads?.artifact;
    if (!artifact || !allowed(lib.rules, platform, arch) || seen.has(key(lib.name))) continue;
    list.push({ path: artifact.path, url: artifact.url, sha1: artifact.sha1 });
  }
  return list;
}

function expand(entries, values, platform, arch) {
  const out = [];
  for (const entry of entries || []) {
    if (typeof entry !== 'string' && !allowed(entry.rules, platform, arch)) continue;
    for (const value of [].concat(typeof entry === 'string' ? entry : entry.value)) {
      out.push(value.replace(/\$\{(\w+)\}/g, (all, key) => values[key] ?? all).trim());
    }
  }
  return out;
}

function buildArgs(prepared, session, { gameDir, memoryGb = 3, platform = process.platform, arch = process.arch }) {
  const { vanilla, fabric, root, classpath } = prepared;
  const values = {
    auth_player_name: session.name, auth_uuid: session.uuid, auth_access_token: session.token,
    auth_xuid: '0', clientid: '0', user_type: session.offline ? 'legacy' : 'msa', version_type: 'release', version_name: fabric.id,
    game_directory: gameDir, assets_root: path.join(root, 'assets'), assets_index_name: vanilla.assetIndex.id,
    natives_directory: path.join(root, 'natives', MC), library_directory: path.join(root, 'libraries'),
    launcher_name: 'Visualised', launcher_version: '1', classpath: classpath.join(platform === 'win32' ? ';' : ':'),
    classpath_separator: platform === 'win32' ? ';' : ':',
  };
  const memory = Math.max(1, Math.min(32, Math.round(memoryGb)));
  return [
    `-Xmx${memory}G`,
    ...expand(vanilla.arguments.jvm, values, platform, arch),
    ...expand(fabric.arguments?.jvm, values, platform, arch),
    fabric.mainClass,
    ...expand(vanilla.arguments.game, values, platform, arch),
    ...expand(fabric.arguments?.game, values, platform, arch),
  ];
}

function javaPlatform(platform = process.platform, arch = process.arch) {
  if (platform === 'win32') return arch === 'arm64' ? 'windows-arm64' : 'windows-x64';
  if (platform === 'darwin') return arch === 'arm64' ? 'mac-os-arm64' : 'mac-os';
  return 'linux';
}

async function installJava(root, component, say) {
  const all = await getJson(RUNTIMES);
  const runtime = all[javaPlatform()]?.[component]?.[0];
  if (!runtime) throw new Error('Mojang has no Java runtime for this computer.');
  const dir = path.join(root, 'runtime', component);
  const { files } = await getJson(runtime.manifest.url);
  const entries = Object.entries(files);
  await pool(entries.filter(([, f]) => f.type === 'file'), async ([name, f]) => {
    const target = inside(dir, name);
    await download(f.downloads.raw.url, target, f.downloads.raw.sha1);
    if (f.executable) await fs.chmod(target, 0o755);
  }, (n, total) => say(`Java ${n} of ${total}`));
  for (const [name, f] of entries) {
    if (f.type !== 'link') continue;
    const target = inside(dir, name);
    inside(dir, path.dirname(name), f.target); // the link must stay inside the runtime
    await fs.mkdir(path.dirname(target), { recursive: true });
    await fs.symlink(f.target, target).catch((e) => { if (e.code !== 'EEXIST') throw e; });
  }
  if (process.platform === 'win32') return path.join(dir, 'bin', 'javaw.exe');
  if (process.platform === 'darwin') return path.join(dir, 'jre.bundle', 'Contents', 'Home', 'bin', 'java');
  return path.join(dir, 'bin', 'java');
}

/** The newest stable Fabric profile for this Minecraft version. */
async function fabricProfile() {
  const loaders = await getJson(`${FABRIC}/${MC}`);
  const loader = (loaders.find((l) => l.loader.stable) || loaders[0])?.loader.version;
  if (!loader) throw new Error(`Fabric has no loader for ${MC}`);
  return getJson(`${FABRIC}/${MC}/${encodeURIComponent(loader)}/profile/json`);
}

/** Downloads whatever is missing. `assets: false` is only for automated checks. */
async function prepare(root, say = () => {}, { assets = true } = {}) {
  say('Checking versions');
  const entry = (await getJson(VERSIONS)).versions.find((v) => v.id === MC);
  if (!entry) throw new Error(`Mojang does not list ${MC}`);
  const versionDir = path.join(root, 'versions', MC);
  await download(entry.url, path.join(versionDir, `${MC}.json`), entry.sha1);
  const vanilla = JSON.parse(await fs.readFile(path.join(versionDir, `${MC}.json`), 'utf8'));
  const fabric = await fabricProfile();

  const jar = path.join(versionDir, `${MC}.jar`);
  say('Downloading Minecraft');
  await download(vanilla.downloads.client.url, jar, vanilla.downloads.client.sha1);

  const libs = libraries(vanilla, fabric);
  const libDir = path.join(root, 'libraries');
  await pool(libs, (l) => download(l.url, inside(libDir, l.path), l.sha1), (n, total) => say(`Libraries ${n} of ${total}`));
  await fs.mkdir(path.join(root, 'natives', MC), { recursive: true });

  if (assets) {
    const indexFile = path.join(root, 'assets', 'indexes', `${vanilla.assetIndex.id}.json`);
    await download(vanilla.assetIndex.url, indexFile, vanilla.assetIndex.sha1);
    const objects = [...new Set(Object.values(JSON.parse(await fs.readFile(indexFile, 'utf8')).objects).map((o) => o.hash))];
    await pool(objects, async (hash) => {
      if (!/^[0-9a-f]{40}$/.test(hash)) throw new Error('Bad asset hash');
      const target = path.join(root, 'assets', 'objects', hash.slice(0, 2), hash);
      // Assets are named after their hash, so an existing file is already the right one.
      if (!fsSync.existsSync(target)) await download(`${RESOURCES}/${hash.slice(0, 2)}/${hash}`, target, hash);
    }, (n, total) => say(`Game files ${n} of ${total}`));
  }

  const java = await installJava(root, vanilla.javaVersion.component, say);
  return { root, java, vanilla, fabric, classpath: [...libs.map((l) => path.join(libDir, l.path)), jar] };
}

/**
 * A session with no account: starts the game straight away, with no browser. The UUID matches
 * the one offline Minecraft servers give this name, so worlds and offline servers accept it.
 */
function offlineSession(name) {
  const clean = String(name || '').replace(/[^A-Za-z0-9_]/g, '').slice(0, 16) || 'Player';
  const hash = crypto.createHash('md5').update(`OfflinePlayer:${clean}`).digest();
  hash[6] = (hash[6] & 0x0f) | 0x30;
  hash[8] = (hash[8] & 0x3f) | 0x80;
  const h = hash.toString('hex');
  const uuid = `${h.slice(0, 8)}-${h.slice(8, 12)}-${h.slice(12, 16)}-${h.slice(16, 20)}-${h.slice(20)}`;
  return { offline: true, name: clean, uuid, token: '0' };
}

/** Starts the game and resolves once the process is running. No extra window is opened. */
async function start(prepared, session, options, onExit) {
  await fs.mkdir(options.gameDir, { recursive: true });
  const logFile = path.join(prepared.root, 'last-game.log');
  const log = fsSync.openSync(logFile, 'w');
  const child = spawn(prepared.java, buildArgs(prepared, session, options), {
    cwd: options.gameDir, detached: true, windowsHide: true, stdio: ['ignore', log, log],
  });
  try {
    await new Promise((ok, no) => { child.once('spawn', ok); child.once('error', no); });
  } finally {
    fsSync.closeSync(log);
  }
  child.once('exit', (code) => onExit?.(code, logFile));
  child.unref();
}

module.exports = { MC, allowed, mavenPath, libraries, buildArgs, javaPlatform, inside, prepare, start, fabricProfile, offlineSession };
