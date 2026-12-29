<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="采购单号/供应商" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
          <el-option v-for="(t, k) in statusMap" :key="k" :label="t.label" :value="k" />
        </el-select>
        <el-select v-if="isAdmin" v-model="query.storeId" placeholder="门店" clearable style="width: 160px">
          <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" style="float: right" @click="openCreate">新建采购单</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="orderNo" label="采购单号" width="180" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="storeName" label="收货门店" width="120" />
        <el-table-column prop="totalAmount" label="总金额" width="100" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status].type">{{ statusMap[row.status].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createByName" label="创建人" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 0 && isAdmin" size="small" type="primary" @click="audit(row)">审核</el-button>
            <el-button v-if="row.status === 1" size="small" type="success" @click="confirm(row)">入库</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" size="small" type="danger" @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size"
        @current-change="load"
      />
    </el-card>

    <!-- 新建采购单 -->
    <el-dialog v-model="createVisible" title="新建采购单" width="760px">
      <el-form label-width="90px">
        <el-row :gutter="12">
          <el-col :span="10">
            <el-form-item label="供应商" required>
              <el-select v-model="createForm.supplierId" filterable style="width: 100%">
                <el-option v-for="s in suppliers" :key="s.id" :label="s.supplierName" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item label="收货门店" required>
              <el-select v-if="isAdmin" v-model="createForm.storeId" style="width: 100%">
                <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
              </el-select>
              <el-input v-else :model-value="myStoreName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="4" class="text-right">
            <el-button type="primary" plain @click="addItem">添加药品</el-button>
          </el-col>
        </el-row>

        <el-table :data="createForm.items" border>
          <el-table-column label="药品" min-width="200">
            <template #default="{ row }">
              <el-select v-model="row.drugId" filterable style="width: 100%" @change="(v) => onDrugChange(row, v)">
                <el-option v-for="d in drugs" :key="d.id" :label="d.drugName + '（' + d.spec + '）'" :value="d.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" />
            </template>
          </el-table-column>
          <el-table-column label="采购单价" width="140">
            <template #default="{ row }">
              <el-input-number v-model="row.purchasePrice" :min="0" :precision="2" />
            </template>
          </el-table-column>
          <el-table-column label="金额" width="100">
            <template #default="{ row }">
              {{ ((row.quantity || 0) * (row.purchasePrice || 0)).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="70">
            <template #default="{ $index }">
              <el-button size="small" type="danger" @click="createForm.items.splice($index, 1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="total-line">
          合计金额：<span class="total-amount">￥{{ totalAmount }}</span>
        </div>
        <el-form-item label="备注" style="margin-top: 12px">
          <el-input v-model="createForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="采购单详情" width="760px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="采购单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="门店">{{ detail.storeName }}</el-descriptions-item>
        <el-descriptions-item label="总金额">￥{{ detail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusMap[detail.status] ? statusMap[detail.status].type : ''">
            {{ statusMap[detail.status] ? statusMap[detail.status].label : '' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detail.createByName }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border style="margin-top: 12px">
        <el-table-column prop="drugName" label="药品" min-width="160" />
        <el-table-column prop="spec" label="规格" width="120" />
        <el-table-column prop="quantity" label="数量" width="90" />
        <el-table-column prop="purchasePrice" label="单价" width="100" />
        <el-table-column prop="amount" label="金额" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pagePurchase, createPurchase, purchaseDetail, auditPurchase, confirmPurchase, cancelPurchase } from '@/api/purchase'
import { listSupplier } from '@/api/supplier'
import { listStore } from '@/api/store'
import { listDrug } from '@/api/drug'
import { useUserStore } from '@/store/user'

const statusMap = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已审核', type: 'primary' },
  2: { label: '已入库', type: 'success' },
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
const query = reactive({ page: 1, size: 10, kw: '', status: null, storeId: null })
const createForm = reactive({ supplierId: null, storeId: null, remark: '', items: [] })

const userStore = useUserStore()
const isAdmin = computed(() => (userStore.userInfo.roleKey || '') === 'admin')
const myStoreName = computed(() => {
  const id = userStore.userInfo.storeId
  const st = stores.value.find((x) => x.id === id)
  return st ? st.storeName : '本门店'
})

const totalAmount = computed(() => {
  return createForm.items
    .reduce((sum, it) => sum + (it.quantity || 0) * (it.purchasePrice || 0), 0)
    .toFixed(2)
})

async function load() {
  loading.value = true
  try {
    const res = await pagePurchase(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.status = null
  query.storeId = null
  query.page = 1
  load()
}

function openCreate() {
  Object.assign(createForm, { supplierId: null, storeId: isAdmin.value ? null : userStore.userInfo.storeId, remark: '', items: [] })
  createVisible.value = true
}

function addItem() {
  createForm.items.push({ drugId: null, quantity: 1, purchasePrice: 0 })
}

function onDrugChange(row, drugId) {
  const drug = drugs.value.find((d) => d.id === drugId)
  if (drug) {
    row.purchasePrice = drug.purchasePrice
  }
}

async function submitCreate() {
  if (!createForm.supplierId || !createForm.storeId || createForm.items.length === 0) {
    ElMessage.warning('请填写供应商、门店并添加采购明细')
    return
  }
  for (const it of createForm.items) {
    if (!it.drugId) {
      ElMessage.warning('请选择药品')
      return
    }
  }
  await createPurchase(createForm)
  ElMessage.success('采购单创建成功')
  createVisible.value = false
  load()
}

async function openDetail(row) {
  detail.value = (await purchaseDetail(row.id)).data
  detailVisible.value = true
}

function audit(row) {
  ElMessageBox.confirm(`确定审核采购单「${row.orderNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await auditPurchase(row.id)
      ElMessage.success('审核成功')
      load()
    })
    .catch(() => {})
}

function confirm(row) {
  ElMessageBox.confirm(`确定将采购单「${row.orderNo}」入库吗？将按明细增加库存。`, '提示', { type: 'warning' })
    .then(async () => {
      await confirmPurchase(row.id)
      ElMessage.success('入库成功')
      load()
    })
    .catch(() => {})
}

function cancel(row) {
  ElMessageBox.confirm(`确定取消采购单「${row.orderNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await cancelPurchase(row.id)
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
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
.text-right {
  text-align: right;
}
.total-line {
  margin-top: 12px;
  text-align: right;
  font-size: 14px;
}
.total-amount {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}
</style>
