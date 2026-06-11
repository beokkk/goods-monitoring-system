<template>
  <div class="sale-audit">
    <el-card shadow="hover">
      <template #header>
        <span>出售审核管理</span>
      </template>

      <el-form :model="queryParams" inline style="margin-bottom: 20px">
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核拒绝" :value="2" />
            <el-option label="已售出" :value="3" />
            <el-option label="已下架" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="saleList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column prop="sellerName" label="卖家" width="120" />
        <el-table-column label="图片" width="120">
          <template #default="{ row }">
            <div v-if="row.images && row.images.length > 0" style="cursor: pointer" @click="handlePreviewImage(row.images)">
              <el-image
                :src="row.images[0]"
                fit="cover"
                style="width: 60px; height: 60px"
              >
                <template #error>
                  <div class="image-slot">无图</div>
                </template>
              </el-image>
            </div>
            <span v-else>无图</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="condition" label="成色" width="100" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleViewDetail(row)">查看详情</el-button>
            <el-button
              v-if="row.status === 0"
              size="small"
              type="success"
              @click="handleAudit(row, true)"
            >通过</el-button>
            <el-button
              v-if="row.status === 0"
              size="small"
              type="danger"
              @click="handleAudit(row, false)"
            >拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="total > 0"
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchSales"
        @current-change="fetchSales"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="出售详情" width="700px">
      <div v-if="currentSale" class="sale-detail">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="image-gallery">
              <div v-if="currentSale.images && currentSale.images.length > 0" style="cursor: pointer" @click="handlePreviewImage(currentSale.images)">
                <el-image
                  :src="currentSale.images[currentImage]"
                  fit="cover"
                  style="width: 100%; height: 300px"
                >
                  <template #error>
                    <div class="image-slot">暂无图片</div>
                  </template>
                </el-image>
              </div>
              <div v-else class="image-slot">暂无图片</div>
              <div class="thumbnail-list" v-if="currentSale.images && currentSale.images.length > 1">
                <div
                  v-for="(img, index) in currentSale.images"
                  :key="index"
                  class="thumbnail"
                  :class="{ active: currentImage === index }"
                  @click="currentImage = index"
                >
                  <el-image :src="img" fit="cover" style="width: 100%; height: 100%" />
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <h3>{{ currentSale.title }}</h3>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="卖家">{{ currentSale.sellerName }}</el-descriptions-item>
              <el-descriptions-item label="价格">¥{{ currentSale.price }}</el-descriptions-item>
              <el-descriptions-item label="成色">{{ currentSale.condition }}</el-descriptions-item>
              <el-descriptions-item label="数量">{{ currentSale.quantity }}</el-descriptions-item>
              <el-descriptions-item label="可议价">
                {{ currentSale.negotiable ? '是' : '否' }}
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="getStatusType(currentSale.status)">
                  {{ getStatusText(currentSale.status) }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
            <div class="description-section">
              <h4>商品描述</h4>
              <p>{{ currentSale.description || '暂无描述' }}</p>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-dialog>

    <!-- 图片预览组件 -->
    <el-image-viewer
      v-if="previewVisible"
      :url-list="previewImages"
      @close="previewVisible = false"
    />

    <!-- 审核对话框 -->
    <el-dialog v-model="auditDialogVisible" :title="auditForm.approved ? '审核通过' : '审核拒绝'" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="审核备注">
          <el-input
            v-model="auditForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入审核备注（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { saleApi } from '@/api/sale'
import { ElMessage } from 'element-plus'
import { ElImageViewer } from 'element-plus'

const loading = ref(false)
const saleList = ref([])
const total = ref(0)
const detailVisible = ref(false)
const auditDialogVisible = ref(false)
const currentSale = ref(null)
const currentImage = ref(0)

const previewVisible = ref(false)
const previewImages = ref([])

const queryParams = reactive({
  keyword: '',
  status: 0,
  pageNum: 1,
  pageSize: 10
})

const auditForm = reactive({
  approved: true,
  remark: ''
})

const fetchSales = async () => {
  loading.value = true
  try {
    const res = await saleApi.getPendingSales(queryParams)
    const data = res.data || res
    saleList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchSales()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.status = 0
  queryParams.pageNum = 1
  fetchSales()
}

const handleViewDetail = (row) => {
  currentSale.value = row
  currentImage.value = 0
  detailVisible.value = true
}

const handlePreviewImage = (images) => {
  previewImages.value = images
  previewVisible.value = true
}

const handleAudit = (row, approved) => {
  currentSale.value = row
  auditForm.approved = approved
  auditForm.remark = ''
  auditDialogVisible.value = true
}

const submitAudit = async () => {
  try {
    await saleApi.auditSale(currentSale.value.id, auditForm.approved, auditForm.remark)
    ElMessage.success('审核成功')
    auditDialogVisible.value = false
    fetchSales()
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info',
    4: 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    0: '待审核',
    1: '审核通过',
    2: '审核拒绝',
    3: '已售出',
    4: '已下架'
  }
  return textMap[status] || '未知'
}

onMounted(() => {
  fetchSales()
})
</script>

<style scoped>
.sale-audit {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.image-slot {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
  font-size: 12px;
}

.sale-detail {
  padding: 10px 0;
}

.image-gallery {
  margin-bottom: 20px;
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.thumbnail {
  width: 60px;
  height: 60px;
  border: 2px solid transparent;
  border-radius: 4px;
  cursor: pointer;
  overflow: hidden;
}

.thumbnail.active {
  border-color: #409eff;
}

.description-section {
  margin-top: 20px;
}

.description-section h4 {
  margin-bottom: 8px;
}

.description-section p {
  line-height: 1.6;
  color: #606266;
  white-space: pre-wrap;
}
</style>
