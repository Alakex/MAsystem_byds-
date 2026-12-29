import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 文件下载工具
 * 后端导出接口直接返回二进制流，不能走 request.js 的 JSON 响应拦截器
 * @param {string} url    /export/xxx
 * @param {object} params 查询参数(含 format=xlsx|pdf)
 * @param {string} fallbackName 后端未返回文件名时的兜底名称
 */
export function downloadFile(url, params = {}, fallbackName = 'export') {
  return axios({
    url: `/api${url}`,
    method: 'get',
    params,
    responseType: 'blob',
    timeout: 60000,
    headers: {
      Authorization: localStorage.getItem('token') || ''
    }
  }).then((response) => {
    const blob = new Blob([response.data])
    // 后端出错时会返回 JSON，这里做一次兜底提示
    if (blob.type && blob.type.indexOf('application/json') >= 0) {
      return blob.text().then((text) => {
        let msg = '导出失败'
        try {
          msg = JSON.parse(text).message || msg
        } catch (e) {
          // ignore
        }
        ElMessage.error(msg)
        return Promise.reject(new Error(msg))
      })
    }
    const fileName = resolveName(response.headers['content-disposition'], fallbackName)
    const link = document.createElement('a')
    const href = window.URL.createObjectURL(blob)
    link.href = href
    link.download = fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(href)
    ElMessage.success('导出成功')
    return true
  }).catch((error) => {
    if (error && error.message && error.message !== 'Network Error') {
      ElMessage.error(error.message)
    } else {
      ElMessage.error('导出失败，请稍后重试')
    }
    return Promise.reject(error)
  })
}

function resolveName(disposition, fallback) {
  if (!disposition) {
    return fallback
  }
  const utf8 = /filename\*=UTF-8''([^;]+)/i.exec(disposition)
  if (utf8 && utf8[1]) {
    try {
      return decodeURIComponent(utf8[1])
    } catch (e) {
      // ignore
    }
  }
  const plain = /filename="?([^";]+)"?/i.exec(disposition)
  if (plain && plain[1]) {
    try {
      return decodeURIComponent(plain[1])
    } catch (e) {
      return plain[1]
    }
  }
  return fallback
}

/**
 * 便捷方法: 传 xlsx / pdf
 */
export function exportData(url, params, format, fallbackName) {
  const ext = format === 'pdf' ? 'pdf' : 'xlsx'
  return downloadFile(url, { ...params, format: ext }, `${fallbackName || 'export'}.${ext}`)
}
