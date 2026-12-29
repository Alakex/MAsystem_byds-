<template>
  <div class="dashboard">
    <!-- 顶部标题 -->
    <div class="page-head">
      <div>
        <div class="page-title">{{ headTitle }}</div>
        <div class="page-sub">{{ data.today }} · {{ headSub }}</div>
      </div>
      <div class="role-badge" :class="'role-' + roleKey">{{ roleName }}</div>
    </div>

    <!-- ==================== 过期批次警示 ==================== -->
    <el-alert
      v-if="expiredCount > 0"
      class="expire-alert"
      type="error"
      show-icon
      :closable="false"
      @click="go('/stock/list?expiryStatus=2')"
    >
      <template #title>
        <span class="expire-text">过期警示：当前有 {{ expiredCount }} 个批次已过期，禁止销售，请及时下架或报损处理。</span>
        <span class="expire-link">点击查看详情 »</span>
      </template>
    </el-alert>

    <!-- ==================== 统计卡片(按角色不同) ==================== -->
    <el-row :gutter="16">
      <el-col v-for="card in cards" :key="card.title" :span="cardSpan">
        <div
          class="stat-card"
          :class="{ clickable: card.to }"
          :style="{ background: card.bg }"
          :title="card.to ? '点击查看' + card.title + '详情' : ''"
          @click="go(card.to)"
        >
          <div class="stat-icon"><el-icon :size="26"><component :is="card.icon" /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-title">{{ card.title }}</div>
          </div>
          <el-icon v-if="card.to" class="stat-arrow"><ArrowRight /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 待办事项: 管理员 / 店长 ==================== -->
    <div v-if="!isStaff" class="todo-bar">
      <div class="todo-title"><el-icon><Bell /></el-icon> 待办提醒</div>
      <div class="todo-list">
        <div v-for="t in todos" :key="t.label" class="todo-item" @click="go(t.to)">
          <span class="todo-dot" :style="{ background: t.color }"></span>
          <span class="todo-label">{{ t.label }}</span>
          <span class="todo-value" :style="{ color: t.value > 0 ? t.color : '#c0c4cc' }">{{ t.value }}</span>
        </div>
      </div>
    </div>

    <!-- ==================== 管理员: 全公司图表 ==================== -->
    <template v-if="isAdmin">
      <el-row :gutter="16">
        <el-col :span="16">
          <div class="card">
            <div class="card-title">近14天销售趋势(全部门店)</div>
            <div ref="trendRef" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="card">
            <div class="card-title">分类销售占比</div>
            <div ref="categoryRef" class="chart"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <div class="card">
            <div class="card-title">各门店销售额对比</div>
            <div ref="storeRef" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="card">
            <div class="card-title">热销药品 TOP10</div>
            <div ref="topDrugRef" class="chart"></div>
          </div>
        </el-col>
      </el-row>

      <div class="card">
        <div class="card-title">
          <span>各分店本月经营情况</span>
          <span class="card-tip">成本按药品进货价估算，净利润 = 营业额 − 成本 − 已审批费用</span>
        </div>
        <div class="profit-strip">
          <div class="profit-item">
            <span>本月营业额</span>
            <b>{{ money(data.monthlyRevenue) }}</b>
          </div>
          <div class="profit-item">
            <span>本月成本</span>
            <b>{{ money(data.monthlyCost) }}</b>
          </div>
          <div class="profit-item">
            <span>本月费用</span>
            <b>{{ money(data.monthlyExpense) }}</b>
          </div>
          <div class="profit-item">
            <span>本月净利润</span>
            <b :class="{ minus: Number(data.monthlyProfit) < 0 }">{{ money(data.monthlyProfit) }}</b>
          </div>
        </div>
        <el-table :data="storeMonthlyRows" size="small" border :row-class-name="profitRowClass">
          <el-table-column prop="storeName" label="门店" min-width="140" />
          <el-table-column label="本月营业额(元)" width="140" align="right">
            <template #default="{ row }">{{ money(row.revenue) }}</template>
          </el-table-column>
          <el-table-column label="成本(元)" width="120" align="right">
            <template #default="{ row }">{{ money(row.cost) }}</template>
          </el-table-column>
          <el-table-column label="毛利(元)" width="120" align="right">
            <template #default="{ row }">{{ money(row.gross) }}</template>
          </el-table-column>
          <el-table-column label="费用(元)" width="110" align="right">
            <template #default="{ row }">{{ money(row.expense) }}</template>
          </el-table-column>
          <el-table-column label="净利润(元)" width="120" align="right">
            <template #default="{ row }">
              <span :class="{ minus: Number(row.profit) < 0 }">{{ money(row.profit) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="订单数" width="90" align="right">
            <template #default="{ row }">{{ row.orders }}</template>
          </el-table-column>
          <el-table-column label="利润率" width="90" align="right">
            <template #default="{ row }">{{ row.rate }}</template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!storeMonthlyRows.length" description="本月暂无经营数据" :image-size="60" />
      </div>
    </template>

    <!-- ==================== 店长: 本店图表 + 预警明细 ==================== -->
    <template v-else-if="isManager">
      <el-row :gutter="16">
        <el-col :span="14">
          <div class="card">
            <div class="card-title">本店近14天销售趋势</div>
            <div ref="trendRef" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="10">
          <div class="card">
            <div class="card-title">本店热销药品 TOP10</div>
            <div ref="topDrugRef" class="chart"></div>
          </div>
        </el-col>
      </el-row>

      <div class="card">
        <div class="card-title">
          本店库存预警明细
          <el-button link type="primary" @click="go('/stock/list?warningOnly=1')">查看全部</el-button>
        </div>
        <el-table :data="data.lowStockList || []" size="small" border>
          <el-table-column prop="drugName" label="药品名称" min-width="140" />
          <el-table-column prop="batchNo" label="批号" width="130" />
          <el-table-column prop="quantity" label="当前库存" width="90" />
          <el-table-column prop="warningQuantity" label="预警值" width="90" />
          <el-table-column prop="expiryDate" label="有效期至" width="110" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag type="danger" size="small">库存偏低</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!(data.lowStockList || []).length" description="本店暂无库存预警" :image-size="60" />
      </div>
    </template>

    <!-- ==================== 仓管员: 仓储作业台 ==================== -->
    <template v-else-if="isWarehouse">
      <div class="card">
        <div class="card-title">仓储作业</div>
        <div class="quick-grid">
          <div v-for="q in warehouseActions" :key="q.label" class="quick-item" @click="go(q.to)">
            <el-icon :size="28" :color="q.color"><component :is="q.icon" /></el-icon>
            <div class="quick-label">{{ q.label }}</div>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-title">
          本仓库存预警明细
          <el-button link type="primary" @click="go('/stock/list?warningOnly=1')">查看全部</el-button>
        </div>
        <el-table :data="data.lowStockList || []" size="small" border>
          <el-table-column prop="drugName" label="药品名称" min-width="140" />
          <el-table-column prop="batchNo" label="批号" width="130" />
          <el-table-column prop="quantity" label="当前库存" width="90" />
          <el-table-column prop="warningQuantity" label="预警值" width="90" />
          <el-table-column prop="expiryDate" label="有效期至" width="110" />
          <el-table-column label="状态" width="90">
            <template #default>
              <el-tag type="danger" size="small">库存偏低</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!(data.lowStockList || []).length" description="本仓暂无库存预警" :image-size="60" />
      </div>
    </template>

    <!-- ==================== 店员: 收银工作台 ==================== -->
    <template v-else>
      <div class="card">
        <div class="card-title">快捷操作</div>
        <div class="quick-grid">
          <div v-for="q in quickActions" :key="q.label" class="quick-item" @click="go(q.to)">
            <el-icon :size="28" :color="q.color"><component :is="q.icon" /></el-icon>
            <div class="quick-label">{{ q.label }}</div>
          </div>
        </div>
      </div>

      <el-row :gutter="16">
        <el-col :span="12">
          <div class="card">
            <div class="card-title">
              本店库存预警
              <el-button link type="primary" @click="go('/stock/list?warningOnly=1')">查看全部</el-button>
            </div>
            <el-table :data="data.lowStockList || []" size="small" border>
              <el-table-column prop="drugName" label="药品" min-width="130" />
              <el-table-column prop="quantity" label="库存" width="70" />
              <el-table-column prop="warningQuantity" label="预警值" width="80" />
            </el-table>
            <el-empty v-if="!(data.lowStockList || []).length" description="暂无预警" :image-size="60" />
          </div>
        </el-col>
        <el-col :span="12">
          <div class="card">
            <div class="card-title">本店热销药品</div>
            <div v-for="(d, i) in (data.storeTopDrugs || []).slice(0, 6)" :key="d.name" class="rank-item">
              <span class="rank-no" :class="{ top3: i < 3 }">{{ i + 1 }}</span>
              <span class="rank-name">{{ d.name }}</span>
              <span class="rank-value">{{ d.value }} 件</span>
            </div>
            <el-empty v-if="!(data.storeTopDrugs || []).length" description="暂无销售数据" :image-size="60" />
          </div>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { dashboardWorkbench } from '@/api/dashboard'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const trendRef = ref()
const categoryRef = ref()
const storeRef = ref()
const topDrugRef = ref()
const data = ref({})
// 已过期批次数量(后端按角色门店口径返回)
const expiredCount = computed(() => Number(data.value.expiredCount) || 0)

let charts = []

/* ---------------- 角色 ---------------- */
const roleKey = computed(() => userStore.userInfo.roleKey || '')
const isAdmin = computed(() => roleKey.value === 'admin')
const isManager = computed(() => roleKey.value === 'manager')
const isStaff = computed(() => roleKey.value === 'staff')
const isWarehouse = computed(() => roleKey.value === 'warehouse')
const roleName = computed(
  () =>
    ({ admin: '管理员', manager: '店长', staff: '店员', warehouse: '仓管员' }[roleKey.value] || '用户')
)

const headTitle = computed(() => {
  if (isAdmin.value) return '总部运营总览'
  if (isManager.value) return (data.value.storeName || '本店') + ' · 经营看板'
  if (isWarehouse.value) return (data.value.storeName || '总仓库') + ' · 仓储作业台'
  return (data.value.storeName || '本店') + ' · 收银工作台'
})
const headSub = computed(() => {
  if (isAdmin.value) return '全部门店经营数据汇总'
  if (isManager.value) return '本店经营与待办'
  if (isWarehouse.value) return '在库批次 / 发货 / 盘点'
  return '今日收银与门店速览'
})

/* ---------------- 菜单权限 ---------------- */
const allowedPaths = computed(() => {
  const out = []
  const walk = (list) => {
    ;(list || []).forEach((m) => {
      if (m.path) out.push(m.path)
      if (m.children && m.children.length) walk(m.children)
    })
  }
  walk(userStore.menus)
  return out
})

function go(to) {
  if (!to) return
  const path = to.split('?')[0]
  if (!allowedPaths.value.includes(path)) {
    ElMessage.warning('当前角色没有该模块的查看权限')
    return
  }
  router.push(to)
}

/* ---------------- 卡片 ---------------- */
const BLUE = 'linear-gradient(135deg,#409eff,#337ecc)'
const GREEN = 'linear-gradient(135deg,#67c23a,#529b2e)'
const ORANGE = 'linear-gradient(135deg,#e6a23c,#cf9236)'
const RED = 'linear-gradient(135deg,#f56c6c,#d9534f)'
const GRAY = 'linear-gradient(135deg,#909399,#7a7f85)'
const PURPLE = 'linear-gradient(135deg,#8e44ad,#6f3b8f)'
const DEEP_ORANGE = 'linear-gradient(135deg,#e67e22,#cf6f1c)'
const CYAN = 'linear-gradient(135deg,#00bcd4,#0097a7)'

const money = (v) => Number(v || 0).toFixed(2)
const num = (v) => Number(v || 0)

// 管理员: 全公司口径
const adminCards = computed(() => [
  { title: '今日销售额(元)', value: money(data.value.todaySales), icon: 'Money', bg: BLUE, to: '/sale/order?range=today' },
  { title: '本月销售额(元)', value: money(data.value.monthSales), icon: 'TrendCharts', bg: GREEN, to: '/sale/order?range=month' },
  { title: '今日订单数', value: num(data.value.todayOrderCount), icon: 'Tickets', bg: ORANGE, to: '/sale/order?range=today' },
  { title: '药品总数', value: num(data.value.drugCount), icon: 'Box', bg: RED, to: '/drug/info' },
  { title: '会员总数', value: num(data.value.memberCount), icon: 'UserFilled', bg: GRAY, to: '/sale/member' },
  { title: '门店总数', value: num(data.value.storeCount), icon: 'Shop', bg: PURPLE, to: '/system/store' },
  { title: '库存预警数', value: num(data.value.lowStockCount), icon: 'Warning', bg: DEEP_ORANGE, to: '/stock/list?warningOnly=1' },
  { title: '近效期批次', value: num(data.value.expirySoonCount), icon: 'AlarmClock', bg: CYAN, to: '/stock/list?expiryStatus=1' }
])

// 店长: 本店口径
const managerCards = computed(() => [
  { title: '本店今日销售额(元)', value: money(data.value.storeTodaySales), icon: 'Money', bg: BLUE, to: '/sale/order?range=today' },
  { title: '本店本月销售额(元)', value: money(data.value.storeMonthSales), icon: 'TrendCharts', bg: GREEN, to: '/sale/order?range=month' },
  { title: '本店今日订单', value: num(data.value.storeTodayOrderCount), icon: 'Tickets', bg: ORANGE, to: '/sale/order?range=today' },
  { title: '本店库存预警', value: num(data.value.storeLowStockCount), icon: 'Warning', bg: DEEP_ORANGE, to: '/stock/list?warningOnly=1' },
  { title: '本店近效期批次', value: num(data.value.storeExpirySoonCount), icon: 'AlarmClock', bg: CYAN, to: '/stock/list?expiryStatus=1' },
  { title: '本店在库品种', value: num(data.value.storeDrugKinds), icon: 'Box', bg: RED, to: '/stock/list' }
])

// 店员: 本人 + 本店口径
const staffCards = computed(() => [
  { title: '我今日收银笔数', value: num(data.value.myTodayOrderCount), icon: 'Tickets', bg: BLUE, to: '/sale/order?range=today' },
  { title: '我今日收银金额(元)', value: money(data.value.myTodaySales), icon: 'Money', bg: GREEN, to: '/sale/order?range=today' },
  { title: '本店库存预警', value: num(data.value.storeLowStockCount), icon: 'Warning', bg: DEEP_ORANGE, to: '/stock/list?warningOnly=1' },
  { title: '本店在库品种', value: num(data.value.storeDrugKinds), icon: 'Box', bg: PURPLE, to: '/stock/list' }
])

// 仓管员: 仓库口径(库存为主, 不看销售)
const warehouseCards = computed(() => [
  { title: '本仓在库品种', value: num(data.value.storeDrugKinds), icon: 'Box', bg: BLUE, to: '/warehouse/stock' },
  { title: '本仓库存总量', value: num(data.value.storeStockTotal), icon: 'Files', bg: GREEN, to: '/warehouse/stock' },
  { title: '本仓库存预警', value: num(data.value.storeLowStockCount), icon: 'Warning', bg: DEEP_ORANGE, to: '/warehouse/stock' },
  { title: '本仓近效期批次', value: num(data.value.storeExpirySoonCount), icon: 'AlarmClock', bg: CYAN, to: '/warehouse/stock' }
])

const cards = computed(() => {
  if (isAdmin.value) return adminCards.value
  if (isManager.value) return managerCards.value
  if (isWarehouse.value) return warehouseCards.value
  return staffCards.value
})
const cardSpan = computed(() => (isManager.value || isWarehouse.value ? 8 : 6))

// 各分店本月经营情况(含合计行)
const storeMonthlyRows = computed(() => {
  const rows = (data.value.storeMonthly || []).map((r) => {
    const revenue = Number(r.revenue || 0)
    const cost = Number(r.cost || 0)
    const expense = Number(r.expense || 0)
    const profit = Number(r.profit || 0)
    return {
      storeName: r.storeName,
      revenue,
      cost,
      expense,
      profit,
      gross: revenue - cost,
      orders: Number(r.orders || 0),
      rate: revenue > 0 ? ((profit / revenue) * 100).toFixed(1) + '%' : '—'
    }
  })
  if (rows.length) {
    const sum = (k) => rows.reduce((a, b) => a + b[k], 0)
    const revenue = sum('revenue')
    const cost = sum('cost')
    const expense = sum('expense')
    const profit = sum('profit')
    rows.push({
      storeName: '合计',
      revenue,
      cost,
      expense,
      profit,
      gross: revenue - cost,
      orders: sum('orders'),
      rate: revenue > 0 ? ((profit / revenue) * 100).toFixed(1) + '%' : '—',
      total: true
    })
  }
  return rows
})

function profitRowClass({ row }) {
  return row.total ? 'total-row' : ''
}

const quickActions = [
  { label: '开始收银', icon: 'ShoppingCart', color: '#409eff', to: '/sale/pos' },
  { label: '销售退货', icon: 'RefreshLeft', color: '#e6a23c', to: '/sale/return' },
  { label: '会员查询', icon: 'UserFilled', color: '#67c23a', to: '/sale/member' },
  { label: '库存查询', icon: 'List', color: '#8e44ad', to: '/stock/list' }
]

const warehouseActions = [
  { label: '仓库发货', icon: 'Van', color: '#409eff', to: '/warehouse/outbound' },
  { label: '仓库库存', icon: 'Box', color: '#67c23a', to: '/warehouse/stock' },
  { label: '库存盘点', icon: 'DocumentChecked', color: '#e6a23c', to: '/stock/check' },
  { label: '库存调拨', icon: 'Sort', color: '#8e44ad', to: '/delivery/transfer' }
]

/* ---------------- 待办 ---------------- */
const todos = computed(() => {
  const d = data.value
  if (isAdmin.value) {
    return [
      { label: '待审核采购计划', value: num(d.todoPlan), to: '/stock/purchaseplan', color: '#409eff' },
      { label: '待审批费用报销', value: num(d.todoExpense), to: '/finance/expense', color: '#e6a23c' },
      { label: '进行中盘点单', value: num(d.todoCheck), to: '/stock/check', color: '#67c23a' },
      { label: '在途待收货', value: num(d.todoReceive), to: '/delivery/order', color: '#8e44ad' }
    ]
  }
  if (isWarehouse.value) {
    return [
      { label: '待收货调拨单', value: num(d.todoReceive), to: '/delivery/order', color: '#409eff' },
      { label: '进行中盘点单', value: num(d.todoCheck), to: '/stock/check', color: '#67c23a' },
      { label: '已提交待审批的采购计划', value: num(d.todoPlan), to: '/stock/purchaseplan', color: '#e6a23c' }
    ]
  }
  return [
    { label: '本店在途待收货', value: num(d.todoReceive), to: '/delivery/order', color: '#409eff' },
    { label: '本店进行中盘点', value: num(d.todoCheck), to: '/stock/check', color: '#67c23a' },
    { label: '本店待审批报销', value: num(d.todoExpense), to: '/finance/expense', color: '#e6a23c' }
  ]
})

/* ---------------- 图表 ---------------- */
function initChart(el, option) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption(option)
  charts.push(chart)
}

function renderCharts() {
  const d = data.value

  if (isAdmin.value) {
    initChart(trendRef.value, {
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: (d.salesTrend || []).map((i) => i.date) },
      yAxis: { type: 'value' },
      series: [
        {
          name: '销售额',
          type: 'line',
          smooth: true,
          areaStyle: { opacity: 0.15 },
          data: (d.salesTrend || []).map((i) => i.amount)
        }
      ]
    })

    initChart(categoryRef.value, {
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, type: 'scroll' },
      series: [
        {
          type: 'pie',
          radius: ['35%', '65%'],
          center: ['50%', '45%'],
          data: (d.categorySales || []).map((i) => ({ name: i.name || '未分类', value: i.value }))
        }
      ]
    })

    initChart(storeRef.value, {
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: (d.storeSales || []).map((i) => i.name) },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', barWidth: 36, data: (d.storeSales || []).map((i) => i.value), itemStyle: { color: '#409eff' } }]
    })

    initChart(topDrugRef.value, {
      tooltip: { trigger: 'axis' },
      grid: { left: 120, right: 30, top: 20, bottom: 30 },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: (d.topDrugs || []).map((i) => i.name).reverse() },
      series: [
        {
          type: 'bar',
          barWidth: 14,
          data: (d.topDrugs || []).map((i) => i.value).reverse(),
          itemStyle: { color: '#67c23a' }
        }
      ]
    })
  } else if (isManager.value) {
    initChart(trendRef.value, {
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: (d.storeSalesTrend || []).map((i) => i.date) },
      yAxis: { type: 'value' },
      series: [
        {
          name: '本店销售额',
          type: 'line',
          smooth: true,
          areaStyle: { opacity: 0.15 },
          itemStyle: { color: '#409eff' },
          data: (d.storeSalesTrend || []).map((i) => i.amount)
        }
      ]
    })

    initChart(topDrugRef.value, {
      tooltip: { trigger: 'axis' },
      grid: { left: 110, right: 30, top: 20, bottom: 30 },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: (d.storeTopDrugs || []).map((i) => i.name).reverse() },
      series: [
        {
          type: 'bar',
          barWidth: 14,
          data: (d.storeTopDrugs || []).map((i) => i.value).reverse(),
          itemStyle: { color: '#67c23a' }
        }
      ]
    })
  }
}

