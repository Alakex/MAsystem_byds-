import request from '@/utils/request'

export function pagePlan(params) {
  return request({ url: '/purchasePlan/page', method: 'get', params })
}
export function planDetail(id) {
  return request({ url: `/purchasePlan/${id}`, method: 'get' })
}
export function createPlan(data) {
  return request({ url: '/purchasePlan', method: 'post', data })
}
export function submitPlan(id) {
  return request({ url: `/purchasePlan/submit/${id}`, method: 'put' })
}
export function convertPlan(id) {
  return request({ url: `/purchasePlan/convert/${id}`, method: 'put' })
}
export function cancelPlan(id) {
  return request({ url: `/purchasePlan/cancel/${id}`, method: 'put' })
}
