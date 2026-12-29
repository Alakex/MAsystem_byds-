<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="10">
        <el-card>
          <div class="card-title">仓库发货</div>
          <el-form :model="form" label-width="90px">
            <el-form-item label="收货门店" required>
              <el-select v-model="form.toStoreId" filterable placeholder="请选择要补货的门店" style="width: 100%">
                <el-option v-for="s in shops" :key="s.id" :label="s.storeName" :value="s.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="药品" required>
              <el-select v-model="form.drugId" filterable placeholder="按名称搜索" style="width: 100%" @change="onDrugChange">
                <el-option
                  v-for="d in stockDrugs"
                  :key="d.drugId"
                  :label="`${d.drugName}（${d.spec || '-'}）库存 ${d.quantity}`"
                  :value="d.drugId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="发货数量" required>
              <el-input-number v-model="form.quantity" :min="1" :max="maxQty" style="width: 100%" />
              <div class="hint">当前仓库可用库存 {{ maxQty }}</div>
            </el-form-item>
            <el-form-item label="批号">
              <el-select v-model="form.batchNo" clearable placeholder="默认按效期先进先出" style="width: 100%">
                <el-option v-for="b in batchOptions" :key="b.batchNo" :label="`${b.batchNo}（${b.quantity}）`" :value="b.batchNo" />
              </el-select>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="如：门店补货 / 紧急调拨" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="submit">确认发货</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card>
          <div class="card-title">
            最近发货记录
            <el-button size="small" style="float: right" @click="load">刷新</el-button>
          </div>
          <el-table :data="list" border stripe v-loading="loading" size="small">
            <el-table-column prop="orderNo" label="调拨单号" width="170" />
            <el-table-column prop="toStoreName" label="收货门店" width="110" />
            <el-table-column prop="drugName" label="药品" min-width="110" />
            <el-table-column prop="quantity" label="数量" width="70" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="statusMap[row.status] ? statusMap[row.status].type : 'info'">
                  {{ statusMap[row.status] ? statusMap[row.status].label : '-' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="outTime" label="发货时间" width="160" />
            <el-table-column label="操作" width="130">
              <template #default="{ row }">
                <el-button v-if="row.status === 1" size="small" type="success" @click="doReceive(row)">确认收货</el-button>
                <el-button size="small" @click="showTrack(row)">轨迹</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination class="pager" background layout="total, prev, pager, next"
            :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="trackVisible" title="在途轨迹" width="520px">
      <el-timeline v-if="tracks.length">
        <el-timeline-item
          v-for="t in tracks" :key="t.id"
          :timestamp="t.createTime"
          :type="t.status === 4 ? 'success' : t.status === 1 ? 'primary' : 'warning'"
        >
          <div class="track-title">{{ t.description || statusText(t.status) }}</div>
          <div class="track-sub">{{ t.location || '' }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无轨迹记录" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageDelivery, transferOutDelivery, receiveDelivery, deliveryTrack } from '@/api/delivery'
import { listStore } from '@/api/store'
import { listDrug } from '@/api/drug'
import { pageStock } from '@/api/stock'

const statusMap = {
  0: { label: '计划中', type: 'info' },
  1: { label: '已出库', type: 'primary' },
  2: { label: '已收货', type: 'success' },
  3: { label: '已取消', type: 'info' }
}

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const drugs = ref([])
const stockRows = ref([])
const trackVisible = ref(false)
const tracks = ref([])
const query = reactive({ page: 1, size: 10, kw: '', status: null })
const form = reactive({ toStoreId: null, drugId: null, quantity: 1, batchNo: '', remark: '' })

const shops = computed(() => stores.value.filter((s) => s.storeType !== 2))
const stockDrugs = computed(() => {
  const map = new Map()
  stockRows.value.forEach((s) => {
    if (!s.drugId) return
    if (!map.has(s.drugId)) {
      map.set(s.drugId, { drugId: s.drugId, drugName: s.drugName, spec: s.spec, quantity: 0 })
    }
    map.get(s.drugId).quantity += Number(s.quantity || 0)
  })
  return Array.from(map.values())
})
const batchOptions = computed(() => stockRows.value.filter((s) => s.drugId === form.drugId))
const maxQty = computed(() => {
  const item = stockDrugs.value.find((d) => d.drugId === form.drugId)
  return item ? item.quantity : 1
})

async function load() {
  loading.value = true
  try {
    const res = await pageDelivery({ ...query, type: 1 })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadStock() {
  const res = await pageStock({ page: 1, size: 500 })
  stockRows.value = res.data.records || []
}

function onDrugChange() {
  form.batchNo = ''
  form.quantity = 1
}

function resetForm() {
  Object.assign(form, { toStoreId: null, drugId: null, quantity: 1, batchNo: '', remark: '' })
}

async function submit() {
  if (!form.toStoreId || !form.drugId) {
    ElMessage.warning('请选择收货门店和药品')
    return
  }
  if (!form.quantity || form.quantity <= 0) {
    ElMessage.warning('请输入发货数量')
    return
  }
  submitting.value = true
  try {
    const res = await transferOutDelivery({ ...form })
    ElMessage.success(`发货成功，调拨单号 ${res.data.orderNo}`)
    resetForm()
    await loadStock()
    load()
  } finally {
    submitting.value = false
  }
}

function doReceive(row) {
  ElMessageBox.confirm(`确认门店「${row.toStoreName}」已收到「${row.orderNo}」吗？将增加门店库存。`, '提示', { type: 'warning' })
    .then(async () => {
      await receiveDelivery(row.id)
      ElMessage.success('收货成功')
      load()
    })
    .catch(() => {})
}

async function showTrack(row) {
  tracks.value = (await deliveryTrack(row.id)).data || []
  trackVisible.value = true
}

function statusText(status) {
  return status === 1 ? '已出库' : status === 4 ? '已收货' : '运输中'
}

onMounted(async () => {
  stores.value = (await listStore()).data
  drugs.value = (await listDrug()).data
  await loadStock()
  load()
})
</script>

<style scoped>
.card-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 14px; }
.hint { font-size: 12px; color: #909399; margin-left: 8px; }
.track-title { font-size: 14px; color: #303133; font-weight: 500; }
.track-sub { font-size: 12px; color: #909399; }
.pager { margin-top: 12px; justify-content: flex-end; }
</style>
