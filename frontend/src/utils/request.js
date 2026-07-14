import axios from 'axios'
import { Toast } from './vantFeedback'
import { trackApi } from './monitor'
import { beginNetworkActivity, finishNetworkActivity } from './networkActivity'

function traceId() {
  return `${Date.now().toString(36)}${Math.random().toString(36).slice(2, 10)}`
}

const service = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || '/api',
  timeout: 10000
})

const pendingGetRequests = new Map()

function requestKey(config) {
  return `${config.method || 'get'}:${config.url}:${JSON.stringify(config.params || {})}`
}

service.interceptors.request.use(config => {
  beginNetworkActivity()
  config.metadata = { start: Date.now() }
  config.headers['X-Trace-Id'] = traceId()
  const token = sessionStorage.getItem('token') || localStorage.getItem('token')
  if (token) config.headers.token = token
  if ((config.method || 'get').toLowerCase() === 'get') {
    const key = requestKey(config)
    if (pendingGetRequests.has(key)) {
      pendingGetRequests.get(key).abort()
    }
    const controller = new AbortController()
    config.signal = controller.signal
    config.metadata.pendingKey = key
    pendingGetRequests.set(key, controller)
  }
  return config
})

service.interceptors.response.use(response => {
  finishNetworkActivity()
  if (response.config.metadata.pendingKey) {
    pendingGetRequests.delete(response.config.metadata.pendingKey)
  }
  trackApi(response.config, response, null, Date.now() - response.config.metadata.start)
  const data = response.data
  if (data.code !== 200) {
    Toast(data.msg || 'Request failed')
    if (data.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('role')
      sessionStorage.removeItem('userId')
      window.location.href = '/login'
    }
    return Promise.reject(data)
  }
  return data
}, error => {
  finishNetworkActivity()
  if (error.config?.metadata?.pendingKey) {
    pendingGetRequests.delete(error.config.metadata.pendingKey)
  }
  if (error.code === 'ERR_CANCELED') {
    return Promise.reject(error)
  }
  trackApi(error.config || {}, null, error, Date.now() - (error.config?.metadata?.start || Date.now()))
  Toast(error.response?.data?.msg || 'Network error')
  return Promise.reject(error)
})

export default service
