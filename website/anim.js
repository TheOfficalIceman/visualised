'use strict';
// Reveals sections and cards as they scroll into view. Nothing is hidden when motion is off.
(() => {
  if (matchMedia('(prefers-reduced-motion: reduce)').matches || !('IntersectionObserver' in window)) return;
  const targets = [...document.querySelectorAll('.band, .stage, .book, .files, .shelf > *, .gallery > *')];
  if (!targets.length) return;
  document.documentElement.classList.add('anim');
  const watcher = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue;
      entry.target.classList.add('in');
      watcher.unobserve(entry.target);
    }
  }, { rootMargin: '0px 0px -6% 0px', threshold: 0.08 });
  targets.forEach((node, i) => {
    node.classList.add('reveal');
    node.style.setProperty('--delay', `${(i % 6) * 70}ms`);
    watcher.observe(node);
  });
})();
