<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="姓名/手机号/卡号" clearable style="width: 220px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="primary" style="float: right" @click="openAdd">新增会员</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="memberNo" label="会员卡号" width="120" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="性别" width="70">
          <template #default="{ row }">{{ ['未知', '男', '女'][row.gender] || '未知' }}</template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="totalConsumption" label="累计消费" width="110" />
        <el-table-column prop="level" label="等级" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="330" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="primary" @click="openPoints(row)">积分明细</el-button>
            <el-button size="small" type="success" @click="openHealth(row)">健康档案</el-button>
            <el-button size="small" type="danger" @click="del(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pager" background layout="total, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size"
        @current-change="load"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑会员' : '新增会员'" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :label="0">未知</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pointsVisible" title="积分明细" width="560px">
      <el-table :data="pointsLog" border>
        <el-table-column prop="changePoints" label="积分变动" width="100" />
        <el-table-column prop="type" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 0 ? 'success' : 'warning'">{{ row.type === 0 ? '增加' : '扣减' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="healthVisible" title="会员健康档案" width="800px">
      <div class="health-head">{{ healthMember.name }}（{{ healthMember.memberNo }}）</div>
      <el-form :model="healthForm" label-width="78px">
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="身高(cm)">
              <el-input-number v-model="healthForm.height" :min="0" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="体重(kg)">
              <el-input-number v-model="healthForm.weight" :min="0" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="血型">
              <el-select v-model="healthForm.bloodType" style="width: 100%">
                <el-option v-for="b in ['A', 'B', 'AB', 'O', '未知']" :key="b" :label="b" :value="b" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过敏史">
              <el-input v-model="healthForm.allergy" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="慢性病">
              <el-input v-model="healthForm.chronicDisease" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="用药史">
              <el-input v-model="healthForm.medicationHistory" type="textarea" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="记录日期">
              <el-date-picker v-model="healthForm.recordDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="备注">
              <el-input v-model="healthForm.note" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-button type="primary" @click="saveHealth">{{ healthForm.id ? '保存修改' : '新增记录' }}</el-button>
        <el-button v-if="healthForm.id" @click="resetHealthForm">取消编辑</el-button>
      </el-form>
      <el-table :data="healthList" border style="margin-top: 14px" height="230">
        <el-table-column prop="recordDate" label="记录日期" width="110" />
        <el-table-column label="身高/体重" width="120">
          <template #default="{ row }">{{ row.height || '-' }}cm / {{ row.weight || '-' }}kg</template>
        </el-table-column>
        <el-table-column prop="bloodType" label="血型" width="70" />
        <el-table-column prop="allergy" label="过敏史" show-overflow-tooltip />
        <el-table-column prop="chronicDisease" label="慢性病" show-overflow-tooltip />
        <el-table-column label="操作" width="130">
          <template #default="{ row }">
            <el-button size="small" @click="editHealth(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="delHealth(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageMember, addMember, updateMember, deleteMember, memberPointsLog } from '@/api/member'
import { listHealth, addHealth, updateHealth, deleteHealth } from '@/api/health'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const pointsVisible = ref(false)
const pointsLog = ref([])
const query = reactive({ page: 1, size: 10, kw: '' })
const form = reactive({ id: null, name: '', phone: '', gender: 0, birthday: '', status: 1 })

const healthVisible = ref(false)
const healthList = ref([])
const healthMember = ref({})
const healthForm = reactive({ id: null, memberId: null, height: null, weight: null, bloodType: '', allergy: '', chronicDisease: '', medicationHistory: '', note: '', recordDate: '' })

async function load() {
  loading.value = true
  try {
    const res = await pageMember(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function openAdd() {
  Object.assign(form, { id: null, name: '', phone: '', gender: 0, birthday: '', status: 1 })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.name) {
    ElMessage.warning('请输入会员姓名')
    return
  }
  if (form.id) {
    await updateMember(form)
  } else {
    await addMember(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

function del(row) {
  ElMessageBox.confirm(`确定删除会员「${row.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteMember(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

async function openPoints(row) {
  pointsLog.value = (await memberPointsLog(row.id)).data
  pointsVisible.value = true
}

function resetHealthForm() {
  Object.assign(healthForm, {
    id: null, memberId: healthMember.value.id, height: null, weight: null, bloodType: '',
    allergy: '', chronicDisease: '', medicationHistory: '', note: '', recordDate: ''
  })
}

async function openHealth(row) {
  healthMember.value = row
  healthVisible.value = true
  resetHealthForm()
  healthList.value = (await listHealth(row.id)).data || []
}

function editHealth(row) {
  Object.assign(healthForm, row)
}

async function saveHealth() {
  if (healthForm.id) {
    await updateHealth(healthForm)
  } else {
    await addHealth(healthForm)
  }
  ElMessage.success('保存成功')
  healthList.value = (await listHealth(healthMember.value.id)).data || []
  resetHealthForm()
}

function delHealth(row) {
  ElMessageBox.confirm('确定删除该条健康记录吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteHealth(row.id)
      ElMessage.success('删除成功')
      healthList.value = (await listHealth(healthMember.value.id)).data || []
    })
    .catch(() => {})
}

onMounted(load)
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
.health-head {
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}
</style>
