<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.kw" placeholder="药品名称/编码/条码" clearable style="width: 220px" @keyup.enter="load" />
        <el-select v-model="query.categoryId" placeholder="分类" clearable style="width: 160px">
          <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="在售" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="primary" style="float: right" @click="openAdd">新增药品</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="drugCode" label="药品编码" width="110" />
        <el-table-column prop="drugName" label="药品名称" min-width="140" />
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column prop="spec" label="规格" width="110" />
        <el-table-column prop="unit" label="单位" width="60" />
        <el-table-column prop="manufacturer" label="生产厂家" min-width="130" />
        <el-table-column prop="purchasePrice" label="进价" width="80" />
        <el-table-column prop="salePrice" label="售价" width="80" />
        <el-table-column prop="stockQuantity" label="库存" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在售' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="del(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pager" background layout="total, sizes, prev, pager, next"
        :total="total" :current-page="query.page" :page-size="query.size"
        :page-sizes="[10, 20, 50]" @current-change="load" @size-change="onSizeChange"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑药品' : '新增药品'" width="620px">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="药品编码" required>
              <el-input v-model="form.drugCode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药品名称" required>
              <el-input v-model="form.drugName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商">
              <el-select v-model="form.supplierId" style="width: 100%">
                <el-option v-for="s in suppliers" :key="s.id" :label="s.supplierName" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="form.spec" placeholder="如 0.3g*20粒" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="盒/瓶/支" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产厂家">
              <el-input v-model="form.manufacturer" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批准文号">
              <el-input v-model="form.approvalNumber" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="条形码">
              <el-input v-model="form.barcode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效期(月)">
              <el-input-number v-model="form.shelfLife" :min="1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="进价">
              <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="售价">
              <el-input-number v-model="form.salePrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">在售</el-radio>
                <el-radio :label="0">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="说明">
              <el-input v-model="form.description" type="textarea" />
            </el-form-item>
          </el-col>
        </el-row>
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
import { pageDrug, addDrug, updateDrug, deleteDrug } from '@/api/drug'
import { categoryTree } from '@/api/category'
import { listSupplier } from '@/api/supplier'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const categories = ref([])
const suppliers = ref([])
const dialogVisible = ref(false)
const query = reactive({ page: 1, size: 10, kw: '', categoryId: null, status: null })
const form = reactive({
  id: null, drugCode: '', drugName: '', categoryId: null, supplierId: null, spec: '', unit: '',
  manufacturer: '', approvalNumber: '', barcode: '', purchasePrice: 0, salePrice: 0,
  shelfLife: 24, status: 1, description: ''
})

async function load() {
  loading.value = true
  try {
    const res = await pageDrug(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.kw = ''
  query.categoryId = null
  query.status = null
  query.page = 1
  load()
}

function onSizeChange(size) {
  query.size = size
  load()
}

function openAdd() {
  Object.assign(form, {
    id: null, drugCode: '', drugName: '', categoryId: null, supplierId: null, spec: '', unit: '',
    manufacturer: '', approvalNumber: '', barcode: '', purchasePrice: 0, salePrice: 0,
    shelfLife: 24, status: 1, description: ''
  })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.drugCode || !form.drugName) {
    ElMessage.warning('请输入药品编码和名称')
    return
  }
  if (form.id) {
    await updateDrug(form)
  } else {
    await addDrug(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

function del(row) {
  ElMessageBox.confirm(`确定删除药品「${row.drugName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteDrug(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(async () => {
  categories.value = (await categoryTree()).data
  suppliers.value = (await listSupplier()).data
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
</style>
