<template>
    <div class="system-logs">
      <el-card shadow="hover">
        <template #header>
          <div class="card-header">
            <h2>系统日志</h2>
            <div class="header-actions">
              <el-select v-model="filterStatus" placeholder="请求状态" clearable style="width: 120px">
                <el-option label="成功" value="SUCCESS" />
                <el-option label="失败" value="FAIL" />
              </el-select>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 240px"
              />
              <el-button type="primary" @click="handleSearch">
                搜索
              </el-button>
            </div>
          </div>
        </template>

        <el-table v-loading="loading" :data="logList" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="createTime" label="时间" width="180">
            <template #default="{ row }">
              {{ row.createTime ? row.createTime.replace('T', ' ').substring(0, 19) : '' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'">
                {{ row.status === 'SUCCESS' ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="module" label="模块" width="120" />
          <el-table-column prop="operation" label="操作" width="150" />
          <el-table-column prop="userName" label="操作用户" width="120" />
          <el-table-column prop="message" label="内容" min-width="300" show-overflow-tooltip />
          <el-table-column prop="ip" label="IP地址" width="140" />
          <el-table-column prop="duration" label="耗时" width="100">
            <template #default="{ row }">
              {{ row.duration ? row.duration + 'ms' : '-' }}
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.size"
            :page-sizes="[20, 50, 100]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </el-card>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'

const loading = ref(false)
const logList = ref([])
const filterStatus = ref('')
const dateRange = ref([])
const pagination = ref({ page: 1, size: 20, total: 0 })

const fetchLogs = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      size: pagination.value.size
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await adminApi.getLogs(params)
    const data = res.data || res
    logList.value = data.records || []
    pagination.value.total = data.total || 0
  } catch (error) {
    console.error('获取日志失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.value.page = 1
  fetchLogs()
}

const handlePageChange = (page) => {
  pagination.value.page = page
  fetchLogs()
}

const handleSizeChange = (size) => {
  pagination.value.size = size
  pagination.value.page = 1
  fetchLogs()
}

onMounted(fetchLogs)
</script>

<style scoped>
.system-logs {
  padding-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
