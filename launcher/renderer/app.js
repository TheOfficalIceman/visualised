'use strict';
const view = document.getElementById('view');
const status = document.getElementById('status');

function el(tag, props = {}, ...children) {
  const node = Object.assign(document.createElement(tag), props);
  node.append(...children);
  return node;
}
const say = (text) => { status.textContent = text; };
function button(label, action) {
  const b = el('button', { type: 'button', textContent: label });
  b.onclick = async () => {
    b.disabled = true;
    try { await action(); } catch (e) { say(e.message.replace(/^Error invoking remote method '\w+': (Error: )?/, '')); }
    b.disabled = false;
  };
  return b;
}
const card = (title, detail, ...actions) =>
  el('div', { className: 'card' }, el('div', {}, el('div', { textContent: title }), el('small', { textContent: detail })), el('div', {}, ...actions));
const row = (...children) => el('div', { className: 'row' }, ...children);

const pages = {
  async Dashboard(out) {
    const i = await window.api.info();
    out.append(
      card('Minecraft 1.21.11 (Fabric)', `Game folder: ${i.gameDir}`, button('Change', async () => { await window.api.chooseDir(); show('Dashboard'); })),
      card('Installed mods', String(i.mods)),
      card('Processor', `${i.cpu}, ${i.cores} threads`),
      card('Memory', `${i.ramGb} GB`),
      card('System', i.system),
      el('p', {}, el('small', { textContent: 'To play, start the Fabric 1.21.11 profile in the official Minecraft Launcher.' })),
    );
  },
  async Modrinth(out) {
    const input = el('input', { placeholder: 'Search Modrinth' });
    const type = el('select', {}, ...[['mod', 'Mods'], ['resourcepack', 'Resource packs'], ['shader', 'Shaders']]
      .map(([value, textContent]) => el('option', { value, textContent })));
    const results = el('div');
    const run = button('Search', async () => {
      const chosen = type.value;
      say('Searching...');
      const hits = await window.api.search(input.value, chosen);
      results.replaceChildren(...hits.map((h) => card(h.title, `${h.author} · ${h.description}`,
        button('Install', async () => {
          say(`Installing ${h.title}...`);
          const files = await window.api.install(h.project_id, chosen);
          say(files.length ? `Installed ${files.join(', ')}` : 'Already installed');
        }))));
      say(hits.length ? 'Results from Modrinth' : 'Nothing found');
    });
    input.onkeydown = (e) => { if (e.key === 'Enter') run.click(); };
    out.append(row(input, type, run), results);
  },
  async Mods(out) {
    const list = await window.api.listMods();
    out.append(row(
      button('Import JAR', async () => { await window.api.importMod(); show('Mods'); }),
      button('Open mods folder', () => window.api.openModsFolder()),
    ));
    out.append(...list.map((m) => card(`${m.name} ${m.version}`,
      `${m.enabled ? 'Enabled' : 'Disabled'} · ${m.fabric ? m.description || m.file : 'Not recognised as a Fabric mod'}`,
      button(m.enabled ? 'Disable' : 'Enable', async () => { await window.api.toggleMod(m.file); show('Mods'); }))));
    if (!list.length) out.append(el('p', { textContent: 'No mods in this game folder yet.' }));
  },
  async 'FPS Optimizer'(out) {
    const i = await window.api.info();
    const plan = el('div');
    out.append(el('p', { textContent: 'Close Minecraft first. You see every change before it is applied.' }));
    out.append(row(...i.presets.map((name) => button(name, async () => {
      const changes = await window.api.preview(name);
      plan.replaceChildren(...changes.map((c) => card(c.key, `${c.from} → ${c.to}`)));
      if (changes.length) plan.append(button(`Apply ${name}`, async () => {
        await window.api.optimise(name); plan.replaceChildren(); say(`${name} applied. A backup was saved.`);
      }));
      else say('Settings already match this preset.');
    })), button('Undo last change', async () => { await window.api.undo(); say('Previous settings restored.'); })), plan);
    out.append(el('h3', { textContent: 'Performance mods' }));
    for (const slug of ['fabric-api', 'sodium', 'lithium', 'ferrite-core', 'immediatelyfast', 'entityculling']) {
      out.append(card(slug, 'From Modrinth, with required dependencies', button('Install', async () => {
        say(`Installing ${slug}...`);
        const files = await window.api.install(slug, 'mod');
        say(files.length ? `Installed ${files.join(', ')}` : 'Already installed');
      })));
    }
  },
  async Worlds(out) {
    const list = await window.api.listWorlds();
    out.append(...list.map((w) => card(w.name, `Last saved ${new Date(w.lastPlayed).toLocaleString()}`,
      button('Back up', async () => { say('Copying... keep Minecraft closed.'); say(`Saved to ${await window.api.backupWorld(w.name)}`); }))));
    if (!list.length) out.append(el('p', { textContent: 'No worlds in this game folder yet.' }));
  },
  async Discord(out) {
    out.append(el('p', { textContent: 'JOIN OUR DISCORD: help, updates and feedback for Visualised PvP.' }),
      button('Join Our Discord', () => window.api.discord()));
  },
};

async function show(name) {
  say('');
  for (const b of document.getElementById('tabs').children) b.classList.toggle('active', b.textContent === name);
  const out = el('div', {}, el('h2', { textContent: name }));
  view.replaceChildren(out);
  try { await pages[name](out); } catch (e) { say(e.message); }
}
document.getElementById('tabs').append(...Object.keys(pages).map((n) => {
  const b = el('button', { type: 'button', textContent: n });
  b.onclick = () => show(n);
  return b;
}));
show('Dashboard');
