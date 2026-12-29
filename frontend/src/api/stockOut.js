import request from '@/utils/request'

export function pageStockOut(params) {
  return request({ url: '/stockOut/page', method: 'get', params })
}
export function createStockOut(data) {
  return request({ url: '/stockOut', method: 'post', data })
}
