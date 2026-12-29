<template>
  <div>
    <div class="toolbar">
      <span class="toolbar-title">财务总览</span>
      <el-dropdown @command="doExport">
        <el-button type="success" plain :loading="exporting">导出报表<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="xlsx">导出 Excel (.xlsx)</el-dropdown-item>
            <el-dropdown-item command="pdf">导出 PDF (.pdf)</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
    <el-row :gutter="16">
      <el-col :span="8">
        <div class="stat-card" style="background: linear-gradient(135deg,#67c23a,#529b2e)">
          <div class="stat-title">总收入（收款）</div>
          <div class="stat-value">￥{{ income }}</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card" style="background: linear-gradient(135deg,#e6a23c,#cf9236)">
          <div class="stat-title">总支出（付款）</div>
          <div class="stat-value">￥{{ expense }}</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card" style="background: linear-gradient(135deg,#409eff,#337ecc)">
          <div class="stat-title">净收入</div>
          <div class="stat-value">￥{{ net }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card>
          <div class="card-title">月度收支</div>
          <el-table :data="monthly" border size="small">
            <el-table-column prop="month" label="月份" width="110" />
            <el-table-column prop="income" label="收入" />
            <el-table-column prop="expense" label="支出" />
            <el-table-column label="净额">
              <template #default="{ row }">{{ (Number(row.income) - Number(row.expense)).toFixed(2) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div class="card-title">销售对账（应收 / 实收 / 已收款）</div>
          <el-table :data="reconcileList" border size="small" height="380">
            <el-table-column prop="order_no" label="销售单号" width="170" />
            <el-table-column prop="total_amount" label="应收" width="90" />
            <el-table-column prop="pay_amount" label="实收" width="90" />
            <el-table-column prop="received" label="已收款" width="90" />
            <el-table-column label="差额">
              <template #default="{ row }">
                {{ (Number(row.pay_amount) - Number(row.received)).toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ArrowDown } from '@element-plus/icons-vue'
import { financeReport, reconcile } from '@/api/finance'
import { exportData } from '@/utils/download'

const income = ref('0.00')
const expense = ref('0.00')
const monthly = ref([])
const reconcileList = ref([])
const exporting = ref(false)

async function doExport(format) {
  exporting.value = true
  try {
    await exportData('/export/finance', {}, format, '财务报表')
  } finally {
    exporting.value = false
  }
}

const net = computed(() => (Number(income.value) - Number(expense.value)).toFixed(2))

onMounted(async () => {
  const res = await financeReport()
  const total = res.data.total || {}
  income.value = Number(total.income || 0).toFixed(2)
  expense.value = Number(total.expense || 0).toFixed(2)
  monthly.value = res.data.monthly || []
  reconcileList.value = (await reconcile()).data || []
})
</script>

<style scoped>
.toolbar { display: flex; align-items: center; margin-bottom: 14px; }
.toolbar-title { font-size: 16px; font-weight: 600; color: #303133; flex: 1; }
.stat-card { padding: 22px; border-radius: 8px; color: #fff; }
.stat-title { font-size: 14px; opacity: 0.9; margin-bottom: 10px; }
.stat-value { font-size: 26px; font-weight: bold; }
.card-title { font-size: 15px; font-weight: 600; margin-bottom: 12px; color: #303133; }
</style>
