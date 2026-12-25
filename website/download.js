'use strict';
const REPO = 'TheOfficalIceman/visualised';
const ua = navigator.userAgent;
document.getElementById('os').textContent = /Android|iPhone|iPad/.test(ua) ? 'a Windows or Mac computer'
  : /Windows/.test(ua) ? 'the Windows installer (.exe)'
  : /Mac/.test(ua) ? 'the macOS .dmg (Apple Silicon and Intel)' : 'the mod (.jar)';

const el = (tag, text) => Object.assign(document.createElement(tag), { textContent: text || '' });

(async () => {
  const box = document.getElementById('releases');
  try {
    const res = await fetch(`https://api.github.com/repos/${REPO}/releases`);
    if (res.status !== 404 && !res.ok) throw new Error(String(res.status));
    const releases = res.ok ? (await res.json()).filter((r) => !r.draft && !r.prerelease) : [];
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
    box.replaceChildren(el('p', 'Could not reach GitHub. Please try again later.'));
  }
})();
