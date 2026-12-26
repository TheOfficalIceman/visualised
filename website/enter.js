'use strict';
// Walk towards the sign you clicked before the next page loads.
for (const link of document.querySelectorAll('a.enter')) {
  link.addEventListener('click', (e) => {
    if (e.ctrlKey || e.metaKey || e.shiftKey || matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    e.preventDefault();
    // From the home screen, Download flies the camera into the chamber entrance.
    const fly = link.pathname.endsWith('download.html') && document.body.classList.contains('home') && document.getElementById('gl');
    if (fly) dispatchEvent(new Event('fly'));
    document.body.classList.add(fly ? 'flying' : 'leaving');
    setTimeout(() => location.assign(link.href), fly ? 1300 : 350);
  });
}
window.addEventListener('pageshow', () => document.body.classList.remove('leaving', 'flying'));

// Number keys pick a hotbar slot, as in the game.
addEventListener('keydown', (e) => {
  if (e.ctrlKey || e.metaKey || e.altKey || /INPUT|TEXTAREA|SELECT/.test(e.target.tagName) || document.querySelector('dialog[open]')) return;
  const slot = document.querySelector(`.hotbar a[data-key="${e.key}"]`);
  if (slot && !slot.hasAttribute('aria-current')) slot.click();
});
