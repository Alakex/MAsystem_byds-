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
        <el-button type="primary" style="float: right" @click="openCreate">新建调拨单</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="orderNo" label="调拨单号" width="180" />
        <el-table-column prop="fromStoreName" label="来源门店" width="120" />
        <el-table-column prop="toStoreName" label="目标门店" width="120" />
        <el-table-column prop="drugName" label="药品" min-width="120" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status].type">{{ statusMap[row.status].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="planDate" label="计划日期" width="110" />
        <el-table-column prop="createByName" label="创建人" width="90" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="primary" @click="doOutbound(row)">出库</el-button>
            <el-button v-if="row.status === 1" size="small" type="success" @click="doReceive(row)">收货</el-button>
            <el-button v-if="row.status === 0" size="small" type="danger" @click="doCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="createVisible" title="新建调拨单" width="540px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="来源门店" required>
          <el-select v-model="form.fromStoreId" style="width: 100%">
            <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标门店" required>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageDelivery, createDelivery, outboundDelivery, receiveDelivery, cancelDelivery } from '@/api/delivery'
import { listStore } from '@/api/store'
import { listDrug } from '@/api/drug'

const DOC_TYPE = 1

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
    ElMessage.warning('请选择来源门店、目标门店和药品')
    return
  }
  await createDelivery({ ...form, type: DOC_TYPE })
  ElMessage.success('调拨单创建成功')
  createVisible.value = false
  load()
}

function doOutbound(row) {
  ElMessageBox.confirm(`确定对「${row.orderNo}」执行出库吗？将从来源门店扣减库存。`, '提示', { type: 'warning' })
    .then(async () => {
      await outboundDelivery(row.id)
      ElMessage.success('出库成功')
      load()
    })
    .catch(() => {})
}

function doReceive(row) {
  ElMessageBox.confirm(`确定对「${row.orderNo}」执行收货吗？将增加目标门店库存。`, '提示', { type: 'warning' })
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

onMounted(async () => {
  stores.value = (await listStore()).data
  drugs.value = (await listDrug()).data
  load()
})
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
