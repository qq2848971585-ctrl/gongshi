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
function makeDom({ consent = null } = {}) {
  const calls = [];
  const vc = new VirtualConsole();
  vc.on('jsdomError', e => {
    if (!/Not implemented: navigation/.test(e.message)) errors.push('jsdomError: ' + e.message);
  });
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
      window.fetch = () => Promise.resolve({ ok: true, status: 201, text: () => Promise.resolve('') });
      window.AndroidBridge = {
        openUrl(u) { calls.push(['openUrl', u]); },
        exitApp() { calls.push(['exitApp']); },
        openAppSettings() { calls.push(['openAppSettings']); },
        askNotify() { calls.push(['askNotify']); },
        openNotifySettings() { calls.push(['openNotifySettings']); },
      };
      if (consent && window.localStorage) window.localStorage.setItem('gongshi.privacy.consent.v1', consent);
    }
  });
  return { dom, calls };
}
const wait = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { dom, calls } = makeDom();
  const w = dom.window, d = w.document;
  await wait(80);
  const gate = d.getElementById('privacyGate');
  console.log('1 gate visible:', !gate.hidden, '| agree:', !!d.getElementById('pgAgree'), '| reject:', !!d.getElementById('pgReject'));
  console.log('1 no consent stored:', w.localStorage.getItem('gongshi.privacy.consent.v1') === null, '| view empty:', d.getElementById('view').innerHTML.trim() === '');
  if (!gate || gate.hidden) throw new Error('gate not shown');
  console.log('1 policy has email:', gate.textContent.includes('2856047180@qq.com'), '| no mic permission:', !gate.textContent.includes('RECORD_AUDIO'), '| no webdav:', !/webdav/i.test(gate.textContent), '| offline no-filing:', gate.textContent.includes('单机离线应用，无需备案'), '| no placeholder:', !gate.textContent.includes('待填写'));
  if (!gate.textContent.includes('单机离线应用，无需备案') || gate.textContent.includes('待填写')) throw new Error('filing text wrong');
  if (gate.textContent.includes('RECORD_AUDIO')) throw new Error('policy still mentions mic');
  if (/webdav/i.test(gate.textContent)) throw new Error('policy still mentions webdav');
  // pre-consent callbacks must be guarded
  w.__applyQuick(); w.__onResume();
  console.log('1 pre-consent callbacks safe, no native calls:', calls.length === 0);
  d.getElementById('pgReject').click();
  console.log('2 reject view exit/review:', !!d.getElementById('pgExit'), !!d.getElementById('pgReview'));
  d.getElementById('pgExit').click();
  console.log('2 exitApp called:', calls.some(c => c[0] === 'exitApp'));
  d.getElementById('pgReview').click();
  console.log('2 back to main:', !!d.getElementById('pgAgree'));
  d.getElementById('pgAgree').click();
  await wait(200);
  console.log('3 gate hidden:', gate.hidden, '| consent stored:', w.localStorage.getItem('gongshi.privacy.consent.v1'), '| view rendered:', d.getElementById('view').textContent.length > 20);
  const meTab = [...d.querySelectorAll('.tab')].find(t => t.dataset.tab === 'me');
  if (!meTab) throw new Error('me tab not found');
  meTab.click(); await wait(80);
  const viewText = d.getElementById('view').textContent;
  console.log('4 me page compliance:', viewText.includes('隐私与合规'), '| privacy:', viewText.includes('隐私政策'), '| permissions:', viewText.includes('权限说明'), '| beian:', viewText.includes('备案信息') && viewText.includes('本应用为单机离线应用，无需备案'), '| dev:', viewText.includes('个人开发者'), '| version:', viewText.includes('5.25'), '| no sync card:', !/云端同步|WebDAV/i.test(viewText), '| local backup:', viewText.includes('数据与备份'));
  if (!viewText.includes('5.25') || /云端同步|WebDAV/i.test(viewText) || d.querySelector('[data-act="sync-setup"]')) throw new Error('webdav UI still present or version wrong');
  d.querySelector('[data-act="open-privacy"]').click(); await wait(50);
  console.log('5 policy sheet:', d.getElementById('sheet').classList.contains('on'), '| date:', d.getElementById('sheet').textContent.includes('2026 年 12 月 27 日'), '| wipe btn:', !!d.querySelector('[data-act="wipe-all"]'), '| no webdav:', !/webdav/i.test(d.getElementById('sheet').textContent));
  d.querySelector('#sheet [data-act="close"]').click(); await wait(80);
  d.querySelector('[data-act="open-permissions"]').click(); await wait(50);
  console.log('5 permissions sheet:', d.getElementById('sheet').textContent.includes('是否必需'), '| no mic row:', !d.getElementById('sheet').textContent.includes('麦克风'), '| network is local:', d.getElementById('sheet').textContent.includes('本机离线页面'), '| no webdav:', !/webdav/i.test(d.getElementById('sheet').textContent));
  d.querySelector('[data-act="open-app-settings"]').click();
  console.log('5 openAppSettings called:', calls.some(c => c[0] === 'openAppSettings'));
  d.querySelector('#sheet [data-act="close"]').click(); await wait(80);
  // beian click
  d.querySelector('[data-act="open-beian"]').click();
  console.log('6 openUrl beian:', JSON.stringify(calls.find(c => c[0] === 'openUrl')));
  if (!calls.some(c => c[0] === 'openUrl' && c[1] === 'https://beian.miit.gov.cn/')) throw new Error('beian link missing');
  // WebDAV removed entirely
  console.log('7 Sync API removed:', typeof w.Sync === 'undefined', '| no webdav actions:', !d.querySelector('[data-act^="sync-"]'), '| DOM clean:', !/webdav/i.test(d.documentElement.innerHTML));
  if (typeof w.Sync !== 'undefined' || d.querySelector('[data-act^="sync-"]')) throw new Error('webdav still present');
  // second boot with consent pre-set
  const c = makeDom({ consent: '1' });
  await wait(150);
  const g2 = c.dom.window.document.getElementById('privacyGate');
  console.log('8 second launch gate hidden:', g2.hidden, '| view rendered:', c.dom.window.document.getElementById('view').textContent.length > 20);
  // verify legacy cleanup in boot with pre-seeded storage via beforeParse
  const d2 = new JSDOM(html, {
    runScripts: 'dangerously', url: 'http://127.0.0.1:8770/index.html', pretendToBeVisual: true,
    virtualConsole: new VirtualConsole(),
    beforeParse(window) {
      window.matchMedia = () => ({ matches: false, addEventListener(){}, removeEventListener(){} });
      window.requestAnimationFrame = cb => setTimeout(() => cb(Date.now()), 16);
      window.cancelAnimationFrame = id => clearTimeout(id);
      window.HTMLElement.prototype.animate = function () { return { cancel(){}, finished: Promise.resolve() }; };
      window.scrollTo = () => {}; window.confirm = () => true; window.open = () => null;
      window.localStorage.setItem('gongshi.privacy.consent.v1', '1');
      window.localStorage.setItem('gongshi.sync.v1', JSON.stringify({ url: 'https://example.com/dav/', user: 'u', pass: 'p' }));
    }
  });
  await wait(150);
  console.log('9 legacy webdav config cleared on boot:', d2.window.localStorage.getItem('gongshi.sync.v1') === null);
  if (d2.window.localStorage.getItem('gongshi.sync.v1') !== null) throw new Error('legacy webdav config not cleared');
  console.log('errors:', errors.length ? errors : 'none');
  if (errors.length) process.exitCode = 1;
  process.exit(errors.length ? 1 : 0);
})().catch(e => { console.error('TEST FAIL', e); process.exit(1); });
