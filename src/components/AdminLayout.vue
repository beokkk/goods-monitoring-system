<template>
  <div class="admin-layout">
    <el-container style="min-height: 100vh">
      <el-aside width="200px" class="sidebar">
        <div class="logo">
          <h3>管理后台</h3>
        </div>
        <el-menu
          router
          :default-active="$route.path"
          background-color="#001529"
          text-color="#fff"
          active-text-color="#409eff"
        >
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/feedbacks">
            <el-icon><ChatDotRound /></el-icon>
            <span>用户反馈</span>
          </el-menu-item>
          <el-menu-item index="/admin/announcements">
            <el-icon><Bell /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/logs">
            <el-icon><Document /></el-icon>
            <span>日志查看</span>
          </el-menu-item>
          <el-menu-item index="/admin/sale-audit">
            <el-icon><Check /></el-icon>
            <span>出售审核</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container class="admin-main-container">
        <el-header style="display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #eee;">
          <div class="header-left">
            <el-button
              :icon="ArrowLeft"
              text
              @click="goBack"
              class="back-btn"
            />
            <Breadcrumb />
          </div>
          <div class="user-info">
            <el-dropdown>
              <span class="el-dropdown-link">
                管理员 <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <el-main class="admin-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Breadcrumb from './Breadcrumb.vue'
import { User, ChatDotRound, Bell, Document, Check, ArrowDown, ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const goBack = () => {
  router.back()
}

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-btn {
  font-size: 20px;
  color: #666;
  transition: color 0.3s;
}

.back-btn:hover {
  color: #409eff;
}

.sidebar {
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 999;
  background-color: #001529;
  color: white;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #002140;
}

.logo h3 {
  color: white;
  margin: 0;
}

.el-menu {
  border-right: none;
}

.user-info {
  cursor: pointer;
}

.admin-main-container {
  margin-left: 200px;
}

.admin-main {
  background-color: #f0f2f5;
}
</style>
