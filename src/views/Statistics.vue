<template>
  <div class="page-container">
    <AppHeader title="数据统计" />
    
    <div class="statistics-content">
      <!-- 数据概览卡片 -->
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(78, 205, 196, 0.1); color: var(--primary-color);">
            <el-icon :size="24"><Box /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.totalItems }}</div>
            <div class="stat-label">物品总数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(255, 107, 107, 0.1); color: var(--danger-color);">
            <el-icon :size="24"><WarningFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.expiredItems }}</div>
            <div class="stat-label">已过期</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(255, 179, 71, 0.1); color: var(--warning-color);">
            <el-icon :size="24"><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.expiringItems }}</div>
            <div class="stat-label">临期物品</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(103, 194, 58, 0.1); color: #67c23a;">
            <el-icon :size="24"><Collection /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.categoryCount }}</div>
            <div class="stat-label">分类数量</div>
          </div>
        </div>
      </div>
      
      <!-- 图表区域 -->
      <div class="charts-section">
        <!-- 分类分布 -->
        <div class="chart-card">
          <div class="chart-header">
            <h3 class="chart-title">
              <el-icon><PieChart /></el-icon>
              分类分布
            </h3>
          </div>
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>
        
        <!-- 存放位置分布 -->
        <div class="chart-card">
          <div class="chart-header">
            <h3 class="chart-title">
              <el-icon><Location /></el-icon>
              存放位置分布
            </h3>
          </div>
          <div ref="locationChartRef" class="chart-container"></div>
        </div>
        
        <!-- 到期趋势 -->
        <div class="chart-card chart-card--full">
          <div class="chart-header">
            <h3 class="chart-title">
              <el-icon><TrendCharts /></el-icon>
              到期趋势（未来30天）
            </h3>
          </div>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </div>
      
      <!-- 导出操作 -->
      <div class="export-section card">
        <h3 class="section-title">数据导出</h3>
        <div class="export-buttons">
          <el-button type="primary" :icon="Download" @click="exportInventory">
            导出库存清单
          </el-button>
          <el-button type="danger" :icon="Download" @click="exportExpired">
            导出过期清单
          </el-button>
        </div>
      </div>
    </div>
    
    <MobileTabBar />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import {
  Box,
  WarningFilled,
  Timer,
  Collection,
  PieChart,
  Location,
  TrendCharts,
  Download
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import AppHeader from '../components/AppHeader.vue'
import MobileTabBar from '../components/MobileTabBar.vue'

// 图表DOM引用
const categoryChartRef = ref(null)
const locationChartRef = ref(null)
const trendChartRef = ref(null)

// 图表实例
let categoryChart = null
let locationChart = null
let trendChart = null

// 概览数据
const overview = ref({
  totalItems: 156,
  expiredItems: 8,
  expiringItems: 23,
  categoryCount: 12
})

// 分类数据
const categoryData = [
  { name: '食品', value: 45 },
  { name: '饮料', value: 32 },
  { name: '日用品', value: 28 },
  { name: '化妆品', value: 18 },
  { name: '药品', value: 15 },
  { name: '其他', value: 18 }
]

// 位置数据
const locationData = [
  { name: '冰箱', value: 52 },
  { name: '储物柜', value: 38 },
  { name: '厨房', value: 35 },
  { name: '卧室', value: 18 },
  { name: '浴室', value: 13 }
]

// 趋势数据
const trendDates = Array.from({ length: 30 }, (_, i) => {
  const date = new Date()
  date.setDate(date.getDate() + i)
  return `${date.getMonth() + 1}/${date.getDate()}`
})

const trendData = [
  2, 3, 1, 4, 2, 5, 3, 2, 4, 1,
  3, 2, 5, 4, 2, 3, 1, 4, 2, 3,
  5, 2, 4, 1, 3, 2, 4, 5, 2, 3
]

// 初始化分类分布图表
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
      right: '5%',
      top: 'center',
      textStyle: {
        color: '#666'
      }
    },
    color: ['#4ECDC4', '#FFB347', '#FF6B6B', '#95E1D3', '#F38181', '#AA96DA'],
    series: [
      {
        name: '分类分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: categoryData
      }
    ]
  }
  categoryChart.setOption(option)
}

// 初始化位置分布图表
const initLocationChart = () => {
  if (!locationChartRef.value) return
  
  locationChart = echarts.init(locationChartRef.value)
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
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0'
        }
      }
    },
    yAxis: {
      type: 'category',
      data: locationData.map(item => item.name).reverse(),
      axisLine: { show: false },
      axisTick: { show: false }
    },
    color: ['#4ECDC4'],
    series: [
      {
        name: '物品数量',
        type: 'bar',
        data: locationData.map(item => item.value).reverse(),
        barWidth: '60%',
        itemStyle: {
          borderRadius: [0, 4, 4, 0]
        }
      }
    ]
  }
  locationChart.setOption(option)
}

// 初始化趋势图表
const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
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
      boundaryGap: false,
      data: trendDates,
      axisLine: {
        lineStyle: {
          color: '#e0e0e0'
        }
      },
      axisLabel: {
        color: '#999',
        interval: 4
      }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0'
        }
      }
    },
    color: ['#FF6B6B'],
    series: [
      {
        name: '到期数量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        sampling: 'average',
        itemStyle: {
          color: '#FF6B6B'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 107, 107, 0.3)' },
            { offset: 1, color: 'rgba(255, 107, 107, 0.05)' }
          ])
        },
        data: trendData
      }
    ]
  }
  trendChart.setOption(option)
}

// 处理窗口大小变化
const handleResize = () => {
  categoryChart?.resize()
  locationChart?.resize()
  trendChart?.resize()
}

// 导出库存清单
const exportInventory = () => {
  // TODO: 调用导出API
  // await api.exportInventory()
  ElMessage.success('库存清单导出成功')
}

// 导出过期清单
const exportExpired = () => {
  // TODO: 调用导出API
  // await api.exportExpired()
  ElMessage.success('过期清单导出成功')
}

onMounted(() => {
  initCategoryChart()
  initLocationChart()
  initTrendChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  categoryChart?.dispose()
  locationChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.statistics-content {
  padding: 16px;
  max-width: 1200px;
  margin: 0 auto;
  padding-bottom: 100px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow-sm);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--border-radius);
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.chart-card {
  background: var(--bg-card);
  border-radius: var(--border-radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.chart-card--full {
  grid-column: span 2;
}

.chart-header {
  margin-bottom: 16px;
}

.chart-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.chart-container {
  width: 100%;
  height: 300px;
}

.chart-card--full .chart-container {
  height: 250px;
}

.export-section {
  padding: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 16px 0;
  padding-left: 12px;
  border-left: 4px solid var(--primary-color);
}

.export-buttons {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.export-buttons .el-button {
  height: 44px;
  padding: 0 24px;
}

@media (max-width: 768px) {
  .statistics-content {
    padding: 12px;
  }
  
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .stat-card {
    padding: 16px;
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .chart-card--full {
    grid-column: span 1;
  }
  
  .chart-container {
    height: 250px;
  }
  
  .export-buttons {
    flex-direction: column;
  }
  
  .export-buttons .el-button {
    width: 100%;
  }
}
</style>
