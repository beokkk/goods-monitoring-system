<template>
  <div class="page-container">
    <div class="reminder-content">
      <!-- 统计概览 -->
      <div class="stats-overview">
        <div class="stat-item stat-item--danger">
          <div class="stat-number">{{ todayList.length }}</div>
          <div class="stat-label">今日到期</div>
        </div>
        <div class="stat-item stat-item--warning">
          <div class="stat-number">{{ monthList.length }}</div>
          <div class="stat-label">本月到期</div>
        </div>
        <div class="stat-item stat-item--expired">
          <div class="stat-number">{{ expiredList.length }}</div>
          <div class="stat-label">已过期</div>
        </div>
      </div>

      <!-- 今日到期 -->
      <div class="reminder-section">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><Calendar /></el-icon>
            今日到期
            <el-tag type="danger" size="small">{{ todayList.length }}</el-tag>
          </h3>
        </div>

        <div v-if="todayList.length > 0" class="reminder-list">
          <div
            v-for="item in todayList"
            :key="item.id"
            class="reminder-card reminder-card--danger"
            @click="goToDetail(item.id)"
          >
            <div class="reminder-info">
              <div class="reminder-name">{{ item.name }}</div>
              <div class="reminder-meta">
                <span>{{ item.categoryName }}</span>
                <span>{{ item.quantity }} {{ item.unit }}</span>
              </div>
            </div>
            <div class="reminder-status">
              <span class="status-badge status-badge--danger">今日到期</span>
            </div>
          </div>
        </div>
        <el-empty v-else description="今日没有到期物品" />
      </div>

      <!-- 本月到期 -->
      <div class="reminder-section">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><Timer /></el-icon>
            本月到期
            <el-tag type="warning" size="small">{{ monthList.length }}</el-tag>
          </h3>
        </div>

        <div v-if="monthList.length > 0" class="reminder-list">
          <div
            v-for="item in monthList"
            :key="item.id"
            class="reminder-card reminder-card--warning"
            @click="goToDetail(item.id)"
          >
            <div class="reminder-info">
              <div class="reminder-name">{{ item.name }}</div>
              <div class="reminder-meta">
                <span>{{ item.categoryName }}</span>
                <span>{{ item.quantity }} {{ item.unit }}</span>
              </div>
            </div>
            <div class="reminder-status">
              <span class="status-badge status-badge--warning">
                {{ getDaysText(item.expiryDate) }}
              </span>
            </div>
          </div>
        </div>
        <el-empty v-else description="本月没有到期物品" />
      </div>

      <!-- 已过期 -->
      <div class="reminder-section">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><WarningFilled /></el-icon>
            已过期
            <el-tag type="info" size="small">{{ expiredList.length }}</el-tag>
          </h3>
          <el-button
            v-if="expiredList.length > 0"
            type="danger"
            link
            size="small"
            @click="handleBatchDiscard"
          >
            批量丢弃
          </el-button>
        </div>

        <div v-if="expiredList.length > 0" class="reminder-list">
          <div
            v-for="item in expiredList"
            :key="item.id"
            class="reminder-card reminder-card--expired"
            @click="goToDetail(item.id)"
          >
            <div class="reminder-info">
              <div class="reminder-name">{{ item.name }}</div>
              <div class="reminder-meta">
                <span>{{ item.categoryName }}</span>
                <span>{{ item.quantity }} {{ item.unit }}</span>
              </div>
            </div>
            <div class="reminder-status">
              <span class="status-badge status-badge--expired">
                已过期 {{ getExpiredDays(item.expiryDate) }} 天
              </span>
            </div>
          </div>
        </div>
        <el-empty v-else description="没有已过期物品" />
      </div>
    </div>

    <MobileTabBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Calendar,
  Timer,
  WarningFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import MobileTabBar from '../components/MobileTabBar.vue'
import itemApi from '@/api/item'

const router = useRouter()

// 列表数据
const todayList = ref([])
const monthList = ref([])
const expiredList = ref([])

