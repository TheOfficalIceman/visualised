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
    const [i, me] = await Promise.all([window.api.info(), window.api.account()]);
    const play = button('', async () => {
      progress.textContent = 'Starting...';
      const result = await window.api.play();
      if (result.started) progress.textContent = result.offline
        ? 'Minecraft is starting offline. The first window can take a minute.'
        : 'Minecraft is starting. The first window can take a minute.';
    });
    play.id = 'play';
    play.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 5.5v13l11-6.5z"/></svg>';
    play.append(el('span', {}, el('b', { textContent: 'Play' }), el('small', { textContent: 'Minecraft 1.21.11 with Visualised PvP' })));
    const progress = el('p', { id: 'progress', role: 'status' });
    progress.textContent = me.name
      ? `Signed in as ${me.name}. Online servers are available.`
      : me.canSignIn ? 'Play starts Minecraft directly. Sign in to join online servers.' : 'Play starts Minecraft directly.';
    const quick = (title, detail, key, action) => {
      const b = button('', action);
      b.className = 'quick';
      b.append(el('img', { src: picture(key, `ic_${key}.png`), alt: '' }), el('b', { textContent: title }), el('small', { textContent: detail }));
      return b;
    };
    out.append(
      div('hero', el('img', { src: 'logo.png', alt: '' }), el('h2', { textContent: 'Visualised PvP' }),
        el('p', { textContent: 'Your PvP experience, your way.' }), play, progress),
      div('quicks',
        quick('Performance pack', 'Sodium, Lithium and more', 'bulb', async () => {
          for (const slug of ['fabric-api', 'sodium', 'lithium', 'ferrite-core', 'immediatelyfast', 'entityculling']) {
            say(`Installing ${slug}...`);
            await window.api.install(slug, 'mod');
          }
          say('Performance pack is installed');
          show('Home');
        }),
        quick(`${i.mods} mods`, 'Switch them on or off', 'copper', () => show('Mods')),
        quick('Get more', 'Mods, packs, shaders', 'grass', () => show('Browse'))),
      div('stats', stat('Processor', i.cpu), stat('Threads', String(i.cores)), stat('Memory', `${i.ramGb} GB`), stat('System', i.system)),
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
      b.append(el('i'));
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
      choice('Menu position', 'menu', ['Left', 'Top', 'Bottom']),
      slider('Roundness', 'corners', 0, 24, 'px'),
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
  async Settings(out) {
    const [i, me] = await Promise.all([window.api.info(), window.api.account()]);
    const memory = el('input', { type: 'number', min: 2, max: Math.max(2, Math.min(16, i.ramGb - 2)), value: me.memoryGb });
    memory.setAttribute('aria-label', 'Memory in GB');
    const username = el('input', { value: me.username, placeholder: 'Player' });
    username.setAttribute('aria-label', 'Player name for offline play');
    const id = el('input', { value: me.clientId, placeholder: me.canSignIn ? 'Built in' : '00000000-0000-0000-0000-000000000000' });
    id.setAttribute('aria-label', 'Microsoft app client ID');
    out.append(
      el('h3', { textContent: 'Game folder' }),
      card(i.gameDir, 'Mods, packs and worlds are read from here.', button('Change', async () => { await window.api.chooseDir(); show('Settings'); })),
      el('h3', { textContent: 'Launching' }),
      div('setting', el('b', { textContent: 'Memory for the game (GB)' }), div('choices', memory)),
      div('setting', el('b', { textContent: 'Player name for offline play' }), div('choices', username)),
      div('setting', el('b', { textContent: 'Microsoft app client ID' }), div('choices', id)),
      sub('Play starts Minecraft directly and opens nothing else. Without sign-in it uses your player name. Sign in with a Microsoft account that owns Minecraft: Java Edition to join online servers. A web browser opens once for the sign-in; the game still starts from Play.'),
      row(primary('Save', async () => { await window.api.saveLaunchSettings(id.value, memory.value, username.value); say('Saved'); await refreshAccount(); }),
        button(me.name ? `Sign out (${me.name})` : 'Sign in with Microsoft', async () => {
          if (me.name) { await window.api.signOut(); say('Signed out'); await refreshAccount(); show('Settings'); }
          else { await signIn(); show('Settings'); }
        })),
    );
  },
  async Discord(out) {
    out.append(div('invite', el('h2', { textContent: 'Join our Discord' }), el('p', { textContent: 'Help, updates and feedback for Visualised PvP.' }),
      primary('Join Our Discord', () => window.api.discord())));
  },
};

