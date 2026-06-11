<template>
  <nav class="mobile-tab-bar">
    <div 
      v-for="item in tabs" 
      :key="item.path"
      class="mobile-tab-bar__item"
      :class="{ active: isActive(item.path) }"
      @click="navigateTo(item.path)"
    >
      <el-icon class="mobile-tab-bar__icon">
        <component :is="item.icon" />
      </el-icon>
      <span class="mobile-tab-bar__label">{{ item.label }}</span>
    </div>
  </nav>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeFilled,
  Box,
  Bell,
  PieChart
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const tabs = [
  { path: '/dashboard', label: '首页', icon: HomeFilled },
  { path: '/items', label: '物品', icon: Box },
  { path: '/reminder/board', label: '提醒', icon: Bell },
  { path: '/statistics', label: '统计', icon: PieChart }
]

const isActive = (path) => {
  return route.path === path || route.path.startsWith(path + '/')
}

const navigateTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.mobile-tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: var(--bg-card);
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: space-around;
  padding: 6px 0;
  z-index: 100;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}

.mobile-tab-bar__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4px 16px;
  color: var(--text-tertiary);
  cursor: pointer;
  transition: color 0.3s ease;
}

.mobile-tab-bar__item.active {
  color: var(--primary-color);
}

.mobile-tab-bar__icon {
  font-size: 22px;
  margin-bottom: 2px;
}

.mobile-tab-bar__label {
  font-size: 11px;
}

@media (min-width: 769px) {
  .mobile-tab-bar {
    display: none;
  }
}
</style>
