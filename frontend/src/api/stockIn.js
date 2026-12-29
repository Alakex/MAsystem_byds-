import request from '@/utils/request'

export function pageStockIn(params) {
  return request({ url: '/stockIn/page', method: 'get', params })
}
