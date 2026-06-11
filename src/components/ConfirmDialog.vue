<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="90%"
    :show-close="false"
    class="confirm-dialog"
    align-center
  >
    <div class="confirm-content">
      <el-icon v-if="icon" class="confirm-icon" :class="iconClass">
        <component :is="icon" />
      </el-icon>
      <p class="confirm-message">{{ message }}</p>
    </div>
    <template #footer>
      <div class="confirm-actions">
        <el-button @click="handleCancel" :disabled="loading">
          {{ cancelText }}
        </el-button>
        <el-button 
          :type="confirmType" 
          @click="handleConfirm" 
          :loading="loading"
        >
          {{ confirmText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  title: {
    type: String,
    default: '提示'
  },
  message: {
    type: String,
    default: ''
  },
  icon: {
    type: String,
    default: 'WarningFilled'
  },
  iconType: {
    type: String,
    default: 'warning',
    validator: (value) => ['primary', 'success', 'warning', 'danger', 'info'].includes(value)
  },
  confirmText: {
    type: String,
    default: '确定'
  },
  cancelText: {
    type: String,
    default: '取消'
  },
  confirmType: {
    type: String,
    default: 'primary'
  }
})

const emit = defineEmits(['confirm', 'cancel'])

const visible = ref(false)
const loading = ref(false)
const resolveFn = ref(null)
const rejectFn = ref(null)

const iconClass = computed(() => {
  return `confirm-icon--${props.iconType}`
})

const open = () => {
  visible.value = true
  return new Promise((resolve, reject) => {
    resolveFn.value = resolve
    rejectFn.value = reject
  })
}

const close = () => {
  visible.value = false
  loading.value = false
}

const handleConfirm = async () => {
  loading.value = true
  try {
    emit('confirm')
    if (resolveFn.value) {
      resolveFn.value(true)
    }
    close()
  } catch (error) {
    loading.value = false
  }
}

const handleCancel = () => {
  emit('cancel')
  if (rejectFn.value) {
    rejectFn.value(false)
  }
  close()
}

defineExpose({
  open,
  close
})
</script>

<style scoped>
.confirm-dialog {
  max-width: 400px;
}

.confirm-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.confirm-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.confirm-icon--primary {
  color: var(--primary-color);
}

.confirm-icon--success {
  color: var(--success-color);
}

.confirm-icon--warning {
  color: var(--warning-color);
}

.confirm-icon--danger {
  color: var(--danger-color);
}

.confirm-icon--info {
  color: var(--info-color);
}

.confirm-message {
  font-size: 16px;
  color: var(--text-primary);
  text-align: center;
  line-height: 1.6;
  margin: 0;
}

.confirm-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  width: 100%;
}

@media (max-width: 768px) {
  .confirm-dialog {
    width: 85% !important;
  }
  
  .confirm-icon {
    font-size: 40px;
  }
  
  .confirm-message {
    font-size: 15px;
  }
}
</style>
