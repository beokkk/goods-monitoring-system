<template>
  <div class="sale-market">
    <el-card shadow="hover" class="tab-card">
      <div class="tab-header">
        <div class="tab-item" :class="{ active: activeTab === 'market' }" @click="switchTab('market')">
          <el-icon><ShoppingBag /></el-icon> 出售市场
        </div>
        <div class="tab-item" :class="{ active: activeTab === 'favorites' }" @click="switchTab('favorites')">
          <el-icon><Star /></el-icon> 我的收藏
        </div>
        <div class="tab-item" :class="{ active: activeTab === 'my-sales' }" @click="switchTab('my-sales')">
          <el-icon><Document /></el-icon> 我的出售
        </div>
        <div class="tab-item" :class="{ active: activeTab === 'my-purchases' }" @click="switchTab('my-purchases')">
          <el-icon><ShoppingCart /></el-icon> 我的购买
        </div>
      </div>
    </el-card>

    <!-- 市场搜索栏 -->
    <el-card shadow="hover" class="search-card" v-if="activeTab === 'market'">
      <el-form :model="queryParams" inline>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索标题/描述" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="价格区间">
          <el-input-number v-model="queryParams.minPrice" :min="0" placeholder="最低价" style="width: 140px" @change="validatePriceRange" />
          <span style="margin: 0 8px">-</span>
          <el-input-number v-model="queryParams.maxPrice" :min="0" placeholder="最高价" style="width: 140px" @change="validatePriceRange" />
        </el-form-item>
        <el-form-item label="成色">
          <el-select v-model="queryParams.condition" placeholder="全部成色" clearable style="width: 120px">
            <el-option label="全新" value="全新" />
            <el-option label="95新" value="95新" />
            <el-option label="9成新" value="9成新" />
            <el-option label="二手" value="二手" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表/记录搜索栏 -->
    <el-card shadow="hover" class="search-card" v-if="activeTab === 'favorites' || activeTab === 'my-sales' || activeTab === 'my-purchases'">
      <el-form :model="queryParams" inline>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索标题..." clearable style="width: 200px" />
        </el-form-item>

        <!-- 仅在"我的出售"和"我的购买"显示排序选项 -->
        <template v-if="activeTab === 'my-sales' || activeTab === 'my-purchases'">
          <el-form-item label="排序方式">
            <el-select v-model="queryParams.sortField" style="width: 120px">
              <el-option label="发布时间" value="createTime" />
              <el-option label="价格" value="price" />
            </el-select>
          </el-form-item>
          <el-form-item label="排序顺序">
            <el-select v-model="queryParams.sortOrder" style="width: 120px">
              <el-option label="倒序" value="desc" />
              <el-option label="正序" value="asc" />
            </el-select>
          </el-form-item>
        </template>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="sale-list" v-loading="loading">
      <!-- 市场与收藏列表 -->
      <template v-if="activeTab === 'market' || activeTab === 'favorites'">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in displayList" :key="item.id">
            <el-card shadow="hover" class="sale-card" @click="goToDetail(item.id)">
              <div class="sale-image">
                <el-image
                  v-if="item.images && item.images.length > 0"
                  :src="getImageUrl(item.images[0])"
                  fit="cover"
                  style="width: 100%; height: 180px"
                >
                  <template #error>
                    <div class="image-slot">暂无图片</div>
                  </template>
                </el-image>
                <div v-else class="image-slot">暂无图片</div>
              </div>
              <div class="sale-info">
                <h3 class="sale-title">{{ item.title }}</h3>
                <div class="sale-price">¥{{ item.price }}</div>
                <div class="sale-meta">
                  <span v-if="item.sellerName"><el-icon><User /></el-icon> {{ item.sellerName }}</span>
                  <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
                </div>
                <div class="sale-tags">
                  <el-tag v-if="item.condition" size="small">{{ item.condition }}</el-tag>
                  <el-tag v-if="item.negotiable" type="warning" size="small">可议价</el-tag>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </template>

      <!-- 我的出售列表 -->
      <template v-if="activeTab === 'my-sales'">
        <el-table :data="mySalesList" style="width: 100%" v-loading="loading">
          <el-table-column prop="title" label="商品标题" min-width="200" />
          <el-table-column prop="price" label="价格" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="发布时间" width="180">
            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" @click.stop="editSale(row.id)">编辑</el-button>
              <el-button size="small" type="danger" @click.stop="deleteSale(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>

          <!-- 我的购买列表 -->
          <template v-if="activeTab === 'my-purchases'">
            <el-table :data="myPurchasesList" style="width: 100%" v-loading="loading">
              <el-table-column label="商品" min-width="200">
                <template #default="{ row }">
                  <el-link @click.stop="goToDetail(row.saleId)">{{ row.saleTitle || row.itemName }}</el-link>
                </template>
              </el-table-column>
              <el-table-column prop="sellerName" label="卖家" width="120" />
              <el-table-column label="数量" width="80">
                <template #default="{ row }">{{ row.quantity || 1 }}</template>
              </el-table-column>
              <el-table-column label="总价" width="120">
                <template #default="{ row }">¥{{ row.totalAmount || row.price * (row.quantity || 1) }}</template>
              </el-table-column>

              <!-- 【修改】根据 cancelType 显示不同状态 -->
              <el-table-column label="订单状态" width="120">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 4 && row.cancelType === 1" type="info">超时取消</el-tag>
                  <el-tag v-else-if="row.status === 4" type="danger">已取消</el-tag>
                  <el-tag v-else :type="getOrderStatusType(row.status)">{{ getOrderStatusText(row.status) }}</el-tag>
                </template>
              </el-table-column>

             <el-table-column label="下单时间" width="180">
                            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
                          </el-table-column>
                          <el-table-column label="取消时间" width="180" v-if="row.status === 4">
                            <template #default="{ row }">{{ formatTime(row.cancelTime) }}</template>
                          </el-table-column>
                          <el-table-column label="操作" width="200">
                <template #default="{ row }">
                  <el-button v-if="row.status === 2" size="small" type="primary" @click.stop="confirmReceipt(row.id)">确认收货</el-button>
                  <el-button v-if="row.status === 0 || row.status === 1" size="small" type="danger" @click.stop="cancelOrder(row.id)">取消订单</el-button>
                </template>
              </el-table-column>
            </el-table>
          </template>
      <el-empty v-if="!loading && displayList.length === 0 && activeTab !== 'my-sales' && activeTab !== 'my-purchases'" :description="emptyDescription" />
      <el-empty v-if="!loading && activeTab === 'my-sales' && mySalesList.length === 0" description="暂无出售记录" />
      <el-empty v-if="!loading && activeTab === 'my-purchases' && myPurchasesList.length === 0" description="暂无购买记录" />
    </div>

    <el-pagination
      v-if="total > 0"
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      :page-sizes="[12, 24, 36]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="fetchData"
      @current-change="fetchData"
      style="margin-top: 20px; justify-content: center"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { saleApi } from '@/api/sale'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, View, ShoppingBag, Star, Document } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('market')
