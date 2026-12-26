'use strict';
const view = document.getElementById('view');
const status = document.getElementById('status');

function el(tag, props = {}, ...children) {
  const node = Object.assign(document.createElement(tag), props);
  node.append(...children);
  return node;
}
const say = (text) => {
  status.textContent = text;
  clearTimeout(say.timer);
  say.timer = setTimeout(() => { status.textContent = ''; }, 6000);
};
function button(label, action) {
  const b = el('button', { type: 'button', textContent: label });
  b.onclick = async () => {
    b.disabled = true;
    try { await action(); } catch (e) { say(e.message.replace(/^Error invoking remote method '\w+': (Error: )?/, '')); }
    b.disabled = false;
  };
  return b;
}
const div = (className, ...children) => el('div', { className }, ...children);
const tile = (title, url) => url
  ? el('img', { src: url, alt: '', loading: 'lazy' })
  : div('tile', title.slice(0, 1).toUpperCase());
const card = (title, detail, action, icon) => div('card', tile(title, icon),
  div('info', el('b', { textContent: title }), el('small', { textContent: detail })), ...(action ? [action] : []));
const stat = (label, value) => div('stat', el('small', { textContent: label }), el('b', { textContent: value, title: value }));
const row = (...children) => div('row', ...children);
const sub = (text) => el('p', { className: 'sub', textContent: text });
const primary = (label, action) => Object.assign(button(label, action), { className: 'primary' });

function installer(project, type, title) {
  return button('Install', async () => {
    say(`Installing ${title}...`);
    const files = await window.api.install(project, type);
    say(files.length ? `Installed ${files.join(', ')}` : `${title} is already installed`);
  });
}

const PRESET_TEXT = {
  'Maximum FPS': 'Short view distance, minimal particles, no clouds or shadows.',
  'Balanced': 'Smooth and clear for most computers.',
  'Potato PC': 'The lightest settings, for weak hardware.',
  'Visual Quality': 'Long view distance with everything on.',
};

