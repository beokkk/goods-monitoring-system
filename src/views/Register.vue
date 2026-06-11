<template>
  <div class="register-page notranslate" translate="no">
    <div class="register-container">
      <div class="register-header">
        <h1>日用品库存与效期管理系统</h1>
        <p>创建账号，开始高效管理</p>
      </div>

      <el-card class="register-card">
        <h2 class="register-title">用户注册</h2>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @keyup.enter="handleSubmit"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名（3-20个字符）"
              :prefix-icon="User"
              size="large"
            />
          </el-form-item>



          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱"
              :prefix-icon="Message"
              size="large"
            />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号"
              :prefix-icon="Phone"
              size="large"
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码（至少6位，包含字母和数字）"
              :prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              :prefix-icon="Key"
              size="large"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="submit-btn"
              :loading="loading"
              @click="handleSubmit"
            >
              注 册
            </el-button>
          </el-form-item>
        </el-form>

        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Message, Avatar, Key, Phone } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { required, lengthRange, email, mobile, password, confirmPassword } from '@/utils/validators'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',

  email: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const rules = {
  username: [required('请输入用户名'), lengthRange(3, 20)],

  email: [required('请输入邮箱'), email()],
  phone: [required('请输入手机号'), mobile()],
  password: [required('请输入密码'), password(6)],
  confirmPassword: [
    required('请确认密码'),
    confirmPassword(() => form.password)
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.register(form)
        router.push('/login')
      } catch (error) {
        console.error('注册失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-container {
  width: 100%;
  max-width: 420px;
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
  color: #fff;
}

.register-header h1 {
  font-size: 28px;
  margin-bottom: 10px;
}

.register-header p {
  font-size: 16px;
  opacity: 0.9;
}

.register-card {
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.register-title {
  text-align: center;
  margin-bottom: 24px;
  font-size: 20px;
  color: #333;
}

.submit-btn {
  width: 100%;
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  color: #666;
}

.login-link {
  color: #667eea;
  margin-left: 5px;
}

.login-link:hover {
  color: #764ba2;
}
</style>