'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const os = require('node:os');
const path = require('node:path');
const game = require('../lib/game');
const client = require('../lib/client');
const auth = require('../lib/auth');

const vanilla = {
  assetIndex: { id: '29' },
  libraries: [
    { name: 'a:b:1', downloads: { artifact: { path: 'a/b/1/b-1.jar', url: 'https://libraries.minecraft.net/a', sha1: 'x' } } },
    { name: 'org.ow2.asm:asm:1', downloads: { artifact: { path: 'old', url: 'u', sha1: 'x' } } },
    { name: 'a:mac:1', rules: [{ action: 'allow', os: { name: 'osx' } }], downloads: { artifact: { path: 'm', url: 'u', sha1: 'x' } } },
  ],
  arguments: {
    jvm: [{ rules: [{ action: 'allow', os: { name: 'osx' } }], value: ['-XstartOnFirstThread'] }, '-cp', '${classpath}'],
    game: ['--username', '${auth_player_name}', { rules: [{ action: 'allow', features: { is_demo_user: true } }], value: '--demo' }],
  },
};
const fabric = { id: 'fabric-x', mainClass: 'Knot', libraries: [{ name: 'org.ow2.asm:asm:2', url: 'https://maven.fabricmc.net/' }], arguments: { jvm: [], game: [] } };

test('Fabric libraries replace Mojang copies and OS rules apply', () => {
  const list = game.libraries(vanilla, fabric, 'win32', 'x64').map((l) => l.path);
  assert.deepEqual(list, ['org/ow2/asm/asm/2/asm-2.jar', 'a/b/1/b-1.jar']);
  assert.ok(game.libraries(vanilla, fabric, 'darwin', 'arm64').some((l) => l.path === 'm'));
});

test('launch arguments are filled in and never include demo mode', () => {
  const prepared = { vanilla, fabric, root: '/r', classpath: ['x.jar', 'y.jar'] };
  const args = game.buildArgs(prepared, { name: 'Steve', uuid: 'u', token: 't' }, { gameDir: '/g', memoryGb: 4, platform: 'win32', arch: 'x64' });
  assert.deepEqual(args, ['-Xmx4G', '-cp', 'x.jar;y.jar', 'Knot', '--username', 'Steve']);
});

test('offline play starts with a fixed name and offline UUID', () => {
  const session = game.offlineSession('Steve');
  assert.equal(session.offline, true);
  assert.equal(session.name, 'Steve');
  assert.equal(session.uuid, '5627dd98-e6be-3c21-b8a8-e92344183641');
  assert.equal(session.token, '0');
  assert.equal(game.offlineSession('bad name!').name, 'badname');
  assert.equal(game.offlineSession('').name, 'Player');
});

test('downloads cannot escape their folder', () => {
  assert.throws(() => game.inside('/r/libraries', '../../etc/passwd'));
  assert.equal(game.mavenPath('net.fabricmc:fabric-loader:0.18.2'), 'net/fabricmc/fabric-loader/0.18.2/fabric-loader-0.18.2.jar');
});

test('installing the client replaces only our own old jar', async () => {
  const dir = await fs.mkdtemp(path.join(os.tmpdir(), 'vp-'));
  const bundled = path.join(dir, 'bundled');
  await fs.mkdir(bundled);
  await fs.mkdir(path.join(dir, 'mods'));
  await fs.writeFile(path.join(bundled, 'visualised-pvp-1.21.11-0.6.0.jar'), 'new');
  await fs.writeFile(path.join(dir, 'mods', 'visualised-pvp-1.21.11-0.5.0.jar'), 'old');
  await fs.writeFile(path.join(dir, 'mods', 'someone-else.jar'), 'keep');
  // Fabric API counts as present, so nothing is downloaded.
  const mods = require('../lib/mods');
  const list = mods.list;
  mods.list = async () => [{ name: 'Fabric API' }];
  try { await client.installClient(dir, bundled); } finally { mods.list = list; }
  assert.deepEqual((await fs.readdir(path.join(dir, 'mods'))).sort(), ['someone-else.jar', 'visualised-pvp-1.21.11-0.6.0.jar']);
});

test('the official launcher profile is added with a backup', async () => {
  const dir = await fs.mkdtemp(path.join(os.tmpdir(), 'vp-'));
  const before = '{"profiles":{"mine":{"name":"Mine"}}}';
  await fs.writeFile(path.join(dir, 'launcher_profiles.json'), before);
  await client.addProfile(dir, fabric);
  const after = JSON.parse(await fs.readFile(path.join(dir, 'launcher_profiles.json'), 'utf8'));
  assert.equal(after.profiles.mine.name, 'Mine');
  assert.equal(after.profiles['visualised-pvp'].lastVersionId, 'fabric-x');
  assert.equal(await fs.readFile(path.join(dir, 'launcher_profiles.json.visualised-backup'), 'utf8'), before);
});

test('an account without the game is refused', async (t) => {
  t.mock.method(global, 'fetch', async (url) => {
    if (String(url).endsWith('/minecraft/profile')) return Response.json({}, { status: 404 });
    return Response.json({ Token: 't', DisplayClaims: { xui: [{ uhs: 'h' }] }, access_token: 'a' });
  });
  await assert.rejects(auth.minecraft('ms'), /does not own/);
});
