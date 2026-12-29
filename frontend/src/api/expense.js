import request from '@/utils/request'

export function pageExpense(params) {
  return request({ url: '/expense/page', method: 'get', params })
}
export function createExpense(data) {
  return request({ url: '/expense', method: 'post', data })
}
export function approveExpense(id) {
  return request({ url: `/expense/approve/${id}`, method: 'put' })
}
export function rejectExpense(id) {
  return request({ url: `/expense/reject/${id}`, method: 'put' })
}
export function payExpense(id) {
  return request({ url: `/expense/pay/${id}`, method: 'put' })
}
