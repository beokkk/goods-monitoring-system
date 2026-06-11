<template>
  <div class="chat-container">
    <!-- 左侧联系人列表 -->
    <div class="contact-list">
      <div class="list-header">
        <h3>消息</h3>
        <el-badge :value="unreadCount + systemNoticeUnread" :hidden="unreadCount + systemNoticeUnread === 0" />
      </div>
      <div class="list-search">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索联系人"
          clearable
        />
      </div>
      <div class="list-content" v-loading="contactsLoading">
        <!-- 系统公告固定入口 -->
        <div
          class="contact-item system-notice"
          :class="{ active: currentChatUser?.userId === ADMIN_USER_ID }"
          @click="selectSystemNotice"
        >
          <el-avatar :size="48" icon="Bell" style="background: #409eff;" />
          <div class="contact-info">
            <div class="contact-header">
              <span class="contact-name">系统公告 & 建议反馈</span>
              <div class="contact-meta">
                <span class="contact-time">官方</span>
                <el-badge v-if="systemNoticeUnread > 0" :value="systemNoticeUnread" :max="99" class="unread-badge" />
              </div>
            </div>
            <div class="contact-preview">
              <span class="preview-text">{{ systemNoticeUnread > 0 ? `你有 ${systemNoticeUnread} 条未读消息` : '点击查看系统公告或向管理员提交建议' }}</span>
            </div>
          </div>
        </div>

        <div
          v-for="contact in filteredContacts"
          :key="contact.userId"
          class="contact-item"
          :class="{ active: currentChatUser?.userId === contact.userId }"
          @click="selectContact(contact)"
        >
          <el-avatar :size="48" :src="contact.avatar">
            {{ contact.userName?.charAt(0) }}
          </el-avatar>
          <div class="contact-info">
            <div class="contact-header">
              <span class="contact-name">{{ contact.userName }}</span>
              <span class="contact-time">{{ formatTime(contact.lastMessageTime) }}</span>
            </div>
            <div class="contact-preview">
              <span class="preview-text">{{ contact.lastMessage || '暂无消息' }}</span>
              <el-badge
                v-if="contact.unreadCount > 0"
                :value="contact.unreadCount"
                :max="99"
                class="unread-badge"
              />
            </div>
          </div>
        </div>
        <el-empty v-if="filteredContacts.length === 0 && !isSystemNotice" description="暂无其他消息" />
      </div>
    </div>

    <!-- 右侧聊天窗口 -->
    <div class="chat-window">
      <!-- 系统公告视图 -->
      <div v-if="isSystemNotice" class="chat-content">
        <div class="chat-header">
          <div class="header-left">
            <el-avatar :size="36" icon="Bell" style="background: #409eff;" />
            <div class="header-info">
              <div class="user-name">系统公告 & 建议反馈</div>
              <div class="user-status">普通用户可向管理员提交建议</div>
            </div>
          </div>
        </div>

        <div class="message-list" ref="messageListRef">
          <!-- 系统公告消息 -->
          <div
            v-for="announcement in announcements"
            :key="'ann-' + announcement.id"
            class="message-item other"
          >
            <el-avatar :size="40" icon="Bell" style="background: #409eff;" />
            <div class="message-content">
              <div class="message-bubble announcement-bubble">
                <div class="announcement-title">{{ announcement.title }}</div>
                <div class="message-text">{{ announcement.content }}</div>
                <div class="message-status">
                  <span class="message-time">{{ formatDate(announcement.publishTime || announcement.createTime) }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 建议反馈消息 -->
          <template v-if="feedbackMessages.length > 0">
            <div class="suggestions-divider">
              <el-divider>我的建议</el-divider>
            </div>

            <template v-for="msg in feedbackMessages" :key="'fb-' + msg.id">
              <div
                v-if="!msg.isMine"
                class="message-item other"
              >
                <el-avatar :size="40" icon="Bell" style="background: #409eff;" />
                <div class="message-content">
                  <div class="message-bubble">
                    <div class="message-text">{{ msg.content }}</div>
                    <div class="message-status">
                      <span class="message-time">{{ formatMessageTime(msg.sendTime) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div
                v-else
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
                      <span class="message-time">{{ formatMessageTime(msg.sendTime) }}</span>
                    </div>
                  </div>
                </div>
                <el-avatar :size="40" :src="userStore.userInfo?.avatar" class="mine-avatar">
                  {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
                </el-avatar>
              </div>
            </template>
          </template>

          <div v-if="announcements.length === 0 && feedbackMessages.length === 0" class="empty-hint">
            暂无消息
          </div>
        </div>

        <div class="input-area">
          <div class="input-wrapper">
            <el-input
              v-model="suggestionInput"
              type="textarea"
              :rows="3"
              placeholder="向管理员提交建议..."
              @keydown.enter.exact.prevent="sendSuggestion"
            />
          </div>
          <div class="input-actions">
            <span class="tip-text">按 Enter 发送</span>
            <el-button
              type="primary"
              :loading="sending"
              :disabled="!suggestionInput.trim()"
              @click="sendSuggestion"
            >
              发送
            </el-button>
          </div>
        </div>
      </div>

      <!-- 原有聊天窗口 -->
      <div v-else-if="currentChatUser" class="chat-content">
        <div class="chat-header">
          <div class="header-left">
            <el-avatar :size="36" :src="currentChatUser.avatar">
              {{ currentChatUser.userName?.charAt(0) }}
            </el-avatar>
            <div class="header-info">
              <div class="user-name">{{ currentChatUser.userName }}</div>
              <div class="user-status" v-if="currentChatUser.saleTitle">
                关联商品：{{ currentChatUser.saleTitle }}
              </div>
            </div>
          </div>
          <el-button
            type="danger"
            link
            size="small"
            @click="handleClearChat"
          >
            清空聊天记录
          </el-button>
        </div>

        <div class="message-list" ref="messageListRef">
          <template v-for="msg in chatMessages" :key="msg.id">
            <!-- 对方发的消息：头像在左，聊天框在右 -->
            <div
              v-if="!msg.isMine"
              class="message-item other"
            >
              <el-avatar :size="40" :src="msg.senderAvatar">
                {{ msg.senderName?.charAt(0) }}
              </el-avatar>
              <div class="message-content">
                <div class="message-bubble">
                  <div class="message-text">{{ msg.content }}</div>
                  <div v-if="msg.saleItemTitle" class="message-sale">
                    关联商品：{{ msg.saleItemTitle }}
                  </div>
                </div>
              </div>
            </div>
            <!-- 自己发的消息：聊天框在左，头像在右 -->
            <div
              v-else
              class="message-item mine"
              @contextmenu.prevent="showContextMenu($event, msg)"
            >
              <div class="message-content mine-content">
                <div class="message-bubble mine-bubble">
                  <div class="message-text">{{ msg.content }}</div>
                  <div v-if="msg.saleItemTitle" class="message-sale">
                    关联商品：{{ msg.saleItemTitle }}
                  </div>
                  <div class="message-status">
                    <span class="read-status">
                      {{ msg.isRead === 1 ? '已读' : '未读' }}
                    </span>
                    <span class="message-time">{{ formatMessageTime(msg.sendTime) }}</span>
                  </div>
                </div>
              </div>
              <el-avatar :size="40" :src="userStore.userInfo?.avatar" class="mine-avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
              </el-avatar>
            </div>
          </template>
          <div v-if="chatMessages.length === 0" class="empty-hint">
            暂无消息，发送第一条消息开始聊天吧
          </div>
        </div>

        <div class="input-area">
          <div class="input-wrapper">
            <el-input
              v-model="messageInput"
              type="textarea"
              :rows="3"
              placeholder="输入消息..."
              @keydown.enter.exact.prevent="sendMessage"
            />
          </div>
          <div class="input-actions">
            <span class="tip-text">按 Enter 发送</span>
            <el-button
              type="primary"
              :loading="sending"
              :disabled="!messageInput.trim()"
              @click="sendMessage"
            >
              发送
            </el-button>
          </div>
        </div>
      </div>

      <div v-else class="chat-empty">
        <el-empty description="选择一个联系人开始聊天" />
      </div>
    </div>
  </div>

  <!-- 右键菜单 -->
  <div v-if="contextMenuVisible" class="context-menu" :style="{ left: contextMenuX + 'px', top: contextMenuY + 'px' }">
    <div class="context-menu-item" @click="handleRecallMessage">
      <el-icon><RefreshLeft /></el-icon> 撤回消息
    </div>
    <div class="context-menu-item" @click="handleDeleteMessage">
      <el-icon><Delete /></el-icon> 删除消息
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { messageApi } from '@/api/message'
import { announcementApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDate } from '@/utils/date'
import { Delete, RefreshLeft } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const searchKeyword = ref('')
const contactsLoading = ref(false)
const sending = ref(false)
const messageInput = ref('')
const suggestionInput = ref('')
const currentChatUser = ref(null)
const chatMessages = ref([])
const contacts = ref([])
const messageListRef = ref(null)
const announcements = ref([])
const feedbackMessages = ref([])
const isSystemNotice = ref(false)

const ADMIN_USER_ID = 9

const contextMenuVisible = ref(false)
const contextMenuX = ref(0)
const contextMenuY = ref(0)
const selectedMessage = ref(null)

const unreadCount = computed(() => {
  return contacts.value.reduce((sum, c) => sum + (c.unreadCount || 0), 0)
})

const systemNoticeUnread = computed(() => {
  const adminContact = contacts.value.find(c => c.userId === ADMIN_USER_ID)
  return adminContact ? (adminContact.unreadCount || 0) : 0
})

const filteredContacts = computed(() => {
  let result = contacts.value.filter(c => c.userId !== ADMIN_USER_ID)
  if (!searchKeyword.value) return result
  return result.filter(c =>
    c.userName.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const fetchContacts = async () => {
  contactsLoading.value = true
  try {
    const data = await messageApi.getMyMessages({ page: 1, size: 100 })
    const messages = data.list || data.records || []

    const contactMap = new Map()
    messages.forEach(msg => {
      const isMine = msg.senderId === userStore.userInfo?.id
      const otherUserId = isMine ? msg.receiverId : msg.senderId
      const otherUserName = isMine ? (msg.receiverName || '未知用户') : (msg.senderName || '未知用户')
      const otherAvatar = isMine ? msg.receiverAvatar : msg.senderAvatar

      if (!contactMap.has(otherUserId)) {
        contactMap.set(otherUserId, {
          userId: otherUserId,
          userName: otherUserName,
          avatar: otherAvatar,
          lastMessage: isMine ? `我: ${msg.content}` : msg.content,
          lastMessageTime: msg.sendTime,
          unreadCount: 0,
          saleTitle: msg.saleItemTitle,
          saleId: msg.saleItemId
        })
      } else {
        const contact = contactMap.get(otherUserId)
        if (new Date(msg.sendTime) > new Date(contact.lastMessageTime)) {
          contact.lastMessage = isMine ? `我: ${msg.content}` : msg.content
          contact.lastMessageTime = msg.sendTime
          if (msg.saleItemTitle) {
            contact.saleTitle = msg.saleItemTitle
            contact.saleId = msg.saleItemId
          }
        }
      }

      if (!isMine && msg.isRead === 0) {
        const contact = contactMap.get(otherUserId)
        contact.unreadCount = (contact.unreadCount || 0) + 1
      }
    })

    contacts.value = Array.from(contactMap.values()).sort((a, b) =>
      new Date(b.lastMessageTime) - new Date(a.lastMessageTime)
    )
  } catch (error) {
    console.error('获取联系人失败:', error)
  } finally {
    contactsLoading.value = false
  }
}

const selectContact = async (contact) => {
  if (contact.userId === ADMIN_USER_ID) {
    selectSystemNotice()
    return
  }
  isSystemNotice.value = false
  currentChatUser.value = contact
  await fetchChatMessages(contact.userId)
  await markMessagesAsRead(contact.userId)
}

const selectSystemNotice = async () => {
  isSystemNotice.value = true
  currentChatUser.value = { userId: ADMIN_USER_ID, userName: '系统公告' }
  await fetchAnnouncements()
  await fetchFeedbackMessages()
  await markMessagesAsRead(ADMIN_USER_ID)
}

const fetchAnnouncements = async () => {
  try {
    const data = await announcementApi.getAnnouncements({ page: 1, size: 20 })
    announcements.value = data?.records || []
  } catch (error) {
    console.error('获取系统公告失败:', error)
    announcements.value = []
  }
}

const fetchFeedbackMessages = async () => {
  try {
    const data = await messageApi.getConversation(ADMIN_USER_ID, { page: 1, size: 100 })
    const messages = data.list || data.records || []
    feedbackMessages.value = messages.map(msg => ({
      ...msg,
      isMine: msg.senderId === userStore.userInfo?.id
    }))
  } catch (error) {
    console.warn('获取建议记录失败:', error)
    feedbackMessages.value = []
  }
}

const fetchChatMessages = async (otherUserId) => {
  try {
    const data = await messageApi.getConversation(otherUserId, { page: 1, size: 50 })
    const messages = data.list || data.records || []
    chatMessages.value = messages.map(msg => ({
      ...msg,
      isMine: msg.senderId === userStore.userInfo?.id
    }))

    nextTick(() => {
      scrollToBottom()
    })
  } catch (error) {
    console.error('获取对话消息失败:', error)
  }
}

const markMessagesAsRead = async (otherUserId) => {
  try {
    await messageApi.markAllAsRead()
    const contact = contacts.value.find(c => c.userId === otherUserId)
    if (contact) {
      contact.unreadCount = 0
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

const sendMessage = async () => {
  if (!messageInput.value.trim() || !currentChatUser.value) return

  sending.value = true
  try {
    await messageApi.send({
      receiverId: currentChatUser.value.userId,
      saleItemId: currentChatUser.value.saleId,
      content: messageInput.value.trim()
    })

    messageInput.value = ''
    await fetchChatMessages(currentChatUser.value.userId)
    await fetchContacts()
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const sendSuggestion = async () => {
  if (!suggestionInput.value.trim()) return

  sending.value = true
  try {
    await messageApi.send({
      receiverId: 9,
      saleItemId: null,
      content: suggestionInput.value.trim()
    })

    suggestionInput.value = ''
    await fetchFeedbackMessages()
    await fetchContacts()
    ElMessage.success('建议已提交给管理员')
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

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
    await fetchContacts()
    ElMessage.success('消息已撤回')
  } catch (error) {
    ElMessage.error(error.message || '撤回失败')
  } finally {
    contextMenuVisible.value = false
    selectedMessage.value = null
  }
}

const handleDeleteMessage = async () => {
  if (!selectedMessage.value) return

  try {
    await messageApi.deleteMessage(selectedMessage.value.id)
    chatMessages.value = chatMessages.value.filter(m => m.id !== selectedMessage.value.id)
    await fetchContacts()
    ElMessage.success('消息已删除')
  } catch (error) {
    ElMessage.error('删除失败')
  } finally {
    contextMenuVisible.value = false
    selectedMessage.value = null
  }
}

const handleClearChat = async () => {
  if (!currentChatUser.value) return

  ElMessageBox.confirm(
    `确定要清空与 ${currentChatUser.value.userName} 的所有聊天记录吗？`,
    '清空聊天记录',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await messageApi.clearChatHistory(currentChatUser.value.userId)
      chatMessages.value = []
      await fetchContacts()
      ElMessage.success('聊天记录已清空')
    } catch (error) {
      ElMessage.error('清空失败')
    }
  }).catch(() => {})
}

const handleClickOutside = () => {
  contextMenuVisible.value = false
}

onMounted(async () => {
  await fetchContacts()
  document.addEventListener('click', handleClickOutside)

  if (route.query.chatWith) {
    const userId = parseInt(route.query.chatWith)
    const saleId = route.query.saleId ? parseInt(route.query.saleId) : null
    const saleTitle = route.query.saleTitle || ''

    if (userId === ADMIN_USER_ID) {
      setTimeout(() => {
        selectSystemNotice()
      }, 300)
      return
    }

    let contact = contacts.value.find(c => c.userId === userId)
    if (!contact) {
      contact = {
        userId,
        userName: route.query.sellerName || '卖家',
        avatar: '',
        lastMessage: '',
        lastMessageTime: new Date().toISOString(),
        unreadCount: 0,
        saleTitle,
        saleId
      }
    } else if (saleTitle) {
      contact.saleTitle = saleTitle
      contact.saleId = saleId
    }

    setTimeout(() => {
      selectContact(contact)
    }, 300)
  }
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.chat-container {
  display: flex;
  height: calc(100vh - 120px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.contact-list {
  width: 320px;
  border-right: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;
}

.list-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.list-header h3 {
  margin: 0;
  font-size: 18px;
}

.list-search {
  padding: 12px 16px;
  border-bottom: 1px solid #e8e8e8;
}

.list-content {
  flex: 1;
  overflow-y: auto;
}

.contact-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  cursor: pointer;
  transition: background 0.3s;
  border-bottom: 1px solid #f0f0f0;
}

.contact-item:hover {
  background: #f5f7fa;
}

.contact-item.active {
  background: #e6f7ff;
}

.contact-item.system-notice {
  background: #f0f9ff;
  border-left: 3px solid #409eff;
}

.contact-info {
  flex: 1;
  min-width: 0;
}

.contact-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.contact-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.contact-name {
  font-weight: 500;
  font-size: 15px;
}

.contact-time {
  font-size: 12px;
  color: #999;
}

.contact-preview {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.preview-text {
  font-size: 13px;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.unread-badge {
  margin-left: 8px;
}

.chat-window {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chat-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e8e8e8;
  background: #fafafa;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-info {
  flex: 1;
}

.user-name {
  font-weight: 500;
  font-size: 16px;
}

.user-status {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f5f5;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: flex-start;
}

.message-item.other {
  flex-direction: row;
}

.message-item.mine {
  flex-direction: row;
  justify-content: flex-end;
}

.mine-content {
  order: 1;
}

.mine-avatar {
  order: 2;
}

.message-content {
  max-width: 60%;
}

.message-bubble {
  background: #fff;
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.mine-bubble {
  background: #95ec69;
}

.announcement-bubble {
  background: #fffbeb;
  border: 1px solid #fef3c7;
}

.announcement-title {
  font-weight: 600;
  color: #b45309;
  margin-bottom: 8px;
  font-size: 15px;
}

.message-text {
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.message-sale {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed rgba(0, 0, 0, 0.1);
  font-size: 12px;
  color: #666;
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

.message-time {
  font-size: 11px;
  color: #999;
}

.empty-hint {
  text-align: center;
  color: #999;
  padding: 40px;
}

.suggestions-divider {
  margin: 30px 0 20px;
}

.input-area {
  border-top: 1px solid #e8e8e8;
  background: #fff;
  padding: 16px;
}

.input-wrapper {
  margin-bottom: 12px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tip-text {
  font-size: 12px;
  color: #999;
}

.chat-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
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
