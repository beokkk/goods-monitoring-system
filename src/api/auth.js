import request from './request'

export const authApi = {
  // 用户登录
  login(data) {
    return request.post('/auth/login', data)
  },

  // 用户注册
  register(data) {
    return request.post('/auth/register', data)
  },

  // 获取当前用户信息
  getCurrentUser() {
    return request.get('/auth/me')
  },

// 修改密码
changePassword(data) {
  return request.put('/auth/password', data)
},

  // 更新用户信息
  updateProfile(data) {
    return request.put('/auth/profile', data)
  }
}

export default authApi
