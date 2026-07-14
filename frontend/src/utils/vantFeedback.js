import { showConfirmDialog, showSuccessToast, showToast } from 'vant'

export function Toast(message) {
  return showToast(message)
}

Toast.success = function success(message) {
  return showSuccessToast(message)
}

export const Dialog = {
  confirm(options) {
    return showConfirmDialog(options)
  }
}
