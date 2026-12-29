import request from '@/utils/request'

export function listHealth(memberId) {
  return request({ url: `/health/${memberId}`, method: 'get' })
}
export function addHealth(data) {
  return request({ url: '/health', method: 'post', data })
}
export function updateHealth(data) {
  return request({ url: '/health', method: 'put', data })
}
export function deleteHealth(id) {
  return request({ url: `/health/${id}`, method: 'delete' })
}
