'use strict';
const fs = require('node:fs/promises');
const path = require('node:path');
const crypto = require('node:crypto');
const { safeName } = require('./mods');

const API = 'https://api.modrinth.com/v2';
const MC = '1.21.11';
const HEADERS = { 'User-Agent': 'TheOfficalIceman/visualised/0.1.0' };
const FOLDERS = { mod: 'mods', resourcepack: 'resourcepacks', shader: 'shaderpacks' };

async function get(url) {
  const res = await fetch(url, { headers: HEADERS, signal: AbortSignal.timeout(60000) });
  if (!res.ok) throw new Error(`Modrinth returned ${res.status}`);
  return res;
}

async function search(query, type) {
  if (!FOLDERS[type]) throw new Error('Unknown project type');
  const facets = [[`project_type:${type}`], [`versions:${MC}`]];
  if (type === 'mod') facets.push(['categories:fabric']);
  const params = new URLSearchParams({ query, limit: '20', facets: JSON.stringify(facets) });
  return (await (await get(`${API}/search?${params}`)).json()).hits;
}

/** Downloads the newest compatible version and its required dependencies. */
async function install(gameDir, project, type, done = new Set(), versionId = null) {
  if (!FOLDERS[type]) throw new Error('Unknown project type');
  if (done.has(project)) return [];
  done.add(project);

  let version;
  if (versionId) {
    version = await (await get(`${API}/version/${encodeURIComponent(versionId)}`)).json();
  } else {
    const params = new URLSearchParams({ game_versions: JSON.stringify([MC]) });
    if (type === 'mod') params.set('loaders', '["fabric"]');
    const versions = await (await get(`${API}/project/${encodeURIComponent(project)}/version?${params}`)).json();
    version = versions.find((v) => v.version_type === 'release') || versions[0];
  }
  if (!version) throw new Error(`No ${MC} version of ${project}`);
  done.add(version.project_id);

  const installed = [];
  for (const dep of version.dependencies || []) {
    if (dep.dependency_type === 'required' && dep.project_id) {
      installed.push(...await install(gameDir, dep.project_id, 'mod', done, dep.version_id));
    }
  }

  const file = version.files.find((f) => f.primary) || version.files[0];
  const name = safeName(file.filename);
  if (!/\.(jar|zip)$/i.test(name)) throw new Error('Unexpected file type');
  if (new URL(file.url).origin !== 'https://cdn.modrinth.com') throw new Error('Unexpected download host');
  const dir = path.join(gameDir, FOLDERS[type]);
  await fs.mkdir(dir, { recursive: true });
  const target = path.join(dir, name);
  if (await fs.stat(target).catch(() => null)) return installed;

  const data = Buffer.from(await (await get(file.url)).arrayBuffer());
  if (crypto.createHash('sha512').update(data).digest('hex') !== file.hashes.sha512) {
    throw new Error(`Checksum mismatch for ${name}`);
  }
  await fs.writeFile(`${target}.part`, data);
  await fs.rename(`${target}.part`, target);
  return [...installed, name];
}
module.exports = { search, install };
