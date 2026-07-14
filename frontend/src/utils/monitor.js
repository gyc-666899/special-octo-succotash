const queue = []
let timer = null

const apiSampleRate = Number(process.env.VUE_APP_MONITOR_API_SAMPLE_RATE || 0.1)
const slowApiThreshold = Number(process.env.VUE_APP_MONITOR_SLOW_API_MS || 1000)
const longTaskThreshold = Number(process.env.VUE_APP_MONITOR_LONG_TASK_MS || 120)
const longTaskEnabled = process.env.VUE_APP_MONITOR_LONG_TASK_ENABLED === 'true'

function baseEvent(type, payload = {}) {
  return {
    type,
    payload,
    url: window.location.href,
    ua: navigator.userAgent,
    ts: Date.now()
  }
}

function flush() {
  timer = null
  if (!queue.length) return
  const events = queue.splice(0, queue.length)
  const body = JSON.stringify(events)
  const url = `${process.env.VUE_APP_API_BASE_URL || '/api'}/monitor/client`
  if (navigator.sendBeacon) {
    navigator.sendBeacon(url, new Blob([body], { type: 'application/json' }))
    return
  }
  fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body,
    keepalive: true
  }).catch(() => {})
}

function scheduleFlush() {
  if (timer) return
  if (window.requestIdleCallback) {
    timer = window.requestIdleCallback(() => {
      timer = null
      flush()
    }, { timeout: 4000 })
    return
  }
  timer = window.setTimeout(flush, 2000)
}

export function report(type, payload) {
  if (process.env.VUE_APP_MONITOR_ENABLED === 'false') return
  queue.push(baseEvent(type, payload))
  if (queue.length >= 12) {
    flush()
    return
  }
  scheduleFlush()
}

export function trackApi(config, response, error, cost) {
  const status = response?.status || error?.response?.status || 0
  const code = response?.data?.code || error?.response?.data?.code
  const shouldReport = status >= 400 || code >= 400 || cost >= slowApiThreshold || Math.random() < apiSampleRate
  if (!shouldReport) return
  report('api', {
    method: config?.method,
    url: config?.url,
    status,
    code,
    cost
  })
}

export function initMonitor() {
  window.addEventListener('error', event => {
    report(event.target && event.target !== window ? 'resource_error' : 'js_error', {
      message: event.message || '资源加载失败',
      filename: event.filename || event.target?.src || event.target?.href,
      line: event.lineno,
      column: event.colno
    })
  }, true)

  window.addEventListener('unhandledrejection', event => {
    report('promise_error', {
      message: event.reason?.message || String(event.reason || '未捕获 Promise 异常')
    })
  })

  window.addEventListener('load', () => {
    window.setTimeout(() => {
      const nav = performance.getEntriesByType && performance.getEntriesByType('navigation')[0]
      if (!nav) return
      report('performance', {
        dns: Math.round(nav.domainLookupEnd - nav.domainLookupStart),
        tcp: Math.round(nav.connectEnd - nav.connectStart),
        ttfb: Math.round(nav.responseStart - nav.requestStart),
        domReady: Math.round(nav.domContentLoadedEventEnd),
        load: Math.round(nav.loadEventEnd)
      })
    }, 0)
  })

  if ('PerformanceObserver' in window) {
    try {
      const observer = new PerformanceObserver(list => {
        list.getEntries().forEach(entry => {
          if (entry.entryType === 'largest-contentful-paint') {
            report('web_vital', { name: 'LCP', value: Math.round(entry.startTime) })
          }
          if (entry.entryType === 'first-input') {
            report('web_vital', { name: 'FID', value: Math.round(entry.processingStart - entry.startTime) })
          }
          if (entry.entryType === 'longtask' && longTaskEnabled && entry.duration >= longTaskThreshold) {
            report('long_task', { duration: Math.round(entry.duration), start: Math.round(entry.startTime) })
          }
        })
      })
      observer.observe({
        entryTypes: longTaskEnabled
          ? ['largest-contentful-paint', 'first-input', 'longtask']
          : ['largest-contentful-paint', 'first-input']
      })
    } catch (e) {
      // Monitoring must never affect the business page.
    }
  }
}

window.addEventListener('pagehide', flush)
