<template>
  <div class="seller-profile" v-loading="loading">
    <!-- 卖家信息卡片 -->
    <el-card shadow="hover" class="seller-info-card">
      <div class="seller-header">
        <el-avatar :size="80" :src="sellerInfo?.avatar">
          {{ sellerInfo?.nickname?.charAt(0) || sellerInfo?.username?.charAt(0) }}
        </el-avatar>
        <div class="seller-detail">
          <h2 class="seller-name">{{ sellerInfo?.nickname || sellerInfo?.username }}</h2>
          <p class="seller-joined">加入时间：{{ sellerInfo?.createTime || '未知' }}</p>
        </div>
      </div>
      <div class="seller-stats">
        <div class="stat-item">
          <span class="stat-number">{{ onsaleList.length }}</span>
          <span class="stat-label">在售商品</span>
        </div>
      </div>
    </el-card>

    <!-- 商品展示区 -->
    <el-card shadow="hover" class="sales-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <el-radio-group v-model="activeTab" @change="handleTabChange">
            <el-radio-button label="onsale">在售商品</el-radio-button>
            <el-radio-button label="history">已售/下架</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div v-loading="salesLoading">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in displayList" :key="item.id">
            <el-card shadow="hover" class="sale-card">
              <div class="sale-image" @click="goToDetail(item.id)">
                <el-image
                  v-if="item.images && item.images.length > 0"
                  :src="item.images[0]"
                  fit="cover"
                  style="width: 100%; height: 180px"
                >
                  <template #error><div class="image-slot">暂无图片</div></template>
                </el-image>
                <div v-else class="image-slot">暂无图片</div>
              </div>
              <div class="sale-info">
                <h3 class="sale-title" @click="goToDetail(item.id)">{{ item.title }}</h3>
                <div class="sale-price">¥{{ item.price }}</div>

                <div class="sale-status">
                  <el-tag v-if="activeTab === 'onsale'" type="success" size="small">在售</el-tag>
                  <el-tag v-else-if="item.status === 3" type="info" size="small">已售出</el-tag>
                  <el-tag v-else-if="item.status === 4" type="danger" size="small">已下架</el-tag>
                </div>

                <div v-if="activeTab === 'history'" class="action-area">
                  <el-button type="danger" link size="small" @click="handleDelete(item.id)">删除</el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="!salesLoading && displayList.length === 0" description="暂无相关商品" />
      </div>

      <el-pagination
        v-if="total > 0"
        v-model:current-page="pageNum"
        :total="total"
        :page-size="pageSize"
        layout="prev, pager, next"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { saleApi } from '@/api/sale'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const salesLoading = ref(false)
const activeTab = ref('onsale')
const pageNum = ref(1)
const pageSize = 12
const total = ref(0)

const sellerInfo = ref({})
const onsaleList = ref([])
const historyList = ref([])

const displayList = computed(() => {
  return activeTab.value === 'onsale' ? onsaleList.value : historyList.value
})

const fetchData = async () => {
  salesLoading.value = true
  try {
    const userId = parseInt(route.params.userId)
    let res
    if (activeTab.value === 'onsale') {
      res = await saleApi.getSellerSales(userId, { pageNum: pageNum.value, pageSize })
    } else {
      res = await saleApi.getSellerHistory(userId, { pageNum: pageNum.value, pageSize })
    }
    const data = res.data || res
    if (activeTab.value === 'onsale') onsaleList.value = data.records || []
    else historyList.value = data.records || []

    total.value = data.total || 0

    if (displayList.value.length > 0) {
      sellerInfo.value = {
        nickname: displayList.value[0].sellerName,
        avatar: displayList.value[0].sellerAvatar
      }
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    salesLoading.value = false
  }
}

const handleTabChange = () => {
  pageNum.value = 1
  fetchData()
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要永久删除此商品吗？', '提示', { type: 'warning' })
    await saleApi.deleteSale(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const goToDetail = (id) => {
  router.push(`/sale/${id}`)
}

onMounted(() => fetchData())
</script>

<style scoped>
.seller-profile { padding: 20px; max-width: 1400px; margin: 0 auto; }
.seller-info-card { margin-bottom: 20px; }
.seller-header { display: flex; align-items: center; gap: 24px; margin-bottom: 24px; }
.seller-detail { flex: 1; }
.seller-name { margin: 0 0 8px; font-size: 24px; color: #303133; }
.seller-joined { margin: 0; color: #909399; font-size: 14px; }
.seller-stats { display: flex; gap: 40px; padding-top: 20px; border-top: 1px solid #ebeef5; }
.stat-item { text-align: center; }
.stat-number { display: block; font-size: 28px; font-weight: 600; color: #409eff; margin-bottom: 4px; }
.stat-label { font-size: 14px; color: #909399; }
.card-header { font-size: 18px; font-weight: 600; }
.sale-card { margin-bottom: 20px; cursor: pointer; transition: all 0.3s; }
.sale-card:hover { transform: translateY(-5px); }
.sale-image { width: 100%; height: 180px; overflow: hidden; border-radius: 4px; margin-bottom: 12px; }
.image-slot { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; background: #f5f7fa; color: #909399; }
.sale-title { font-size: 14px; margin: 0 0 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.sale-price { font-size: 20px; color: #f56c6c; font-weight: bold; margin-bottom: 8px; }
.sale-status { margin: 8px 0; }
.action-area { margin-top: 8px; text-align: right; }
</style>
