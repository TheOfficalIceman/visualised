'use strict';
// CI check: fetches everything the launcher needs except game sounds and textures, then runs that Java.
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { execFileSync } = require('node:child_process');
const game = require('./lib/game');

(async () => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'vp-smoke-'));
  const prepared = await game.prepare(root, () => {}, { assets: false });
  execFileSync(prepared.java.replace(/javaw\.exe$/, 'java.exe'), ['-version'], { stdio: 'inherit' });
  const missing = prepared.classpath.filter((f) => !fs.existsSync(f));
  if (missing.length) throw new Error(`Missing: ${missing.join(', ')}`);
  const args = game.buildArgs(prepared, { name: 'x', uuid: 'x', token: 'x' }, { gameDir: root });
  const unfilled = args.filter((a) => a.includes('${'));
  if (unfilled.length) throw new Error(`Unfilled arguments: ${unfilled.join(' ')}`);
  console.log(`OK: ${prepared.fabric.id}, ${prepared.classpath.length} classpath entries, ${args.length} arguments`);
})().catch((e) => { console.error(e); process.exit(1); });
