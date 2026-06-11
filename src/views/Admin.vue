<template>
  <div class="admin-container">
    <!-- 侧边栏 -->
    <aside class="admin-sidebar" :class="{ 'is-collapsed': isSidebarCollapsed }">
      <div class="sidebar-header">
        <div class="logo">
          <el-icon :size="28"><Setting /></el-icon>
          <span v-if="!isSidebarCollapsed" class="logo-text">管理后台</span>
        </div>
        <el-button
          v-if="isMobile"
          class="sidebar-toggle"
          text
          :icon="isSidebarCollapsed ? Expand : Fold"
          @click="isSidebarCollapsed = !isSidebarCollapsed"
        />
      </div>
      
      <el-menu
        :default-active="activeTab"
        class="admin-menu"
        :collapse="isSidebarCollapsed"
        :collapse-transition="false"
        @select="handleMenuSelect"
      >
        <el-menu-item index="users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        <el-menu-item index="feedbacks">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>用户反馈</template>
          <el-badge v-if="feedbackUnreadCount > 0" :value="feedbackUnreadCount" :max="99" class="menu-badge" />
        </el-menu-item>
        <el-menu-item index="announcements">
          <el-icon><Bell /></el-icon>
          <template #title>公告管理</template>
        </el-menu-item>
        <el-menu-item index="logs">
          <el-icon><Document /></el-icon>
          <template #title>日志查看</template>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <el-button text :icon="Back" @click="goBack">
          {{ isSidebarCollapsed ? '' : '返回前台' }}
        </el-button>
      </div>
    </aside>

    <!-- 遮罩层（移动端） -->
    <div
      v-if="isMobile && !isSidebarCollapsed"
      class="sidebar-overlay"
      @click="isSidebarCollapsed = true"
    />

    <!-- 主内容区 -->
    <main class="admin-main">
      <!-- 顶部导航 -->
      <header class="admin-header">
        <div class="header-left">
          <el-button
            v-if="isMobile"
            text
            :icon="isSidebarCollapsed ? Expand : Fold"
            @click="isSidebarCollapsed = !isSidebarCollapsed"
          />
          <h2 class="page-title">{{ pageTitle }}</h2>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleUserCommand">
            <span class="user-info">
              <el-avatar :size="32" :icon="UserFilled" />
              <span class="user-name">管理员</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区 -->
      <div class="admin-content">
        <!-- 用户管理 -->
        <div v-show="activeTab === 'users'" class="tab-panel">
          <!-- 搜索栏 -->
          <div class="toolbar">
            <el-input
              v-model="userSearchForm.keyword"
              placeholder="搜索昵称/手机号"
              :prefix-icon="Search"
              clearable
              style="width: 240px"
              @keyup.enter="fetchUserList"
            />
            <el-select
              v-model="userSearchForm.status"
              placeholder="全部状态"
              clearable
              style="width: 120px"
              @change="fetchUserList"
            >
              <el-option label="正常" value="active" />
              <el-option label="禁用" value="disabled" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="fetchUserList">搜索</el-button>
            <el-button :icon="Refresh" @click="resetUserSearch">重置</el-button>
          </div>

          <!-- 用户表格 -->
          <el-table :data="userList" v-loading="userLoading" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="nickname" label="昵称" min-width="120" />
            <el-table-column prop="phone" label="手机号" min-width="120" />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="row.role === 'admin' ? 'danger' : ''">
                  {{ row.role === 'admin' ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'active' ? 'success' : 'info'">
                  {{ row.status === 'active' ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间" min-width="160" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button
                  link
                  type="primary"
                  size="small"
                  @click="handleToggleStatus(row)"
                >
                  {{ row.status === 'active' ? '禁用' : '启用' }}
                </el-button>
                <el-button
                  link
                  type="warning"
                  size="small"
                  @click="handleResetPassword(row)"
                >
                  重置密码
                </el-button>
                <el-button
                  link
                  type="danger"
                  size="small"
                  @click="handleDeleteUser(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="userPagination.page"
              v-model:page-size="userPagination.size"
              :page-sizes="[10, 20, 50]"
              :total="userPagination.total"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchUserList"
              @current-change="fetchUserList"
            />
          </div>
        </div>

        <!-- 用户反馈 -->
        <div v-show="activeTab === 'feedbacks'" class="tab-panel">
          <div class="feedback-container">
            <div class="feedback-list-wrapper">
              <h3 class="section-title">反馈列表</h3>
              <div class="feedback-list" v-loading="feedbackLoading">
                <div
                  v-for="feedback in feedbackList"
                  :key="feedback.userId"
                  class="feedback-item"
                  :class="{ active: currentFeedbackUser?.userId === feedback.userId }"
                  @click="selectFeedbackUser(feedback)"
                >
                  <div class="feedback-header">
                    <el-avatar :size="40" :src="feedback.avatar">
                      {{ feedback.userName?.charAt(0) }}
                    </el-avatar>
                    <div class="feedback-info">
                      <div class="feedback-user">{{ feedback.userName }}</div>
                      <div class="feedback-preview">{{ feedback.lastMessage }}</div>
                    </div>
                    <div class="feedback-meta">
                      <span class="feedback-time">{{ formatTime(feedback.lastMessageTime) }}</span>
                      <el-badge v-if="feedback.unreadCount > 0" :value="feedback.unreadCount" :max="99" />
                    </div>
                  </div>
                </div>
                <el-empty v-if="feedbackList.length === 0" description="暂无用户反馈" />
              </div>
            </div>

            <div class="feedback-detail-wrapper">
              <div v-if="currentFeedbackUser" class="feedback-detail">
                <div class="detail-header">
                  <el-avatar :size="36" :src="currentFeedbackUser.avatar">
                    {{ currentFeedbackUser.userName?.charAt(0) }}
                  </el-avatar>
                  <div class="detail-info">
                    <div class="detail-user">{{ currentFeedbackUser.userName }}</div>
                    <div class="detail-hint">与用户对话</div>
                  </div>
                </div>

                <div class="detail-messages" ref="feedbackMessageListRef">
                  <div
                    v-for="msg in feedbackMessages"
                    :key="msg.id"
                    class="message-item"
                    :class="msg.isMine ? 'mine' : 'other'"
                  >
                    <el-avatar v-if="!msg.isMine" :size="36" :src="msg.senderAvatar">
                      {{ msg.senderName?.charAt(0) }}
                    </el-avatar>
                    <div class="message-content">
                      <div class="message-bubble">
                        <div class="message-text">{{ msg.content }}</div>
                      </div>
                      <div class="message-time">{{ formatMessageTime(msg.sendTime) }}</div>
                    </div>
                    <el-avatar v-if="msg.isMine" :size="36" icon="UserFilled" />
                  </div>
                  <el-empty v-if="feedbackMessages.length === 0" description="暂无消息" />
                </div>

                <div class="detail-input">
                  <el-input
                    v-model="replyInput"
                    type="textarea"
                    :rows="3"
                    placeholder="回复用户..."
                    @keydown.enter.exact.prevent="sendReply"
                  />
                  <div class="input-actions">
                    <span class="tip-text">按 Enter 发送</span>
                    <el-button
                      type="primary"
                      :loading="replying"
                      :disabled="!replyInput.trim()"
                      @click="sendReply"
                    >
                      发送
                    </el-button>
                  </div>
                </div>
              </div>
              <div v-else class="empty-detail">
                <el-empty description="选择一个用户查看反馈" />
              </div>
            </div>
          </div>
        </div>

        <!-- 公告管理 -->
        <div v-show="activeTab === 'announcements'" class="tab-panel">
          <!-- 发布公告表单 -->
          <div class="announcement-form card">
            <h3 class="section-title">发布公告</h3>
            <el-form :model="announcementForm" label-width="80px">
              <el-form-item label="标题">
                <el-input
                  v-model="announcementForm.title"
                  placeholder="请输入公告标题"
                  maxlength="100"
                  show-word-limit
                />
              </el-form-item>
              <el-form-item label="类型">
                <el-radio-group v-model="announcementForm.type">
                  <el-radio label="system">系统公告</el-radio>
                  <el-radio label="activity">活动通知</el-radio>
                  <el-radio label="maintenance">维护通知</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="内容">
                <el-input
                  v-model="announcementForm.content"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入公告内容"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handlePublishAnnouncement">发布</el-button>
                <el-button @click="resetAnnouncementForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 公告列表 -->
          <div class="announcement-list">
            <h3 class="section-title">公告列表</h3>
            <el-timeline>
              <el-timeline-item
                v-for="item in announcementList"
                :key="item.id"
                :type="item.type === 'system' ? 'primary' : item.type === 'activity' ? 'success' : 'warning'"
                :timestamp="item.createTime"
              >
                <el-card class="announcement-card">
                  <template #header>
                    <div class="announcement-header">
                      <span class="announcement-title">{{ item.title }}</span>
                      <el-tag size="small" :type="getAnnouncementType(item.type)">
                        {{ getAnnouncementTypeText(item.type) }}
                      </el-tag>
                    </div>
                  </template>
                  <p class="announcement-content">{{ item.content }}</p>
                  <div class="announcement-footer">
                    <span class="announcement-author">发布人：{{ item.author }}</span>
                    <el-button link type="danger" size="small" @click="handleDeleteAnnouncement(item)">
                      删除
                    </el-button>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>

        <!-- 日志查看 -->
        <div v-show="activeTab === 'logs'" class="tab-panel">
          <!-- 筛选栏 -->
          <div class="toolbar">
            <el-select
              v-model="logSearchForm.userId"
              placeholder="选择用户"
              clearable
              filterable
              style="width: 180px"
              @change="fetchLogList"
            >
              <el-option
                v-for="user in userOptions"
                :key="user.id"
                :label="user.nickname"
                :value="user.id"
              />
            </el-select>
            <el-select
              v-model="logSearchForm.operationType"
              placeholder="操作类型"
              clearable
              style="width: 140px"
              @change="fetchLogList"
            >
              <el-option label="登录" value="login" />
              <el-option label="新增" value="create" />
              <el-option label="修改" value="update" />
              <el-option label="删除" value="delete" />
              <el-option label="导出" value="export" />
            </el-select>
            <el-date-picker
              v-model="logSearchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              @change="fetchLogList"
            />
            <el-button :icon="Refresh" @click="resetLogSearch">重置</el-button>
          </div>

          <!-- 日志表格 -->
          <el-table :data="logList" v-loading="logLoading" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="userName" label="用户" min-width="120" />
            <el-table-column prop="operationType" label="操作类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getLogType(row.operationType)">
                  {{ getLogTypeText(row.operationType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operationDesc" label="操作描述" min-width="200" show-overflow-tooltip />
            <el-table-column prop="ip" label="IP地址" width="140" />
            <el-table-column prop="createTime" label="操作时间" min-width="160" />
          </el-table>

          <!-- 分页 -->
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="logPagination.page"
              v-model:page-size="logPagination.size"
              :page-sizes="[10, 20, 50, 100]"
              :total="logPagination.total"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchLogList"
              @current-change="fetchLogList"
            />
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useNoticeStore } from '@/stores/notice'
import { messageApi } from '@/api/message'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, Bell, Document, HomeFilled, ArrowDown, ChatDotRound,
  Menu, Close, Back, Search, Refresh,
  UserFilled, Setting, SwitchButton, Expand, Fold
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 侧边栏状态
const isSidebarCollapsed = ref(false)
const isMobile = ref(false)

// 当前激活的标签
const activeTab = ref('users')

// 页面标题
const pageTitle = computed(() => {
  const titles = {
    users: '用户管理',
    feedbacks: '用户反馈',
    announcements: '公告管理',
    logs: '日志查看'
  }
  return titles[activeTab.value]
})

// 用户管理
const userLoading = ref(false)
const userSearchForm = ref({
  keyword: '',
  status: ''
})
const userPagination = ref({
  page: 1,
  size: 10,
  total: 0
})
const userList = ref([])

// 用户反馈
const feedbackLoading = ref(false)
const feedbackList = ref([])
const currentFeedbackUser = ref(null)
const feedbackMessages = ref([])
const replyInput = ref('')
const replying = ref(false)
const feedbackMessageListRef = ref(null)

const feedbackUnreadCount = computed(() => {
  return feedbackList.value.reduce((sum, f) => sum + (f.unreadCount || 0), 0)
})

// 公告管理
const announcementForm = ref({
  title: '',
  type: 'system',
  content: ''
})
const announcementList = ref([])

// 日志查看
const logLoading = ref(false)
const logSearchForm = ref({
  userId: null,
  operationType: '',
  dateRange: []
})
const logPagination = ref({
  page: 1,
  size: 20,
  total: 0
})
const logList = ref([])
const userOptions = ref([])

// 检测移动端
const checkMobile = () => {
  isMobile.value = window.innerWidth <= 768
  if (isMobile.value) {
    isSidebarCollapsed.value = true
  }
}

// 菜单选择
const handleMenuSelect = (index) => {
  activeTab.value = index
  if (isMobile.value) {
    isSidebarCollapsed.value = true
  }
}

// 返回前台
const goBack = () => {
  router.push('/dashboard')
}

// 用户下拉菜单
const handleUserCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    window.location.href = '/login'
    return
  }

  switch (command) {
    case 'profile':
      ElMessage.info('个人中心功能开发中')
      break
    case 'settings':
      ElMessage.info('系统设置功能开发中')
      break
  }
}

// 获取用户反馈列表
const fetchFeedbackList = async () => {
  feedbackLoading.value = true
  try {
    const data = await messageApi.getMyMessages({ page: 1, size: 100 })
    const messages = data.list || data.records || []

    const feedbackMap = new Map()
    messages.forEach(msg => {
      if (msg.receiverId !== 1 && msg.senderId !== 1) return

      const isAdmin = msg.senderId === 1
      const otherUserId = isAdmin ? msg.receiverId : msg.senderId
      const otherUserName = isAdmin ? (msg.receiverName || '未知用户') : (msg.senderName || '未知用户')
      const otherAvatar = isAdmin ? msg.receiverAvatar : msg.senderAvatar

      if (!feedbackMap.has(otherUserId)) {
        feedbackMap.set(otherUserId, {
          userId: otherUserId,
          userName: otherUserName,
          avatar: otherAvatar,
          lastMessage: msg.content,
          lastMessageTime: msg.sendTime,
          unreadCount: 0
        })
      } else {
        const feedback = feedbackMap.get(otherUserId)
        if (new Date(msg.sendTime) > new Date(feedback.lastMessageTime)) {
          feedback.lastMessage = msg.content
          feedback.lastMessageTime = msg.sendTime
        }
      }

      if (!isAdmin && msg.isRead === 0) {
        const feedback = feedbackMap.get(otherUserId)
        feedback.unreadCount = (feedback.unreadCount || 0) + 1
      }
    })

    feedbackList.value = Array.from(feedbackMap.values()).sort((a, b) =>
      new Date(b.lastMessageTime) - new Date(a.lastMessageTime)
    )
  } catch (error) {
    console.error('获取反馈列表失败:', error)
  } finally {
    feedbackLoading.value = false
  }
}

// 选择反馈用户
const selectFeedbackUser = async (user) => {
  currentFeedbackUser.value = user
  await fetchFeedbackMessages(user.userId)
  await markFeedbackAsRead(user.userId)
}

// 获取反馈消息
const fetchFeedbackMessages = async (userId) => {
  try {
    const data = await messageApi.getConversation(userId, { page: 1, size: 100 })
    const messages = data.list || data.records || []
    feedbackMessages.value = messages.map(msg => ({
      ...msg,
      isMine: msg.senderId === 1
    })).reverse()

    nextTick(() => {
      scrollToFeedbackBottom()
    })
  } catch (error) {
    console.error('获取反馈消息失败:', error)
  }
}

// 标记已读
const markFeedbackAsRead = async (userId) => {
  try {
    await messageApi.markAllAsRead()
    const feedback = feedbackList.value.find(f => f.userId === userId)
    if (feedback) {
      feedback.unreadCount = 0
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

// 发送回复
const sendReply = async () => {
  if (!replyInput.value.trim() || !currentFeedbackUser.value) return

  replying.value = true
  try {
    await messageApi.send({
      receiverId: currentFeedbackUser.value.userId,
      saleItemId: null,
      content: replyInput.value.trim()
    })

    replyInput.value = ''
    await fetchFeedbackMessages(currentFeedbackUser.value.userId)
    await fetchFeedbackList()
    ElMessage.success('回复成功')
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    replying.value = false
  }
}

// 滚动到底部
const scrollToFeedbackBottom = () => {
  if (feedbackMessageListRef.value) {
    feedbackMessageListRef.value.scrollTop = feedbackMessageListRef.value.scrollHeight
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  return `${date.getMonth() + 1}-${date.getDate()}`
}

const formatMessageTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

// 获取用户列表
const fetchUserList = async () => {
  userLoading.value = true
  try {
    userList.value = [
      {
        id: 1,
        nickname: '张三',
        phone: '13800138000',
        role: 'user',
        status: 'active',
        createTime: '2024-01-15 10:30:00'
      },
      {
        id: 2,
        nickname: '李四',
        phone: '13900139000',
        role: 'admin',
        status: 'active',
        createTime: '2024-01-10 14:20:00'
      },
      {
        id: 3,
        nickname: '王五',
        phone: '13700137000',
        role: 'user',
        status: 'disabled',
        createTime: '2024-01-05 09:15:00'
      }
    ]
    userPagination.value.total = 3
  } finally {
    userLoading.value = false
  }
}

const resetUserSearch = () => {
  userSearchForm.value = {
    keyword: '',
    status: ''
  }
  userPagination.value.page = 1
  fetchUserList()
}

const handleToggleStatus = (row) => {
  const action = row.status === 'active' ? '禁用' : '启用'
  ElMessageBox.confirm(
    `确定要${action}用户 "${row.nickname}" 吗？`,
    '确认',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    row.status = row.status === 'active' ? 'disabled' : 'active'
    ElMessage.success(`${action}成功`)
  }).catch(() => {})
}

const handleResetPassword = (row) => {
  ElMessageBox.confirm(
    `确定要重置用户 "${row.nickname}" 的密码吗？`,
    '重置密码',
    {
      confirmButtonText: '确认重置',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.success('密码重置成功，新密码已发送至用户手机')
  }).catch(() => {})
}

const handleDeleteUser = (row) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.nickname}" 吗？此操作不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(() => {
    ElMessage.success('删除成功')
    fetchUserList()
  }).catch(() => {})
}

// 公告管理
const handlePublishAnnouncement = () => {
  if (!announcementForm.value.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!announcementForm.value.content.trim()) {
    ElMessage.warning('请输入公告内容')
    return
  }

  const newAnnouncement = {
    id: Date.now(),
    ...announcementForm.value,
    author: '管理员',
    createTime: new Date().toLocaleString('zh-CN')
  }
  announcementList.value.unshift(newAnnouncement)
  ElMessage.success('发布成功')
  resetAnnouncementForm()
}

const resetAnnouncementForm = () => {
  announcementForm.value = {
    title: '',
    type: 'system',
    content: ''
  }
}

const getAnnouncementType = (type) => {
  const types = {
    system: 'primary',
    activity: 'success',
    maintenance: 'warning'
  }
  return types[type] || 'info'
}

const getAnnouncementTypeText = (type) => {
  const texts = {
    system: '系统公告',
    activity: '活动通知',
    maintenance: '维护通知'
  }
  return texts[type] || type
}

const handleDeleteAnnouncement = (item) => {
  ElMessageBox.confirm(
    '确定要删除这条公告吗？',
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const index = announcementList.value.findIndex(a => a.id === item.id)
    if (index > -1) {
      announcementList.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

// 日志查看
const fetchLogList = async () => {
  logLoading.value = true
  try {
    logList.value = [
      {
        id: 1,
        userName: '张三',
        operationType: 'login',
        operationDesc: '用户登录',
        ip: '192.168.1.100',
        createTime: '2024-03-20 14:30:00'
      },
      {
        id: 2,
        userName: '李四',
        operationType: 'create',
        operationDesc: '新增物品：纯牛奶',
        ip: '192.168.1.101',
        createTime: '2024-03-20 14:25:00'
      },
      {
        id: 3,
        userName: '张三',
        operationType: 'update',
        operationDesc: '修改物品信息：鸡蛋',
        ip: '192.168.1.100',
        createTime: '2024-03-20 14:20:00'
      },
      {
        id: 4,
        userName: '王五',
        operationType: 'delete',
        operationDesc: '删除物品：过期面包',
        ip: '192.168.1.102',
        createTime: '2024-03-20 14:15:00'
      },
      {
        id: 5,
        userName: '李四',
        operationType: 'export',
        operationDesc: '导出库存清单',
        ip: '192.168.1.101',
        createTime: '2024-03-20 14:10:00'
      }
    ]
    logPagination.value.total = 5
  } finally {
    logLoading.value = false
  }
}

const resetLogSearch = () => {
  logSearchForm.value = {
    userId: null,
    operationType: '',
    dateRange: []
  }
  logPagination.value.page = 1
  fetchLogList()
}

const getLogType = (type) => {
  const types = {
    login: 'info',
    create: 'success',
    update: 'warning',
    delete: 'danger',
    export: 'primary'
  }
  return types[type] || 'info'
}

const getLogTypeText = (type) => {
  const texts = {
    login: '登录',
    create: '新增',
    update: '修改',
    delete: '删除',
    export: '导出'
  }
  return texts[type] || type
}

// 定时刷新反馈
let feedbackRefreshTimer = null

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  fetchUserList()
  fetchLogList()
  fetchFeedbackList()

  // 模拟公告数据
  announcementList.value = [
    {
      id: 1,
      title: '系统维护通知',
      type: 'maintenance',
      content: '系统将于本周日凌晨2:00-4:00进行维护升级，期间部分功能可能无法使用，请提前做好准备。',
      author: '系统管理员',
      createTime: '2024-03-19 10:00:00'
    },
    {
      id: 2,
      title: '新功能上线',
      type: 'system',
      content: '效期提醒功能已正式上线，现在您可以设置提前提醒天数，系统将在物品到期前自动提醒您。',
      author: '产品团队',
      createTime: '2024-03-18 15:30:00'
    }
  ]

  // 模拟用户选项
  userOptions.value = [
    { id: 1, nickname: '张三' },
    { id: 2, nickname: '李四' },
    { id: 3, nickname: '王五' }
  ]

  // 每30秒刷新一次反馈列表
  feedbackRefreshTimer = setInterval(() => {
    fetchFeedbackList()
  }, 30000)
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
  if (feedbackRefreshTimer) {
    clearInterval(feedbackRefreshTimer)
  }
})
</script>

<style scoped>
.admin-container {
  display: flex;
  min-height: 100vh;
  background: var(--bg-secondary);
}

.menu-badge {
  margin-left: 8px;
}

/* 侧边栏 */
.admin-sidebar {
  width: 220px;
  background: var(--bg-card);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  transition: width 0.3s;
}

.admin-sidebar.is-collapsed {
  width: 64px;
}

.sidebar-header {
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-color);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--primary-color);
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.admin-menu {
  flex: 1;
  border-right: none;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--border-color);
}

/* 主内容区 */
.admin-main {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.3s;
}

.admin-sidebar.is-collapsed + .admin-main {
  margin-left: 64px;
}

/* 顶部导航 */
.admin-header {
  height: 64px;
  background: var(--bg-card);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 99;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--border-radius);
  transition: background 0.3s;
}

.user-info:hover {
  background: var(--bg-secondary);
}

.user-name {
  font-size: 14px;
  color: var(--text-primary);
}

/* 内容区 */
.admin-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.tab-panel {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 工具栏 */
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

/* 分页 */
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 用户反馈 */
.feedback-container {
  display: flex;
  height: calc(100vh - 200px);
  gap: 20px;
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.feedback-list-wrapper {
  width: 320px;
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
}

.feedback-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.feedback-item {
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 8px;
}

.feedback-item:hover {
  background: var(--bg-secondary);
}

.feedback-item.active {
  background: #e6f7ff;
}

.feedback-header {
  display: flex;
  gap: 12px;
  align-items: center;
}

.feedback-info {
  flex: 1;
  min-width: 0;
}

.feedback-user {
  font-weight: 500;
  font-size: 14px;
  margin-bottom: 4px;
}

.feedback-preview {
  font-size: 12px;
  color: var(--text-tertiary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.feedback-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.feedback-time {
  font-size: 11px;
  color: var(--text-tertiary);
}

.feedback-detail-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.feedback-detail {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.detail-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  gap: 12px;
  align-items: center;
  background: var(--bg-secondary);
}

.detail-info {
  flex: 1;
}

.detail-user {
  font-weight: 500;
  font-size: 16px;
}

.detail-hint {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-top: 2px;
}

.detail-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f5f5;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message-item.mine {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 60%;
}

.message-bubble {
  background: #fff;
  padding: 10px 14px;
  border-radius: 8px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.message-item.mine .message-bubble {
  background: #95ec69;
}

.message-text {
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.message-time {
  font-size: 11px;
  color: var(--text-tertiary);
  margin-top: 4px;
  text-align: right;
}

.detail-input {
  padding: 16px;
  border-top: 1px solid var(--border-color);
  background: var(--bg-card);
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.tip-text {
  font-size: 12px;
  color: var(--text-tertiary);
}

.empty-detail {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-secondary);
}

/* 公告 */
.announcement-form {
  margin-bottom: 24px;
  padding: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 16px 0;
  padding-left: 12px;
  border-left: 4px solid var(--primary-color);
}

.announcement-list {
  padding: 20px;
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
}

.announcement-card {
  margin-bottom: 12px;
}

.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.announcement-title {
  font-weight: 500;
  color: var(--text-primary);
}

.announcement-content {
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.announcement-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color);
}

.announcement-author {
  font-size: 13px;
  color: var(--text-tertiary);
}

/* 遮罩层 */
.sidebar-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 99;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .admin-sidebar {
    transform: translateX(-100%);
    width: 220px !important;
  }

  .admin-sidebar:not(.is-collapsed) {
    transform: translateX(0);
  }

  .admin-main {
    margin-left: 0 !important;
  }

  .admin-header {
    padding: 0 16px;
  }

  .admin-content {
    padding: 16px;
  }

  .toolbar {
    flex-direction: column;
  }

  .toolbar .el-input,
  .toolbar .el-select,
  .toolbar .el-date-picker {
    width: 100% !important;
  }

  .el-table {
    font-size: 13px;
  }

  .pagination-wrapper {
    justify-content: center;
  }

  .feedback-container {
    flex-direction: column;
    height: auto;
  }

  .feedback-list-wrapper {
    width: 100%;
    max-height: 300px;
    border-right: none;
    border-bottom: 1px solid var(--border-color);
  }

  .feedback-detail-wrapper {
    min-height: 400px;
  }
}
</style>
