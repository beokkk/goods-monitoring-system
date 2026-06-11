<template>
  <div class="item-form">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑物品' : '添加物品' }}</span>
        </div>
      </template>

      <div v-if="isDataReady">
        <el-form ref="formRef" :model="itemForm" label-width="120px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="物品名称" required>
                <el-input v-model="itemForm.name" placeholder="请输入物品名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="分类" required>
                <el-select
                  v-model="itemForm.categoryId"
                  placeholder="请选择分类"
                  filterable
                  allow-create
                  style="width: 100%"
                >
                  <el-option
                    v-for="cat in categories"
                    :key="cat.id"
                    :label="cat.name"
                    :value="cat.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="品牌">
                <el-input v-model="itemForm.brand" placeholder="请输入品牌" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="保质期截止日" required>
                <el-date-picker
                  v-model="itemForm.expiryDate"
                  type="date"
                  placeholder="选择日期"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="数量">
                <el-input-number v-model="itemForm.quantity" :min="1" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="单位">
                <el-input v-model="itemForm.unit" placeholder="如：个、瓶、盒" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="单价">
                <el-input-number v-model="itemForm.price" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="提醒天数">
                <el-input-number v-model="itemForm.remindDays" :min="1" :max="365" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="备注">
            <el-input v-model="itemForm.remark" type="textarea" :rows="3" placeholder="可选填" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="submitForm">提交保存</el-button>
            <el-button @click="$router.back()">返回</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div v-else class="loading-container">
        <p>正在加载数据...</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const isDataReady = ref(false)

const categories = ref([])

const itemForm = reactive({
  id: null,
  name: '',
  categoryId: undefined,
  brand: '',
  price: 0,
  expiryDate: '',
  quantity: 1,
  unit: '个',
  locationId: undefined,
  remark: '',
  remindDays: 7
})

onMounted(async () => {
  const token = localStorage.getItem('token')
  const headers = { Authorization: `Bearer ${token}` }

  try {
    const [catRes] = await Promise.all([
      axios.get('/api/categories', { headers })
    ])

    categories.value = catRes.data.data || catRes.data || []

    if (isEdit.value) {
      const detailRes = await axios.get(`/api/items/${route.params.id}`, { headers })
      const detail = detailRes.data.data || detailRes.data

      itemForm.id = detail.id
      itemForm.name = detail.name || ''
      itemForm.brand = detail.brand || ''
      itemForm.price = detail.price || 0
      itemForm.quantity = detail.quantity || 1
      itemForm.unit = detail.unit || '个'
      itemForm.remark = detail.remark || ''
      itemForm.remindDays = detail.remindDays || 7

      if (detail.expiryDate) itemForm.expiryDate = detail.expiryDate.split('T')[0]

      itemForm.categoryId = detail.categoryId
      itemForm.locationId = detail.locationId
    }

    isDataReady.value = true

  } catch (error) {
    console.error('加载失败', error)
    ElMessage.error('页面加载失败')
    isDataReady.value = true
  }
})

const submitForm = () => {
  if (!itemForm.name) { ElMessage.warning('请输入物品名称'); return }
  if (!itemForm.categoryId) { ElMessage.warning('请选择分类'); return }
  if (!itemForm.expiryDate) { ElMessage.warning('请选择保质期截止日'); return }

  const token = localStorage.getItem('token')
  const headers = { Authorization: `Bearer ${token}` }

  const api = isEdit.value ? axios.put : axios.post
  const url = isEdit.value ? `/api/items/${itemForm.id}` : '/api/items'

  api(url, itemForm, { headers })
    .then(() => {
      ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
      router.push('/items')
    })
    .catch(() => ElMessage.error('保存失败'))
}
</script>

<style scoped>
.item-form { max-width: 900px; margin: 0 auto; padding-top: 20px; }
.loading-container { padding: 50px; text-align: center; color: #999; }
</style>

