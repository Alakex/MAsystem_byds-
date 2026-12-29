<template>
  <el-sub-menu v-if="hasChildren" :index="menu.path">
    <template #title>
      <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
      <span>{{ menu.menuName }}</span>
      <span v-if="total > 0" class="menu-badge">{{ total > 99 ? '99+' : total }}</span>
    </template>
    <sidebar-item v-for="child in menu.children" :key="child.id" :menu="child" />
  </el-sub-menu>
  <el-menu-item v-else :index="menu.path">
    <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
    <template #title>
      <span>{{ menu.menuName }}</span>
      <span v-if="self > 0" class="menu-badge">{{ self > 99 ? '99+' : self }}</span>
    </template>
  </el-menu-item>
</template>

<script setup>
import { computed, inject } from 'vue'

const props = defineProps({
  menu: {
    type: Object,
    required: true
  }
})

// 由 layout/index.vue provide 的角标数据（60 秒轮询刷新）
const badges = inject('menuBadges', null)

// 菜单路径 -> 角标数据字段，可多个累加
const BADGE_MAP = {
  '/stock/list': ['lowStock', 'expired'],
  '/warehouse/stock': ['lowStock', 'expired'],
  '/stock/check': ['checking'],
  '/stock/purchaseplan': ['plan'],
  '/delivery/order': ['receive'],
  '/delivery/transfer': ['receive'],
  '/finance/expense': ['expense']
}

const hasChildren = computed(() => !!(props.menu.children && props.menu.children.length))

function countOf(path) {
  const keys = BADGE_MAP[path]
  if (!keys || !badges) return 0
  const src = badges.value || {}
  return keys.reduce((sum, k) => sum + (Number(src[k]) || 0), 0)
}

const self = computed(() => countOf(props.menu.path))
const total = computed(() => (props.menu.children || []).reduce((s, c) => s + countOf(c.path), 0))
</script>

<style scoped>
.menu-badge {
  margin-left: 6px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 9px;
  background: #f56c6c;
  color: #fff;
  font-size: 11px;
  line-height: 18px;
  text-align: center;
  display: inline-block;
  box-sizing: border-box;
}
</style>
