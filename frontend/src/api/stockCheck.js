import request from '@/utils/request'

export function pageCheck(params) {
  return request({ url: '/stockCheck/page', method: 'get', params })
}
export function checkDetail(id) {
  return request({ url: `/stockCheck/${id}`, method: 'get' })
}
export function createCheck(data) {
  return request({ url: '/stockCheck', method: 'post', data })
}
export function updateCheckItems(id, items) {
  return request({ url: `/stockCheck/items/${id}`, method: 'put', data: items })
}
export function confirmCheck(id) {
  return request({ url: `/stockCheck/confirm/${id}`, method: 'put' })
}
export function cancelCheck(id) {
  return request({ url: `/stockCheck/cancel/${id}`, method: 'put' })
}
