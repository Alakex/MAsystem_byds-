import request from '@/utils/request'

export function pageSale(params) {
  return request({ url: '/sale/page', method: 'get', params })
}
export function saleDetail(id) {
  return request({ url: `/sale/${id}`, method: 'get' })
}
export function createSale(data) {
  return request({ url: '/sale', method: 'post', data })
}
