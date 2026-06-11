import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { reminderApi } from '@/api'
import { ElMessage } from 'element-plus'

export const useNoticeStore = defineStore('notice', () => {
  // State
  const notices = ref([])
  const unreadCount = ref(0)
  const loading = ref(false)
  const hasMore = ref(true)

  // Getters
  const unreadNotices = computed(() => notices.value.filter(n => !n.read))
  const readNotices = computed(() => notices.value.filter(n => n.read))

  // Actions
  // 获取通知列表
  async function fetchNotices(params = {}) {
    loading.value = true
    try {
      const data = await reminderApi.getNotices(params)
      if (params.page === 1 || !params.page) {
        notices.value = data.list || []
      } else {
        notices.value.push(...(data.list || []))
      }
      hasMore.value = (data.list || []).length === (params.size || 10)
      return data
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取未读通知数量
  async function fetchUnreadCount() {
    try {
      const data = await reminderApi.getUnreadCount()
      unreadCount.value = data.count || 0
      return data
    } catch (error) {
      console.error('获取未读通知数量失败:', error)
    }
  }

  // 标记通知为已读
  async function markAsRead(id) {
    try {
      await reminderApi.markNoticeRead(id)
      const notice = notices.value.find(n => n.id === id)
      if (notice && !notice.read) {
        notice.read = true
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      }
    } catch (error) {
      ElMessage.error('标记已读失败')
      throw error
    }
  }

  // 标记所有通知为已读
  async function markAllAsRead() {
    try {
      await reminderApi.markAllNoticesRead()
      notices.value.forEach(n => n.read = true)
      unreadCount.value = 0
      ElMessage.success('已全部标记为已读')
    } catch (error) {
      ElMessage.error('操作失败')
      throw error
    }
  }

  // 添加本地通知（用于实时推送）
  function addNotice(notice) {
    notices.value.unshift(notice)
    if (!notice.read) {
      unreadCount.value++
    }
  }

  // 清除通知
  function clearNotices() {
    notices.value = []
    unreadCount.value = 0
    hasMore.value = true
  }

  return {
    notices,
    unreadCount,
    loading,
    hasMore,
    unreadNotices,
    readNotices,
    fetchNotices,
    fetchUnreadCount,
    markAsRead,
    markAllAsRead,
    addNotice,
    clearNotices
  }
})
