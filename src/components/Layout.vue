<template>
  <el-container class="layout">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon :size="32"><Box /></el-icon>
        <span>库存管理系统</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :key="activeMenu"
        class="sidebar-menu"
        background-color="transparent"
        text-color="#fff"
        active-text-color="#4ECDC4"
        @select="handleMenuSelect"
      >
        <template v-if="!userStore.isAdmin">
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>个人仪表盘</span>
          </el-menu-item>

          <el-menu-item index="/items">
            <el-icon><Goods /></el-icon>
            <span>物品管理</span>
          </el-menu-item>

          <el-menu-item index="/reminder/board">
            <el-icon><Bell /></el-icon>
            <span>效期提醒</span>
            <el-badge v-if="noticeStore.unreadCount > 0" :value="noticeStore.unreadCount" class="menu-badge" />
          </el-menu-item>

          <el-menu-item index="/sale-market">
            <el-icon><ShoppingCart /></el-icon>
            <span>出售市场</span>
          </el-menu-item>

          <el-menu-item index="/messages">
            <el-icon><ChatDotRound /></el-icon>
            <span>我的消息</span>
            <el-badge v-if="unreadMessageCount > 0" :value="unreadMessageCount" class="menu-badge" />
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button
            :icon="ArrowLeft"
            text
            @click="goBack"
            class="back-btn"
          />
          <breadcrumb />
        </div>

        <div class="header-right">
          <el-dropdown trigger="click" @command="handleNoticeCommand">
            <el-badge :value="noticeStore.unreadCount" :hidden="noticeStore.unreadCount === 0">
              <el-icon :size="20" class="header-icon"><Bell /></el-icon>
            </el-badge>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="board">
                  <el-icon><List /></el-icon>
                  查看全部提醒
                </el-dropdown-item>
                <el-dropdown-item command="readAll" divided>
                  <el-icon><Check /></el-icon>
                  全部标记为已读
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-dropdown trigger="click" @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>
                  修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
    <el-form
      ref="passwordFormRef"
      :model="passwordForm"
      :rules="passwordRules"
      label-width="100px"
    >
      <el-form-item label="原密码" prop="oldPassword">
        <el-input v-model="passwordForm.oldPassword" type="password" show-password />
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="passwordForm.newPassword" type="password" show-password />
      </el-form-item>
      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="passwordDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Box, HomeFilled, Goods, Bell, TrendCharts, Setting, ArrowDown, User, Lock, SwitchButton, List, Check, ShoppingCart, ChatDotRound, Document, ArrowLeft } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useNoticeStore } from '@/stores/notice'
import { required, password, confirmPassword } from '@/utils/validators'
import Breadcrumb from './Breadcrumb.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const noticeStore = useNoticeStore()

const goBack = () => {
  router.back()
}

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/items')) return '/items'
  return path
})

const handleMenuSelect = (index) => {
  if (index !== route.path) {
    router.push(index)
  }
}

const unreadMessageCount = ref(0)

const fetchUnreadMessageCount = async () => {
  try {
    const { messageApi } = await import('@/api')
    unreadMessageCount.value = await messageApi.getUnreadCount()
  } catch (error) {
    console.error('获取未读消息数失败:', error)
  }
}

const handleNoticeCommand = async (command) => {
  if (command === 'board') {
    router.push('/reminder/board')
  } else if (command === 'readAll') {
    await noticeStore.markAllAsRead()
  }
}

const passwordDialogVisible = ref(false)
const passwordFormRef = ref(null)
const passwordLoading = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [required('请输入原密码')],
  newPassword: [required('请输入新密码'), password(6)],
  confirmPassword: [
    required('请确认新密码'),
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请确认新密码'))
        } else if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const handleUserCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'password') {
    passwordDialogVisible.value = true
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } else if (command === 'logout') {
    userStore.logout()
    window.location.href = '/login'
  }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      passwordLoading.value = true
      try {
        await userStore.changePassword({
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword
        })
        passwordDialogVisible.value = false
      } catch (error) {
        console.error('修改密码失败:', error)
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

onMounted(() => {
  noticeStore.fetchUnreadCount()
  fetchUnreadMessageCount()
  setInterval(() => {
    noticeStore.fetchUnreadCount()
    fetchUnreadMessageCount()
  }, 60000)
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.sidebar {
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 999;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  color: #fff;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-menu {
  border-right: none;
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(78, 205, 196, 0.1) !important;
}

.menu-badge {
  margin-left: 8px;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  z-index: 100;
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
  color: #4ECDC4;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  cursor: pointer;
  color: #666;
  transition: color 0.3s;
}

.header-icon:hover {
  color: #4ECDC4;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f5f5;
}

.username {
  font-size: 14px;
  color: #333;
}

.main {
  margin-left: 220px;
  background: #f5f7fa;
  padding: 20px;
}
</style>
