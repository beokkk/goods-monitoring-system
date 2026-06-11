<template>
  <div class="my-sales">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>我的出售</span>
          <el-button type="primary" @click="$router.push('/sale/publish')">发布新出售</el-button>
        </div>
      </template>

      <!-- 大分类 Tab -->
      <el-tabs v-model="mainTab" @tab-click="handleMainTabClick">

        <!-- Tab 1: 我发布的商品 -->
        <el-tab-pane label="我发布的商品" name="listings">
          <div style="margin-bottom: 16px">
            <el-radio-group v-model="statusFilter" @change="fetchListings">
              <el-radio-button :label="null">全部</el-radio-button>
              <el-radio-button :label="1">审核通过</el-radio-button>
              <el-radio-button :label="3">已售出</el-radio-button>
              <el-radio-button :label="4">已下架</el-radio-button>
            </el-radio-group>
          </div>

          <el-table :data="listingList" v-loading="loading" style="width: 100%">
            <el-table-column prop="title" label="标题" min-width="200" />
            <el-table-column prop="price" label="价格" width="120">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="quantity" label="库存" width="80" />
            <el-table-column prop="statusText" label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 3 || row.status === 4" type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
                <el-button type="primary" size="small" @click="$router.push(`/sale/${row.id}`)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- Tab 2: 卖出记录（订单） -->
        <el-tab-pane label="卖出记录" name="orders">
          <el-table :data="orderList" v-loading="loading" style="width: 100%">
            <el-table-column prop="saleTitle" label="商品" min-width="200" />
            <el-table-column prop="buyerName" label="买家" width="120" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="price" label="总价" width="120">
              <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="statusText" label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <!-- 状态 1：待发货 -->
                <el-button v-if="row.status === 1" type="success" size="small" @click="handleShip(row.id)">发货</el-button>
                <!-- 状态 1, 2：可取消/退款 -->
                <el-button v-if="row.status === 1 || row.status === 2" type="danger" size="small" @click="handleCancel(row.id)">取消订单</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <el-pagination
        v-if="total > 0"
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="refreshData"
        @current-change="refreshData"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { saleApi } from '@/api/sale'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const mainTab = ref('listings') // listings | orders
const listingList = ref([])
const orderList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const statusFilter = ref(null)

const refreshData = async () => {
  if (mainTab.value === 'listings') fetchListings()
  else fetchOrders()
}

const fetchListings = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (statusFilter.value !== null) params.status = statusFilter.value
    const res = await saleApi.getMySales(params)
    const data = res.data || res
    listingList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await saleApi.getSellerOrders({ pageNum: pageNum.value, pageSize: pageSize.value })
    const data = res.data || res
    orderList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleMainTabClick = () => {
  pageNum.value = 1
  refreshData()
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要永久删除此商品吗？', '提示', { type: 'warning' })
    await saleApi.deleteSale(id)
    ElMessage.success('删除成功')
    fetchListings()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleShip = async (id) => {
  try {
    await ElMessageBox.confirm('确认已发货吗？', '提示')
    await saleApi.shipOrder(id)
    ElMessage.success('已发货')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消此订单并退款给买家吗？', '提示', { type: 'warning' })
    await saleApi.cancelTransaction(id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

const getStatusType = (status) => {
  const map = { 1: 'success', 2: 'primary', 3: 'info', 4: 'danger' }
  return map[status] || 'info'
}

onMounted(() => fetchListings())
</script>
