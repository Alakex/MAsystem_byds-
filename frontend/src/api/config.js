import request from '@/utils/request'

export function pageConfig(params) {
  return request({ url: '/config/page', method: 'get', params })
}
export function addConfig(data) {
  return request({ url: '/config', method: 'post', data })
}
export function updateConfig(data) {
  return request({ url: '/config', method: 'put', data })
}
export function deleteConfig(id) {
  return request({ url: `/config/${id}`, method: 'delete' })
}
