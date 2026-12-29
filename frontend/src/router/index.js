import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue')
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/index.vue'), meta: { title: '首页' } },
      { path: 'system/user', name: 'SystemUser', component: () => import('@/views/system/user/index.vue'), meta: { title: '用户管理' } },
      { path: 'system/role', name: 'SystemRole', component: () => import('@/views/system/role/index.vue'), meta: { title: '角色管理' } },
      { path: 'system/store', name: 'SystemStore', component: () => import('@/views/system/store/index.vue'), meta: { title: '门店管理' } },
      { path: 'system/menu', name: 'SystemMenu', component: () => import('@/views/system/menu/index.vue'), meta: { title: '菜单管理' } },
      { path: 'drug/category', name: 'DrugCategory', component: () => import('@/views/drug/category/index.vue'), meta: { title: '药品分类' } },
      { path: 'drug/info', name: 'DrugInfo', component: () => import('@/views/drug/info/index.vue'), meta: { title: '药品档案' } },
      { path: 'drug/supplier', name: 'DrugSupplier', component: () => import('@/views/drug/supplier/index.vue'), meta: { title: '供应商管理' } },
      { path: 'stock/list', name: 'StockList', component: () => import('@/views/stock/list/index.vue'), meta: { title: '库存查询' } },
      { path: 'stock/purchase', name: 'StockPurchase', component: () => import('@/views/stock/purchase/index.vue'), meta: { title: '采购管理' } },
      { path: 'stock/stockin', name: 'StockIn', component: () => import('@/views/stock/stockin/index.vue'), meta: { title: '入库记录' } },
      { path: 'sale/pos', name: 'SalePos', component: () => import('@/views/sale/pos/index.vue'), meta: { title: '销售收银' } },
      { path: 'sale/order', name: 'SaleOrder', component: () => import('@/views/sale/order/index.vue'), meta: { title: '销售记录' } },
      { path: 'sale/member', name: 'SaleMember', component: () => import('@/views/sale/member/index.vue'), meta: { title: '会员管理' } },
      { path: 'sale/activity', name: 'SaleActivity', component: () => import('@/views/sale/activity/index.vue'), meta: { title: '优惠活动' } },
      { path: 'system/config', name: 'SystemConfig', component: () => import('@/views/system/config/index.vue'), meta: { title: '系统参数' } },
      { path: 'system/log', name: 'SystemLog', component: () => import('@/views/system/log/index.vue'), meta: { title: '操作日志' } },
      { path: 'system/backup', name: 'SystemBackup', component: () => import('@/views/system/backup/index.vue'), meta: { title: '数据备份' } },
      { path: 'stock/purchaseplan', name: 'StockPurchasePlan', component: () => import('@/views/stock/purchaseplan/index.vue'), meta: { title: '采购计划' } },
      { path: 'stock/stockout', name: 'StockOutPage', component: () => import('@/views/stock/stockout/index.vue'), meta: { title: '药品出库' } },
      { path: 'delivery/transfer', name: 'DeliveryTransfer', component: () => import('@/views/delivery/transfer/index.vue'), meta: { title: '库存调拨' } },
      { path: 'delivery/order', name: 'DeliveryOrderPage', component: () => import('@/views/delivery/order/index.vue'), meta: { title: '配送管理' } },
      { path: 'finance/payment', name: 'FinancePayment', component: () => import('@/views/finance/payment/index.vue'), meta: { title: '收付款管理' } },
      { path: 'finance/report', name: 'FinanceReport', component: () => import('@/views/finance/report/index.vue'), meta: { title: '财务报表' } },
      { path: 'finance/expense', name: 'FinanceExpense', component: () => import('@/views/finance/expense/index.vue'), meta: { title: '费用报销' } },
      { path: 'stock/check', name: 'StockCheck', component: () => import('@/views/stock/check/index.vue'), meta: { title: '库存盘点' } },
      { path: 'sale/return', name: 'SaleReturn', component: () => import('@/views/sale/return/index.vue'), meta: { title: '销售退货' } },
      { path: 'warehouse/stock', name: 'WarehouseStock', component: () => import('@/views/warehouse/stock/index.vue'), meta: { title: '仓库库存' } },
      { path: 'warehouse/outbound', name: 'WarehouseOutbound', component: () => import('@/views/warehouse/outbound/index.vue'), meta: { title: '仓库发货' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  next()
})

export default router
