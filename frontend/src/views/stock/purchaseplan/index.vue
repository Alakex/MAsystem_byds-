<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="计划单号/供应商" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option v-for="(v, k) in statusMap" :key="k" :label="v.label" :value="Number(k)" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" style="float: right" @click="openCreate">制定采购计划</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="planNo" label="计划单号" width="180" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="planDate" label="计划日期" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status].type">{{ statusMap[row.status].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createByName" label="制定人" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 0" size="small" type="primary" @click="doSubmit(row)">提交</el-button>
            <el-button v-if="row.status === 1 && isAdmin" size="small" type="success" @click="doConvert(row)">转采购单</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" size="small" type="danger" @click="doCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <!-- 制定计划 -->
    <el-dialog v-model="createVisible" title="制定采购计划" width="760px">
      <el-form label-width="90px">
        <el-row :gutter="12">
          <el-col :span="9">
            <el-form-item label="供应商">
              <el-select v-model="planForm.supplierId" filterable style="width: 100%">
                <el-option v-for="s in suppliers" :key="s.id" :label="s.supplierName" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="9">
            <el-form-item label="门店">
              <el-select v-if="isAdmin" v-model="planForm.storeId" style="width: 100%">
                <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
              </el-select>
              <el-input v-else :model-value="myStoreName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" plain @click="addItem">添加药品</el-button>
          </el-col>
        </el-row>
        <el-form-item label="计划日期">
          <el-date-picker v-model="planForm.planDate" type="date" value-format="YYYY-MM-DD" style="width: 200px" />
        </el-form-item>
        <el-table :data="planForm.items" border>
          <el-table-column label="药品" min-width="220">
            <template #default="{ row }">
              <el-select v-model="row.drugId" filterable style="width: 100%">
                <el-option v-for="d in drugs" :key="d.id" :label="d.drugName + '（' + d.spec + '）'" :value="d.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="计划数量" width="150">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" />
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="140">
            <template #default="{ row }">
              <el-input v-model="row.remark" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="70">
            <template #default="{ $index }">
              <el-button size="small" type="danger" @click="planForm.items.splice($index, 1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-form-item label="备注" style="margin-top: 12px">
          <el-input v-model="planForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">提交计划</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="采购计划详情" width="700px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="计划单号">{{ detail.planNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="门店">{{ detail.storeName }}</el-descriptions-item>
        <el-descriptions-item label="计划日期">{{ detail.planDate }}</el-descriptions-item>
        <el-descriptions-item label="制定人">{{ detail.createByName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status != null ? statusMap[detail.status].type : ''">
            {{ detail.status != null ? statusMap[detail.status].label : '' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border style="margin-top: 12px">
        <el-table-column prop="drugName" label="药品" min-width="160" />
        <el-table-column prop="spec" label="规格" width="120" />
        <el-table-column prop="quantity" label="计划数量" width="100" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pagePlan, planDetail, createPlan, submitPlan, convertPlan, cancelPlan } from '@/api/purchasePlan'
import { listSupplier } from '@/api/supplier'
import { listStore } from '@/api/store'
import { listDrug } from '@/api/drug'
import { useUserStore } from '@/store/user'

const statusMap = {
  0: { label: '草稿', type: 'info' },
  1: { label: '已提交', type: 'primary' },
  2: { label: '已转采购单', type: 'success' },
  3: { label: '已取消', type: 'info' }
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const suppliers = ref([])
const stores = ref([])
const drugs = ref([])
const createVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const query = reactive({ page: 1, size: 10, kw: '', status: null })
const planForm = reactive({ supplierId: null, storeId: null, planDate: '', remark: '', items: [] })

const userStore = useUserStore()
const isAdmin = computed(() => (userStore.userInfo.roleKey || '') === 'admin')
const myStoreName = computed(() => {
  const id = userStore.userInfo.storeId
  const st = stores.value.find((x) => x.id === id)
  return st ? st.storeName : '本门店'
})

async function load() {
  loading.value = true
  try {
    const res = await pagePlan(query)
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
  Object.assign(planForm, { supplierId: null, storeId: isAdmin.value ? null : userStore.userInfo.storeId, planDate: '', remark: '', items: [] })
  createVisible.value = true
}

function addItem() {
  planForm.items.push({ drugId: null, quantity: 1, remark: '' })
}

async function submitCreate() {
  if (planForm.items.length === 0) {
    ElMessage.warning('请至少添加一条计划明细')
    return
  }
  for (const it of planForm.items) {
    if (!it.drugId) {
      ElMessage.warning('请选择药品')
      return
    }
  }
  await createPlan(planForm)
  ElMessage.success('采购计划创建成功')
  createVisible.value = false
  load()
}

async function openDetail(row) {
  detail.value = (await planDetail(row.id)).data
  detailVisible.value = true
}

function doSubmit(row) {
  ElMessageBox.confirm(`确定提交计划「${row.planNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await submitPlan(row.id)
      ElMessage.success('提交成功')
      load()
    })
    .catch(() => {})
}

function doConvert(row) {
  ElMessageBox.confirm(`确定将计划「${row.planNo}」转为采购单吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await convertPlan(row.id)
      ElMessage.success('已生成采购单')
      load()
    })
    .catch(() => {})
}

function doCancel(row) {
  ElMessageBox.confirm(`确定取消计划「${row.planNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await cancelPlan(row.id)
      ElMessage.success('已取消')
      load()
    })
    .catch(() => {})
}

onMounted(async () => {
  suppliers.value = (await listSupplier()).data
  stores.value = (await listStore()).data
  drugs.value = (await listDrug()).data
  load()
})
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
