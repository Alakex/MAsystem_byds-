import request from '@/utils/request'

export function pageDrug(params) {
  return request({ url: '/drug/page', method: 'get', params })
}
export function listDrug(params) {
  return request({ url: '/drug/list', method: 'get', params })
}
export function getDrug(id) {
  return request({ url: `/drug/${id}`, method: 'get' })
}
export function addDrug(data) {
  return request({ url: '/drug', method: 'post', data })
}
export function updateDrug(data) {
  return request({ url: '/drug', method: 'put', data })
}
export function deleteDrug(id) {
  return request({ url: `/drug/${id}`, method: 'delete' })
}
