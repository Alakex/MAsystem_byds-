import request from '@/utils/request'

export function pageStore(params) {
  return request({ url: '/store/page', method: 'get', params })
}
export function listStore() {
  return request({ url: '/store/list', method: 'get' })
}
export function addStore(data) {
  return request({ url: '/store', method: 'post', data })
}
export function updateStore(data) {
  return request({ url: '/store', method: 'put', data })
}
export function deleteStore(id) {
  return request({ url: `/store/${id}`, method: 'delete' })
}
