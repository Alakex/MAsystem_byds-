<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="盘点单号" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="query.storeId" placeholder="门店" clearable style="width: 160px">
          <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option v-for="(v, k) in statusMap" :key="k" :label="v.label" :value="Number(k)" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" style="float: right" @click="openCreate">新建盘点</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="checkNo" label="盘点单号" width="180" />
        <el-table-column prop="storeName" label="门店" width="130" />
        <el-table-column prop="checkDate" label="盘点日期" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status].type">{{ statusMap[row.status].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createByName" label="制单人" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column prop="confirmTime" label="确认时间" width="160" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="primary" @click="openEntry(row)">录入实盘</el-button>
            <el-button v-if="row.status === 0" size="small" type="success" @click="doConfirm(row)">确认调整</el-button>
            <el-button v-if="row.status === 0" size="small" type="danger" @click="doCancel(row)">取消</el-button>
            <el-button size="small" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="createVisible" title="新建库存盘点" width="480px">
      <el-form :model="createForm" label-width="90px">
        <el-form-item label="盘点门店" required>
          <el-select v-model="createForm.storeId" style="width: 100%">
            <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <div class="hint">系统会自动带出该门店当前全部有库存的药品，生成盘点明细。</div>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">生成盘点单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="entryVisible" title="录入实盘数量" width="820px">
      <el-table :data="checkItems" border height="420">
        <el-table-column prop="drugName" label="药品" min-width="130" />
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column prop="systemQty" label="系统库存" width="90" />
        <el-table-column label="实盘数量" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.actualQty" :min="0" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="差异" width="90">
          <template #default="{ row }">
            <span :style="{ color: diff(row) === 0 ? '#303133' : (diff(row) > 0 ? '#67c23a' : '#f56c6c') }">
              {{ diff(row) > 0 ? '+' + diff(row) : diff(row) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.remark" size="small" placeholder="差异原因" />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="entryVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEntry">保存实盘</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="盘点单详情" width="760px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="盘点单号">{{ detail.checkNo }}</el-descriptions-item>
        <el-descriptions-item label="门店">{{ detail.storeName }}</el-descriptions-item>
        <el-descriptions-item label="盘点日期">{{ detail.checkDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status != null ? statusMap[detail.status].type : ''">
            {{ detail.status != null ? statusMap[detail.status].label : '' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="制单人">{{ detail.createByName }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border style="margin-top: 12px" height="320">
        <el-table-column prop="drugName" label="药品" min-width="130" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column prop="systemQty" label="系统库存" width="90" />
        <el-table-column prop="actualQty" label="实盘" width="90" />
        <el-table-column prop="diffQty" label="差异" width="80" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageCheck, checkDetail, createCheck, updateCheckItems, confirmCheck, cancelCheck } from '@/api/stockCheck'
import { listStore } from '@/api/store'

const statusMap = {
  0: { label: '盘点中', type: 'primary' },
  1: { label: '已确认', type: 'success' },
  2: { label: '已取消', type: 'info' }
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const createVisible = ref(false)
const entryVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const checkItems = ref([])
const currentCheckId = ref(null)
const query = reactive({ page: 1, size: 10, kw: '', storeId: null, status: null })
const createForm = reactive({ storeId: null, remark: '' })

function diff(row) {
  return (row.actualQty || 0) - (row.systemQty || 0)
}

async function load() {
  loading.value = true
  try {
    const res = await pageCheck(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.storeId = null
  query.status = null
  query.page = 1
  load()
}

function openCreate() {
  createForm.storeId = stores.value[0] ? stores.value[0].id : null
  createForm.remark = ''
  createVisible.value = true
}

async function submitCreate() {
  if (!createForm.storeId) {
    ElMessage.warning('请选择盘点门店')
    return
  }
  await createCheck(createForm)
  ElMessage.success('盘点单已生成')
  createVisible.value = false
  load()
}

async function openEntry(row) {
  currentCheckId.value = row.id
  const res = await checkDetail(row.id)
  checkItems.value = res.data.items || []
  entryVisible.value = true
}

async function saveEntry() {
  const items = checkItems.value.map((i) => ({ id: i.id, actualQty: i.actualQty, remark: i.remark }))
  await updateCheckItems(currentCheckId.value, items)
  ElMessage.success('实盘数量已保存')
  entryVisible.value = false
  load()
}

function doConfirm(row) {
  ElMessageBox.confirm('确认后将按实盘数量调整库存，且不可撤销，确定继续吗？', '确认盘点', { type: 'warning' })
    .then(async () => {
      await confirmCheck(row.id)
      ElMessage.success('盘点已确认，库存已按实盘调整')
      load()
    })
    .catch(() => {})
}

function doCancel(row) {
  ElMessageBox.confirm(`确定取消盘点单「${row.checkNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await cancelCheck(row.id)
      ElMessage.success('已取消')
      load()
    })
    .catch(() => {})
}

async function openDetail(row) {
  detail.value = (await checkDetail(row.id)).data
  detailVisible.value = true
}

onMounted(async () => {
  stores.value = (await listStore()).data
  load()
})
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
.hint { color: #909399; font-size: 13px; margin-top: 8px; }
</style>
