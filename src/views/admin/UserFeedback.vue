<template>
  <div class="user-feedback">
    <el-row :gutter="20" style="height: calc(100vh - 160px);">
      <el-col :span="8">
        <el-card style="height: 100%;">
          <template #header>
            <div class="card-header">
              <span>反馈用户列表</span>
              <el-button type="primary" size="small" @click="fetchFeedbackUsers">
                <el-icon><Refresh /></el-icon> 刷新
              </el-button>
            </div>
          </template>
          <div class="user-list" v-loading="loading">
            <div
              v-for="user in feedbackUsers"
              :key="user.userId"
              class="user-item"
              :class="{ active: currentUser?.userId === user.userId }"
              @click="selectUser(user)"
            >
              <el-avatar :size="40" :src="user.avatar">
                {{ user.userName?.charAt(0) }}
              </el-avatar>
              <div class="user-info">
                <div class="user-name">{{ user.userName }}</div>
                <div class="user-last-msg">{{ user.lastMessage }}</div>
              </div>
              <el-badge v-if="user.unreadCount > 0" :value="user.unreadCount" :max="99" />
            </div>
            <el-empty v-if="feedbackUsers.length === 0" description="暂无用户反馈" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card style="height: 100%;">
          <div v-if="currentUser" class="chat-area">
            <div class="chat-header">
              <div class="header-left">
                <el-avatar :size="36" :src="currentUser.avatar">
                  {{ currentUser.userName?.charAt(0) }}
                </el-avatar>
                <span class="chat-title">{{ currentUser.userName }}</span>
              </div>
              <el-popconfirm
                title="确定清空与该用户的所有聊天记录？"
                @confirm="handleClearHistory"
              >
                <template #reference>
                  <el-button type="danger" size="small" :icon="Delete">清空记录</el-button>
                </template>
              </el-popconfirm>
            </div>
            <div class="chat-messages" ref="messageListRef">
              <template v-for="msg in chatMessages" :key="msg.id">
                <div
                  v-if="msg.isMine"
                  class="message-item mine"
                  @contextmenu.prevent="showContextMenu($event, msg)"
                >
                  <div class="message-content mine-content">
                    <div class="message-bubble mine-bubble">
                      <div class="message-text">{{ msg.content }}</div>
                      <div class="message-status">
                        <span class="read-status">
                          {{ msg.isRead === 1 ? '已读' : '未读' }}
                        </span>
                        <span class="msg-time">{{ formatMessageTime(msg.sendTime) }}</span>
                      </div>
                    </div>
                  </div>
                  <el-avatar :size="36" icon="User" class="mine-avatar" />
                </div>
                <div
                  v-else
                  class="message-item other"
                >
                  <el-avatar :size="36" :src="msg.senderAvatar">
                    {{ msg.senderName?.charAt(0) }}
                  </el-avatar>
                  <div class="message-content">
                    <div class="message-bubble">
                      <div class="message-text">{{ msg.content }}</div>
                    </div>
                  </div>
                </div>
              </template>
              <el-empty v-if="chatMessages.length === 0" description="暂无消息" />
            </div>
            <div class="chat-input">
              <el-input
                v-model="replyInput"
                type="textarea"
                :rows="3"
                placeholder="输入回复内容..."
                @keydown.enter.exact.prevent="sendReply"
              />
              <el-button type="primary" :loading="sending" @click="sendReply" style="margin-top: 8px;">
                发送
              </el-button>
            </div>
          </div>
          <el-empty v-else description="选择一个用户查看对话" style="height: 100%; display: flex; align-items: center;" />
        </el-card>
      </el-col>
    </el-row>

    <div v-if="contextMenuVisible" class="context-menu" :style="{ left: contextMenuX + 'px', top: contextMenuY + 'px' }">
      <div class="context-menu-item" @click="handleRecallMessage">
        <el-icon><Delete /></el-icon> 撤回消息
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { messageApi } from '@/api/message'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Refresh, Delete } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loading = ref(false)
const sending = ref(false)
const feedbackUsers = ref([])
const currentUser = ref(null)
const chatMessages = ref([])
const replyInput = ref('')
const messageListRef = ref(null)

const contextMenuVisible = ref(false)
const contextMenuX = ref(0)
const contextMenuY = ref(0)
const selectedMessage = ref(null)

const formatMessageTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}

