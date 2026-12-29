import request from '@/utils/request'

export function pageMember(params) {
  return request({ url: '/member/page', method: 'get', params })
}
export function listMember() {
  return request({ url: '/member/list', method: 'get' })
}
export function getMember(id) {
  return request({ url: `/member/${id}`, method: 'get' })
}
export function addMember(data) {
  return request({ url: '/member', method: 'post', data })
}
export function updateMember(data) {
  return request({ url: '/member', method: 'put', data })
}
export function deleteMember(id) {
  return request({ url: `/member/${id}`, method: 'delete' })
}
export function memberPointsLog(memberId) {
  return request({ url: `/member/pointsLog/${memberId}`, method: 'get' })
}
