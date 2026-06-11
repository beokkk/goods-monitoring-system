<template>
  <div class="sale-detail" v-loading="loading">
    <el-card shadow="hover">
      <el-row :gutter="40">
        <!-- 左侧图片 -->
        <el-col :span="12">
          <div class="image-gallery">
            <el-image
              v-if="saleDetail.images && saleDetail.images.length > 0"
              :src="getImageUrl(saleDetail.images[0])"
              :preview-src-list="saleDetail.images.map(url => getImageUrl(url))"
              :initial-index="currentImage"
              fit="cover"
              style="width: 100%; height: 400px; cursor: pointer;"
            >
              <template #error>
                <div class="image-slot">暂无图片</div>
              </template>
            </el-image>
            <div v-else class="image-slot">暂无图片</div>

            <!-- 缩略图列表 -->
            <div class="thumbnail-list" v-if="saleDetail.images && saleDetail.images.length > 1">
              <div
                v-for="(img, index) in saleDetail.images"
                :key="index"
                class="thumbnail"
                :class="{ active: currentImage === index }"
                @click="currentImage = index"
              >
                <el-image :src="getImageUrl(img)" fit="cover" style="width: 100%; height: 100%" />
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧信息 -->
        <el-col :span="12">
          <h1 class="detail-title">{{ saleDetail.title }}</h1>
          <div class="detail-price">¥{{ saleDetail.price }}</div>

          <!-- 卖家信息卡片 -->
          <div class="seller-info" v-if="!isOwnItem">
            <div class="seller-card" @click="goToSellerProfile">
              <el-avatar :size="50" :src="saleDetail.sellerAvatar" class="seller-avatar" style="cursor: pointer;">
                {{ saleDetail.sellerName?.charAt(0) }}
              </el-avatar>
              <div class="seller-detail">
                <div class="seller-name">{{ saleDetail.sellerName }}</div>
                <div class="seller-action">查看卖家主页 <el-icon><ArrowRight /></el-icon></div>
              </div>
            </div>
          </div>

          <el-descriptions :column="1" border>
            <el-descriptions-item label="卖家">
              <span @click="goToSellerProfile" style="cursor: pointer; color: #409eff;">
                {{ saleDetail.sellerName }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="成色">{{ saleDetail.condition || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="数量">{{ saleDetail.quantity }}件</el-descriptions-item>
            <el-descriptions-item label="是否可议价">
              <el-tag :type="saleDetail.negotiable ? 'success' : 'info'">
                {{ saleDetail.negotiable ? '可议价' : '不可议价' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="浏览次数">{{ saleDetail.viewCount }}</el-descriptions-item>
            <el-descriptions-item label="收藏次数">{{ saleDetail.favoriteCount }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">{{ saleDetail.createTime }}</el-descriptions-item>
          </el-descriptions>

          <div class="action-buttons">
            <el-button
              v-if="!isOwnItem"
              type="primary"
              size="large"
              @click="handleBuy"
              :disabled="saleDetail.status !== 1"
            >
              立即购买
            </el-button>
            <el-button
              v-if="isOwnItem && saleDetail.status !== 0"
              type="warning"
              size="large"
              @click="handleEdit"
            >
              编辑商品
            </el-button>
            <el-button
              v-if="!isOwnItem"
              :type="saleDetail.isFavorite ? 'warning' : 'default'"
              size="large"
              @click="handleFavorite"
            >
              {{ saleDetail.isFavorite ? '已收藏' : '收藏' }}
            </el-button>
            <el-button
              v-if="!isOwnItem"
              type="success"
              size="large"
              @click="handleContactSeller"
            >
              联系卖家
            </el-button>
          </div>
        </el-col>
      </el-row>

      <!-- 描述 -->
      <el-divider />
      <div class="description-section">
        <h3>商品描述</h3>
        <p>{{ saleDetail.description || '暂无描述' }}</p>
      </div>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑商品" width="600px">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="100px">
        <el-form-item label="出售标题" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入标题" />
        </el-form-item>

        <el-form-item label="出售价格" prop="price">
          <el-input-number v-model="editForm.price" :min="0.01" :precision="2" placeholder="元" style="width: 100%" />
        </el-form-item>

        <el-form-item label="出售数量" prop="quantity">
          <el-input-number v-model="editForm.quantity" :min="1" style="width: 100%" />
        </el-form-item>

        <el-form-item label="成色" prop="condition">
          <el-select v-model="editForm.condition" placeholder="请选择成色" style="width: 100%">
            <el-option label="全新" value="全新" />
            <el-option label="95新" value="95新" />
            <el-option label="9成新" value="9成新" />
            <el-option label="8成新" value="8成新" />
            <el-option label="二手" value="二手" />
          </el-select>
        </el-form-item>

        <el-form-item label="是否可议价">
          <el-switch v-model="editForm.negotiable" />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input v-model="editForm.description" type="textarea" rows="4" placeholder="描述一下物品状况" />
        </el-form-item>

        <el-form-item label="上传图片">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            :before-upload="beforeUpload"
            :file-list="fileList"
            accept="image/*"
            :limit="5"
            name="file"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 JPG/PNG/GIF/WEBP 格式，最多5张，单张不超过10MB</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { saleApi } from '@/api/sale'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowRight } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const currentImage = ref(0)

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return `http://localhost:8080${url}`
  return `http://localhost:8080/api/sale/images/${url}`
}

const saleDetail = ref({
  id: null,
  title: '',
  price: 0,
  sellerName: '',
  sellerId: null,
  sellerAvatar: '',
  condition: '',
  quantity: 1,
  negotiable: false,
  viewCount: 0,
  favoriteCount: 0,
  isFavorite: false,
  createTime: '',
  images: [],
  description: '',
  status: 1
})

const isOwnItem = computed(() => {
  return saleDetail.value.sellerId === userStore.userInfo?.id
})

const editDialogVisible = ref(false)
const editFormRef = ref(null)
const fileList = ref([])
const uploadedUrls = ref([])

const uploadUrl = '/api/sale/upload-image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const editForm = ref({
  id: null,
  title: '',
  price: null,
  quantity: 1,
  condition: '',
  description: '',
  negotiable: false,
  images: []
})

const editRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }]
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await saleApi.getSaleDetail(route.params.id)
    saleDetail.value = res.data || res
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleBuy = async () => {
  if (saleDetail.value.status !== 1) {
    ElMessage.warning('该商品当前不可购买')
    return
  }

  try {
    const { value: quantity } = await ElMessageBox.prompt(
      `商品单价：¥${saleDetail.value.price}\n可用库存：${saleDetail.value.quantity}件\n请输入购买数量：`,
      '购买商品',
      {
        confirmButtonText: '下一步',
        cancelButtonText: '取消',
        inputPattern: /^[1-9]\d*$/,
        inputErrorMessage: '请输入有效数量',
        inputValue: '1'
      }
    )

    const buyQuantity = parseInt(quantity)
    if (buyQuantity > saleDetail.value.quantity) {
      ElMessage.error('购买数量超过可用库存')
      return
    }

    const totalPrice = (saleDetail.value.price * buyQuantity).toFixed(2)

    // 模拟支付弹窗
    await ElMessageBox.confirm(
      `商品名称：${saleDetail.value.title}\n购买数量：${buyQuantity}件\n支付总额：¥${totalPrice}\n\n点击确定模拟支付`,
      '模拟支付',
      {
        confirmButtonText: '立即支付',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

     await saleApi.payOrder(route.params.id, buyQuantity)
        ElMessage.success('支付成功！')
        // 跳转到"我的购买"页面
        router.push({
          path: '/sale-market',
          query: { tab: 'my-purchases' }
        })
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '购买失败')
        }
      }
    }


