/* 截图：中文模块关键界面
 * 用法：node scripts/screenshots.js
 * 可用环境变量覆盖：BASE（默认 http://localhost:8080）、CHROME_PATH（系统 Chrome 路径）
 */
const path = require('path');
const { chromium } = require('playwright-core');
const BASE = process.env.BASE || 'http://localhost:8080';
const CHROME = process.env.CHROME_PATH || 'C:/Program Files/Google/Chrome/Application/chrome.exe';
const OUT = path.join(__dirname, '..', 'docs', 'screenshots');

(async () => {
  const browser = await chromium.launch({ executablePath: CHROME, headless: true, args: ['--no-sandbox'] });
  const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });

  const username = 'shot_' + Date.now();
  await page.request.fetch(BASE + '/api/user/register', { method: 'POST', data: { username, password: 'Test@12345', nickname: '截图' } });
  const login = await (await page.request.fetch(BASE + '/api/user/login', { method: 'POST', data: { username, password: 'Test@12345' } })).json();
  await page.goto(BASE + '/#/login');
  await page.evaluate(({ token, user }) => {
    localStorage.setItem('typing_token', token);
    localStorage.setItem('typing_user', JSON.stringify(user));
  }, login.data);

  // 1. 中文练习页 · 常用字库
  await page.goto(BASE + '/#/chinese', { waitUntil: 'networkidle' });
  await page.click('.tab:has-text("常用字")');
  await page.waitForSelector('.unit-grid');
  await page.waitForTimeout(800);
  await page.screenshot({ path: OUT + '/chinese-char-library.png', fullPage: true });

  // 2. 常用字打字页（输入两个字后的实时状态）
  await page.goto(BASE + '/#/typing/char?unit=1', { waitUntil: 'networkidle' });
  await page.waitForSelector('.char-panel .cp-target .char');
  const t1 = await page.$eval('.cp-target', el => el.textContent.trim());
  await page.keyboard.type(t1);
  await page.waitForTimeout(1100);
  const t2 = await page.$eval('.cp-target', el => el.textContent.trim());
  await page.keyboard.type(t2);
  await page.waitForTimeout(1100);
  await page.screenshot({ path: OUT + '/char-typing.png' });

  // 3. 中文文章打字页（实时 CPM + 准确率）
  await page.goto(BASE + '/#/typing/chinese/51', { waitUntil: 'networkidle' });
  await page.waitForSelector('.code-panel.chinese-panel .char');
  await page.keyboard.type('千里之行');
  await page.waitForTimeout(1300);
  await page.screenshot({ path: OUT + '/chinese-typing.png' });

  await browser.close();
  console.log('screenshots done');
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
