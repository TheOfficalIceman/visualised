'use strict';
const REPO = 'TheOfficalIceman/visualised';
const ua = navigator.userAgent;
document.getElementById('os').textContent = /Android|iPhone|iPad/.test(ua) ? 'a Windows or Mac computer'
  : /Windows/.test(ua) ? 'the Windows installer (.exe)'
  : /Mac/.test(ua) ? 'the macOS .dmg (Apple Silicon and Intel)' : 'the mod (.jar)';

const el = (tag, text) => Object.assign(document.createElement(tag), { textContent: text || '' });

let latest = null;
let failed = false;
const FILES = { mod: /\.jar$/, windows: /Setup.*\.exe$/, mac: /\.dmg$/ };

/** Starts a real download from the latest release, or says why it cannot. */
async function download(kind, noticeId) {
  const notice = document.getElementById(noticeId);
  notice.textContent = 'Checking...';
  await loaded;
  const asset = latest && latest.assets.find((a) => FILES[kind].test(a.name));
  if (!asset) {
    notice.textContent = failed ? 'Could not reach GitHub. Please try again later.' : 'No public release yet. Check back soon!';
    return;
  }
  notice.textContent = `Downloading ${asset.name}`;
  location.assign(asset.browser_download_url);
}

function showSlide(id) {
  for (const slide of document.querySelectorAll('.slide')) slide.hidden = slide.id !== id;
  document.body.classList.toggle('ominous', id === 'launcher');
  document.getElementById('notice').textContent = '';
}
for (const arrow of document.querySelectorAll('.arrow')) arrow.onclick = () => showSlide(arrow.dataset.to);

const picker = document.getElementById('picker');
document.getElementById('get-mod').onclick = () => download('mod', 'notice');
document.getElementById('get-launcher').onclick = () => picker.showModal();
picker.querySelector('.close').onclick = () => picker.close();
for (const b of picker.querySelectorAll('[data-os]')) b.onclick = () => download(b.dataset.os, 'picker-notice');

const loaded = (async () => {
  const box = document.getElementById('releases');
  try {
    const res = await fetch(`https://api.github.com/repos/${REPO}/releases`);
    if (res.status !== 404 && !res.ok) throw new Error(String(res.status));
    const releases = res.ok ? (await res.json()).filter((r) => !r.draft && !r.prerelease) : [];
    latest = releases[0] || null;
    if (!releases.length) { box.replaceChildren(el('p', 'No public release yet.')); return; }
    box.replaceChildren(...releases.map((r) => {
      const card = el('div');
      card.className = 'card';
      card.append(el('h2', `${r.tag_name} · ${new Date(r.published_at).toLocaleDateString()}`));
      for (const a of r.assets) {
        const line = el('p');
        const link = el('a', a.name);
        link.href = a.browser_download_url;
        line.append(link, ` (${(a.size / 1048576).toFixed(1)} MB) ${a.digest || ''}`);
        card.append(line);
      }
      const notes = el('a', 'Release notes and source code');
      notes.href = r.html_url;
      card.append(notes);
      return card;
    }));
  } catch {
    failed = true;
    box.replaceChildren(el('p', 'Could not reach GitHub. Please try again later.'));
  }
})();
