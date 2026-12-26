'use strict';
// Category buttons and search for the module list.
const browser = document.querySelector('.browser');
const search = browser.querySelector('input');
const chips = [...browser.querySelectorAll('button[data-cat]')];
let category = 'All';
function filter() {
  const text = search.value.trim().toLowerCase();
  let shown = 0;
  for (const card of browser.querySelectorAll('.modules li')) {
    card.hidden = !((category === 'All' || card.dataset.cat === category) && card.textContent.toLowerCase().includes(text));
    if (!card.hidden) shown++;
  }
  browser.querySelector('.none').hidden = shown > 0;
}
search.addEventListener('input', filter);
for (const chip of chips) {
  chip.addEventListener('click', () => {
    category = chip.dataset.cat;
    for (const other of chips) other.setAttribute('aria-pressed', other === chip);
    filter();
  });
}
