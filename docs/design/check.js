// Checks the design proposals: text contrast, touch targets and overflow, including small phones and 200% text.
// Run after build.py: node docs/design/check.js [folder for screenshots]
// These are mockups. The real screens need the same checks again in Compose.
const fs = require('fs'), path = require('path');
const { chromium } = require('playwright');
const root = path.resolve(__dirname, '../..'), shots = process.argv[2];
const files = [path.join(__dirname, 'screens'), path.join(root, 'build/design-check')].flatMap((d) => fs.readdirSync(d).filter((f) => f.endsWith('.dc.html')).map((f) => path.join(d, f)));

// Just enough of the canvas format to lay a page out.
function render() {
  const get = (v, s) => s.trim().split('.').reduce((o, k) => o?.[k], v);
  const fill = (node, v) => {
    if (node.nodeType === 3) { node.data = node.data.replace(/{{(.+?)}}/g, (_, k) => get(v, k) ?? ''); return; }
    if (node.nodeType !== 1) return;
    const tag = node.localName;
    if (tag === 'sc-for' || tag === 'sc-if') {
      const list = tag === 'sc-for' ? get(v, node.getAttribute('list').slice(2, -2)) : get(v, node.getAttribute('value').slice(2, -2)) ? [null] : [];
      for (const item of list) for (const child of [...node.childNodes]) { const c = child.cloneNode(true); node.before(c); fill(c, item === null ? v : { ...v, [node.getAttribute('as')]: item }); }
      node.remove(); return;
    }
    for (const a of [...node.attributes]) if (a.value.includes('{{')) node.setAttribute(a.name, a.value.replace(/{{(.+?)}}/g, (_, k) => get(v, k)));
    [...node.childNodes].forEach((c) => fill(c, v));
  };
  const Logic = class { constructor() { this.props = {}; } setState() {} };
  const code = document.querySelector('[data-dc-script]').textContent;
  const C = new Function('DCLogic', code + ';return Component')(Logic);
  const c = new C(); if (c.state && 'time' in c.state) c.state.time = 2.4;
  fill(document.querySelector('x-dc'), c.renderVals());
}
function audit() {
  const out = [], rgb = (s) => (s.match(/[\d.]+/g) || []).map(Number);
  const lum = (c) => { const [r, g, b] = c.map((x) => { x /= 255; return x <= .04045 ? x / 12.92 : ((x + .055) / 1.055) ** 2.4; }); return .2126 * r + .7152 * g + .0722 * b; };
  const ratio = (a, b) => { const [x, y] = [lum(a), lum(b)].sort((p, q) => q - p); return (x + .05) / (y + .05); };
  const frame = document.querySelector('x-dc > div'), box = frame.getBoundingClientRect();
  const name = (e) => (e.getAttribute('aria-label') || e.textContent).trim().replace(/\s+/g, ' ').slice(0, 40);
  let worst = 99;
  const walk = document.createTreeWalker(frame, NodeFilter.SHOW_TEXT);
  while (walk.nextNode()) {
    const e = walk.currentNode.parentElement; if (!walk.currentNode.data.trim() || e.closest('title')) continue;
    const cs = getComputedStyle(e); let b = e.closest('svg')?.parentElement || e; const svg = !!e.closest('svg');
    while (b && rgb(getComputedStyle(b).backgroundColor)[3] === 0) b = b.parentElement;
    const r = ratio(rgb(svg ? cs.fill : cs.color).slice(0, 3), rgb(getComputedStyle(b).backgroundColor).slice(0, 3)); worst = Math.min(worst, r);
    if (r < 4.5 && !e.closest('[disabled]')) out.push(`contrast ${r.toFixed(2)}: ${name(e)}`);
    const range = document.createRange(); range.selectNodeContents(walk.currentNode); const t = range.getBoundingClientRect();
    if (t.left < box.left - .5 || t.right > box.right + .5) out.push(`runs off the side: ${name(e)}`);
    const tile = e.closest('button, a, label'); if (tile) { const q = tile.getBoundingClientRect(); if (t.right > q.right + 1 || t.left < q.left - 1 || t.bottom > q.bottom + 3) out.push(`text leaves its control: ${name(tile)}`); }
  }
  for (const e of frame.querySelectorAll('button, a, label')) { const q = e.getBoundingClientRect(); if (q.width < 47.5 || q.height < 47.5) { if (!e.querySelector('[type=range]')) out.push(`target ${q.width.toFixed(0)}×${q.height.toFixed(0)}: ${name(e)}`); } }
  for (const e of frame.children) { const q = e.getBoundingClientRect(); if (q.bottom > box.bottom + .5) out.push(`pushed off the bottom: ${e.localName}`); }
  const main = frame.querySelector('main'); if (main && main.clientHeight < 150) out.push(`only ${main.clientHeight}px left for content`);
  return { out, worst: worst.toFixed(2) };
}
(async () => {
  const browser = await chromium.launch(); let failed = 0;
  await Promise.all(files.map(async (f) => {
    const html = fs.readFileSync(f, 'utf8'), [, w, h] = html.match(/"width": (\d+), "height": (\d+)/).map(Number);
    const page = await browser.newPage({ viewport: { width: w, height: h } });
    await page.setContent(html.replace(/<script src=.*?<\/script>/, ''));
    const font = await page.evaluate(() => Promise.race([document.fonts.load('16px Figtree').then((x) => x.length), new Promise((r) => setTimeout(() => r(0), 8000))])).catch(() => 0);
    await page.evaluate(render); const { out, worst } = await page.evaluate(audit);
    failed += out.length; console.log(`${out.length ? 'FAIL' : 'pass'} ${path.basename(f, '.dc.html')} ${w}×${h}, lowest contrast ${worst}${font ? '' : ', fallback font'}`); out.forEach((o) => console.log('     ' + o));
    if (shots) await page.screenshot({ path: path.join(shots, path.basename(f, '.dc.html') + '.png') });
  }));
  await browser.close(); console.log(failed ? `\n${failed} problems` : '\nno problems'); process.exit(failed ? 1 : 0);
})();
