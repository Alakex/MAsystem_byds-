import request from '@/utils/request'

export function dashboardOverview() {
  return request({ url: '/dashboard/overview', method: 'get' })
}

// 首页工作台: 后端按当前登录角色返回对应口径的数据
export function dashboardWorkbench() {
  return request({ url: '/dashboard/workbench', method: 'get' })
}

// 左侧菜单小红点: 按门店口径返回各类待处理数量
export function dashboardBadges() {
  return request({ url: '/dashboard/badges', method: 'get' })
}
