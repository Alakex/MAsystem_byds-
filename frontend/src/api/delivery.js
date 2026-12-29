import request from '@/utils/request'

export function pageDelivery(params) {
  return request({ url: '/delivery/page', method: 'get', params })
}
export function deliveryDetail(id) {
  return request({ url: `/delivery/${id}`, method: 'get' })
}
export function createDelivery(data) {
  return request({ url: '/delivery', method: 'post', data })
}
/** 仓库发货: 创建调拨单并立即出库 */
export function transferOutDelivery(data) {
  return request({ url: '/delivery/transferOut', method: 'post', data })
}
export function outboundDelivery(id) {
  return request({ url: `/delivery/outbound/${id}`, method: 'put' })
}
export function receiveDelivery(id) {
  return request({ url: `/delivery/receive/${id}`, method: 'put' })
}
export function cancelDelivery(id) {
  return request({ url: `/delivery/cancel/${id}`, method: 'put' })
}
export function deliveryTrack(id) {
  return request({ url: `/delivery/track/${id}`, method: 'get' })
}
export function addDeliveryTrack(id, data) {
  return request({ url: `/delivery/track/${id}`, method: 'post', data })
}
