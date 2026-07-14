const http = require('http')
const fs = require('fs')
const path = require('path')
const zlib = require('zlib')

const root = path.resolve(__dirname, '..')
const dist = path.join(root, 'frontend', 'dist')
const port = Number(process.env.PORT || 8090)
const backend = process.env.BACKEND_ORIGIN || 'http://127.0.0.1:8080'
const backendAgent = new http.Agent({
  keepAlive: true,
  maxSockets: Number(process.env.PROXY_MAX_SOCKETS || 256),
  maxFreeSockets: Number(process.env.PROXY_MAX_FREE_SOCKETS || 64),
  timeout: Number(process.env.PROXY_AGENT_TIMEOUT_MS || 10000)
})

const fileCache = new Map()

const types = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2'
}

function sendFile(req, res, file) {
  const ext = path.extname(file)
  const stat = fs.statSync(file)
  const etag = `"${stat.size}-${Number(stat.mtimeMs).toString(36)}"`
  if (req.headers['if-none-match'] === etag) {
    res.writeHead(304)
    res.end()
    return
  }

  const isText = ['.html', '.js', '.css', '.json', '.svg'].includes(ext)
  const acceptEncoding = req.headers['accept-encoding'] || ''
  const br = isText && /\bbr\b/.test(acceptEncoding)
  const gzip = !br && isText && /\bgzip\b/.test(acceptEncoding)
  const encoding = br ? 'br' : gzip ? 'gz' : 'raw'
  const cacheKey = `${file}:${etag}:${encoding}`
  let body = fileCache.get(cacheKey)

  if (!body) {
    const raw = fs.readFileSync(file)
    body = br ? zlib.brotliCompressSync(raw, {
      params: {
        [zlib.constants.BROTLI_PARAM_QUALITY]: 5
      }
    }) : gzip ? zlib.gzipSync(raw, { level: 6 }) : raw
    fileCache.set(cacheKey, body)
    if (fileCache.size > 200) {
      fileCache.delete(fileCache.keys().next().value)
    }
  }

  res.writeHead(200, {
    'Content-Type': types[ext] || 'application/octet-stream',
    'Cache-Control': ext === '.html' ? 'no-cache' : 'public, max-age=31536000, immutable',
    'ETag': etag,
    'Content-Length': body.length,
    'X-Content-Type-Options': 'nosniff',
    'X-Frame-Options': 'DENY',
    'Referrer-Policy': 'strict-origin-when-cross-origin',
    'Permissions-Policy': 'camera=(), microphone=(), geolocation=()',
    'Content-Security-Policy': "default-src 'self'; img-src 'self' data: https:; font-src 'self' data: https:; connect-src 'self' https:; style-src 'self' 'unsafe-inline'; script-src 'self'; frame-ancestors 'none'",
    ...(br ? { 'Content-Encoding': 'br', 'Vary': 'Accept-Encoding' } : {}),
    ...(gzip ? { 'Content-Encoding': 'gzip', 'Vary': 'Accept-Encoding' } : {})
  })
  res.end(body)
}

function safeJsonError(res, status, message) {
  if (res.headersSent || res.writableEnded) {
    res.destroy()
    return
  }
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8' })
  res.end(JSON.stringify({ code: status, msg: message, data: null }))
}

function proxyApi(req, res) {
  const target = new URL(req.url, backend)
  const proxyReq = http.request(target, {
    method: req.method,
    headers: { ...req.headers, host: target.host },
    agent: backendAgent,
    timeout: Number(process.env.PROXY_TIMEOUT_MS || 10000)
  }, proxyRes => {
    if (res.headersSent || res.writableEnded) {
      proxyRes.resume()
      return
    }
    res.writeHead(proxyRes.statusCode || 500, proxyRes.headers)
    proxyRes.pipe(res)
  })

  proxyReq.on('error', err => {
    safeJsonError(res, 502, `Backend service unavailable: ${err.message}`)
  })
  proxyReq.on('timeout', () => {
    proxyReq.destroy(new Error('Backend request timeout'))
  })
  res.on('close', () => {
    if (!proxyReq.destroyed && !res.writableEnded) {
      proxyReq.destroy()
    }
  })
  req.pipe(proxyReq)
}

http.createServer((req, res) => {
  if (req.url.startsWith('/api/')) {
    proxyApi(req, res)
    return
  }

  const urlPath = decodeURIComponent(req.url.split('?')[0])
  const safePath = path.normalize(urlPath).replace(/^(\.\.[/\\])+/, '')
  let file = path.join(dist, safePath)
  if (urlPath === '/' || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
    file = path.join(dist, 'index.html')
  }
  sendFile(req, res, file)
}).listen(port, '0.0.0.0', () => {
  console.log(`Production preview running at http://127.0.0.1:${port}`)
})
