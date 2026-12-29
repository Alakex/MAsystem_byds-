import request from '@/utils/request'

export function pageStock(params) {
  return request({ url: '/stock/page', method: 'get', params })
}
