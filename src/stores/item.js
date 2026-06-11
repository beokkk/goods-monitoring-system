import { defineStore } from 'pinia'
import { ref } from 'vue'
import { itemApi } from '@/api'

export const useItemStore = defineStore('item', () => {
  // 状态
  const items = ref([])
  const loading = ref(false)
  const pagination = ref({
    page: 1,
    size: 12,
    total: 0
  })
  const categories = ref([])
  const locations = ref([])

  // 获取物品列表
  const fetchItems = async (params = {}) => {
    loading.value = true
    try {
      // 组装参数，确保页码正确
      const queryParams = {
        pageNum: pagination.value.page,
        pageSize: pagination.value.size,
        ...params
      }

      const data = await itemApi.getList(queryParams)

      // 兼容后端返回格式
      items.value = data.list || data.records || []
      pagination.value.total = data.total || 0
    } catch (error) {
      console.error('获取物品列表失败:', error)
      items.value = []
    } finally {
      loading.value = false
    }
  }

  // 获取分类列表
  const fetchCategories = async () => {
    try {
      categories.value = await itemApi.getCategories()
    } catch (error) {
      console.error('获取分类失败:', error)
    }
  }

  // 获取位置列表
  const fetchLocations = async () => {
    try {
      locations.value = await itemApi.getLocations()
    } catch (error) {
      console.error('获取位置失败:', error)
    }
  }

  // 删除物品
  const deleteItem = async (id) => {
    await itemApi.deleteItem(id)
    // 删除成功后刷新列表
    await fetchItems()
  }

  return {
    items,
    loading,
    pagination,
    categories,
    locations,
    fetchItems,
    fetchCategories,
    fetchLocations,
    deleteItem,
    // 辅助设置页码
    setPage: (page) => { pagination.value.page = page },
    setPageSize: (size) => { pagination.value.size = size; pagination.value.page = 1 }
  }
})
