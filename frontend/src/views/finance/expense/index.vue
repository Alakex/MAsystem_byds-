<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="报销单号/说明" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option v-for="(v, k) in statusMap" :key="k" :label="v.label" :value="Number(k)" />
        </el-select>
        <el-select v-model="query.expenseType" placeholder="费用类型" clearable style="width: 140px">
          <el-option v-for="t in types" :key="t" :label="t" :value="t" />
        </el-select>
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
        <el-button type="primary" style="float: right" @click="openCreate">新增报销</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="expenseNo" label="报销单号" width="180" />
        <el-table-column prop="expenseType" label="费用类型" width="100" />
        <el-table-column prop="storeName" label="门店" width="120" />
        <el-table-column prop="amount" label="金额" width="100" />
        <el-table-column prop="expenseDate" label="费用日期" width="110" />
        <el-table-column prop="description" label="说明" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status].type">{{ statusMap[row.status].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="申请人" width="90" />
        <el-table-column prop="approveByName" label="审批人" width="90" />
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="success" @click="doApprove(row)">批准</el-button>
            <el-button v-if="row.status === 0" size="small" type="danger" @click="doReject(row)">驳回</el-button>
            <el-button v-if="row.status === 1" size="small" type="primary" @click="doPay(row)">支付</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="createVisible" title="新增费用报销" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="费用类型" required>
          <el-select v-model="form.expenseType" style="width: 100%">
            <el-option v-for="t in types" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="门店">
          <el-select v-model="form.storeId" clearable style="width: 100%">
            <el-option v-for="s in stores" :key="s.id" :label="s.storeName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" required>
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="费用日期">
          <el-date-picker v-model="form.expenseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" placeholder="如：1月水电费" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { pageExpense, createExpense, approveExpense, rejectExpense, payExpense } from '@/api/expense'
import { listStore } from '@/api/store'
import { exportData } from '@/utils/download'

const statusMap = {
  0: { label: '待审批', type: 'warning' },
  1: { label: '已批准', type: 'primary' },
  2: { label: '已驳回', type: 'danger' },
  3: { label: '已支付', type: 'success' }
}
const types = ['房租', '水电', '差旅', '办公', '其他']

const loading = ref(false)
const exporting = ref(false)
const list = ref([])
const total = ref(0)
const stores = ref([])
const createVisible = ref(false)
const query = reactive({ page: 1, size: 10, kw: '', status: null, expenseType: null })
const form = reactive({ expenseType: '水电', storeId: null, amount: 0, expenseDate: '', description: '' })

async function doExport(format) {
  exporting.value = true
  try {
    await exportData('/export/expense', {
      kw: query.kw,
      status: query.status,
      expenseType: query.expenseType
    }, format, '费用报销明细表')
  } finally {
    exporting.value = false
  }
}

async function load() {
  loading.value = true
  try {
    const res = await pageExpense(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.status = null
  query.expenseType = null
  query.page = 1
  load()
}

function openCreate() {
  Object.assign(form, { expenseType: '水电', storeId: stores.value[0] ? stores.value[0].id : null, amount: 0, expenseDate: '', description: '' })
  createVisible.value = true
}

async function submitCreate() {
  if (!form.amount || form.amount <= 0) {
    ElMessage.warning('请输入报销金额')
    return
  }
  await createExpense(form)
  ElMessage.success('报销单已提交')
  createVisible.value = false
  load()
}

function doApprove(row) {
  ElMessageBox.confirm(`确定批准报销单「${row.expenseNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await approveExpense(row.id)
      ElMessage.success('已批准')
      load()
    })
    .catch(() => {})
}

function doReject(row) {
  ElMessageBox.confirm(`确定驳回报销单「${row.expenseNo}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await rejectExpense(row.id)
      ElMessage.success('已驳回')
      load()
    })
    .catch(() => {})
}

function doPay(row) {
  ElMessageBox.confirm(`确定支付报销单「${row.expenseNo}」￥${row.amount} 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await payExpense(row.id)
      ElMessage.success('已支付')
      load()
    })
    .catch(() => {})
}

onMounted(async () => {
  stores.value = (await listStore()).data
  load()
})
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
