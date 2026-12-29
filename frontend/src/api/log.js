import request from '@/utils/request'

export function pageLog(params) {
  return request({ url: '/log/page', method: 'get', params })
}
export function deleteLog(id) {
  return request({ url: `/log/${id}`, method: 'delete' })
}
