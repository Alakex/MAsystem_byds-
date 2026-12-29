<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="退货单号/原销售单号" clearable style="width: 210px" @keyup.enter="load" />
        <el-select v-model="query.storeId" placeholder="门店" clearable style="width: 160px">
          <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" style="float: right" @click="openCreate">新建退货</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="returnNo" label="退货单号" width="180" />
        <el-table-column prop="orderNo" label="原销售单号" width="180" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="memberName" label="会员" width="90" />
        <el-table-column prop="totalAmount" label="退货金额" width="100" />
        <el-table-column prop="reason" label="原因" show-overflow-tooltip />
        <el-table-column prop="operatorName" label="经办人" width="90" />
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="createVisible" title="新建销售退货" width="760px">
      <el-form label-width="90px">
        <el-form-item label="原销售单" required>
          <el-select v-model="createForm.orderId" filterable style="width: 100%" placeholder="选择要退货的销售单" @change="onOrderChange">
            <el-option v-for="o in orders" :key="o.id"
              :label="o.orderNo + '（' + (o.storeName || '') + ' ￥' + o.payAmount + '）'" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-table :data="returnItems" border>
          <el-table-column prop="drugName" label="药品" min-width="140" />
          <el-table-column prop="spec" label="规格" width="110" />
          <el-table-column prop="quantity" label="原数量" width="90" />
          <el-table-column prop="salePrice" label="单价" width="90" />
          <el-table-column label="退货数量" width="150">
            <template #default="{ row }">
              <el-input-number v-model="row.returnQty" :min="0" :max="row.quantity" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="100">
            <template #default="{ row }">{{ ((row.returnQty || 0) * (row.salePrice || 0)).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
        <div class="total-line">退货合计：<span class="total-amount">￥{{ returnTotal }}</span></div>
        <el-form-item label="退货原因" style="margin-top: 12px">
          <el-input v-model="createForm.reason" type="textarea" placeholder="如：药品质量问题 / 顾客要求退货" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确定退货</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="退货单详情" width="720px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="退货单号">{{ detail.returnNo }}</el-descriptions-item>
        <el-descriptions-item label="原销售单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="门店">{{ detail.storeName }}</el-descriptions-item>
        <el-descriptions-item label="会员">{{ detail.memberName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="退货金额">￥{{ detail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="经办人">{{ detail.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="原因" :span="3">{{ detail.reason || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border style="margin-top: 12px">
        <el-table-column prop="drugName" label="药品" min-width="160" />
        <el-table-column prop="spec" label="规格" width="120" />
        <el-table-column prop="quantity" label="退货数量" width="100" />
        <el-table-column prop="salePrice" label="单价" width="100" />
        <el-table-column prop="amount" label="金额" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { pageReturn, returnDetail, createReturn } from '@/api/saleReturn'
import { pageSale, saleDetail } from '@/api/sale'
import { listStore } from '@/api/store'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const orders = ref([])
const createVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const returnItems = ref([])
const query = reactive({ page: 1, size: 10, kw: '', storeId: null })
const createForm = reactive({ orderId: null, reason: '' })

const returnTotal = computed(() =>
  returnItems.value.reduce((s, i) => s + (i.returnQty || 0) * (i.salePrice || 0), 0).toFixed(2)
)

async function load() {
  loading.value = true
  try {
    const res = await pageReturn(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.storeId = null
  query.page = 1
  load()
}

async function openCreate() {
  createForm.orderId = null
  createForm.reason = ''
  returnItems.value = []
  createVisible.value = true
  const res = await pageSale({ page: 1, size: 50 })
  orders.value = res.data.records || []
}

async function onOrderChange(orderId) {
  if (!orderId) {
    returnItems.value = []
    return
  }
  const res = await saleDetail(orderId)
  returnItems.value = (res.data.items || []).map((i) => ({ ...i, returnQty: 0 }))
}

async function submitCreate() {
  if (!createForm.orderId) {
    ElMessage.warning('请选择原销售单')
    return
  }
  const items = returnItems.value
    .filter((i) => i.returnQty > 0)
    .map((i) => ({ drugId: i.drugId, quantity: i.returnQty, salePrice: i.salePrice }))
  if (items.length === 0) {
    ElMessage.warning('请填写退货数量')
    return
  }
  await createReturn({ orderId: createForm.orderId, reason: createForm.reason, items })
  ElMessage.success('退货成功，库存已回补')
  createVisible.value = false
  load()
}

async function openDetail(row) {
  detail.value = (await returnDetail(row.id)).data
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
.total-line { margin-top: 12px; text-align: right; font-size: 14px; }
.total-amount { color: #f56c6c; font-size: 18px; font-weight: bold; }
</style>
