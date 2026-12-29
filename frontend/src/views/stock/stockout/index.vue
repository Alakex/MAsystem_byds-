<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="出库单号/药品" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="query.storeId" placeholder="门店" clearable style="width: 160px">
          <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
        </el-select>
        <el-select v-model="query.outType" placeholder="出库类型" clearable style="width: 140px">
          <el-option v-for="(v, k) in typeMap" :key="k" :label="v" :value="Number(k)" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" style="float: right" @click="openCreate">新增出库</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="outNo" label="出库单号" width="180" />
        <el-table-column prop="drugName" label="药品" min-width="130" />
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="batchNo" label="批号" width="110" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.outType === 1 ? 'success' : (row.outType === 2 ? 'warning' : 'info')">
              {{ typeMap[row.outType] || '其他' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="refNo" label="关联单号" width="150" />
        <el-table-column prop="operatorName" label="操作人" width="90" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="createVisible" title="新增出库" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="门店" required>
          <el-select v-model="form.storeId" style="width: 100%">
            <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="药品" required>
          <el-select v-model="form.drugId" filterable style="width: 100%">
            <el-option v-for="d in drugs" :key="d.id" :label="d.drugName + '（' + d.spec + '）'" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="出库数量" required>
          <el-input-number v-model="form.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="出库类型">
          <el-select v-model="form.outType" style="width: 100%">
            <el-option label="销售出库" :value="1" />
            <el-option label="调拨出库" :value="2" />
            <el-option label="其他/报损" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { pageStockOut, createStockOut } from '@/api/stockOut'
import { listStore } from '@/api/store'
import { listDrug } from '@/api/drug'

const typeMap = { 1: '销售出库', 2: '调拨出库', 3: '其他/报损' }

const loading = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const drugs = ref([])
const createVisible = ref(false)
const query = reactive({ page: 1, size: 10, kw: '', storeId: null, outType: null })
const form = reactive({ storeId: null, drugId: null, quantity: 1, outType: 3, remark: '' })

async function load() {
  loading.value = true
  try {
    const res = await pageStockOut(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.storeId = null
  query.outType = null
  query.page = 1
  load()
}

function openCreate() {
  Object.assign(form, { storeId: stores.value[0] ? stores.value[0].id : null, drugId: null, quantity: 1, outType: 3, remark: '' })
  createVisible.value = true
}

async function submitCreate() {
  if (!form.storeId || !form.drugId) {
    ElMessage.warning('请选择门店和药品')
    return
  }
  await createStockOut(form)
  ElMessage.success('出库成功')
  createVisible.value = false
  load()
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
