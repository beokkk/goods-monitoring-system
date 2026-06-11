<template>
  <div class="item-detail-container">
    <el-card shadow="hover" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>物品详情</span>
          <el-button type="text" @click="$router.back()">返回列表</el-button>
        </div>
      </template>

      <div v-if="item" class="detail-content">
        <el-row :gutter="40">
          <el-col :span="12">
            <div class="info-section">
              <h2 class="item-name">{{ item.name }}</h2>
              <div class="item-brand" v-if="item.brand">品牌：{{ item.brand }}</div>

              <div v-if="item.imageUrl" class="item-image">
                <el-image
                  :src="getImageUrl(item.imageUrl)"
                  fit="cover"
                  :preview-src-list="[getImageUrl(item.imageUrl)]"
                >
                  <template #error>
                    <div class="image-error">图片加载失败</div>
                  </template>
                </el-image>
              </div>

              <el-descriptions :column="1" border>
                <el-descriptions-item label="分类">{{ item.categoryName || '未分类' }}</el-descriptions-item>
                <el-descriptions-item label="位置">{{ item.locationName || '未指定' }}</el-descriptions-item>
                <el-descriptions-item label="单价">¥{{ item.price }}</el-descriptions-item>
                <el-descriptions-item label="总数量">{{ item.quantity }} {{ item.unit }}</el-descriptions-item>
                <el-descriptions-item label="保质期至">{{ item.expiryDate }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="item.status === 0 ? 'success' : item.status === 1 ? 'warning' : 'danger'">
                    {{ item.statusText }}
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </el-col>

          <el-col :span="12">
            <div class="action-section">
              <el-card shadow="never" class="inventory-card">
                <template #header>
                  <div class="card-header">
                    <span>库存分布</span>
                  </div>
                </template>
                <div class="inventory-stats">
                  <div class="stat-item available">
                    <div class="stat-icon">🟢</div>
                    <div class="stat-info">
                      <div class="stat-label">可用</div>
                      <div class="stat-value">{{ item.availableQuantity || 0 }} {{ item.unit }}</div>
                    </div>
                  </div>
                  <div class="stat-item pending">
                    <div class="stat-icon">🟡</div>
                    <div class="stat-info">
                      <div class="stat-label">待审核</div>
                      <div class="stat-value">{{ item.pendingQuantity || 0 }} {{ item.unit }}</div>
                    </div>
                  </div>
                  <div class="stat-item selling">
                    <div class="stat-icon">🔵</div>
                    <div class="stat-info">
                      <div class="stat-label">出售中</div>
                      <div class="stat-value">{{ item.sellingQuantity || 0 }} {{ item.unit }}</div>
                    </div>
                  </div>
                  <div class="stat-item sold">
                    <div class="stat-icon">🔴</div>
                    <div class="stat-info">
                      <div class="stat-label">已售出</div>
                      <div class="stat-value">{{ item.soldQuantity || 0 }} {{ item.unit }}</div>
                    </div>
                  </div>
                </div>
              </el-card>

              <el-card shadow="never" class="actions-card" style="margin-top: 20px;">
                <div class="button-group">
                  <el-button type="primary" @click="$router.push(`/items/edit/${itemId}`)">编辑物品</el-button>
                  <el-button type="success" @click="handleConsume">消耗/使用</el-button>
                  <el-button type="warning" @click="$router.push({ path: '/sale/publish', query: { itemId: itemId } })">发布到出售市场</el-button>
                  <el-button type="danger" @click="handleDelete">删除物品</el-button>
                </div>
              </el-card>

              <div class="notes-section" v-if="item.notes">
                <h3>备注信息</h3>
                <p>{{ item.notes }}</p>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <el-dialog v-model="consumeDialogVisible" title="消耗物品" width="400px">
      <el-form :model="consumeForm">
        <el-form-item label="消耗数量">
          <el-input-number v-model="consumeForm.quantity" :min="1" :max="item.quantity" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="consumeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConsume">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import itemApi from '@/api/item'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const item = ref(null)
const consumeDialogVisible = ref(false)
const consumeForm = reactive({ quantity: 1 })

const itemId = route.params.id

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await itemApi.getDetail(itemId)
    item.value = res.data || res
  } catch (error) {
    ElMessage.error('获取详情失败')
  } finally {
    loading.value = false
  }
}

const handleConsume = () => {
  consumeForm.quantity = 1
  consumeDialogVisible.value = true
}

const submitConsume = async () => {
  try {
    await itemApi.consumeItem({ itemId: parseInt(itemId), quantity: consumeForm.quantity })
    ElMessage.success('消耗成功')
    consumeDialogVisible.value = false
    fetchDetail()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确认删除此物品吗？', '警告', { type: 'warning' })
    await itemApi.deleteItem(itemId)
    ElMessage.success('删除成功')
    router.push('/items')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.item-detail-container { max-width: 1200px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.item-name { margin: 0 0 10px; font-size: 24px; }
.item-brand { color: #909399; margin-bottom: 15px; font-size: 14px; }
.button-group { display: flex; flex-direction: column; gap: 15px; }
.notes-section { margin-top: 20px; background: #f9fafc; padding: 15px; border-radius: 4px; }

.item-image {
  margin: 15px 0;
  border-radius: 8px;
  overflow: hidden;
}

.item-image :deep(.el-image) {
  width: 100%;
  height: 200px;
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 200px;
  background: #f5f7fa;
  color: #909399;
  font-size: 14px;
}

.inventory-card {
  margin-bottom: 20px;
}

.inventory-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  background: #f5f7fa;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 24px;
  margin-right: 12px;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.stat-item.available {
  background: #f0f9ff;
  border-left: 4px solid #409eff;
}

.stat-item.pending {
  background: #fff7e6;
  border-left: 4px solid #e6a23c;
}

.stat-item.selling {
  background: #e8f4ff;
  border-left: 4px solid #67c23a;
}

.stat-item.sold {
  background: #fef0f0;
  border-left: 4px solid #f56c6c;
}
</style>

