import request from './request'

export { default as authApi } from './auth'
export { default as itemApi } from './item'
export { default as reminderApi } from './reminder'
export { default as statApi } from './stat'
export { default as adminApi } from './admin'
export { default as saleApi } from './sale'
export { default as messageApi } from './message'

export const announcementApi = {
  getAnnouncements(params) {
    return request.get('/announcements', { params })
  }
}

export default request