const getDaysText = (dateStr) => {
  if (!dateStr) return '未知'
  const expiry = new Date(dateStr)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  expiry.setHours(0, 0, 0, 0)
  const diff = Math.ceil((expiry - today) / (1000 * 60 * 60 * 24))

  if (diff === 0) return '今日到期'
  if (diff === 1) return '明天到期'
  return `${diff} 天后到期`
}

const getExpiredDays = (dateStr) => {
  if (!dateStr) return 0
  const expiry = new Date(dateStr)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  expiry.setHours(0, 0, 0, 0)
  return Math.ceil((today - expiry) / (1000 * 60 * 60 * 24))
}

const goToDetail = (id) => {
  router.push(`/items/${id}`)
}

const handleBatchDiscard = () => {
  ElMessageBox.confirm(
    `确定要批量丢弃 ${expiredList.value.length} 件已过期物品吗？`,
    '批量丢弃确认',
    {
      confirmButtonText: '确认丢弃',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      for (const item of expiredList.value) {
        await itemApi.discardItem(item.id)
      }
      ElMessage.success('批量丢弃成功')
      await fetchAllData()
    } catch (error) {
      ElMessage.error('批量丢弃失败')
    }
  }).catch(() => {})
}

const fetchAllData = async () => {
  try {
    const today = new Date()
    const monthEnd = new Date(today.getFullYear(), today.getMonth() + 1, 0, 23, 59, 59, 999)
    const todayStr = today.toISOString().split('T')[0]
    const monthEndStr = monthEnd.toISOString().split('T')[0]

    // 获取即将过期和已过期物品
    const [expiringItems, expiredItems] = await Promise.all([
      itemApi.getExpiringItems(),
      itemApi.getExpiredItems()
    ])

    const allItems = [...expiringItems, ...expiredItems]

    // 今日到期
    todayList.value = allItems.filter(item => item.expiryDate === todayStr)

    // 本月到期
    monthList.value = allItems.filter(item =>
      item.expiryDate > todayStr && item.expiryDate <= monthEndStr
    )

    // 已过期
    expiredList.value = expiredItems || []
  } catch (error) {
    console.error('获取效期数据失败:', error)
  }
}

onMounted(() => {
  fetchAllData()
})
</script>

<style scoped>
.page-container {
  min-height: 100vh;
}

.reminder-content {
  padding: 16px;
  max-width: 800px;
  margin: 0 auto;
  padding-bottom: 100px;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}

.stat-item {
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
  padding: 20px 16px;
  text-align: center;
  box-shadow: var(--shadow-sm);
  border-left: 4px solid transparent;
}

.stat-item--danger {
  border-left-color: var(--danger-color);
}

.stat-item--warning {
  border-left-color: var(--warning-color);
}

.stat-item--expired {
  border-left-color: #999;
}

.stat-number {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 4px;
}

.stat-item--danger .stat-number {
  color: var(--danger-color);
}

.stat-item--warning .stat-number {
  color: var(--warning-color);
}

.stat-item--expired .stat-number {
  color: #999;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}

.reminder-section {
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.reminder-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reminder-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid transparent;
}

.reminder-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateX(4px);
}

.reminder-card--danger {
  border-left-color: var(--danger-color);
}

.reminder-card--warning {
  border-left-color: var(--warning-color);
}

.reminder-card--expired {
  border-left-color: #999;
  opacity: 0.8;
}

.reminder-info {
  flex: 1;
}

.reminder-name {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.reminder-meta {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: var(--text-secondary);
}

.reminder-status {
  flex-shrink: 0;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge--danger {
  background: rgba(255, 107, 107, 0.1);
  color: var(--danger-color);
}

.status-badge--warning {
  background: rgba(255, 179, 71, 0.1);
  color: var(--warning-color);
}

.status-badge--expired {
  background: rgba(153, 153, 153, 0.1);
  color: #999;
}

@media (max-width: 768px) {
  .reminder-content {
    padding: 12px;
  }

  .stats-overview {
    gap: 8px;
  }

  .stat-item {
    padding: 16px 12px;
  }

  .stat-number {
    font-size: 24px;
  }

  .reminder-card {
    padding: 12px;
  }

  .reminder-name {
    font-size: 15px;
  }
}
</style>
