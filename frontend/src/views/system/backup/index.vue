<template>
  <div>
    <el-card>
      <div class="tip">
        <el-alert type="info" :closable="false" show-icon
          title="备份将导出全部业务表数据为 JSON 文件；恢复会用备份文件覆盖当前数据，请谨慎操作。" />
      </div>
      <div class="actions">
        <el-button type="primary" size="large" :loading="exporting" @click="doExport">导出备份</el-button>
        <el-upload :auto-upload="false" :show-file-list="false" accept=".json" :on-change="onFileChange">
          <el-button type="warning" size="large" :loading="importing">选择备份文件并恢复</el-button>
        </el-upload>
      </div>
      <div class="hint">
        <p>· 导出的文件名形如：pharmacy-backup-时间戳.json</p>
        <p>· 恢复前建议先导出一份当前数据作为保险</p>
        <p>· 恢复过程中请不要关闭页面</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { exportBackup, importBackup } from '@/api/backup'

const exporting = ref(false)
const importing = ref(false)

async function doExport() {
  exporting.value = true
  try {
    const res = await exportBackup()
    const blob = new Blob([res.data], { type: 'application/json;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `pharmacy-backup-${Date.now()}.json`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    ElMessage.success('备份导出成功')
  } finally {
    exporting.value = false
  }
}

async function onFileChange(uploadFile) {
  const raw = uploadFile.raw
  if (!raw) return
  const text = await raw.text()
  try {
    ElMessageBox.confirm('恢复将覆盖当前全部数据，确定继续吗？', '危险操作', { type: 'warning' })
      .then(async () => {
        importing.value = true
        try {
          await importBackup(text)
          ElMessage.success('数据恢复成功')
        } finally {
          importing.value = false
        }
      })
      .catch(() => {})
  } catch (e) {
    ElMessage.error('读取备份文件失败')
  }
}
</script>

<style scoped>
.tip { margin-bottom: 20px; }
.actions { display: flex; gap: 16px; align-items: center; }
.hint { margin-top: 24px; color: #909399; font-size: 13px; line-height: 1.9; }
</style>
