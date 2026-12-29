import request from '@/utils/request'

export function pageRole(params) {
  return request({ url: '/role/page', method: 'get', params })
}
export function listRole() {
  return request({ url: '/role/list', method: 'get' })
}
export function addRole(data) {
  return request({ url: '/role', method: 'post', data })
}
export function updateRole(data) {
  return request({ url: '/role', method: 'put', data })
}
export function deleteRole(id) {
  return request({ url: `/role/${id}`, method: 'delete' })
}
export function assignMenus(data) {
  return request({ url: '/role/assignMenus', method: 'put', data })
}
export function roleMenuIds(roleId) {
  return request({ url: `/role/menuIds/${roleId}`, method: 'get' })
}
