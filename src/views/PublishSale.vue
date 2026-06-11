<template>
  <div class="publish-sale">
    <el-card shadow="hover">
      <template #header>
        <span>发布出售</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" v-loading="loading">
        <el-form-item label="选择物品" prop="itemId">
          <el-select
            v-model="form.itemId"
            placeholder="请选择要出售的物品"
            filterable
            style="width: 100%"
            @change="handleItemChange"
          >
            <el-option
              v-for="item in myItems"
              :key="item.id"
              :label="`${item.name} (库存: ${item.quantity})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="出售标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：全新未拆封，低价出" />
        </el-form-item>

        <el-form-item label="出售价格" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" placeholder="元" style="width: 100%" />
        </el-form-item>

        <el-form-item label="出售数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" :max="maxQuantity" style="width: 100%" />
        </el-form-item>

        <el-form-item label="成色" prop="condition">
          <el-select v-model="form.condition" placeholder="请选择成色" style="width: 100%">
            <el-option label="全新" value="全新" />
            <el-option label="95新" value="95新" />
            <el-option label="9成新" value="9成新" />
            <el-option label="8成新" value="8成新" />
            <el-option label="二手" value="二手" />
          </el-select>
        </el-form-item>

        <el-form-item label="是否可议价">
          <el-switch v-model="form.negotiable" />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" rows="4" placeholder="描述一下物品状况、转手原因等" />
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

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submitForm">发布出售</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import itemApi from '@/api/item'
import { saleApi } from '@/api/sale'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const myItems = ref([])
const maxQuantity = ref(10)
const fileList = ref([])
const uploadedUrls = ref([])

const uploadUrl = '/api/sale/upload-image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const form = reactive({
  itemId: null,
  title: '',
  price: null,
  quantity: 1,
  condition: '全新',
  description: '',
  negotiable: false,
  images: []
})

const rules = {
  itemId: [{ required: true, message: '请选择物品', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }]
}

const fetchMyItems = async () => {
  try {
    console.log('开始获取物品列表...')
    const res = await itemApi.getList({ pageSize: 100 })
    console.log('后端原始返回:', res)

    if (res && res.records) {
      myItems.value = res.records
      console.log('成功解析物品列表:', myItems.value)
    } else {
      console.error('未找到 records 字段')
      myItems.value = []
    }

  } catch (error) {
    console.error('获取物品列表异常:', error)
    ElMessage.error('加载物品列表失败')
  }
}

const handleItemChange = (val) => {
  console.log('选中物品 ID:', val)
  const item = myItems.value.find(i => i.id === val)
  if (item) {
    form.title = item.name
    form.price = item.price
    form.description = item.notes || ''
    maxQuantity.value = item.quantity || 1
    if (form.quantity > maxQuantity.value) {
      form.quantity = maxQuantity.value
    }
  }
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
    form.images = [...uploadedUrls.value]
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
    form.images = [...uploadedUrls.value]
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        console.log('提交出售数据:', form)
        await saleApi.publishSale(form)
        ElMessage.success('发布成功，请等待管理员审核')
        router.push('/my-sales')
      } catch (error) {
        console.error('发布失败:', error)
        ElMessage.error('发布失败：' + (error.response?.data?.message || error.message))
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(async () => {
  await fetchMyItems()

  const itemId = route.query.itemId
  if (itemId && myItems.value.length > 0) {
    const id = parseInt(itemId)
    form.itemId = id
    handleItemChange(id)
  }
})
</script>

<style scoped>
.publish-sale {
  max-width: 800px;
  margin: 20px auto;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
