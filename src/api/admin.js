import request from './request'

export const adminApi = {
  // 用户管理
  getUserList(params) {
    return request.get('/admin/users', { params })
  },

  // 获取用户详情
  getUserById(id) {
    return request.get(`/admin/users/${id}`)
  },

  // 启用/禁用用户
  updateUserStatus(id, status) {
    return request.put(`/admin/users/${id}/status`, { status })
  },

  // 重置用户密码
  resetPassword(id) {
    return request.put(`/admin/users/${id}/reset-password`)
  },

  // 删除用户
  deleteUser(id) {
    return request.delete(`/admin/users/${id}`)
  },

  // 公告管理
  // 获取公告列表
  getAnnouncements(params) {
    return request.get('/admin/announcements', { params })
  },

  // 发布公告
  createAnnouncement(data) {
    return request.post('/admin/announcements', data)
  },

  // 更新公告
  updateAnnouncement(id, data) {
    return request.put(`/admin/announcements/${id}`, data)
  },

  // 删除公告
  deleteAnnouncement(id) {
    return request.delete(`/admin/announcements/${id}`)
  },

  // 日志查看
  // 获取系统日志
  getLogs(params) {
    return request.get('/admin/logs', { params })
  },

  // 获取登录日志
  getLoginLogs(params) {
    return request.get('/admin/logs/login', { params })
  },

  // 获取操作日志
  getOperationLogs(params) {
    return request.get('/admin/logs/operation', { params })
  },

  // 系统管理
  // 获取系统配置
  getSystemConfig() {
    return request.get('/admin/system/config')
  },

  // 更新系统配置
  updateSystemConfig(data) {
    return request.put('/admin/system/config', data)
  },

  // 获取系统统计
  getSystemStats() {
    return request.get('/admin/system/stats')
  }
}

export default adminApi
