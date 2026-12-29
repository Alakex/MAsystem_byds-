<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="销售单号/会员" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-if="isAdmin" v-model="query.storeId" placeholder="门店" clearable style="width: 160px">
          <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px"
        />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-dropdown @command="doExport">
          <el-button type="success" plain :loading="exporting">导出<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="xlsx">导出 Excel (.xlsx)</el-dropdown-item>
              <el-dropdown-item command="pdf">导出 PDF (.pdf)</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="orderNo" label="销售单号" width="180" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="totalAmount" label="应收" width="90" />
        <el-table-column prop="discountAmount" label="折扣" width="80" />
        <el-table-column prop="payAmount" label="实收" width="90" />
        <el-table-column prop="paymentMethod" label="支付方式" width="90" />
        <el-table-column prop="operatorName" label="收银员" width="90" />
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size"
        @current-change="load"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="销售单详情" width="700px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="销售单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="门店">{{ detail.storeName }}</el-descriptions-item>
        <el-descriptions-item label="会员">{{ detail.memberName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="应收">￥{{ detail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="折扣">￥{{ detail.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="实收">￥{{ detail.payAmount }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ detail.paymentMethod }}</el-descriptions-item>
        <el-descriptions-item label="收银员">{{ detail.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border style="margin-top: 12px">
        <el-table-column prop="drugName" label="药品" min-width="160" />
        <el-table-column prop="spec" label="规格" width="120" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="salePrice" label="单价" width="90" />
        <el-table-column prop="amount" label="金额" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { pageSale, saleDetail } from '@/api/sale'
import { listStore } from '@/api/store'
import { exportData } from '@/utils/download'

const route = useRoute()
const loading = ref(false)
const exporting = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const detailVisible = ref(false)
const detail = ref({})
const dateRange = ref([])
const query = reactive({ page: 1, size: 10, kw: '', storeId: null, startDate: '', endDate: '' })
const isAdmin = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || '{}').roleKey === 'admin'
  } catch (e) {
    return false
  }
})

async function doExport(format) {
  exporting.value = true
  try {
    await exportData('/export/sale', {
      kw: query.kw,
      storeId: isAdmin.value ? query.storeId : null,
      startDate: dateRange.value && dateRange.value[0] ? dateRange.value[0] : '',
      endDate: dateRange.value && dateRange.value[1] ? dateRange.value[1] : ''
    }, format, '销售明细表')
  } finally {
    exporting.value = false
  }
}

async function load() {
  query.startDate = dateRange.value && dateRange.value[0] ? dateRange.value[0] : ''
  query.endDate = dateRange.value && dateRange.value[1] ? dateRange.value[1] : ''
  loading.value = true
  try {
    const res = await pageSale(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.storeId = null
  dateRange.value = []
  query.page = 1
  load()
}

async function openDetail(row) {
  detail.value = (await saleDetail(row.id)).data
  detailVisible.value = true
}

function fmtDate(d) {
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`
}

// 首页看板"今日/本月销售额"跳转过来时，自动带上日期范围
function applyRouteQuery(q) {
  if (q.range === 'today' || q.range === 'month') {
    const now = new Date()
    const start = q.range === 'today' ? now : new Date(now.getFullYear(), now.getMonth(), 1)
    dateRange.value = [fmtDate(start), fmtDate(now)]
  } else {
    dateRange.value = []
  }
  query.page = 1
}

onMounted(async () => {
  applyRouteQuery(route.query)
  stores.value = (await listStore()).data
  load()
})

watch(
  () => route.query,
  (q) => {
    if (route.path !== '/sale/order') return
    applyRouteQuery(q)
    load()
  }
)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
