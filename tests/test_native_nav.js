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
const wait = ms => new Promise(r => setTimeout(r, ms));
function makeNativeDom({ consent = '1', instantAnimate = false } = {}) {
  const errors = [];
  const nativeCalls = [];
  const vc = new VirtualConsole();
  vc.on('jsdomError', e => { if (!/Not implemented: navigation/.test(e.message)) errors.push('jsdomError: ' + e.message); });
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
      window.HTMLElement.prototype.animate = function () {
        const o = { cancel(){}, finished: Promise.resolve() };
        if (instantAnimate) setTimeout(() => { if (o.onfinish) o.onfinish(); }, 0);
        return o;
      };
      window.scrollTo = () => {};
      if (!window.navigator.vibrate) window.navigator.vibrate = () => true;
      window.confirm = () => true;
      window.open = () => null;
      window.fetch = () => Promise.resolve({ ok: true, status: 201, text: () => Promise.resolve('') });
      window.AndroidBridge = { isSystemDark() { return false; }, setDarkMode(){} };
      window.NativeNavBridge = {
        onReady(tab, dark) { nativeCalls.push(['onReady', tab, dark]); },
        onTabChanged(tab) { nativeCalls.push(['onTabChanged', tab]); },
        onThemeChanged(dark) { nativeCalls.push(['onThemeChanged', dark]); },
        onContentChanged() { nativeCalls.push(['onContentChanged']); },
        setVisible(v) { nativeCalls.push(['setVisible', v]); },
      };
      if (consent && window.localStorage) window.localStorage.setItem('gongshi.privacy.consent.v1', consent);
    }
  });
  return { dom, nativeCalls, errors };
}
(async () => {
  // Scenario A: existing user, consent already stored
  {
    const { dom, nativeCalls, errors } = makeNativeDom();
    const w = dom.window, d = w.document;
    await wait(250);
    console.log('native-nav class:', d.documentElement.classList.contains('native-nav'));
    console.log('onReady:', JSON.stringify(nativeCalls.find(c => c[0] === 'onReady')));
    console.log('web nav not mounted:', d.getElementById('nav').innerHTML === '');
    console.log('setVisible(true) called:', nativeCalls.some(c => c[0] === 'setVisible' && c[1] === true));
    console.log('view rendered:', d.getElementById('view').textContent.length > 20);
    if (!d.documentElement.classList.contains('native-nav')) throw new Error('native-nav class missing');
    if (!nativeCalls.some(c => c[0] === 'onReady' && c[1] === 'today' && c[2] === false)) throw new Error('onReady missing');
    if (d.getElementById('nav').innerHTML !== '') throw new Error('web nav mounted under native bridge');
    if (!nativeCalls.some(c => c[0] === 'setVisible' && c[1] === true)) throw new Error('setVisible true missing');
    if (!errors.length) {
      w.__nativeNavSetTab('cal');
      await wait(700);
      console.log('tab cal switched:', d.getElementById('view').textContent.includes('日历'), '| onTabChanged(cal):', nativeCalls.some(c => c[0] === 'onTabChanged' && c[1] === 'cal'));
      if (!nativeCalls.some(c => c[0] === 'onTabChanged' && c[1] === 'cal')) throw new Error('onTabChanged(cal) missing');
      w.__nativeNavSetTab('me');
      await wait(700);
      console.log('tab me switched:', d.getElementById('view').textContent.includes('隐私与合规'), '| onTabChanged(me):', nativeCalls.some(c => c[0] === 'onTabChanged' && c[1] === 'me'));
      if (!nativeCalls.some(c => c[0] === 'onTabChanged' && c[1] === 'me')) throw new Error('onTabChanged(me) missing');
      w.__sysTheme(true);
      await wait(100);
      console.log('theme -> dark:', d.documentElement.dataset.theme === 'dark', '| onThemeChanged(true):', nativeCalls.some(c => c[0] === 'onThemeChanged' && c[1] === true));
      if (!nativeCalls.some(c => c[0] === 'onThemeChanged' && c[1] === true)) throw new Error('onThemeChanged(true) missing');
      w.__sysTheme(false);
      await wait(100);
      console.log('theme -> light:', d.documentElement.dataset.theme === 'light', '| onThemeChanged(false):', nativeCalls.some(c => c[0] === 'onThemeChanged' && c[1] === false));
      d.querySelector('[data-act="open-privacy"]').click();
      await wait(150);
      const lastVis = nativeCalls.filter(c => c[0] === 'setVisible').map(c => c[1]).slice(-1)[0];
      console.log('sheet open hides native bar:', lastVis === false);
      if (lastVis !== false) throw new Error('native bar not hidden on sheet');
    }
    console.log('scenario A errors:', errors.length ? errors : 'none');
    if (errors.length) throw new Error(errors.join('; '));
    dom.window.close();
  }
  // Scenario B: fresh install, privacy gate shown; native bar must stay hidden until consent
  {
    const { dom, nativeCalls, errors } = makeNativeDom({ consent: null });
    const w = dom.window, d = w.document;
    await wait(200);
    const gate = d.getElementById('privacyGate');
    const visible = nativeCalls.some(c => c[0] === 'setVisible' && c[1] === true);
    console.log('fresh gate visible:', !gate.hidden, '| onReady before consent:', nativeCalls.some(c => c[0] === 'onReady'), '| setVisible(true) before consent:', visible);
    if (gate.hidden) throw new Error('privacy gate not shown');
    if (nativeCalls.some(c => c[0] === 'onReady') || visible) throw new Error('native bar must stay hidden before consent');
    d.getElementById('pgAgree').click();
    await wait(350);
    console.log('after agree: onReady:', JSON.stringify(nativeCalls.find(c => c[0] === 'onReady')), '| setVisible(true):', nativeCalls.some(c => c[0] === 'setVisible' && c[1] === true), '| nav:', d.getElementById('nav').innerHTML === '');
    if (!nativeCalls.some(c => c[0] === 'onReady') || !nativeCalls.some(c => c[0] === 'setVisible' && c[1] === true)) throw new Error('native bar not shown after consent');
    // open sheet and close it; bar should hide then show again (needs animate onfinish)
    const { dom: dom2, nativeCalls: calls2, errors: errors2 } = makeNativeDom({ instantAnimate: true });
    const w2 = dom2.window, d2 = w2.document;
    await wait(250);
    d2.querySelector('[data-act="open-privacy"]') || w2.__nativeNavSetTab('me');
    await wait(700);
    d2.querySelector('[data-act="open-privacy"]').click();
    await wait(120);
    const hidden = calls2.filter(c => c[0] === 'setVisible' && c[1] === false).length > 0;
    d2.querySelector('#sheet [data-act="close"]').click();
    await wait(600);
    const shownAgain = calls2.filter(c => c[0] === 'setVisible').map(c => c[1]).slice(-1)[0] === true;
    console.log('sheet hide/show cycle:', hidden, shownAgain);
    if (!hidden || !shownAgain) throw new Error('sheet hide/show cycle failed');
    console.log('scenario B errors:', errors.length ? errors : 'none', '| B2 errors:', errors2.length ? errors2 : 'none');
    if (errors.length || errors2.length) throw new Error(errors.concat(errors2).join('; '));
  }
  console.log('TEST PASS');
})().catch(e => { console.error('TEST FAIL', e); process.exit(1); });
