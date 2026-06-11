<template>
  <div class="my-purchases">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>我的购买</span>
        </div>
      </template>

      <el-table :data="purchaseList" v-loading="loading" style="width: 100%">
        <el-table-column prop="saleTitle" label="商品" min-width="200" />
        <el-table-column prop="price" label="单价" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="总价" width="100">
          <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="sellerName" label="卖家" width="120" />
        <el-table-column prop="statusText" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="购买时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <!-- 状态 1：已支付，可以取消（退款） -->
            <el-button v-if="row.status === 1" type="danger" size="small" @click="handleCancel(row.id)">取消订单</el-button>
            <!-- 状态 2：已发货，可以确认收货 -->
            <el-button v-if="row.status === 2" type="success" size="small" @click="handleConfirm(row.id)">确认收货</el-button>
            <!-- 查看详情 -->
            <el-button type="primary" link size="small" @click="$router.push(`/sale/${row.saleId}`)">查看商品</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="total > 0"
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchPurchases"
        @current-change="fetchPurchases"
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
const purchaseList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const fetchPurchases = async () => {
  loading.value = true
  try {
    const res = await saleApi.getMyPurchases({ pageNum: pageNum.value, pageSize: pageSize.value })
    const data = res.data || res
    purchaseList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消订单并退款吗？', '提示', { type: 'warning' })
    await saleApi.cancelTransaction(id)
    ElMessage.success('订单已取消，库存已恢复')
    fetchPurchases()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('取消失败')
  }
}

const handleConfirm = async (id) => {
  try {
    await ElMessageBox.confirm('确认已收到商品吗？', '提示', { type: 'success' })
    await saleApi.confirmReceipt(id)
    ElMessage.success('交易完成！')
    fetchPurchases()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

onMounted(() => fetchPurchases())
</script>
