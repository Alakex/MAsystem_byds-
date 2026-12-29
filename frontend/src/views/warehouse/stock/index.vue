<template>
  <div>
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg,#409eff,#337ecc)">
          <div class="stat-title">在库品种</div>
          <div class="stat-value">{{ 0 + drugKinds }}</div>
          <div class="stat-sub">共 {{ list.length }} 个批次</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg,#67c23a,#529b2e)">
          <div class="stat-title">库存总量</div>
          <div class="stat-value">{{ totalQty }}</div>
          <div class="stat-sub">件</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg,#e6a23c,#cf9236)">
          <div class="stat-title">库存预警</div>
          <div class="stat-value">{{ warningCount }}</div>
          <div class="stat-sub">低于预警值的批次</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg,#f56c6c,#c45656)">
          <div class="stat-title">近效期 / 过期</div>
          <div class="stat-value">{{ expiryCount }}</div>
          <div class="stat-sub">需优先出库</div>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 过期警示 ==================== -->
    <el-alert
      v-if="expiredCount > 0"
      class="expire-alert"
      type="error"
      show-icon
      :closable="false"
    >
      <template #title>
        <span class="alert-title">过期警示：本仓有 {{ expiredCount }} 个批次已过期，禁止出库，请及时报损。</span>
        <el-button link type="danger" @click="onlyExpired">只看已过期</el-button>
      </template>
    </el-alert>

    <el-card style="margin-top: 16px">
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="药品名称/编码" clearable style="width: 220px" @keyup.enter="load" />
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
        <el-button type="primary" plain @click="$router.push('/warehouse/outbound')">去发货</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading" :row-class-name="rowClass">
        <el-table-column prop="drugCode" label="药品编码" width="110" />
        <el-table-column prop="drugName" label="药品名称" min-width="140" />
        <el-table-column prop="spec" label="规格" width="110" />
        <el-table-column prop="unit" label="单位" width="70" />
        <el-table-column prop="batchNo" label="批号" width="130" />
        <el-table-column label="库存数量" width="110">
          <template #default="{ row }">
            <span :style="{ color: row.quantity <= row.warningQuantity ? '#f56c6c' : '#303133', fontWeight: 'bold' }">
              {{ row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="warningQuantity" label="预警值" width="90" />
        <el-table-column prop="productionDate" label="生产日期" width="110" />
        <el-table-column prop="expiryDate" label="有效期至" width="110" />
        <el-table-column label="效期状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.expiryStatus === 2" type="danger">已过期</el-tag>
            <el-tag v-else-if="row.expiryStatus === 1" type="warning">近效期</el-tag>
            <el-tag v-else type="success">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="160" />
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ArrowDown } from '@element-plus/icons-vue'
import { pageStock } from '@/api/stock'
import { exportData } from '@/utils/download'

const loading = ref(false)
const exporting = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 100, kw: '', expiryStatus: null, warningOnly: false })

const drugKinds = computed(() => new Set(list.value.map((s) => s.drugId)).size)
const totalQty = computed(() => list.value.reduce((sum, s) => sum + Number(s.quantity || 0), 0))
const warningCount = computed(() => list.value.filter((s) => Number(s.quantity) <= Number(s.warningQuantity)).length)
const expiryCount = computed(() => list.value.filter((s) => s.expiryStatus === 1 || s.expiryStatus === 2).length)
const expiredCount = computed(() => list.value.filter((s) => s.expiryStatus === 2).length)

// 过期批次整行标红, 便于一眼看出哪些不能出库
function rowClass({ row }) {
  if (row.expiryStatus === 2) return 'row-expired'
  if (Number(row.quantity) <= Number(row.warningQuantity)) return 'row-warning'
  return ''
}

function onlyExpired() {
  query.expiryStatus = 2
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
  query.expiryStatus = null
  query.warningOnly = false
  query.page = 1
  load()
}

async function doExport(format) {
  exporting.value = true
  try {
    await exportData('/export/stock', {
      kw: query.kw,
      expiryStatus: query.expiryStatus,
      warningOnly: query.warningOnly
    }, format, '仓库库存明细')
  } finally {
    exporting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.stat-row { margin-bottom: 4px; }
.stat-card { padding: 20px; border-radius: 8px; color: #fff; }
.stat-title { font-size: 14px; opacity: 0.9; }
.stat-value { font-size: 28px; font-weight: bold; margin: 6px 0 2px; }
.stat-sub { font-size: 12px; opacity: 0.85; }
.toolbar { display: flex; gap: 10px; align-items: center; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
.expire-alert {
  margin-top: 16px;
}
.alert-title {
  margin-right: 12px;
}
:deep(.el-table .row-expired) {
  --el-table-tr-bg-color: #fef0f0;
}
:deep(.el-table .row-warning) {
  --el-table-tr-bg-color: #fdf6ec;
}
</style>
