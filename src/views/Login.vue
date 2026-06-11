<template>
  <div class="login-page notranslate" translate="no">
    <div class="login-container">
      <div class="login-header">
        <div class="logo">
          <el-icon :size="48" color="#4ECDC4"><Box /></el-icon>
        </div>
        <h1 class="app-title">{{ isAdminMode ? '管理员登录' : '日用品库存管理' }}</h1>
        <p class="app-subtitle">高效管理您的家庭库存与效期</p>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item v-if="isAdminMode" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入管理员账号（用户名）"
            :prefix-icon="User"
            size="large"
            clearable
          />
        </el-form-item>
        <el-form-item v-else prop="phone">
          <el-input
            v-model="loginForm.phone"
            placeholder="请输入手机号"
            :prefix-icon="Iphone"
            size="large"
            clearable
          />
        </el-form-item>
        <!-- 修复 1：加上 el-form-item 包裹 -->


        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            clearable
          />
        </el-form-item>


        <div class="form-options" style="justify-content: flex-end;">
          <el-link type="primary" :underline="false" @click="forgotPassword">
            忘记密码？
          </el-link>
        </div>

       <div class="admin-entry">
         <el-link
           :type="isAdminMode ? 'danger' : 'info'"
           :underline="false"
           @click="toggleAdminMode"
         >
           {{ isAdminMode ? '切换至普通用户登录' : '管理员入口' }}
         </el-link>
       </div>

       <!-- 修复 2：管理员自动跳转 -->
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <p v-if="!isAdminMode">
          还没有账号？
          <el-link type="primary" :underline="false" @click="goToRegister">
            立即注册
          </el-link>
        </p>
        <p v-else>
          <el-link type="primary" :underline="false" @click="isAdminMode = false">
            返回普通用户登录
          </el-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { Box, Iphone, Lock, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
// 修复 3：去掉了重复的定义
const isAdminMode = ref(false)

const loginForm = reactive({
  phone: '',
  username: '',
  password: ''
})

const loginRules = computed(() => {
  if (isAdminMode.value) {
    return {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度应在3-20个字符之间', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ]
    }
  } else {
    return {
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ]
    }
  }
})

const toggleAdminMode = () => {
  isAdminMode.value = !isAdminMode.value
  if (isAdminMode.value) {
    loginForm.phone = ''
  } else {
    loginForm.username = ''
  }
  setTimeout(() => {
    if (loginFormRef.value) {
      loginFormRef.value.clearValidate()
    }
  }, 50)
}


const handleLogin = async () => {
  // 手动验证，避免Element Plus验证所有字段
  let isValid = true
  let errorMessage = ''

  if (isAdminMode.value) {
    // 管理员模式验证
    if (!loginForm.username) {
      isValid = false
      errorMessage = '请输入用户名'
    } else if (loginForm.username.length < 3 || loginForm.username.length > 20) {
      isValid = false
      errorMessage = '用户名长度应在3-20个字符之间'
    }
  } else {
    // 普通用户模式验证
    if (!loginForm.phone) {
      isValid = false
      errorMessage = '请输入手机号'
    } else if (!/^1[3-9]\d{9}$/.test(loginForm.phone)) {
      isValid = false
      errorMessage = '请输入正确的手机号'
    }
  }

  // 验证密码
  if (isValid && !loginForm.password) {
    isValid = false
    errorMessage = '请输入密码'
  } else if (isValid && loginForm.password.length < 6) {
    isValid = false
    errorMessage = '密码长度不能少于6位'
  }

  if (!isValid) {
    ElMessage.error(errorMessage)
    return
  }

     loading.value = true
     try {
       const data = await userStore.login({
         [isAdminMode.value ? 'username' : 'phone']: isAdminMode.value ? loginForm.username : loginForm.phone,
         password: loginForm.password
       })

       if (data.userInfo?.role === 'ROLE_ADMIN') {
         router.push('/admin')
       } else {
         router.push('/dashboard')
       }
     } catch (error) {
       console.error('登录失败:', error)
     } finally {
       loading.value = false
     }
}

const goToRegister = () => {
  router.push('/register')
}

const forgotPassword = () => {
  ElMessage.info('请联系管理员重置密码')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 400px;
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
  padding: 40px 32px;
  box-shadow: var(--shadow-lg);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  box-shadow: 0 8px 24px rgba(78, 205, 196, 0.3);
}

.app-title {
  font-size: 26px;
  font-weight: 600;
  color: #2D3436 !important;
  background: transparent !important;
  -webkit-text-fill-color: #2D3436 !important;
  margin: 0 0 10px 0;
}

.app-subtitle {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.login-form {
  margin-bottom: 24px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

/* 修复 5：把样式移到外面 */
.admin-entry {
  text-align: center;
  margin-bottom: 10px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
}

.login-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.login-footer p {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
}

:deep(.el-input__wrapper) {
  border-radius: var(--border-radius-md);
}

@media (max-width: 480px) {
  .login-container {
    padding: 32px 24px;
  }

  .logo {
    width: 64px;
    height: 64px;
  }

.app-title {
  font-size: 20px;
}

:deep(input:-webkit-autofill),
:deep(input:-webkit-autofill:hover),
:deep(input:-webkit-autofill:focus),
:deep(input:-webkit-autofill:active) {
  -webkit-box-shadow: 0 0 0 30px #ffffff inset !important;
  -webkit-text-fill-color: #333 !important;
  background-color: #ffffff !important;
  background-image: none !important;
}

}
</style>