import { reactive } from 'vue'

export const networkActivity = reactive({ visible: false })

let pendingCount = 0
let showTimer = 0
let hideTimer = 0

export function beginNetworkActivity() {
  pendingCount += 1
  window.clearTimeout(hideTimer)
  if (pendingCount !== 1) return

  showTimer = window.setTimeout(() => {
    if (pendingCount > 0) networkActivity.visible = true
  }, 140)
}

export function finishNetworkActivity() {
  pendingCount = Math.max(0, pendingCount - 1)
  if (pendingCount > 0) return

  window.clearTimeout(showTimer)
  hideTimer = window.setTimeout(() => {
    networkActivity.visible = false
  }, 160)
}
