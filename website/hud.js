'use strict';
// The HUD preview on the home page: bulbs show and hide modules, which can be dragged.
const demo = document.querySelector('.demo');
const screen = demo.querySelector('.screen');

for (const bulb of demo.querySelectorAll('.switch')) {
  bulb.addEventListener('click', () => {
    const on = bulb.getAttribute('aria-pressed') !== 'true';
    bulb.setAttribute('aria-pressed', on);
    screen.querySelector(`[data-hud="${bulb.dataset.for}"]`).hidden = !on;
  });
}

for (const box of screen.querySelectorAll('.hud')) {
  box.addEventListener('pointerdown', (e) => {
    const grabX = e.clientX - box.offsetLeft;
    const grabY = e.clientY - box.offsetTop;
    box.setPointerCapture(e.pointerId);
    box.onpointermove = (m) => {
      const x = Math.max(0, Math.min(screen.clientWidth - box.offsetWidth, m.clientX - grabX));
      const y = Math.max(0, Math.min(screen.clientHeight - box.offsetHeight, m.clientY - grabY));
      box.style.left = `${x}px`;
      box.style.top = `${y}px`;
    };
    box.onpointerup = box.onpointercancel = () => { box.onpointermove = null; };
  });
}

const keys = demo.querySelectorAll('[data-code]');
const press = (e, down) => keys.forEach((k) => { if (k.dataset.code === e.code) k.classList.toggle('down', down); });
addEventListener('keydown', (e) => press(e, true));
addEventListener('keyup', (e) => press(e, false));

// The frame rate shown is this browser's own.
const fps = demo.querySelector('[data-hud="fps"] b');
let frames = 0;
let since = performance.now();
(function count(now) {
  frames++;
  if (now - since >= 500) {
    fps.textContent = Math.round((frames * 1000) / (now - since));
    frames = 0;
    since = now;
  }
  requestAnimationFrame(count);
})(since);
