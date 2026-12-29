import request from '@/utils/request'

export function menuTree() {
  return request({ url: '/menu/tree', method: 'get' })
}
export function addMenu(data) {
  return request({ url: '/menu', method: 'post', data })
}
export function updateMenu(data) {
  return request({ url: '/menu', method: 'put', data })
}
export function deleteMenu(id) {
  return request({ url: `/menu/${id}`, method: 'delete' })
}
