<template>
  <div>
    <!-- ==================== 过期 / 效期警示 ==================== -->
    <el-alert
      v-if="expiredTotal > 0"
      class="expire-alert"
      type="error"
      show-icon
      :closable="false"
    >
      <template #title>
        <span class="alert-title">过期警示：当前有 {{ expiredTotal }} 个批次已过期，禁止销售，请及时下架或报损处理。</span>
        <el-button link type="danger" @click="onlyExpired">只看已过期</el-button>
      </template>
    </el-alert>
    <el-alert
      v-else-if="soonTotal > 0"
      class="expire-alert"
      type="warning"
      show-icon
      :closable="false"
    >
      <template #title>
        <span class="alert-title">效期提醒：有 {{ soonTotal }} 个批次将在 90 天内到期，请优先销售。</span>
        <el-button link type="warning" @click="onlySoon">只看近效期</el-button>
      </template>
    </el-alert>

    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="药品名称/编码" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-if="isAdmin" v-model="query.storeId" placeholder="门店" clearable style="width: 160px">
          <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
        </el-select>
        <el-select v-model="query.expiryStatus" placeholder="效期状态" clearable style="width: 140px">
          <el-option label="正常" :value="0" />
          <el-option label="近效期" :value="1" />
          <el-option label="已过期" :value="2" />
        </el-select>
        <el-checkbox v-model="query.warningOnly" label="仅看库存预警" />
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

      <el-table :data="list" border stripe v-loading="loading" :row-class-name="rowClass">
        <el-table-column prop="drugCode" label="药品编码" width="110" />
        <el-table-column prop="drugName" label="药品名称" min-width="130" />
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column label="库存数量" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.quantity <= row.warningQuantity ? '#f56c6c' : '#303133', fontWeight: 'bold' }">
              {{ row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="warningQuantity" label="预警值" width="80" />
        <el-table-column prop="productionDate" label="生产日期" width="110" />
        <el-table-column label="有效期至" width="110">
          <template #default="{ row }">{{ row.expiryDate }}</template>
        </el-table-column>
        <el-table-column label="效期状态" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.expiryStatus === 2" type="danger">已过期</el-tag>
            <el-tag v-else-if="row.expiryStatus === 1" type="warning">近效期</el-tag>
            <el-tag v-else type="success">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="警示" width="150">
          <template #default="{ row }">
            <el-tag v-if="row.expiryStatus === 2" type="danger" effect="dark">已过期·禁止销售</el-tag>
            <el-tag v-else-if="row.quantity <= row.warningQuantity" type="danger">库存不足</el-tag>
            <el-tag v-else-if="row.expiryStatus === 1" type="warning">近效期·优先销售</el-tag>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="160" />
      </el-table>

      <el-pagination
        class="pager" background layout="total, sizes, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size"
        :page-sizes="[10, 20, 50]" @current-change="load" @size-change="onSizeChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { pageStock } from '@/api/stock'
import { listStore } from '@/api/store'
import { dashboardBadges } from '@/api/dashboard'
import { exportData } from '@/utils/download'

const route = useRoute()
const loading = ref(false)
const exporting = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const query = reactive({ page: 1, size: 10, kw: '', storeId: null, expiryStatus: null, warningOnly: false })
const expiredTotal = ref(0)
const soonTotal = ref(0)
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
    await exportData('/export/stock', {
      kw: query.kw,
      storeId: isAdmin.value ? query.storeId : null,
      expiryStatus: query.expiryStatus,
      warningOnly: query.warningOnly
    }, format, '库存明细表')
  } finally {
    exporting.value = false
  }
}

// 顶部警示条的数量(与本角色门店口径一致)
async function loadWarnings() {
  try {
    const res = await dashboardBadges()
    expiredTotal.value = Number(res.expired) || 0
    soonTotal.value = Number(res.expirySoon) || 0
  } catch (e) {
    expiredTotal.value = 0
    soonTotal.value = 0
  }
}

// 已过期 / 近效期 / 库存不足的行高亮
function rowClass({ row }) {
  if (row.expiryStatus === 2) return 'row-expired'
  if (row.quantity <= row.warningQuantity) return 'row-warning'
  if (row.expiryStatus === 1) return 'row-soon'
  return ''
}

function onlyExpired() {
  query.expiryStatus = 2
  query.warningOnly = false
  query.page = 1
  load()
}

function onlySoon() {
  query.expiryStatus = 1
  query.warningOnly = false
  query.page = 1
  load()
}

async function load() {
  loading.value = true
  try {
    const res = await pageStock(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.storeId = null
  query.expiryStatus = null
  query.warningOnly = false
  query.page = 1
  load()
}

function onSizeChange(size) {
  query.size = size
  load()
}

// 首页看板卡片跳转过来时，带上对应筛选条件
function applyRouteQuery(q) {
  query.warningOnly = q.warningOnly === '1' || q.warningOnly === 'true'
  query.expiryStatus = q.expiryStatus !== undefined && q.expiryStatus !== '' ? Number(q.expiryStatus) : null
  query.page = 1
}

onMounted(async () => {
  applyRouteQuery(route.query)
  stores.value = (await listStore()).data
  loadWarnings()
  load()
})

// 已在库存页时，从菜单再次进入（query 变化）也要跟着切换筛选
watch(
  () => route.query,
  (q) => {
    if (route.path !== '/stock/list') return
    applyRouteQuery(q)
    load()
  }
)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
.expire-alert {
  margin-bottom: 12px;
}
.alert-title {
  margin-right: 12px;
}
.muted {
  color: #c0c4cc;
}
:deep(.el-table .row-expired) {
  --el-table-tr-bg-color: #fef0f0;
}
:deep(.el-table .row-warning) {
  --el-table-tr-bg-color: #fdf6ec;
}
:deep(.el-table .row-soon) {
  --el-table-tr-bg-color: #fdfaf3;
}
</style>