const pages = {
  async Home(out) {
    const i = await window.api.info();
    const vault = button('', async () => {
      for (const slug of ['fabric-api', 'sodium', 'lithium', 'ferrite-core', 'immediatelyfast', 'entityculling']) {
        say(`Installing ${slug}...`);
        await window.api.install(slug, 'mod');
      }
      say('Performance pack is installed');
      show('Home');
    });
    vault.className = 'vault';
    vault.append(el('img', { src: picture('vault', 'vault.png'), alt: '' }), el('span', { textContent: 'Install performance pack' }));
    out.append(
      div('home', div('', el('h2', { textContent: 'Ready your loadout' }),
        el('p', { textContent: 'Open the vault to add the 1.21.11 performance mods. Start the game from the official Minecraft Launcher.' })), vault),
      div('stats', stat('Installed mods', String(i.mods)), stat('Processor', i.cpu), stat('Threads', String(i.cores)),
        stat('Memory', `${i.ramGb} GB`), stat('System', i.system)),
      el('h3', { textContent: 'Game folder' }),
      card(i.gameDir, 'Mods, packs and worlds are read from here.', button('Change', async () => { await window.api.chooseDir(); show('Home'); })),
    );
  },
  async Browse(out) {
    const input = el('input', { placeholder: 'Search mods, packs and shaders' });
    const type = el('select', {}, ...[['mod', 'Mods'], ['resourcepack', 'Resource packs'], ['shader', 'Shaders']]
      .map(([value, textContent]) => el('option', { value, textContent })));
    const results = div('grid');
    const search = async () => {
      const chosen = type.value;
      results.replaceChildren(el('p', { textContent: 'Loading...' }));
      try {
        const hits = await window.api.search(input.value, chosen);
        results.replaceChildren(...hits.map((h) => card(h.title, `${h.author} · ${h.description}`,
          installer(h.project_id, chosen, h.title), h.icon_url)));
        if (!hits.length) results.replaceChildren(el('p', { textContent: 'Nothing found' }));
      } catch (e) {
        results.replaceChildren(el('p', { textContent: 'Could not reach Modrinth. Check your connection.' }));
      }
    };
    input.onkeydown = (e) => { if (e.key === 'Enter') search(); };
    type.onchange = search;
    out.append(sub('From Modrinth, filtered to 1.21.11.'), row(input, type, primary('Search', search)), results);
    search();
  },
  async Mods(out) {
    const list = await window.api.listMods();
    out.append(sub('Turning a mod off renames it. Nothing is deleted.'), row(
      primary('Import JAR', async () => { await window.api.importMod(); show('Mods'); }),
      button('Open mods folder', () => window.api.openModsFolder()),
    ));
    out.append(div('grid', ...list.map((m) => {
      const toggle = button('', async () => { await window.api.toggleMod(m.file); show('Mods'); });
      toggle.className = m.enabled ? 'switch on' : 'switch';
      toggle.setAttribute('aria-label', `${m.enabled ? 'Disable' : 'Enable'} ${m.name}`);
      toggle.append(el('i'));
      return card(`${m.name} ${m.version}`, m.fabric ? m.description || m.file : 'Not recognised as a Fabric mod', toggle);
    })));
    if (!list.length) out.append(sub('No mods yet. Try Browse.'));
  },
  async Performance(out) {
    const i = await window.api.info();
    const plan = div('grid');
    const actions = row();
    const cards = i.presets.map((name) => {
      const c = div('card preset', el('b', { textContent: name }), el('small', { className: 'sub', textContent: PRESET_TEXT[name] || '' }));
      c.append(button('Preview', async () => {
        const changes = await window.api.preview(name);
        cards.forEach((x) => x.classList.toggle('chosen', x === c));
        plan.replaceChildren(...changes.map((x) => stat(x.key, `${x.from} → ${x.to}`)));
        actions.replaceChildren(...(changes.length ? [primary(`Apply ${name}`, async () => {
          await window.api.optimise(name); plan.replaceChildren(); actions.replaceChildren(); say(`${name} applied. A backup was saved.`);
        })] : []));
        if (!changes.length) say('Settings already match this preset.');
      }));
      return c;
    });
    out.append(sub('Close Minecraft first. You see every change before it is applied.'), div('grid', ...cards),
      el('h3', { textContent: 'Changes' }), actions, plan,
      row(button('Undo last change', async () => { await window.api.undo(); say('Previous settings restored.'); })));
  },
  async Worlds(out) {
    const list = await window.api.listWorlds();
    out.append(sub('Back up a world before big changes. Keep Minecraft closed while copying.'),
      div('grid', ...list.map((w) => card(w.name, `Last saved ${new Date(w.lastPlayed).toLocaleString()}`,
        button('Back up', async () => { say('Copying...'); say(`Saved to ${await window.api.backupWorld(w.name)}`); })))));
    if (!list.length) out.append(sub('No worlds in this game folder yet.'));
  },
  async Style(out) {
    const choice = (label, key, options) => {
      const buttons = options.map((option) => {
        const b = button(option, () => { setLook(key, option); show('Style'); });
        b.setAttribute('aria-pressed', look[key] === option);
        return b;
      });
      return div('setting', el('b', { textContent: label }), div('choices', ...buttons));
    };
    const slider = (label, key, min, max, unit) => {
      const value = el('span', { textContent: `${look[key]}${unit}` });
      const input = el('input', { type: 'range', min, max, value: look[key] });
      input.setAttribute('aria-label', label);
      input.oninput = () => { setLook(key, Number(input.value)); value.textContent = `${input.value}${unit}`; };
      return div('setting', el('b', { textContent: label }), div('choices', input, value));
    };
    const toggle = (label, key, after) => {
      const b = button('', async () => { setLook(key, !look[key]); if (after) await after(); show('Style'); });
      b.className = look[key] ? 'switch on' : 'switch';
      b.setAttribute('aria-label', label);
      b.setAttribute('aria-pressed', look[key]);
      return div('setting', el('b', { textContent: label }), div('choices', b));
    };
    const file = el('input', { type: 'file', accept: 'image/*', hidden: true });
    file.onchange = async () => {
      try {
        const url = URL.createObjectURL(file.files[0]);
        // Shrink it so it fits in local storage. createImageBitmap needs no extra permission.
        const bitmap = await createImageBitmap(file.files[0]);
        URL.revokeObjectURL(url);
        const scale = Math.min(1, 1600 / bitmap.width);
        const canvas = el('canvas', { width: Math.round(bitmap.width * scale), height: Math.round(bitmap.height * scale) });
        canvas.getContext('2d').drawImage(bitmap, 0, 0, canvas.width, canvas.height);
        setLook('picture', canvas.toDataURL('image/jpeg', 0.82));
        setLook('background', 'My picture');
        show('Style');
      } catch {
        say('That file is not a picture the launcher can read.');
      }
    };
    out.append(
      choice('Theme', 'theme', Object.keys(THEMES)),
      choice('Background', 'background', ['Chamber', 'World', 'Plain', 'My picture']),
      row(button('Choose my picture', () => file.click()), file),
      slider('Background dimming', 'dim', 40, 100, '%'),
      slider('Interface size', 'size', 80, 130, '%'),
      choice('Hotbar position', 'hotbar', ['Bottom', 'Left', 'Top']),
      choice('Panels', 'panels', ['Solid', 'Glass']),
      toggle('Animations', 'motion'),
      toggle('Block pictures from my installed game', 'gameTextures', refreshPictures),
      row(button('Reset to default', async () => {
        Object.keys(DEFAULTS).forEach((key) => setLook(key, DEFAULTS[key]));
        await refreshPictures();
        show('Style');
      })),
    );
  },
  async Discord(out) {
    out.append(div('invite', el('h2', { textContent: 'Join our Discord' }), el('p', { textContent: 'Help, updates and feedback for Visualised PvP.' }),
      primary('Join Our Discord', () => window.api.discord())));
  },
};

