import { reactive } from 'vue'

export const routeLoading = reactive({ visible: true })

let startedAt = Date.now()
let finishTimer = 0

export function startRouteLoading() {
  window.clearTimeout(finishTimer)
  startedAt = Date.now()
  routeLoading.visible = true
}

export function finishRouteLoading() {
  const elapsed = Date.now() - startedAt
  const delay = Math.max(0, 260 - elapsed)

  window.clearTimeout(finishTimer)
  finishTimer = window.setTimeout(() => {
    routeLoading.visible = false
  }, delay)
}
