import request from '@/utils/request'

export function pagePurchase(params) {
  return request({ url: '/purchase/page', method: 'get', params })
}
export function purchaseDetail(id) {
  return request({ url: `/purchase/${id}`, method: 'get' })
}
export function createPurchase(data) {
  return request({ url: '/purchase', method: 'post', data })
}
export function auditPurchase(id) {
  return request({ url: `/purchase/audit/${id}`, method: 'put' })
}
export function confirmPurchase(id) {
  return request({ url: `/purchase/confirm/${id}`, method: 'put' })
}
export function cancelPurchase(id) {
  return request({ url: `/purchase/cancel/${id}`, method: 'put' })
}
