import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(localStorage.getItem('token') || '')

  // 修改这里：安全地读取用户信息
  let userInfoData = null
  try {
    const storedInfo = localStorage.getItem('userInfo')
    userInfoData = storedInfo ? JSON.parse(storedInfo) : null
  } catch (e) {
    console.error('读取用户信息失败，已清除缓存', e)
    localStorage.removeItem('userInfo')
  }
  const userInfo = ref(userInfoData)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ROLE_ADMIN')

  // Actions
  // 登录
    async function login(credentials) {
      try {
        const data = await authApi.login(credentials)
        token.value = data.token
        userInfo.value = data.userInfo

        localStorage.setItem('token', data.token)
        localStorage.setItem('userInfo', JSON.stringify(data.userInfo))

        ElMessage.success('登录成功')
        return data
      } catch (error) {
        throw error
      }
    }


  // 注册
  async function register(data) {
    try {
      const result = await authApi.register(data)
      ElMessage.success('注册成功，请登录')
      return result
    } catch (error) {
      throw error
    }
  }

  // 获取用户信息
  async function fetchUserInfo() {
    try {
      const data = await authApi.getCurrentUser()
      userInfo.value = data
      localStorage.setItem('userInfo', JSON.stringify(data))
      return data
    } catch (error) {
      // 如果获取失败，清除登录状态
      if (error.response?.status === 401) {
        logout()
      }
      throw error
    }
  }

  // 更新用户信息
  async function updateProfile(data) {
    try {
      const result = await authApi.updateProfile(data)
      userInfo.value = { ...userInfo.value, ...data }
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      ElMessage.success('个人信息更新成功')
      return result
    } catch (error) {
      throw error
    }
  }

 // 修改密码
 async function changePassword(data) {
   // 确保传递了 confirmPassword，如果前端表单没传，这里补上
   const requestData = {
     oldPassword: data.oldPassword,
     newPassword: data.newPassword,
     confirmPassword: data.confirmPassword || data.newPassword // 兼容处理
   }

   await authApi.changePassword(requestData)
 }


   // 登出
    function logout() {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    login,
    register,
    fetchUserInfo,
    updateProfile,
    changePassword,
    logout
  }
})
