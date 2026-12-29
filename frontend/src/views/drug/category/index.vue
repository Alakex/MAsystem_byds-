<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openAdd">新增分类</el-button>
        <el-button @click="load">刷新</el-button>
      </div>

      <el-table :data="treeData" border row-key="id" :tree-props="{ children: 'children' }" default-expand-all v-loading="loading">
        <el-table-column prop="categoryName" label="分类名称" min-width="180" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="del(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="上级分类">
          <el-tree-select
            v-model="form.parentId"
            :data="selectTreeData"
            :props="{ label: 'categoryName', children: 'children' }"
            node-key="id"
            check-strictly
            default-expand-all
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类名称" required>
          <el-input v-model="form.categoryName" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryTree, addCategory, updateCategory, deleteCategory } from '@/api/category'

const loading = ref(false)
const treeData = ref([])
const dialogVisible = ref(false)
const form = reactive({ id: null, parentId: 0, categoryName: '', description: '', sort: 0 })

const selectTreeData = computed(() => [{ id: 0, categoryName: '顶级分类', children: treeData.value }])

async function load() {
  loading.value = true
  try {
    treeData.value = (await categoryTree()).data
  } finally {
    loading.value = false
  }
}

function openAdd() {
  Object.assign(form, { id: null, parentId: 0, categoryName: '', description: '', sort: 0 })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row, parentId: row.parentId || 0 })
  dialogVisible.value = true
}

async function submit() {
  if (!form.categoryName) {
    ElMessage.warning('请输入分类名称')
    return
  }
  const data = { ...form, parentId: form.parentId || 0 }
  if (data.id) {
    await updateCategory(data)
  } else {
    await addCategory(data)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

function del(row) {
  ElMessageBox.confirm(`确定删除分类「${row.categoryName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteCategory(row.id)
      ElMessage.success('删除成功')
      load()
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
</style>
