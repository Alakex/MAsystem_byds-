<template>
  <div class="layout">
    <div class="sidebar">
      <div class="logo">💊 连锁药店运营管理系统</div>
      <el-scrollbar class="menu-scroll">
        <el-menu
          :default-active="route.path"
          router
          background-color="#001529"
          text-color="rgba(255,255,255,0.68)"
          active-text-color="#ffffff"
        >
          <sidebar-item v-for="menu in userStore.menus" :key="menu.id" :menu="menu" />
        </el-menu>
      </el-scrollbar>
    </div>

    <div class="main">
      <div class="header">
        <div class="title">{{ route.meta.title }}</div>
        <div class="right">
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              {{ userStore.userInfo.realName || userStore.userInfo.username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      <div class="content">
        <router-view />
      </div>
    </div>

    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form :model="pwdForm" label-width="80px">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, provide, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { changePassword } from '@/api/auth'
import { dashboardBadges } from '@/api/dashboard'
import SidebarItem from './components/SidebarItem.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const pwdVisible = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

// ==================== 菜单小红点 ====================
const menuBadges = ref({})
provide('menuBadges', menuBadges)
let badgeTimer = null

async function loadBadges() {
  try {
    const res = await dashboardBadges()
    menuBadges.value = res || {}
  } catch (e) {
    // 角标属于辅助信息, 取不到不影响使用
  }
}

onMounted(() => {
  loadBadges()
  badgeTimer = setInterval(loadBadges, 60000)
})

onBeforeUnmount(() => {
  if (badgeTimer) clearInterval(badgeTimer)
})

// 页面切换后待办可能已处理, 顺手刷新一次
watch(
  () => route.fullPath,
  () => loadBadges()
)

function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
      .then(() => {
        userStore.logout()
        router.push('/login')
      })
      .catch(() => {})
  } else if (command === 'password') {
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdVisible.value = true
  }
}

async function submitPassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请输入原密码和新密码')
    return
  }
  await changePassword(pwdForm)
  ElMessage.success('密码修改成功')
  pwdVisible.value = false
}
</script>

<style scoped>
.layout {
  display: flex;
  height: 100%;
}
.sidebar {
  width: 220px;
  background: #001529;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 56px;
  line-height: 56px;
  color: #fff;
  font-size: 15px;
  font-weight: bold;
  text-align: center;
  background: #002140;
  white-space: nowrap;
  overflow: hidden;
}
.menu-scroll {
  flex: 1;
}
.sidebar :deep(.el-menu) {
  border-right: none;
}
.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.header {
  height: 56px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.user-name {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  color: #303133;
}
.content {
  flex: 1;
  padding: 16px;
  overflow: auto;
}
</style>