// Hotbar slot pictures.
const ICONS = { Home: 'grass', Browse: 'bulb', Mods: 'copper', Performance: 'red', Worlds: 'log', Style: 'bulb', Discord: 'soul' };
let made = {};
const picture = (key, fallback) => made[key] || fallback;

async function show(name) {
  [...document.getElementById('tabs').children].forEach((b) => b.classList.toggle('active', b.dataset.page === name));
  const out = el('div');
  if (name !== 'Home' && name !== 'Discord') out.append(el('h2', { textContent: name }));
  view.replaceChildren(out);
  try { await pages[name](out); } catch (e) { say(e.message); }
}
document.getElementById('tabs').append(...Object.keys(pages).map((n) => {
  const b = el('button', { type: 'button', title: `Press ${Object.keys(pages).indexOf(n) + 1}` },
    el('img', { src: `ic_${ICONS[n]}.png`, alt: '', className: 'icon' }), el('span', { textContent: n }));
  b.dataset.page = n;
  b.onclick = () => show(n);
  return b;
}));

async function refreshPictures() {
  made = await gameIcons();
  for (const b of document.getElementById('tabs').children) {
    const key = ICONS[b.dataset.page];
    b.querySelector('img').src = picture(b.dataset.page === 'Style' ? 'style' : key, `ic_${key}.png`);
  }
}
// Number keys pick a slot, as in the game.
addEventListener('keydown', (e) => {
  if (e.ctrlKey || e.metaKey || e.altKey || /INPUT|SELECT|TEXTAREA/.test(e.target.tagName)) return;
  const slot = document.getElementById('tabs').children[Number(e.key) - 1];
  if (slot) slot.click();
});
show('Home');
refreshPictures().then(() => { if (made.vault && document.querySelector('.vault img')) document.querySelector('.vault img').src = made.vault; });
