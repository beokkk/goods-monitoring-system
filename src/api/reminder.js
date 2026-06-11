import request from './request'

export const reminderApi = {
  // 获取提醒看板数据
  getBoard() {
    return request.get('/reminder/board')
  },

  // 获取即将过期物品列表
  getExpiring(params) {
    return request.get('/reminder/expiring', { params })
  },

  // 获取已过期物品列表
  getExpired(params) {
    return request.get('/reminder/expired', { params })
  },

  // 获取提醒设置
  getSettings() {
    return request.get('/reminder/settings')
  },

  // 更新提醒设置
  updateSettings(data) {
    return request.put('/reminder/settings', data)
  },

  // 获取通知列表 - 后端暂无接口
  getNotices(params) {
    return Promise.resolve({ list: [], total: 0 })
  },

  // 标记通知为已读
  markNoticeRead(id) {
    return Promise.resolve()
  },

  // 标记所有通知为已读
  markAllNoticesRead() {
    return Promise.resolve()
  },

  // 获取未读通知数量
  getUnreadCount() {
    return Promise.resolve(0)
  }
}

export default reminderApi
