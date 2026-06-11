<template>
  <header class="app-header">
    <div class="header-left">
      <el-button 
        v-if="showBack" 
        :icon="ArrowLeft" 
        text 
        @click="goBack"
        class="back-btn"
      />
      <h1 class="page-title">{{ title }}</h1>
    </div>
    <div class="header-right">
      <el-dropdown v-if="userStore.isLoggedIn" trigger="click">
        <div class="user-info">
          <el-avatar 
            :size="32" 
            :src="userStore.userInfo?.avatar"
            :icon="UserFilled"
            class="user-avatar"
          />
          <span class="user-name desktop-only">{{ userStore.userInfo?.nickname }}</span>
          <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item :icon="User">个人中心</el-dropdown-item>
            <el-dropdown-item :icon="Setting">设置</el-dropdown-item>
            <el-dropdown-item v-if="userStore.isAdmin" :icon="Management" @click="goToAdmin">
              管理员后台
            </el-dropdown-item>
            <el-dropdown-item divided :icon="SwitchButton" @click="handleLogout">
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import {
  ArrowLeft,
  UserFilled,
  ArrowDown,
  User,
  Setting,
  Management,
  SwitchButton
} from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'


const props = defineProps({
  title: {
    type: String,
    default: ''
  }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const showBack = computed(() => {
  return route.path !== '/dashboard' && route.path !== '/'
})

const goBack = () => {
  router.back()
}

const goToAdmin = () => {
  router.push('/admin')
}

const handleLogout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    userStore.logout()
    window.location.href = '/login'
  }).catch(() => {})
}


</script>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: var(--bg-card);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.back-btn {
  font-size: 20px;
  color: var(--text-primary);
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-info:hover {
  background: var(--bg-hover);
}

.user-avatar {
  background: var(--primary-color);
}

.user-name {
  font-size: 14px;
  color: var(--text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  font-size: 12px;
  color: var(--text-tertiary);
}

@media (max-width: 768px) {
  .app-header {
    padding: 10px 12px;
  }
  
  .page-title {
    font-size: 16px;
  }
}
</style>
