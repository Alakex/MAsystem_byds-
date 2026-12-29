import request from '@/utils/request'

export function pagePayment(params) {
  return request({ url: '/finance/page', method: 'get', params })
}
export function createPayment(data) {
  return request({ url: '/finance', method: 'post', data })
}
export function reconcile() {
  return request({ url: '/finance/reconcile', method: 'get' })
}
export function financeReport() {
  return request({ url: '/finance/report', method: 'get' })
}
