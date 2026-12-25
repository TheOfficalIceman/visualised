'use strict';
// Walk towards the sign you clicked before the next page loads.
for (const link of document.querySelectorAll('a.enter')) {
  link.addEventListener('click', (e) => {
    if (e.ctrlKey || e.metaKey || e.shiftKey || matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    e.preventDefault();
    const box = link.getBoundingClientRect();
    document.body.style.transformOrigin = `${box.left + box.width / 2 + scrollX}px ${box.top + scrollY}px`;
    document.body.classList.add('leaving');
    setTimeout(() => location.assign(link.href), 450);
  });
}
window.addEventListener('pageshow', () => document.body.classList.remove('leaving'));
