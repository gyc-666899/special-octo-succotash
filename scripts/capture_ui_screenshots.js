const path = require('path')
const fs = require('fs')
const { chromium } = require(process.env.PW_MODULE)

const base = 'http://127.0.0.1:8081'
const output = path.resolve(__dirname, '..', 'docs', 'generated', 'screenshots')
fs.mkdirSync(output, { recursive: true })

async function settle(page) {
  await page.waitForLoadState('networkidle').catch(() => {})
  await page.waitForTimeout(800)
}

async function login(page, jobNo, password) {
  await page.goto(`${base}/login`, { waitUntil: 'domcontentloaded' })
  const result = await page.evaluate(async ({ jobNo, password }) => {
    const response = await fetch('/api/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ jobNo, password })
    })
    return response.json()
  }, { jobNo, password })
  if (result.code !== 200) throw new Error(`Login failed: ${result.msg}`)
  await page.evaluate(data => {
    sessionStorage.setItem('token', data.token)
    sessionStorage.setItem('role', data.user.role)
    sessionStorage.setItem('userId', data.user.id)
    localStorage.setItem('token', data.token)
    localStorage.setItem('role', data.user.role)
    localStorage.setItem('userId', data.user.id)
  }, result.data)
  await page.goto(`${base}${result.data.user.role === 'ADMIN' ? '/admin' : '/index'}`)
  await settle(page)
}

async function shot(page, name, route) {
  await page.goto(`${base}${route}`, { waitUntil: 'domcontentloaded' })
  await settle(page)
  await page.screenshot({ path: path.join(output, `${name}.png`), fullPage: false })
  console.log(`${name}: ${page.url()}`)
}

async function main() {
  const browser = await chromium.launch({
    headless: true,
    executablePath: process.env.BROWSER_PATH || chromium.executablePath()
  })
  try {
    const mobile = await browser.newContext({
      viewport: { width: 390, height: 844 },
      deviceScaleFactor: 1,
      isMobile: true,
      hasTouch: true,
      userAgent: 'Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/124 Mobile Safari/537.36'
    })
    const m = await mobile.newPage()
    await m.goto(`${base}/login`, { waitUntil: 'domcontentloaded' }); await settle(m)
    await m.screenshot({ path: path.join(output, 'mobile-login.png'), fullPage: false })
    await login(m, '1001', '123456')
    for (const [name, route] of [
      ['mobile-index', '/index'],
      ['mobile-form', '/form?batchId=1&batchName=2026%20年辅导员基础信息采集'],
      ['mobile-record', '/record'],
      ['mobile-ai', '/ai'],
      ['mobile-contact', '/contact'],
      ['mobile-mine', '/mine'],
      ['mobile-mail', '/mail']
    ]) await shot(m, name, route)
    await mobile.close()

    const desktop = await browser.newContext({ viewport: { width: 1440, height: 900 }, deviceScaleFactor: 1 })
    const d = await desktop.newPage()
    await login(d, 'admin', '123456')
    await shot(d, 'desktop-admin', '/admin')
    await shot(d, 'desktop-index', '/index')
    await desktop.close()
  } finally {
    await browser.close()
  }
}

main().catch(error => {
  console.error(error)
  process.exit(1)
})