const marketList = ref([])
const favoritesList = ref([])
const mySalesList = ref([])
const myPurchasesList = ref([])
const total = ref(0)

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return `http://localhost:8080${url}`
  return `http://localhost:8080/api/sale/images/${url}`
}

// 时间格式化函数
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}`
}

const displayList = computed(() => {
  if (activeTab.value === 'market') return marketList.value
  if (activeTab.value === 'favorites') return favoritesList.value
  return []
})

const emptyDescription = computed(() => {
  switch (activeTab.value) {
    case 'market': return '暂无出售信息'
    case 'favorites': return '暂无收藏商品'
    case 'my-sales': return '暂无出售记录'
    case 'my-purchases': return '暂无购买记录'
    default: return '暂无数据'
  }
})

const queryParams = reactive({
  keyword: '',
  minPrice: null,
  maxPrice: null,
  condition: '',
  sortField: 'createTime',
  sortOrder: 'desc',
  pageNum: 1,
  pageSize: 12
})

const validatePriceRange = () => {
  if (queryParams.minPrice !== null && queryParams.maxPrice !== null && queryParams.minPrice > queryParams.maxPrice) {
    ElMessage.warning('最低价不能高于最高价，已自动交换')
    const temp = queryParams.minPrice
    queryParams.minPrice = queryParams.maxPrice
    queryParams.maxPrice = temp
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    switch (activeTab.value) {
      case 'market': {
        const res = await saleApi.getSaleList(queryParams)
        const data = res.data || res
        marketList.value = data.records || []
        total.value = data.total || 0
        break
      }
      case 'favorites': {
        const res = await saleApi.getMyFavorites(queryParams)
        const data = res.data || res
        favoritesList.value = data.records || []
        total.value = data.total || 0
        break
      }
      case 'my-sales': {
        const res = await saleApi.getMySales(queryParams)
        const data = res.data || res
        mySalesList.value = data.records || []
        total.value = data.total || 0
        break
      }
      case 'my-purchases': {
        const res = await saleApi.getMyPurchases(queryParams)
        const data = res.data || res
        myPurchasesList.value = data.records || []
        total.value = data.total || 0
        break
      }
    }
  } catch (error) {
    ElMessage.error('加载失败: ' + (error.message || error))
  } finally {
    loading.value = false
  }
}

const switchTab = (tab) => {
  activeTab.value = tab
  queryParams.pageNum = 1
  fetchData()
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.minPrice = null
  queryParams.maxPrice = null
  queryParams.condition = ''
  queryParams.sortField = 'createTime'
  queryParams.sortOrder = 'desc'
  queryParams.pageNum = 1
  fetchData()
}

const goToDetail = (id) => {
  router.push(`/sale/${id}`)
}

const editSale = (id) => {
  router.push(`/sale/${id}`)
}

const deleteSale = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await saleApi.deleteSale(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const confirmReceipt = async (id) => {
  try {
    await ElMessageBox.confirm('确认已收到商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await saleApi.confirmReceipt(id)
    ElMessage.success('确认成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const cancelOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await saleApi.cancelTransaction(id)
    ElMessage.success('订单已取消')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    0: '待审核',
    1: '在售',
    2: '已下架',
    3: '已售出',
    4: '已拒绝'
  }
  return textMap[status] || '未知'
}

const getOrderStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'primary',
    2: 'warning',
    3: 'success',
    4: 'danger'
  }
  return typeMap[status] || 'info'
}

const getOrderStatusText = (status) => {
  const textMap = {
    0: '待支付',
    1: '待发货',
    2: '已发货',
    3: '已完成',
    4: '已取消'
  }
  return textMap[status] || '未知'
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.sale-market {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.tab-card {
  margin-bottom: 20px;
  padding: 0;
}

.tab-header {
  display: flex;
  border-bottom: 2px solid #ebeef5;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 16px;
  font-size: 16px;
  color: #606266;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.tab-item:hover {
  color: #409eff;
  background: #f5f7fa;
}

.tab-item.active {
  color: #409eff;
  border-bottom: 3px solid #409eff;
  font-weight: 600;
}

.search-card {
  margin-bottom: 20px;
}

.sale-list {
  min-height: 400px;
}

.sale-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.sale-card:hover {
  transform: translateY(-5px);
}

.sale-image {
  width: 100%;
  height: 180px;
  overflow: hidden;
  border-radius: 4px;
  margin-bottom: 12px;
}

.image-slot {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
}

.sale-title {
  font-size: 14px;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sale-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 8px;
}

.sale-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.sale-tags {
  display: flex;
  gap: 8px;
}
</style>
