/* ============================================================
 * 探针：中文模块速度/准确率修复 + 常用字练习全流程实测
 * 覆盖：
 *   A. 中文文章：标题正确（不再串到词汇页）、实时统计含 CPM/正确率、
 *      输入后 CPM>0、进度推进、完整练完出成绩卡（CPM 展示）
 *   B. 常用字：单元入口、拼音+组词面板、输入汉字判定、完整练完出成绩卡
 *   C. 错题：常用字错题收录 → 错题本重练入口
 *   D. 回归：英文词汇页、代码页正常加载
 *
 * 用法：先启动 5 个微服务，再执行 node scripts/e2e-chinese.js
 * 可用环境变量覆盖：BASE（默认 http://localhost:8080）、CHROME_PATH（系统 Chrome 路径）
 * ============================================================ */
const { chromium } = require('playwright-core');

const BASE = process.env.BASE || 'http://localhost:8080';
const CHROME = process.env.CHROME_PATH || 'C:/Program Files/Google/Chrome/Application/chrome.exe';

const results = [];
function check(name, ok, detail) {
  results.push({ name, ok, detail });
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${detail ? '  | ' + detail : ''}`);
}

async function jget(ctx, path, token) {
  const res = await ctx.request.fetch(BASE + path, {
    headers: token ? { Authorization: `Bearer ${token}` } : {}
  });
  return { status: res.status(), body: await res.json().catch(() => null) };
}

(async () => {
  const browser = await chromium.launch({
    executablePath: CHROME,
    headless: true,
    args: ['--no-sandbox', '--disable-dev-shm-usage']
  });
  let failed = 0;
  try {
    const ctx = await browser.newContext({ viewport: { width: 1280, height: 900 } });
    const page = await ctx.newPage();
    page.on('pageerror', e => console.log('  [pageerror] ' + e.message));

    /* ---------- 0. 注册测试用户并登录拿 token ---------- */
    const username = 'probe_' + Date.now();
    const password = 'Test@12345';
    const reg = await ctx.request.fetch(BASE + '/api/user/register', {
      method: 'POST',
      data: { username, password, nickname: '探针用户' }
    });
    const regBody = await reg.json().catch(() => null);
    check('注册测试用户', regBody?.code === 200, `${username} msg=${regBody?.message}`);
    // 注册不返回 token，需登录获取
    const loginRes = await ctx.request.fetch(BASE + '/api/user/login', {
      method: 'POST',
      data: { username, password }
    });
    const loginBody = await loginRes.json().catch(() => null);
    const token = loginBody?.data?.token;
    const user = loginBody?.data?.user;
    check('登录获取 token', !!token, `userId=${user?.id}`);
    if (!token) throw new Error('登录失败，终止');

    await page.goto(BASE + '/#/login', { waitUntil: 'networkidle' });
    await page.evaluate(({ token, user }) => {
      localStorage.setItem('typing_token', token);
      localStorage.setItem('typing_user', JSON.stringify(user));
    }, { token, user });

    /* ---------- A. 中文文章：速度/准确率 + 完整流程 ---------- */
    await page.goto(BASE + '/#/typing/chinese/51', { waitUntil: 'networkidle' });
    // 等到文章字符真正渲染出来（数据加载完成）再断言，避免读到默认标题
    await page.waitForSelector('.code-panel.chinese-panel .char', { timeout: 10000 });
    const cnTitle = (await page.textContent('.typing-head h2'))?.trim();
    check('A1 中文页标题为文章名（未串到词汇页）', (cnTitle || '').includes('千里之行'), cnTitle);

    const statLabels = await page.$$eval('.live-stats .live-stat .k', els => els.map(e => e.textContent.trim()));
    check('A2 实时统计含 CPM 与正确率', statLabels.includes('CPM 字/分') && statLabels.includes('正确率'), statLabels.join(' / '));

    await page.keyboard.type('千里之行');
    await page.waitForTimeout(1300);
    const liveVals = await page.$$eval('.live-stats .live-stat .v', els => els.map(e => e.textContent.trim()));
    check('A3 输入后 CPM > 0 且正确率有值', parseFloat(liveVals[0]) > 0 && parseFloat(liveVals[1]) > 0, `CPM=${liveVals[0]} 正确率=${liveVals[1]}`);
    const pw = await page.$eval('.progress-fill', el => el.style.width);
    check('A4 进度条推进', parseFloat(pw) >= 30, `width=${pw}`);

    await page.keyboard.type('，始于足下。');
    await page.waitForSelector('.result-card', { timeout: 10000 });
    const rLabels = await page.$$eval('.result-card .cell .k', els => els.map(e => e.textContent.trim()));
    const rVals = await page.$$eval('.result-card .cell .v', els => els.map(e => e.textContent.trim()));
    check('A5 成绩卡按 CPM 展示', rLabels.includes('CPM 字/分') && rLabels.includes('总字数'), rLabels.join(' / '));
    check('A6 成绩卡总字数=10', rVals[rLabels.indexOf('总字数')] === '10', JSON.stringify(rVals));
    const grade = (await page.textContent('.result-grade'))?.trim();
    check('A7 成绩等级已评定', ['S', 'A', 'B', 'C', 'D'].includes(grade), `grade=${grade}`);

    await page.waitForTimeout(1200); // 等 finish 落库完成再查
    const rec = await jget(ctx, '/api/practice/records?page=0&size=5&type=chinese', token);
    const r0 = rec.body?.data?.list?.[0];
    check('A8 后端已存中文记录且 cpm>0', !!r0 && r0.type === 'chinese' && r0.cpm > 0,
      r0 ? `wpm=${r0.wpm} cpm=${r0.cpm} grade=${r0.grade}` : '无记录');

    /* ---------- B. 常用字：随机 25 字完整流程 ---------- */
    await page.goto(BASE + '/#/typing/char?random=1', { waitUntil: 'networkidle' });
    await page.waitForSelector('.char-panel .cp-target .char', { timeout: 10000 });
    const cpPinyin = (await page.textContent('.cp-pinyin'))?.trim();
    const cpWord = (await page.textContent('.cp-word'))?.trim();
    const cpTarget = (await page.textContent('.cp-target'))?.trim();
    check('B1 常用字面板含拼音与组词', !!cpPinyin && cpWord.startsWith('组词：') && cpWord.length > 3, `拼音=${cpPinyin} ${cpWord}`);
    check('B2 目标汉字已渲染', cpTarget.length === 1, `target=${cpTarget}`);

    const statLabelsB = await page.$$eval('.live-stats .live-stat .k', els => els.map(e => e.textContent.trim()));
    check('B3 实时统计为 CPM 模式', statLabelsB.includes('CPM 字/分'), statLabelsB.join(' / '));

    // 读取当前目标字并从 DOM 收集全部目标字（待输入字符在页面上可见）
    const allTargets = await page.$$eval('.word-progress i', els => els.length);
    check('B4 进度点数量=25', allTargets === 25, `dots=${allTargets}`);

    // 逐字输入：先故意输错第一个字，再输正确的（验证错题收录）
    const firstChar = cpTarget;
    const wrongChar = firstChar === '的' ? '一' : '的';
    await page.keyboard.type(wrongChar);
    await page.keyboard.type(firstChar);
    await page.waitForTimeout(300);
    const dotStates = await page.$$eval('.word-progress i', els => els.map(e => e.className));
    check('B5 首字完成且标记错误', dotStates[0].includes('done') && dotStates[0].includes('error'), dotStates[0]);
    const accAfterErr = await page.$eval('.live-stats .live-stat:nth-child(2) .v', el => el.textContent.trim());
    check('B6 错误后正确率下降', parseFloat(accAfterErr) < 100, `正确率=${accAfterErr}%`);

    // 输入剩余 23 字（前 2 次输入已消耗 2 个位置：错字 + 正确的首字）
    for (let i = 0; i < 23; i++) {
      const t = await page.$eval('.cp-target', el => el.textContent.trim()).catch(() => null);
      if (!t) break;
      await page.keyboard.type(t);
    }
    await page.waitForSelector('.result-card', { timeout: 15000 });
    const bLabels = await page.$$eval('.result-card .cell .k', els => els.map(e => e.textContent.trim()));
    check('B7 常用字成绩卡按 CPM 展示', bLabels.includes('CPM 字/分') && bLabels.includes('总字数'), bLabels.join(' / '));
    const bVals = await page.$$eval('.result-card .cell .v', els => els.map(e => e.textContent.trim()));
    check('B8 常用字总字数=25', bVals[bLabels.indexOf('总字数')] === '25', JSON.stringify(bVals));

    await page.waitForTimeout(1200); // 等 finish 落库完成再查
    const recB = await jget(ctx, '/api/practice/records?page=0&size=5&type=chinese_char', token);
    const rb0 = recB.body?.data?.list?.[0];
    check('B9 后端已存常用字记录且 cpm>0', !!rb0 && rb0.type === 'chinese_char' && rb0.cpm > 0,
      rb0 ? `wpm=${rb0.wpm} cpm=${rb0.cpm} grade=${rb0.grade}` : '无记录');

    /* ---------- C. 错题：常用字错题收录 + 重练入口 ---------- */
    const mis = await jget(ctx, '/api/practice/mistakes?page=0&size=10&type=chinese_char', token);
    const m0 = mis.body?.data?.list?.find(m => m.title === firstChar);
    check('C1 常用字错题已收录', !!m0 && m0.type === 'chinese_char' && m0.title === firstChar,
      m0 ? `title=${m0.title} translation=${m0.translation}` : '无错题');

    await page.goto(BASE + '/#/mistakes', { waitUntil: 'networkidle' });
    await page.waitForSelector('.list-item', { timeout: 10000 });
    await page.click('.tab:has-text("常用字")');
    await page.waitForTimeout(600);
    const mistakeTag = await page.$eval('.list-item .tag', el => el.textContent.trim());
    check('C2 错题本显示常用字标签', mistakeTag === '常用字', mistakeTag);

    // 点首字对应的错题的重练按钮（错题本可能有多条）
    const items = await page.$$('.list-item');
    let clicked = false;
    for (const item of items) {
      const t = await item.$eval('.li-title', el => el.textContent.trim());
      if (t.startsWith(firstChar)) {
        await item.$('button.btn-primary').then(b => b.click());
        clicked = true;
        break;
      }
    }
    check('C2b 找到首字错题并点击重练', clicked, `共 ${items.length} 条错题`);
    await page.waitForSelector('.char-panel .cp-target .char', { timeout: 10000 });
    const retryTitle = (await page.textContent('.typing-head h2'))?.trim();
    check('C3 错题重练页标题正确', (retryTitle || '').startsWith('错题重练：'), retryTitle);
    const retryTarget = (await page.textContent('.cp-target'))?.trim();
    check('C4 重练目标字与错题一致', retryTarget === firstChar, `target=${retryTarget}`);
    await page.keyboard.type(firstChar);
    await page.waitForSelector('.result-card', { timeout: 10000 });
    await page.waitForTimeout(1200);
    const practiced = await jget(ctx, '/api/practice/mistakes?page=0&size=10&type=chinese_char', token);
    const m0after = practiced.body?.data?.list?.find(m => m.title === firstChar);
    check('C5 重练通过后 masteredCount+1', !!m0after && m0after.masteredCount >= 1,
      m0after ? `masteredCount=${m0after.masteredCount}` : '错题已被掌握移除');

    /* ---------- D. 回归：词汇页与代码页 ---------- */
    await page.goto(BASE + '/#/word', { waitUntil: 'networkidle' });
    await page.waitForSelector('.page-title', { timeout: 10000 });
    const wPageText = (await page.textContent('body')) || '';
    check('D1 词汇页正常加载', wPageText.includes('英文词汇打字练习'), '');
    // 进入按单元学习，验证单元列表渲染
    await page.click('.module-card:has-text("按单元学习")');
    await page.waitForSelector('.list-item', { timeout: 10000 });
    const unitItems = await page.$$('.list-item');
    check('D1b 词汇单元列表渲染', unitItems.length > 0, `${unitItems.length} 个单元`);

    await page.goto(BASE + '/#/typing/word?book=cet6&count=5', { waitUntil: 'networkidle' });
    await page.waitForSelector('.word-panel .w-target .char', { timeout: 10000 });
    const wTitle = (await page.textContent('.typing-head h2'))?.trim();
    const wStat = await page.$$eval('.live-stats .live-stat .k', els => els.map(e => e.textContent.trim()));
    check('D2 词汇打字页正常（WPM 模式）', (wTitle || '').includes('词汇') && wStat.includes('WPM 速度'), `${wTitle} | ${wStat.join('/')}`);

    await page.goto(BASE + '/#/code', { waitUntil: 'networkidle' });
    await page.waitForSelector('.page-title', { timeout: 10000 });
    const codePageText = (await page.textContent('body')) || '';
    check('D3 代码页正常加载', codePageText.includes('编程打字专项训练'), '');
    // 进入整段抄写模式，验证片段列表渲染
    await page.click('.module-card:has-text("整段抄写")');
    await page.waitForSelector('.list-item', { timeout: 10000 });
    check('D3b 代码片段列表渲染', (await page.$$('.list-item')).length > 0);

    /* ---------- E. 排行榜：常用字榜按 CPM ---------- */
    const lb = await jget(ctx, '/api/rank/leaderboard?period=all&type=chinese_char');
    const lbItem = lb.body?.data?.[0];
    check('E1 排行榜接口返回常用字条目且含 cpm 字段', !!lbItem && 'cpm' in lbItem,
      lbItem ? `${lbItem.username} wpm=${lbItem.wpm} cpm=${lbItem.cpm}` : '暂无数据');

    /* ---------- F. 首页模块三卡片展示常用字 ---------- */
    await page.goto(BASE + '/#/home', { waitUntil: 'networkidle' });
    await page.waitForSelector('.module-card', { timeout: 15000 });
    const m3meta = await page.$eval('.module-card:nth-child(3) .m-meta', el => el.textContent.trim());
    check('F1 首页模块三展示常用字数量', m3meta.includes('常用字') && m3meta.includes('350'), m3meta);
    // 中文练习页：常用字 tab 与单元入口
    await page.goto(BASE + '/#/chinese', { waitUntil: 'networkidle' });
    await page.click('.tab:has-text("常用字")');
    await page.waitForSelector('.unit-grid', { timeout: 10000 });
    const unitCards = await page.$$('.unit-card');
    check('F2 中文页常用字库 14 个单元入口', unitCards.length === 14, `${unitCards.length} 个单元`);
    const charCards = await page.$$('.char-card');
    check('F3 常用字卡预览渲染', charCards.length > 0, `${charCards.length} 张字卡`);
  } catch (e) {
    failed++;
    console.log('ERROR  ' + e.message);
    console.log(e.stack.split('\n').slice(1, 3).join('\n'));
  } finally {
    await browser.close();
  }

  console.log('\n===== 汇总 =====');
  for (const r of results) console.log(`${r.ok ? '✅' : '❌'} ${r.name}${r.ok ? '' : ' | ' + (r.detail || '')}`);
  const pass = results.filter(r => r.ok).length;
  console.log(`\n通过 ${pass}/${results.length}`);
  process.exit(results.every(r => r.ok) ? 0 : 1);
})();