const fetchFeedbackUsers = async () => {
  loading.value = true
  try {
    const res = await messageApi.getMyMessages({ page: 1, size: 200 })

    let messages = []
    if (Array.isArray(res)) {
      messages = res
    } else if (res && Array.isArray(res.list)) {
      messages = res.list
    } else if (res && Array.isArray(res.records)) {
      messages = res.records
    } else if (res && Array.isArray(res.data)) {
      messages = res.data
    }

    const userMap = new Map()
    const adminId = userStore.userInfo?.id

    messages.forEach(msg => {
      if (!adminId) return

      const isMine = msg.senderId === adminId
      const otherUserId = isMine ? msg.receiverId : msg.senderId
      const otherUserName = isMine ? (msg.receiverName || '未知用户') : (msg.senderName || '未知用户')
      const otherAvatar = isMine ? msg.receiverAvatar : msg.senderAvatar

      if (!userMap.has(otherUserId)) {
        userMap.set(otherUserId, {
          userId: otherUserId,
          userName: otherUserName,
          avatar: otherAvatar,
          lastMessage: isMine ? `我: ${msg.content}` : msg.content,
          lastMessageTime: msg.sendTime,
          unreadCount: 0
        })
      } else {
        const user = userMap.get(otherUserId)
        if (new Date(msg.sendTime) > new Date(user.lastMessageTime)) {
          user.lastMessage = isMine ? `我: ${msg.content}` : msg.content
          user.lastMessageTime = msg.sendTime
        }
      }

      if (!isMine && msg.isRead === 0) {
        const user = userMap.get(otherUserId)
        user.unreadCount = (user.unreadCount || 0) + 1
      }
    })

    feedbackUsers.value = Array.from(userMap.values()).sort((a, b) =>
      new Date(b.lastMessageTime) - new Date(a.lastMessageTime)
    )
  } catch (error) {
    console.error('获取反馈用户失败:', error)
  } finally {
    loading.value = false
  }
}

const selectUser = async (user) => {
  currentUser.value = user
  try {
    const res = await messageApi.getConversation(user.userId, { page: 1, size: 100 })
    let msgs = []
    if (Array.isArray(res)) msgs = res
    else if (res && Array.isArray(res.list)) msgs = res.list
    else if (res && Array.isArray(res.records)) msgs = res.records
    else if (res && Array.isArray(res.data)) msgs = res.data

    chatMessages.value = msgs.map(msg => ({
      ...msg,
      isMine: msg.senderId === userStore.userInfo?.id
    }))

    await messageApi.markAllAsRead()
    user.unreadCount = 0

    nextTick(() => {
      if (messageListRef.value) {
        messageListRef.value.scrollTop = messageListRef.value.scrollHeight
      }
    })
  } catch (error) {
    console.error('获取对话失败:', error)
  }
}

const sendReply = async () => {
  if (!replyInput.value.trim() || !currentUser.value) return

  sending.value = true
  try {
    await messageApi.send({
      receiverId: currentUser.value.userId,
      content: replyInput.value.trim()
    })

    replyInput.value = ''
    await selectUser(currentUser.value)
    await fetchFeedbackUsers()
    ElMessage.success('回复成功')
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const showContextMenu = (event, msg) => {
  if (!msg.isMine) return

  contextMenuVisible.value = true
  contextMenuX.value = event.clientX
  contextMenuY.value = event.clientY
  selectedMessage.value = msg
}

const handleRecallMessage = async () => {
  if (!selectedMessage.value) return

  try {
    await messageApi.recallMessage(selectedMessage.value.id)
    chatMessages.value = chatMessages.value.filter(m => m.id !== selectedMessage.value.id)
    await fetchFeedbackUsers()
    ElMessage.success('消息已撤回')
  } catch (error) {
    ElMessage.error(error.message || '撤回失败')
  } finally {
    contextMenuVisible.value = false
    selectedMessage.value = null
  }
}

const handleClearHistory = async () => {
  if (!currentUser.value) return

  try {
    await messageApi.clearChatHistory(currentUser.value.userId)
    chatMessages.value = []
    await fetchFeedbackUsers()
    ElMessage.success('聊天记录已清空')
  } catch (error) {
    ElMessage.error('清空失败')
  }
}

const handleClickOutside = () => {
  contextMenuVisible.value = false
}

onMounted(() => {
  fetchFeedbackUsers()
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.user-feedback {
  padding: 20px;
  position: relative;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-list {
  overflow-y: auto;
  max-height: calc(100vh - 260px);
}

.user-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  cursor: pointer;
  border-radius: 8px;
  margin-bottom: 8px;
  transition: background 0.2s;
}

.user-item:hover {
  background: #f5f7fa;
}

.user-item.active {
  background: #e6f7ff;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.user-name {
  font-weight: 500;
  margin-bottom: 4px;
}

.user-last-msg {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-area {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
  margin-bottom: 16px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-title {
  font-weight: 500;
  font-size: 16px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
}

.message-item.mine {
  flex-direction: row;
  justify-content: flex-end;
}

.message-item.other {
  flex-direction: row;
}

.message-content {
  max-width: 60%;
}

.mine-content {
  order: 1;
}

.mine-avatar {
  order: 2;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 8px;
  background: #f0f0f0;
  line-height: 1.5;
}

.mine-bubble {
  background: #95ec69;
}

.message-status {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
  gap: 8px;
}

.read-status {
  font-size: 11px;
  color: #909399;
}

.msg-time {
  font-size: 11px;
  color: #909399;
}

.chat-input {
  border-top: 1px solid #eee;
  padding-top: 16px;
}

.context-menu {
  position: fixed;
  background: white;
  border: 1px solid #eee;
  border-radius: 6px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
  padding: 6px 0;
  z-index: 9999;
}

.context-menu-item {
  padding: 8px 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #333;
}

.context-menu-item:hover {
  background: #f5f7fa;
}
</style>
