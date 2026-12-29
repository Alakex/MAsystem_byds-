<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openAdd">新增菜单</el-button>
        <el-button @click="load">刷新</el-button>
      </div>

      <el-table :data="treeData" border row-key="id" :tree-props="{ children: 'children' }" default-expand-all v-loading="loading">
        <el-table-column prop="menuName" label="菜单名称" min-width="160" />
        <el-table-column prop="icon" label="图标" width="90" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 'M'" type="warning">目录</el-tag>
            <el-tag v-else-if="row.menuType === 'C'" type="success">菜单</el-tag>
            <el-tag v-else>按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由地址" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="perms" label="权限标识" />
        <el-table-column prop="sort" label="排序" width="70" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="del(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑菜单' : '新增菜单'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="selectTreeData"
            :props="{ label: 'menuName', children: 'children' }"
            node-key="id"
            check-strictly
            default-expand-all
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" required>
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.menuType">
            <el-radio label="M">目录</el-radio>
            <el-radio label="C">菜单</el-radio>
            <el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由地址">
          <el-input v-model="form.path" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.perms" />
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
import { menuTree, addMenu, updateMenu, deleteMenu } from '@/api/menu'

const loading = ref(false)
const treeData = ref([])
const dialogVisible = ref(false)
const form = reactive({ id: null, parentId: 0, menuName: '', menuType: 'C', path: '', component: '', icon: '', perms: '', sort: 0 })

const selectTreeData = computed(() => [{ id: 0, menuName: '顶级菜单', children: treeData.value }])

async function load() {
  loading.value = true
  try {
    treeData.value = (await menuTree()).data
  } finally {
    loading.value = false
  }
}

function openAdd() {
  Object.assign(form, { id: null, parentId: 0, menuName: '', menuType: 'C', path: '', component: '', icon: '', perms: '', sort: 0 })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row, parentId: row.parentId || 0 })
  dialogVisible.value = true
}

async function submit() {
  if (!form.menuName) {
    ElMessage.warning('请输入菜单名称')
    return
  }
  const data = { ...form, parentId: form.parentId || 0 }
  if (data.id) {
    await updateMenu(data)
  } else {
    await addMenu(data)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

function del(row) {
  ElMessageBox.confirm(`确定删除菜单「${row.menuName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteMenu(row.id)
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
