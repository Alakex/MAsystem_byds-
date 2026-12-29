<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="单号/业务单号" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="query.type" placeholder="收付款" clearable style="width: 130px">
          <el-option label="付款(采购)" :value="1" />
          <el-option label="收款(销售)" :value="2" />
        </el-select>
        <el-select v-model="query.bizType" placeholder="业务类型" clearable style="width: 130px">
          <el-option label="采购单" :value="1" />
          <el-option label="销售单" :value="2" />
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
        <el-button type="primary" style="float: right" @click="openCreate">登记收付款</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="paymentNo" label="收付款单号" width="180" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'warning' : 'success'">{{ row.type === 1 ? '付款' : '收款' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="业务类型" width="100">
          <template #default="{ row }">{{ row.bizType === 1 ? '采购单' : '销售单' }}</template>
        </el-table-column>
        <el-table-column prop="bizNo" label="业务单号" width="180" />
        <el-table-column prop="amount" label="金额" width="110" />
        <el-table-column prop="payMethod" label="方式" width="100" />
        <el-table-column prop="operatorName" label="操作人" width="90" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="createVisible" title="登记收付款" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio :label="1">付款（采购）</el-radio>
            <el-radio :label="2">收款（销售）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select v-model="form.bizType" style="width: 100%">
            <el-option label="采购单" :value="1" />
            <el-option label="销售单" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="业务单号">
          <el-input v-model="form.bizNo" placeholder="如 CG2024.../XS2024..." />
        </el-form-item>
        <el-form-item label="金额" required>
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="form.payMethod" style="width: 100%">
            <el-option v-for="m in methods" :key="m" :label="m" :value="m" />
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
import { ArrowDown } from '@element-plus/icons-vue'
import { pagePayment, createPayment } from '@/api/finance'
import { exportData } from '@/utils/download'

const methods = ['现金', '微信', '支付宝', '银行卡', '转账']

const loading = ref(false)
const exporting = ref(false)
const list = ref([])
const total = ref(0)
const createVisible = ref(false)
const query = reactive({ page: 1, size: 10, kw: '', type: null, bizType: null })
const form = reactive({ type: 2, bizType: 2, bizNo: '', amount: 0, payMethod: '微信', remark: '' })

async function doExport(format) {
  exporting.value = true
  try {
    await exportData('/export/payment', { kw: query.kw, type: query.type, bizType: query.bizType }, format, '收付款明细表')
  } finally {
    exporting.value = false
  }
}

async function load() {
  loading.value = true
  try {
    const res = await pagePayment(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.type = null
  query.bizType = null
  query.page = 1
  load()
}

function openCreate() {
  Object.assign(form, { type: 2, bizType: 2, bizNo: '', amount: 0, payMethod: '微信', remark: '' })
  createVisible.value = true
}

async function submitCreate() {
  if (!form.amount || form.amount <= 0) {
    ElMessage.warning('请输入金额')
    return
  }
  await createPayment(form)
  ElMessage.success('登记成功')
  createVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
