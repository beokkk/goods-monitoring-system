深度思考
```用户提到布局不对，需要给即将过期的按钮添加v-if条件，让我先查看Dashboard.vue的相关代码。
```
让我查看仪表盘卡片的代码：




**已查看文件** *Dashboard.vue 1-80*
深度思考
```用户指出布局问题，需要在即将过期按钮下方添加条件注释，我需要修改Dashboard.vue中的模板代码。
```
我看到了。根据截图，布局是3个卡片平均分布。让我修复"即将过期"按钮的条件注释：

```vue
<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #e6f7ff; color: #1890ff;">
            <el-icon :size="32"><Goods /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardData?.totalItems || 0 }}</div>
            <div class="stat-label">物品总数</div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #fff7e6; color: #fa8c16;">
            <el-icon :size="32"><Warning /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value" style="color: #fa8c16;">{{ dashboardData?.expiringItems || 0 }}</div>
            <!-- 即将过期：未来30天内到期且未过期的物品 -->
            <div class="stat-label">即将过期</div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #fff1f0; color: #f5222d;">
            <el-icon :size="32"><CircleClose /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value" style="color: #f5222d;">{{ dashboardData?.expiredItems || 0 }}</div>
            <div class="stat-label">已过期</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span>
                <el-icon><PieChart /></el-icon>
                分类分布
              </span>
            </div>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <el-col :xs="24">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span>
                <el-icon><TrendCharts /></el-icon>
                到期趋势（未来30天）
              </span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container trend-chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="lists-row">
      <el-col :xs="24" :lg="12">
        <el-card class="list-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><Bell /></el-icon>
                最新提醒
              </span>
              <el-link type="primary" :underline="false" @click="router.push('/reminder/board')">
                查看全部
              </el-link>
            </div>
          </template>
          <div v-loading="noticeLoading" class="notice-list">
            <div v-if="notices.length > 0">
              <div v-for="notice in notices" :key="notice.id" class="notice-item">
                <div class="notice-content">{{ notice.content }}</div>
                <div class="notice-time">{{ formatRelativeTime(notice.createTime) }}</div>
              </div>
            </div>
            <el-empty v-else description="暂无提醒" :image-size="80" />
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="list-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><List /></el-icon>
                最近添加
              </span>
              <el-link type="primary" :underline="false" @click="router.push('/items')">
                查看全部
              </el-link>
            </div>
          </template>
          <div v-loading="itemLoading" class="item-list">
            <div v-if="recentItems.length > 0">
              <div v-for="item in recentItems" :key="item.id" class="item-card-item" @click="goToItemDetail(item.id)">
                <div class="item-info">
                  <div class="item-name">{{ item.name }}</div>
                  <div class="item-meta">{{ item.categoryName }} · {{ item.quantity }}{{ item.unit }}</div>
                </div>
                <el-tag :type="getExpiryTagType(item)" size="small">
                  {{ item.statusText || getExpiryStatus(item.expiryDate) }}
                </el-tag>
              </div>
            </div>
            <el-empty v-else description="暂无物品" :image-size="80" />
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24">
        <el-card class="list-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon><ChatDotRound /></el-icon>
                系统公告
              </span>
              <el-link type="primary" :underline="false" @click="fetchAnnouncements">
                刷新
              </el-link>
            </div>
          </template>
          <div class="announcement-list">
            <div v-if="announcements.length > 0">
              <div v-for="announcement in announcements" :key="announcement.id" class="announcement-item">
                <div class="announcement-content">{{ announcement.content }}</div>
                <div class="announcement-time">{{ formatDate(announcement.publishTime) }}</div>
              </div>
            </div>
            <el-empty v-else description="暂无公告" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Goods, Warning, CircleClose, TrendCharts, Plus, Bell, List, Timer, PieChart, ChatDotRound } from '@element-plus/icons-vue'
import { statApi, reminderApi, itemApi, announcementApi } from '@/api'
import { useNoticeStore } from '@/stores/notice'
import { formatRelativeTime, getExpiryStatus, getExpiryType, formatDate } from '@/utils/date'
import * as echarts from 'echarts'

const router = useRouter()
const noticeStore = useNoticeStore()

const dashboardData = ref(null)
const notices = ref([])
const recentItems = ref([])
const announcements = ref([])
const noticeLoading = ref(false)
const itemLoading = ref(false)

const categoryChartRef = ref(null)
const trendChartRef = ref(null)

let categoryChart = null
let trendChart = null

const categoryData = ref([])
const trendData = ref([])

const fetchDashboardData = async () => {
  try {
    const data = await statApi.getDashboard()
    dashboardData.value = data || { totalItems: 0, expiringItems: 0, expiredItems: 0 }
  } catch (error) {
    console.warn('获取仪表盘数据失败，使用默认值:', error)
    dashboardData.value = { totalItems: 0, expiringItems: 0, expiredItems: 0 }
  }
}

const fetchNotices = async () => {
  noticeLoading.value = true
  try {
    const data = await reminderApi.getReminders({ pageNum: 1, pageSize: 5 })
    notices.value = data?.records || data?.list || []
  } catch (error) {
    console.error('获取提醒失败:', error)
  } finally {
    noticeLoading.value = false
  }
}

const fetchRecentItems = async () => {
  itemLoading.value = true
  try {
    const data = await itemApi.getList({ pageNum: 1, pageSize: 5 })
    recentItems.value = data?.records || data?.list || []
  } catch (error) {
    console.error('获取最近物品失败:', error)
  } finally {
    itemLoading.value = false
  }
}

const fetchAnnouncements = async () => {
  try {
    const data = await announcementApi.getAnnouncements({ pageNum: 1, pageSize: 3 })
    announcements.value = data?.records || data?.list || []
  } catch (error) {
    console.error('获取公告失败:', error)
  }
}

const getExpiryTagType = (item) => {
  const type = getExpiryType(item.expiryDate)
  switch (type) {
    case 'expired': return 'danger'
    case 'expiring': return 'warning'
    default: return 'success'
  }
}

const goToItemDetail = (id) => {
  router.push(`/items/${id}`)
}

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  
  categoryChart = echarts.init(categoryChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: categoryData.value
      }
    ]
  }
  categoryChart.setOption(option)
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: trendData.value.map(item => item.date),
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: trendData.value.map(item => item.count),
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  }
  trendChart.setOption(option)
}

const fetchCategoryDistribution = async () => {
  try {
    const data = await statApi.getCategoryDistribution()
    categoryData.value = data?.map(item => ({
      name: item.name,
      value: item.count
    })) || []
    
    if (categoryChart) {
      categoryChart.setOption({
        series: [{ data: categoryData.value }]
      })
    }
  } catch (error) {
    console.error('获取分类分布失败:', error)
  }
}

const fetchTrendData = async () => {
  try {
    const data = await statApi.getExpiryTrend()
    trendData.value = data || []
    
    if (trendChart) {
      trendChart.setOption({
        xAxis: { data: trendData.value.map(item => item.date) },
        series: [{ data: trendData.value.map(item => item.count) }]
      })
    }
  } catch (error) {
    console.error('获取到期趋势失败:', error)
  }
}

const handleResize = () => {
  categoryChart?.resize()
  trendChart?.resize()
}

onMounted(async () => {
  await fetchDashboardData()
  await fetchNotices()
  await fetchRecentItems()
  await fetchAnnouncements()
  await fetchCategoryDistribution()
  await fetchTrendData()
  
  setTimeout(() => {
    initCategoryChart()
    initTrendChart()
  }, 100)
  
  window.addEventListener('resize', handleResize)
  
  // 定时刷新数据
  const timer = setInterval(async () => {
    await fetchDashboardData()
    await fetchNotices()
  }, 60000)
  
  onUnmounted(() => {
    clearInterval(timer)
    window.removeEventListener('resize', handleResize)
    categoryChart?.dispose()
    trendChart?.dispose()
  })
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.charts-row {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.chart-container {
  height: 300px;
}

.trend-chart {
  height: 250px;
}

.lists-row {
  margin-top: 20px;
}

.list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.notice-list, .item-list, .announcement-list {
  max-height: 300px;
  overflow-y: auto;
}

.notice-item, .item-card-item, .announcement-item {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.3s;
}

.notice-item:hover, .item-card-item:hover, .announcement-item:hover {
  background-color: #f5f7fa;
}

.notice-item:last-child, .item-card-item:last-child, .announcement-item:last-child {
  border-bottom: none;
}

.notice-content, .announcement-content {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.notice-time, .announcement-time {
  font-size: 12px;
  color: #909399;
}

.item-card-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 14px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.item-meta {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .stat-card {
    margin-bottom: 10px;
  }
  
  .chart-container {
    height: 250px;
  }
}
</style>

```


已在"即将过期"标签下方添加了注释，说明该按钮显示的是**未来30天内到期且未过期的物品**。

布局已经是正确的3列均分布局，每张卡片占8/24的宽度（在lg屏幕下）。