// Line icons for the menu.
const ICONS = {
  Home: 'M4 11.5 12 5l8 6.5V19a1 1 0 0 1-1 1h-4v-5H9v5H5a1 1 0 0 1-1-1z',
  Browse: 'M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14zm5 12 4 4',
  Mods: 'M12 3 4 7.5v9L12 21l8-4.5v-9zm-8 4.5 8 4.5 8-4.5M12 12v9',
  Performance: 'M13 3 5 13.5h5L9 21l9-11h-5.5z',
  Worlds: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18zm-9 9h18M12 3c3 3.500 3 14.500 0 18-3-3.500-3-14.500 0-18z',
  Style: 'M12 3a9 9 0 1 0 0 18c2 0 2-1.500 1.500-2.500-.5-1.200.2-2.500 1.700-2.500H18a3 3 0 0 0 3-3c0-5.500-4-10-9-10zM7.500 12h.01M10 7.500h.01M15 8h.01',
  Settings: 'M4 7h10m4 0h2M4 17h4m4 0h8M16 4.500v5M10 14.500v5',
  Discord: 'M4 5h16v11H10l-6 4zM9 10.500h.01M15 10.500h.01',
};
// Block pictures for the home cards: the player's own game textures when found, our art when not.
let made = {};
const picture = (key, fallback) => made[key] || fallback;

async function show(name) {
  [...document.getElementById('tabs').children].forEach((b) => b.classList.toggle('active', b.dataset.page === name));
  const out = el('div');
  if (name !== 'Home' && name !== 'Discord') out.append(el('h2', { textContent: name }));
  view.replaceChildren(out);
  try { await pages[name](out); } catch (e) { say(e.message); }
}
document.getElementById('tabs').append(...Object.keys(pages).map((n, index) => {
  const b = el('button', { type: 'button', title: `Press ${index + 1}` });
  b.innerHTML = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="${ICONS[n]}"/></svg>`;
  b.append(el('span', { textContent: n }));
  b.dataset.page = n;
  b.onclick = () => show(n);
  return b;
}));

async function refreshAccount() {
  const me = await window.api.account();
  document.getElementById('who').textContent = me.name || 'Not signed in';
  document.getElementById('who-sub').textContent = me.name ? 'Click to sign out' : me.canSignIn ? 'Click to sign in' : 'Sign-in not set up';
  document.getElementById('avatar').textContent = (me.name || '?').slice(0, 1).toUpperCase();
}
async function signIn() {
  const { code } = await window.api.signIn();
  status.textContent = `Enter the code ${code} at microsoft.com/link, in the browser that just opened.`;
  clearTimeout(say.timer);
  const name = await window.api.finishSignIn();
  say(`Signed in as ${name}`);
  await refreshAccount();
}
document.getElementById('account').onclick = async () => {
  try {
    const me = await window.api.account();
    if (me.name) { await window.api.signOut(); await refreshAccount(); }
    else if (me.canSignIn) await signIn();
    else show('Settings');
  } catch (e) { say(e.message.replace(/^Error invoking remote method '\w+': (Error: )?/, '')); }
};
window.api.onProgress((text) => {
  const line = document.getElementById('progress');
  if (line) line.textContent = text;
  else say(text);
});

async function refreshPictures() {
  made = await gameIcons();
}
// Number keys pick a slot, as in the game.
addEventListener('keydown', (e) => {
  if (e.ctrlKey || e.metaKey || e.altKey || /INPUT|SELECT|TEXTAREA/.test(e.target.tagName)) return;
  const slot = document.getElementById('tabs').children[Number(e.key) - 1];
  if (slot) slot.click();
});
refreshAccount().catch(() => {});
refreshPictures().finally(() => show('Home'));
