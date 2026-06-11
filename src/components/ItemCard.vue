<template>
  <div class="item-card" @click="goToDetail">
    <div class="item-card__header">
      <div class="item-card__info">
        <h3 class="item-card__name">{{ item.name }}</h3>
        <span class="item-card__category">{{ item.categoryName }}</span>
      </div>
      <div class="item-card__status">
        <span class="status-tag" :class="statusClass">
          {{ statusText }}
        </span>
      </div>
    </div>
    
    <div class="item-card__body">
      <div class="item-card__meta">
        <div class="meta-item">
          <el-icon><OfficeBuilding /></el-icon>
          <span>{{ item.locationName || '未设置位置' }}</span>
        </div>
        <div class="meta-item">
          <el-icon><Calendar /></el-icon>
          <span>到期：{{ formatDate(item.expiryDate) }}</span>
        </div>
      </div>
      
      <div class="item-card__quantity">
        <span class="quantity-label">剩余数量</span>
        <span class="quantity-value" :class="{ 'quantity-low': item.quantity <= 2 }">
          {{ item.quantity }} {{ item.unit }}
        </span>
      </div>
    </div>
    
    <div class="item-card__footer">
      <el-button 
        size="small" 
        text 
        :icon="Edit" 
        @click.stop="handleEdit"
      >
        编辑
      </el-button>
      <el-button 
        size="small" 
        text 
        type="danger" 
        :icon="Delete" 
        @click.stop="handleDelete"
      >
        删除
      </el-button>
      <el-dropdown @command="handleCommand" @click.stop>
        <el-button size="small" text :icon="More">
          更多
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="consume" :icon="Minus">消耗</el-dropdown-item>
            <el-dropdown-item command="discard" :icon="DeleteFilled">丢弃</el-dropdown-item>
            <el-dropdown-item command="used" :icon="CircleCheck">已用完</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Edit,
  Delete,
  More,
  Minus,
  DeleteFilled,
  CircleCheck,
  OfficeBuilding,
  Calendar
} from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'

const props = defineProps({
  item: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['edit', 'delete', 'consume', 'discard', 'used'])

const router = useRouter()

const statusClass = computed(() => {
  const days = getDaysUntilExpiry(props.item.expiryDate)
  if (days < 0) return 'status-tag--expired'
  if (days <= 7) return 'status-tag--danger'
  if (days <= 30) return 'status-tag--warning'
  return 'status-tag--normal'
})

const statusText = computed(() => {
  const days = getDaysUntilExpiry(props.item.expiryDate)
  if (days < 0) return `已过期 ${Math.abs(days)} 天`
  if (days === 0) return '今日到期'
  if (days <= 7) return `${days} 天后到期`
  if (days <= 30) return `${days} 天后到期`
  return '正常'
})

const getDaysUntilExpiry = (date) => {
  const expiry = new Date(date)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  expiry.setHours(0, 0, 0, 0)
  const diffTime = expiry - today
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

const goToDetail = () => {
  router.push(`/items/${props.item.id}`)
}

const handleEdit = () => {
  emit('edit', props.item)
}

const handleDelete = () => {
  ElMessageBox.confirm(
    `确定要删除物品 "${props.item.name}" 吗？`,
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    emit('delete', props.item)
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleCommand = (command) => {
  switch (command) {
    case 'consume':
      ElMessageBox.prompt('请输入消耗数量', '消耗物品', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        inputPattern: /^[1-9]\d*$/,
        inputErrorMessage: '请输入有效的数量',
        inputValue: '1'
      }).then(({ value }) => {
        emit('consume', { item: props.item, quantity: parseInt(value) })
        ElMessage.success(`已消耗 ${value} ${props.item.unit}`)
      }).catch(() => {})
      break
    case 'discard':
      ElMessageBox.confirm(
        `确定要丢弃 "${props.item.name}" 吗？`,
        '丢弃确认',
        {
          confirmButtonText: '丢弃',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        emit('discard', props.item)
        ElMessage.success('已标记为丢弃')
      }).catch(() => {})
      break
    case 'used':
      ElMessageBox.confirm(
        `确定要将 "${props.item.name}" 标记为已用完吗？`,
        '确认',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'info'
        }
      ).then(() => {
        emit('used', props.item)
        ElMessage.success('已标记为用完')
      }).catch(() => {})
      break
  }
}
</script>

<style scoped>
.item-card {
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
  padding: 16px;
  box-shadow: var(--shadow-sm);
  transition: box-shadow 0.3s ease;
  cursor: pointer;
}

.item-card:hover {
  box-shadow: var(--shadow-md);
}

.item-card__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.item-card__info {
  flex: 1;
  min-width: 0;
}

.item-card__name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-card__category {
  font-size: 12px;
  color: var(--text-tertiary);
  background: var(--bg-secondary);
  padding: 2px 8px;
  border-radius: 10px;
}

.item-card__status {
  flex-shrink: 0;
  margin-left: 8px;
}

.item-card__body {
  margin-bottom: 12px;
}

.item-card__meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-secondary);
}

.meta-item .el-icon {
  font-size: 14px;
  color: var(--text-tertiary);
}

.item-card__quantity {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius-md);
}

.quantity-label {
  font-size: 13px;
  color: var(--text-secondary);
}

.quantity-value {
  font-size: 15px;
  font-weight: 600;
  color: var(--primary-color);
}

.quantity-value.quantity-low {
  color: var(--warning-color);
}

.item-card__footer {
  display: flex;
  gap: 4px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color);
}

.item-card__footer .el-button {
  flex: 1;
}

@media (max-width: 768px) {
  .item-card {
    padding: 12px;
  }
  
  .item-card__name {
    font-size: 15px;
  }
}
</style>