const handleFavorite = async () => {
  try {
    await saleApi.toggleFavorite(route.params.id)
    ElMessage.success(saleDetail.value.isFavorite ? '已取消收藏' : '收藏成功')
    fetchDetail()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleContactSeller = () => {
  if (!saleDetail.value.sellerId) {
    ElMessage.warning('卖家信息不存在')
    return
  }
  router.push({
    path: '/messages',
    query: {
      chatWith: saleDetail.value.sellerId,
      saleId: saleDetail.value.id,
      saleTitle: saleDetail.value.title
    }
  })
}

const goToSellerProfile = () => {
  if (saleDetail.value.sellerId) {
    router.push(`/seller/${saleDetail.value.sellerId}`)
  }
}

const handleEdit = () => {
  editForm.value = {
    id: saleDetail.value.id,
    title: saleDetail.value.title,
    price: saleDetail.value.price,
    quantity: saleDetail.value.quantity,
    condition: saleDetail.value.condition,
    description: saleDetail.value.description || '',
    negotiable: saleDetail.value.negotiable,
    images: [...(saleDetail.value.images || [])]
  }
  fileList.value = (saleDetail.value.images || []).map((url, index) => ({
    name: `image${index}`,
    url: url
  }))
  uploadedUrls.value = [...(saleDetail.value.images || [])]
  editDialogVisible.value = true
}

const beforeUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  const isImage = allowedTypes.includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF/WEBP 格式的图片')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response, uploadFile) => {
  if (response.code === 200) {
    uploadedUrls.value.push(response.data)
    editForm.value.images = [...uploadedUrls.value]
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

const handleRemove = (file) => {
  const index = fileList.value.indexOf(file)
  if (index !== -1 && uploadedUrls.value[index]) {
    const fileName = uploadedUrls.value[index].split('/').pop()
    saleApi.deleteImage(fileName).catch(() => {})
    uploadedUrls.value.splice(index, 1)
    editForm.value.images = [...uploadedUrls.value]
  }
}

const submitEdit = async () => {
  if (!editFormRef.value) return
  await editFormRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        const submitData = {
          itemId: saleDetail.value.itemId,
          title: editForm.value.title,
          price: editForm.value.price,
          quantity: editForm.value.quantity,
          condition: editForm.value.condition,
          description: editForm.value.description,
          negotiable: editForm.value.negotiable,
          images: editForm.value.images
        }
        await saleApi.updateSale(saleDetail.value.id, submitData)
        ElMessage.success('编辑成功，已重新提交审核')
        editDialogVisible.value = false
        fetchDetail()
      } catch (error) {
        ElMessage.error('编辑失败：' + (error.response?.data?.message || error.message))
      } finally {
        saving.value = false
      }
    }
  })
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.sale-detail {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.image-gallery {
  margin-bottom: 20px;
}

.image-slot {
  width: 100%;
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
  border-radius: 4px;
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.thumbnail {
  width: 80px;
  height: 80px;
  border: 2px solid transparent;
  border-radius: 4px;
  cursor: pointer;
  overflow: hidden;
}

.thumbnail.active {
  border-color: #409eff;
}

.detail-title {
  font-size: 24px;
  margin: 0 0 16px;
}

.detail-price {
  font-size: 32px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 24px;
}

.seller-info {
  margin-bottom: 20px;
}

.seller-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8f4f8 100%);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.seller-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.seller-avatar {
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.seller-detail {
  flex: 1;
}

.seller-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.seller-action {
  font-size: 13px;
  color: #409eff;
  display: flex;
  align-items: center;
  gap: 4px;
}

.action-buttons {
  margin-top: 24px;
  display: flex;
  gap: 16px;
}

.description-section {
  margin-top: 20px;
}

.description-section h3 {
  margin-bottom: 12px;
}

.description-section p {
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
