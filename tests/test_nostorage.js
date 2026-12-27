const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');
function findHtml() {
  const candidates = [
    path.join(__dirname, 'index_from_apk.html'),
    path.join(__dirname, '..', 'app', 'assets', 'index.html'),
    path.join(__dirname, '..', 'assets', 'index.html'),
  ];
  for (const p of candidates) if (fs.existsSync(p)) return p;
  throw new Error('index.html not found');
}
const html = fs.readFileSync(findHtml(), 'utf8');
const errors = [];
const vc = new VirtualConsole();
vc.on('jsdomError', e => { if (!/Not implemented/.test(e.message)) errors.push(e.message); });
vc.on('error', (...a) => errors.push(a.join(' ')));
const dom = new JSDOM(html, {
  runScripts: 'dangerously', url: 'http://127.0.0.1:8770/index.html', pretendToBeVisual: true, virtualConsole: vc,
  beforeParse(w) {
    w.matchMedia = () => ({ matches: false, addEventListener(){}, removeEventListener(){} });
    w.requestAnimationFrame = cb => setTimeout(() => cb(Date.now()), 16);
    w.cancelAnimationFrame = id => clearTimeout(id);
    w.HTMLElement.prototype.animate = function () { return { cancel(){}, finished: Promise.resolve() }; };
    w.scrollTo = () => {}; w.confirm = () => true; w.open = () => null;
    w.Storage.prototype.getItem = () => { throw new Error('storage blocked'); };
    w.Storage.prototype.setItem = () => { throw new Error('storage blocked'); };
    w.Storage.prototype.removeItem = () => { throw new Error('storage blocked'); };
  }
});
const w = dom.window, d = w.document;
setTimeout(() => {
  const gate = d.getElementById('privacyGate');
  console.log('gate shown w/o storage:', !gate.hidden);
  d.getElementById('pgAgree').click();
  setTimeout(() => {
    console.log('booted after agree w/o storage:', gate.hidden, 'view chars:', d.getElementById('view').textContent.length);
    console.log('errors:', errors.length ? errors : 'none');
    process.exit(errors.length ? 1 : 0);
  }, 200);
}, 80);
