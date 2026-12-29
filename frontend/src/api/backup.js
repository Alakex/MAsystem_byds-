import request from '@/utils/request'

export function exportBackup() {
  return request({ url: '/backup/export', method: 'get' })
}

export function importBackup(jsonText) {
  return request({
    url: '/backup/import',
    method: 'post',
    data: jsonText,
    headers: { 'Content-Type': 'application/json;charset=UTF-8' }
  })
}
