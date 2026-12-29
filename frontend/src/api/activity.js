import request from '@/utils/request'

export function pageActivity(params) {
  return request({ url: '/activity/page', method: 'get', params })
}
export function listActivity() {
  return request({ url: '/activity/list', method: 'get' })
}
export function addActivity(data) {
  return request({ url: '/activity', method: 'post', data })
}
export function updateActivity(data) {
  return request({ url: '/activity', method: 'put', data })
}
export function deleteActivity(id) {
  return request({ url: `/activity/${id}`, method: 'delete' })
}
