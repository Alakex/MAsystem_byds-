<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="单号/药品" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option v-for="(v, k) in statusMap" :key="k" :label="v.label" :value="Number(k)" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" style="float: right" @click="openCreate">制定配送计划</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="orderNo" label="配送单号" width="180" />
        <el-table-column prop="fromStoreName" label="发货门店" width="120" />
        <el-table-column prop="toStoreName" label="收货门店" width="120" />
        <el-table-column prop="drugName" label="药品" min-width="120" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status].type">{{ statusMap[row.status].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="planDate" label="计划日期" width="110" />
        <el-table-column prop="outTime" label="出库时间" width="160" />
        <el-table-column prop="receiveTime" label="收货时间" width="160" />
        <el-table-column label="操作" width="340" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="primary" @click="doOutbound(row)">配送出库</el-button>
            <el-button v-if="row.status === 1" size="small" type="success" @click="doReceive(row)">收货确认</el-button>
            <el-button size="small" @click="openTrack(row)">在途跟踪</el-button>
            <el-button v-if="row.status === 0" size="small" type="danger" @click="doCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="createVisible" title="制定配送计划" width="540px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="发货门店" required>
          <el-select v-model="form.fromStoreId" style="width: 100%">
            <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="收货门店" required>
          <el-select v-model="form.toStoreId" style="width: 100%">
            <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="药品" required>
          <el-select v-model="form.drugId" filterable style="width: 100%">
            <el-option v-for="d in drugs" :key="d.id" :label="d.drugName + '（' + d.spec + '）'" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" required>
          <el-input-number v-model="form.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="批号">
          <el-input v-model="form.batchNo" placeholder="可留空, 收货时自动生成" />
        </el-form-item>
        <el-form-item label="计划日期">
          <el-date-picker v-model="form.planDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="trackVisible" title="配送在途跟踪" width="660px">
      <div class="track-head">{{ trackOrder.orderNo }}（{{ trackOrder.fromStoreName }} → {{ trackOrder.toStoreName }}）</div>
      <el-form :model="trackForm" inline style="margin-bottom: 8px">
        <el-form-item label="位置">
          <el-input v-model="trackForm.location" placeholder="如：高新区中转站" style="width: 170px" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="trackForm.description" placeholder="如：运输中" style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addTrack">追加轨迹</el-button>
        </el-form-item>
      </el-form>
      <el-timeline>
        <el-timeline-item v-for="t in tracks" :key="t.id" :timestamp="t.createTime" placement="top"
          :type="t.status === 4 ? 'success' : (t.status === 1 ? 'primary' : 'info')">
          <div class="track-item">
            <b>{{ trackStatus(t.status) }}</b>
            <span v-if="t.location"> · {{ t.location }}</span>
            <span v-if="t.description"> · {{ t.description }}</span>
            <span class="track-op">（{{ t.operatorName || '-' }}）</span>
          </div>
        </el-timeline-item>
      </el-timeline>
      <div v-if="tracks.length === 0" class="empty">暂无轨迹记录</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageDelivery, createDelivery, outboundDelivery, receiveDelivery, cancelDelivery, deliveryTrack, addDeliveryTrack } from '@/api/delivery'
import { listStore } from '@/api/store'
import { listDrug } from '@/api/drug'

const DOC_TYPE = 2

const statusMap = {
  0: { label: '计划中', type: 'info' },
  1: { label: '已出库', type: 'primary' },
  2: { label: '已收货', type: 'success' },
  3: { label: '已取消', type: 'info' }
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const drugs = ref([])
const createVisible = ref(false)
const query = reactive({ page: 1, size: 10, kw: '', status: null })
const form = reactive({ fromStoreId: null, toStoreId: null, drugId: null, quantity: 1, batchNo: '', planDate: '', remark: '' })

const trackVisible = ref(false)
const tracks = ref([])
const trackOrder = ref({})
const trackForm = reactive({ location: '', description: '运输中' })

async function load() {
  loading.value = true
  try {
    const res = await pageDelivery({ ...query, type: DOC_TYPE })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.status = null
  query.page = 1
  load()
}

function openCreate() {
  Object.assign(form, { fromStoreId: null, toStoreId: null, drugId: null, quantity: 1, batchNo: '', planDate: '', remark: '' })
  createVisible.value = true
}

async function submitCreate() {
  if (!form.fromStoreId || !form.toStoreId || !form.drugId) {
    ElMessage.warning('请选择发货门店、收货门店和药品')
    return
  }
  await createDelivery({ ...form, type: DOC_TYPE })
  ElMessage.success('配送计划创建成功')
  createVisible.value = false
  load()
}

function doOutbound(row) {
  ElMessageBox.confirm(`确定对「${row.orderNo}」执行配送出库吗？将从发货门店扣减库存。`, '提示', { type: 'warning' })
    .then(async () => {
      await outboundDelivery(row.id)
      ElMessage.success('出库成功')
      load()
    })
    .catch(() => {})
}

function doReceive(row) {
  ElMessageBox.confirm(`确定对「${row.orderNo}」执行收货确认吗？将增加收货门店库存。`, '提示', { type: 'warning' })
    .then(async () => {
      await receiveDelivery(row.id)
      ElMessage.success('收货成功')
      load()
    })
    .catch(() => {})
}

function doCancel(row) {
  ElMessageBox.confirm(`确定取消「${row.orderNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await cancelDelivery(row.id)
      ElMessage.success('已取消')
      load()
    })
    .catch(() => {})
}

function trackStatus(s) {
  return { 1: '已出库', 2: '运输中', 3: '已送达', 4: '已收货' }[s] || '未知'
}

async function openTrack(row) {
  trackOrder.value = row
  trackForm.location = ''
  trackForm.description = '运输中'
  trackVisible.value = true
  tracks.value = (await deliveryTrack(row.id)).data || []
}

async function addTrack() {
  await addDeliveryTrack(trackOrder.value.id, { status: 2, location: trackForm.location, description: trackForm.description })
  ElMessage.success('已追加轨迹')
  tracks.value = (await deliveryTrack(trackOrder.value.id)).data || []
}

onMounted(async () => {
  stores.value = (await listStore()).data
  drugs.value = (await listDrug()).data
  load()
})
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
.track-head { font-weight: 600; color: #303133; margin-bottom: 12px; }
.track-item { font-size: 14px; color: #303133; }
.track-op { color: #909399; font-size: 12px; }
.empty { color: #909399; text-align: center; padding: 20px 0; }
</style>
