import request from '@/utils/request'

export function pageUser(params) {
  return request({ url: '/user/page', method: 'get', params })
}
export function addUser(data) {
  return request({ url: '/user', method: 'post', data })
}
export function updateUser(data) {
  return request({ url: '/user', method: 'put', data })
}
export function deleteUser(id) {
  return request({ url: `/user/${id}`, method: 'delete' })
}
export function resetPassword(id, password) {
  return request({ url: `/user/resetPassword/${id}`, method: 'put', params: { password } })
}
