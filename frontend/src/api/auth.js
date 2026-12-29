import request from '@/utils/request'

export function login(data) {
  return request({ url: '/auth/login', method: 'post', data })
}

export function getInfo() {
  return request({ url: '/auth/info', method: 'get' })
}

export function changePassword(data) {
  return request({ url: '/auth/password', method: 'post', data })
}
