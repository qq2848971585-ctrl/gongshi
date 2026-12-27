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
vc.on('jsdomError', e => errors.push('jsdomError: ' + e.message));
vc.on('error', (...a) => errors.push('console.error: ' + a.join(' ')));
const dom = new JSDOM(html, {
  runScripts: 'dangerously',
  url: 'http://127.0.0.1:8770/index.html',
  pretendToBeVisual: true,
  virtualConsole: vc,
  beforeParse(window) {
    window.matchMedia = () => ({ matches: false, addEventListener(){}, removeEventListener(){} });
    window.requestAnimationFrame = cb => setTimeout(() => cb(Date.now()), 16);
    window.cancelAnimationFrame = id => clearTimeout(id);
    window.HTMLElement.prototype.animate = function () { return { cancel(){}, finished: Promise.resolve() }; };
    window.scrollTo = () => {};
    if (!window.navigator.vibrate) window.navigator.vibrate = () => true;
    window.confirm = () => true;
    window.open = () => null;
  }
});
const w = dom.window, d = w.document;
const wait = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  await wait(80);
  const gate = d.getElementById('privacyGate');
  console.log('1 gate visible:', !gate.hidden, 'agree btn:', !!d.getElementById('pgAgree'), 'reject btn:', !!d.getElementById('pgReject'));
  console.log('1 consent stored:', w.localStorage.getItem('gongshi.privacy.consent.v1'), 'view empty:', d.getElementById('view').innerHTML.trim() === '');
  if (!gate || gate.hidden) throw new Error('gate not shown');
  console.log('1 policy text contains email:', gate.textContent.includes('2856047180@qq.com'), 'contains permissions:', gate.textContent.includes('RECORD_AUDIO'));
  d.getElementById('pgReject').click();
  console.log('2 reject view has exit/review:', !!d.getElementById('pgExit'), !!d.getElementById('pgReview'));
  d.getElementById('pgReview').click();
  console.log('2 back to main:', !!d.getElementById('pgAgree'));
  d.getElementById('pgAgree').click();
  await wait(200);
  console.log('3 gate hidden after agree:', gate.hidden, 'consent:', w.localStorage.getItem('gongshi.privacy.consent.v1'));
  console.log('3 view length:', d.getElementById('view').innerHTML.length, 'has app content:', d.getElementById('view').textContent.length > 20);
  // go to me tab
  const tabs = [...d.querySelectorAll('.tab')];
  console.log('3 tabs count:', tabs.length, tabs.map(t=>t.dataset.tab).join(','));
  const meTab = tabs.find(t => t.dataset.tab === 'me');
  if (!meTab) throw new Error('me tab not found');
  meTab.click();
  await wait(80);
  const viewText = d.getElementById('view').textContent;
  console.log('4 me page has compliance:', viewText.includes('隐私与合规'), 'privacy:', viewText.includes('隐私政策'), 'permissions:', viewText.includes('权限说明'), 'beian:', viewText.includes('应用备案信息'), 'dev:', viewText.includes('个人开发者'));
  const openPrivacy = d.querySelector('[data-act="open-privacy"]');
  if (!openPrivacy) throw new Error('open-privacy not found');
  openPrivacy.click();
  await wait(60);
  const sheetText = d.getElementById('sheet').textContent;
  console.log('5 sheet policy opened:', d.getElementById('sheet').classList.contains('on'), 'policy text:', sheetText.includes('更新日期'), 'wipe btn:', !!d.querySelector('[data-act="wipe-all"]'));
  // close via close button
  const closeBtn = d.querySelector('#sheet [data-act="close"]');
  if (closeBtn) closeBtn.click();
  await wait(80);
  // sync test http validation
  const syncSetup = d.querySelector('[data-act="sync-setup"]');
  if (syncSetup) {
    syncSetup.click(); await wait(50);
    const u = d.getElementById('sy-url'); if (u) u.value = 'http://example.com/dav/';
    const saveBtn = d.querySelector('[data-act="sync-save"]');
    if (saveBtn) { saveBtn.click(); await wait(50); }
    console.log('6 http sync rejected toast:', d.getElementById('toast').textContent, 'cfg:', w.localStorage.getItem('gongshi.sync.v1'));
  }
  console.log('errors:', errors.length ? errors : 'none');
  if (errors.length) process.exitCode = 1;
  process.exit(0);
})().catch(e => { console.error('TEST FAIL', e); process.exit(1); });
