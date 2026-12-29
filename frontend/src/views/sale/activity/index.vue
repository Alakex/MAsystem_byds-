<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="活动名称" clearable style="width: 200px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="primary" style="float: right" @click="openAdd">新增活动</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="activityName" label="活动名称" min-width="150" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'success' : (row.type === 2 ? 'warning' : 'primary')">
              {{ typeMap[row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="thresholdAmount" label="门槛金额" width="110" />
        <el-table-column prop="discountValue" label="优惠值" width="100" />
        <el-table-column prop="startDate" label="开始日期" width="110" />
        <el-table-column prop="endDate" label="结束日期" width="110" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="del(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size" @current-change="load" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑活动' : '新增活动'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="活动名称" required>
          <el-input v-model="form.activityName" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="折扣" :value="1" />
            <el-option label="满减" :value="2" />
            <el-option label="积分翻倍" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="门槛金额">
          <el-input-number v-model="form.thresholdAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="form.type === 1 ? '折扣值(0.9=9折)' : '优惠值(元)'">
          <el-input-number v-model="form.discountValue" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageActivity, addActivity, updateActivity, deleteActivity } from '@/api/activity'

const typeMap = { 1: '折扣', 2: '满减', 3: '积分翻倍' }

const loading = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const query = reactive({ page: 1, size: 10, kw: '' })
const form = reactive({ id: null, activityName: '', type: 1, thresholdAmount: 0, discountValue: 0, startDate: '', endDate: '', status: 1, description: '' })

async function load() {
  loading.value = true
  try {
    const res = await pageActivity(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function openAdd() {
  Object.assign(form, { id: null, activityName: '', type: 1, thresholdAmount: 0, discountValue: 0, startDate: '', endDate: '', status: 1, description: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.activityName) {
    ElMessage.warning('请输入活动名称')
    return
  }
  if (form.id) {
    await updateActivity(form)
  } else {
    await addActivity(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

function del(row) {
  ElMessageBox.confirm(`确定删除活动「${row.activityName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteActivity(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