/* ---------------- 加载 ---------------- */
async function load() {
  const res = await dashboardWorkbench()
  data.value = res.data
  await nextTick()
  renderCharts()
}

function onResize() {
  charts.forEach((c) => c.resize())
}

onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach((c) => c.dispose())
  charts = []
})
</script>

<style scoped>
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}
.page-sub {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.role-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  color: #fff;
}
.expire-alert {
  margin-bottom: 12px;
  cursor: pointer;
}
.expire-text {
  font-weight: 600;
}
.expire-link {
  margin-left: 10px;
  text-decoration: underline;
}
.role-admin {
  background: #8e44ad;
}
.role-manager {
  background: #409eff;
}
.role-staff {
  background: #67c23a;
}
.role-warehouse {
  background: #e6a23c;
}

/* 统计卡 */
.stat-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  border-radius: 8px;
  color: #fff;
  margin-bottom: 16px;
  user-select: none;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.stat-card.clickable {
  cursor: pointer;
}
.stat-card.clickable:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.18);
}
.stat-card.clickable:active {
  transform: translateY(-1px);
}
.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-value {
  font-size: 22px;
  font-weight: bold;
  line-height: 1.2;
}
.stat-title {
  font-size: 13px;
  opacity: 0.9;
  margin-top: 2px;
}
.stat-arrow {
  position: absolute;
  right: 12px;
  top: 12px;
  font-size: 16px;
  opacity: 0.6;
}
.stat-card.clickable:hover .stat-arrow {
  opacity: 1;
}

