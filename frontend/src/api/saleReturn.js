import request from '@/utils/request'

export function pageReturn(params) {
  return request({ url: '/saleReturn/page', method: 'get', params })
}
export function returnDetail(id) {
  return request({ url: `/saleReturn/${id}`, method: 'get' })
}
export function createReturn(data) {
  return request({ url: '/saleReturn', method: 'post', data })
}
