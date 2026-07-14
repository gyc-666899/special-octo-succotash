import request from '@/utils/request'

const shortCache = new Map()

function cached(key, ttl, loader) {
  const now = Date.now()
  const hit = shortCache.get(key)
  if (hit && now - hit.time < ttl) return hit.promise
  const promise = loader().catch(error => {
    shortCache.delete(key)
    throw error
  })
  shortCache.set(key, { time: now, promise })
  return promise
}

export const login = data => request({ url: '/login', method: 'post', data })
export const register = data => request({ url: '/register', method: 'post', data })
export const getDashboard = () => cached('dashboard', 30000, () => request({ url: '/dashboard/overview' }))
export const getAnnouncements = params => cached(`announcements:${JSON.stringify(params || {})}`, 30000, () => request({ url: '/announcement/latest', params }))
export const getMe = () => request({ url: '/user/me' })
export const saveMe = data => request({ url: '/user/me', method: 'put', data })
export const getBatchList = params => request({ url: '/batch/list', params })
export const getBatch = id => request({ url: `/batch/${id}` })
export const getBatchRecord = batchId => request({ url: `/record/batch/${batchId}` })
export const submitBatch = batchId => request({ url: `/record/submit/${batchId}`, method: 'post' })
export const cancelBatch = batchId => request({ url: `/record/cancel/${batchId}`, method: 'post' })
export const getBatchRecords = () => request({ url: '/record/batch' })
export const getChanges = () => request({ url: '/change/list' })
export const submitChange = data => request({ url: '/change', method: 'post', data })
export const getExpList = () => request({ url: '/exp/list' })
export const addWork = data => request({ url: '/exp/work', method: 'post', data })
export const updateWork = (id, data) => request({ url: `/exp/work/${id}`, method: 'put', data })
export const deleteWork = id => request({ url: `/exp/work/${id}`, method: 'delete' })
export const addStudy = data => request({ url: '/exp/study', method: 'post', data })
export const updateStudy = (id, data) => request({ url: `/exp/study/${id}`, method: 'put', data })
export const deleteStudy = id => request({ url: `/exp/study/${id}`, method: 'delete' })
export const getContacts = params => request({ url: '/contact/list', params })
export const getContact = id => request({ url: `/contact/${id}` })
export const uploadFile = data => request({ url: '/upload', method: 'post', data })
const dictCache = new Map()
export const getDict = type => {
  const cached = dictCache.get(type)
  const now = Date.now()
  if (cached && now - cached.time < 5 * 60 * 1000) {
    return cached.promise
  }
  const promise = request({ url: `/dict/${type}` }).catch(error => {
    dictCache.delete(type)
    throw error
  })
  dictCache.set(type, { time: now, promise })
  return promise
}
export const getAiProfileReport = () => request({ url: '/ai/profile-report' })
export const polishText = data => request({ url: '/ai/polish', method: 'post', data })
export const askAi = data => request({ url: '/ai/assistant', method: 'post', data })
export const getMailStatus = () => request({ url: '/mail/status' })
export const testMailConnection = () => request({ url: '/mail/test' })
export const getMailInbox = params => request({ url: '/mail/inbox', params })
export const sendMail = data => request({ url: '/mail/send', method: 'post', data })
export const adminStats = () => request({ url: '/admin/stats' })
export const adminAnalytics = params => request({ url: '/admin/analytics', params })
export const adminUsers = params => request({ url: '/admin/users', params })
export const adminUserProfile = id => request({ url: `/admin/users/${id}/profile` })
export const adminSaveUser = data => request({ url: '/admin/users', method: 'post', data })
export const adminDeleteUser = id => request({ url: `/admin/users/${id}`, method: 'delete' })
export const adminBatches = () => request({ url: '/admin/batches' })
export const adminSaveBatch = data => request({ url: '/admin/batches', method: 'post', data })
export const adminDeleteBatch = id => request({ url: `/admin/batches/${id}`, method: 'delete' })
export const adminRecords = params => request({ url: '/admin/records', params })
export const adminApproveRecord = id => request({ url: `/admin/records/${id}/approve`, method: 'post' })
export const adminRejectRecord = (id, data) => request({ url: `/admin/records/${id}/reject`, method: 'post', data })
export const adminChanges = params => request({ url: '/admin/changes', params })
export const adminApproveChange = id => request({ url: `/admin/changes/${id}/approve`, method: 'post' })
export const adminRejectChange = (id, data) => request({ url: `/admin/changes/${id}/reject`, method: 'post', data })
export const adminAnnouncements = () => request({ url: '/admin/announcements' })
export const adminSaveAnnouncement = data => request({ url: '/admin/announcements', method: 'post', data })
export const adminDeleteAnnouncement = id => request({ url: `/admin/announcements/${id}`, method: 'delete' })
