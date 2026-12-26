'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const os = require('node:os');
const path = require('node:path');
const crypto = require('node:crypto');
const mods = require('../lib/mods');
const options = require('../lib/options');
const worlds = require('../lib/worlds');
const modrinth = require('../lib/modrinth');

const tmp = () => fs.mkdtemp(path.join(os.tmpdir(), 'vp-'));

// Smallest valid zip with one stored file (CRC is not checked by the reader).
function zip(name, text) {
  const n = Buffer.from(name), d = Buffer.from(text);
  const local = Buffer.alloc(30); local.writeUInt32LE(0x04034b50); local.writeUInt32LE(d.length, 18); local.writeUInt16LE(n.length, 26);
  const cen = Buffer.alloc(46); cen.writeUInt32LE(0x02014b50); cen.writeUInt32LE(d.length, 20); cen.writeUInt16LE(n.length, 28);
  const end = Buffer.alloc(22); end.writeUInt32LE(0x06054b50); end.writeUInt16LE(1, 10); end.writeUInt32LE(30 + n.length + d.length, 16);
  return Buffer.concat([local, n, d, cen, n, end]);
}

test('mods are listed, toggled and imported safely', async () => {
  const dir = await tmp();
  const source = path.join(await tmp(), 'demo.jar');
  await fs.writeFile(source, zip('fabric.mod.json', '{"id":"demo","name":"Demo","version":"1"}'));
  await mods.importJar(dir, source);
  assert.equal((await mods.list(dir))[0].name, 'Demo');
  await mods.toggle(dir, 'demo.jar');
  assert.equal((await mods.list(dir))[0].enabled, false);
  await assert.rejects(mods.toggle(dir, '../x.jar'));
});

test('options are previewed, applied and undone', async () => {
  const dir = await tmp();
  const before = 'version:1\nrenderDistance:32\nkey_key.jump:key.keyboard.space\n';
  await fs.writeFile(path.join(dir, 'options.txt'), before);
  assert.ok((await options.preview(dir, 'Balanced')).some((c) => c.key === 'renderDistance'));
  await options.optimise(dir, 'Balanced');
  const after = await fs.readFile(path.join(dir, 'options.txt'), 'utf8');
  assert.match(after, /renderDistance:12\n/);
  assert.match(after, /key_key\.jump:key\.keyboard\.space/);
  await options.undo(dir);
  assert.equal(await fs.readFile(path.join(dir, 'options.txt'), 'utf8'), before);
});

test('worlds are backed up', async () => {
  const dir = await tmp();
  await fs.mkdir(path.join(dir, 'saves', 'My World'), { recursive: true });
  await fs.writeFile(path.join(dir, 'saves', 'My World', 'level.dat'), 'x');
  const target = await worlds.backup(dir, (await worlds.list(dir))[0].name);
  assert.equal(await fs.readFile(path.join(target, 'level.dat'), 'utf8'), 'x');
});

test('Modrinth install checks the hash', async (t) => {
  const data = Buffer.from('jar');
  let sha512 = crypto.createHash('sha512').update(data).digest('hex');
  t.mock.method(global, 'fetch', async (url) => {
    if (String(url).startsWith('https://cdn.modrinth.com')) return new Response(data);
    return Response.json([{ project_id: 'p', version_type: 'release', dependencies: [],
      files: [{ primary: true, filename: 'a.jar', url: 'https://cdn.modrinth.com/a.jar', hashes: { sha512 } }] }]);
  });
  assert.deepEqual(await modrinth.install(await tmp(), 'p', 'mod'), ['a.jar']);
  sha512 = 'bad';
  await assert.rejects(modrinth.install(await tmp(), 'p', 'mod'), /Checksum/);
});

test('game textures are empty when the game is not installed', async () => {
  const textures = require('../lib/textures');
  const dir = await require('node:fs/promises').mkdtemp(require('node:path').join(require('node:os').tmpdir(), 'vp-'));
  require('node:assert').deepStrictEqual(await textures.load(dir), {});
});