/* 待办条 */
.todo-bar {
  display: flex;
  align-items: center;
  gap: 18px;
  background: #fff;
  border-radius: 8px;
  padding: 14px 18px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.todo-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}
.todo-list {
  display: flex;
  gap: 28px;
  flex-wrap: wrap;
}
.todo-item {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #606266;
}
.todo-item:hover .todo-label {
  color: #409eff;
}
.todo-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}
.todo-value {
  font-weight: bold;
  font-size: 15px;
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
}
.card-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}
.chart {
  height: 320px;
}

/* 快捷操作 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}
.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 18px 0;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.quick-item:hover {
  border-color: #409eff;
  background: #f5f9ff;
  transform: translateY(-2px);
}
.quick-label {
  font-size: 14px;
  color: #303133;
}

/* 热销排行 */
.rank-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 0;
  border-bottom: 1px dashed #ebeef5;
  font-size: 13px;
}
.rank-item:last-child {
  border-bottom: none;
}
.rank-no {
  width: 20px;
  height: 20px;
  line-height: 20px;
  text-align: center;
  border-radius: 4px;
  background: #f0f2f5;
  color: #909399;
  font-size: 12px;
}
.rank-no.top3 {
  background: #fdf6ec;
  color: #e6a23c;
  font-weight: bold;
}
.rank-name {
  flex: 1;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.rank-value {
  color: #909399;
}

/* 各分店本月经营情况 */
.card-tip {
  font-size: 12px;
  font-weight: normal;
  color: #909399;
}
.profit-strip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin: 6px 0 14px;
}
.profit-item {
  background: #f7f9fc;
  border-radius: 8px;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.profit-item span {
  font-size: 13px;
  color: #909399;
}
.profit-item b {
  font-size: 20px;
  color: #303133;
}
.minus {
  color: #f56c6c;
}
:deep(.total-row) {
  font-weight: 600;
  background: #fafcff;
}
</style>
