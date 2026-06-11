<template>
  <div class="items-page">
    <el-card shadow="hover" class="filter-card">
      <div class="filter-container">
        <el-input
          v-model="searchQuery"
          placeholder="搜索名称/品牌/备注"
          prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
        />

        <el-select v-model="filterCategory" placeholder="全部分类" clearable @change="handleSearch">
          <el-option v-for="cat in itemStore.categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>

        <el-select v-model="filterStatus" placeholder="全部状态" clearable @change="handleSearch">
          <el-option label="正常" value="0" />
          <el-option label="即将过期" value="1" />
          <el-option label="已过期" value="2" />
        </el-select>

        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" @click="$router.push('/items/add')">+ 添加物品</el-button>
      </div>
    </el-card>

    <div class="items-container" v-loading="itemStore.loading">
      <el-row :gutter="20" v-if="sortedItems.length > 0">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in sortedItems" :key="item.id" class="item-col">
          <el-card shadow="hover" class="item-card" @click="$router.push(`/items/${item.id}`)">
            <div class="item-header">
              <span class="item-name">{{ item.name }}</span>
              <el-tag :type="getStatusType(item.status)" size="small">{{ getStatusText(item.status) }}</el-tag>
            </div>

            <div class="item-body">
              <p><span class="label">分类:</span> {{ item.categoryName || '未分类' }}</p>
              <p><span class="label">数量:</span> {{ item.quantity }} {{ item.unit }}</p>
              <p><span class="label">过期:</span> {{ item.expiryDate }}</p>
              <p><span class="label">剩余:</span>
                <span :class="getDaysClass(item.expiryDate)">
                  {{ getDaysRemaining(item.expiryDate) }}
                </span>
              </p>
            </div>

            <div class="item-footer" @click.stop>
              <el-button size="small" type="primary" @click="handleEdit(item)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(item)">删除</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-else description="暂无物品，请点击右上角添加" />
    </div>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="itemStore.pagination.page"
        v-model:page-size="itemStore.pagination.size"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="itemStore.pagination.total"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useItemStore } from '@/stores/item'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const itemStore = useItemStore()

const searchQuery = ref('')
const filterCategory = ref('')
const filterStatus = ref('')

onMounted(async () => {
  await itemStore.fetchCategories()
  await itemStore.fetchLocations()
  fetchData()
})

const fetchData = () => {
  const params = {
    keyword: searchQuery.value,
    categoryId: filterCategory.value,
    status: filterStatus.value !== '' ? parseInt(filterStatus.value) : null
  }
  itemStore.fetchItems(params)
}

const handleSearch = () => {
  itemStore.setPage(1)
  fetchData()
}

const handleReset = () => {
  searchQuery.value = ''
  filterCategory.value = ''
  filterStatus.value = ''
  handleSearch()
}

const handleSizeChange = (size) => {
  itemStore.setPageSize(size)
  fetchData()
}

const handlePageChange = (page) => {
  itemStore.setPage(page)
  fetchData()
}

const handleEdit = (item) => {
  router.push(`/items/edit/${item.id}`)
}

const handleDelete = async (item) => {
  try {
    await ElMessageBox.confirm(`确定删除物品 "${item.name}" 吗？`, '警告', { type: 'warning' })
    await itemStore.deleteItem(item.id)
    ElMessage.success('删除成功')
  } catch (error) {
  }
}

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'success'
    case 1: return 'warning'
    case 2: return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '正常'
    case 1: return '即将过期'
    case 2: return '已过期'
    default: return '未知'
  }
}

const getDaysRemaining = (expiryDate) => {
  if (!expiryDate) return '未知'
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const expiry = new Date(expiryDate)
  const diffTime = expiry - today
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))

  if (diffDays < 0) return `已过期 ${Math.abs(diffDays)} 天`
  if (diffDays === 0) return '今天到期'
  return `还剩 ${diffDays} 天`
}

const getDaysClass = (expiryDate) => {
  if (!expiryDate) return ''
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const expiry = new Date(expiryDate)
  const diffDays = Math.ceil((expiry - today) / (1000 * 60 * 60 * 24))

  if (diffDays < 0) return 'days-expired'
  if (diffDays <= 7) return 'days-warning'
  return 'days-normal'
}

const sortedItems = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)

  const getRealDays = (item) => {
    if (!item.expiryDate) return 9999
    const expiry = new Date(item.expiryDate)
    return Math.ceil((expiry - today) / (1000 * 60 * 60 * 24))
  }

  return [...itemStore.items].sort((a, b) => {
    const daysA = getRealDays(a)
    const daysB = getRealDays(b)

    const getPriority = (days) => {
      if (days >= 0 && days <= 30) return 0
      if (days > 30) return 1
      return 2
    }

    const priorityA = getPriority(daysA)
    const priorityB = getPriority(daysB)

    if (priorityA !== priorityB) {
      return priorityA - priorityB
    }

    return daysA - daysB
  })
})
</script>

<style scoped>
.items-page {
  padding: 20px;
}
.filter-card {
  margin-bottom: 20px;
}
.filter-container {
  display: flex;
  gap: 15px;
  align-items: center;
  flex-wrap: wrap;
}
.filter-container .el-input, .filter-container .el-select {
  width: 200px;
}
.item-col {
  margin-bottom: 20px;
}
.item-card {
  cursor: pointer;
  transition: transform 0.2s;
}
.item-card:hover {
  transform: translateY(-5px);
}
.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.item-name {
  font-weight: bold;
  font-size: 16px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 70%;
}
.item-body p {
  margin: 5px 0;
  font-size: 14px;
  color: #666;
}
.label {
  color: #999;
  margin-right: 5px;
}
.item-footer {
  margin-top: 15px;
  border-top: 1px solid #eee;
  padding-top: 10px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
.days-expired {
  color: #f56c6c;
  font-weight: bold;
}
.days-warning {
  color: #e6a23c;
  font-weight: bold;
}
.days-normal {
  color: #67c23a;
  font-weight: bold;
}
</style>
