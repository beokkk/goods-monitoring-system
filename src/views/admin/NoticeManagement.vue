<template>
  <div class="notice-management">
    <el-row :gutter="20">
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover">
          <template #header>
            <h3>发布公告</h3>
          </template>
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="80px"
          >
            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入公告标题" />
            </el-form-item>
            <el-form-item label="内容" prop="content">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="6"
                placeholder="请输入公告内容"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSubmit">
                发布公告
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <h3>公告列表</h3>
              <el-button type="primary" @click="fetchNotices">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>

          <el-timeline v-loading="loading">
            <el-timeline-item
              v-for="notice in noticeList"
              :key="notice.id"
              :timestamp="formatDate(notice.createTime, 'YYYY-MM-DD HH:mm')"
              placement="top"
            >
              <el-card>
                <template #header>
                  <div class="notice-header">
                    <span class="notice-title">{{ notice.title }}</span>
                    <el-button
                      type="danger"
                      link
                      size="small"
                      @click="handleDelete(notice)"
                    >
                      删除
                    </el-button>
                  </div>
                </template>
                <p class="notice-content">{{ notice.content }}</p>
                <div class="notice-footer">
                  <span class="notice-author">发布者: {{ notice.authorName }}</span>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>

          <el-empty v-if="!loading && noticeList.length === 0" description="暂无公告" />

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :total="pagination.total"
              layout="total, prev, pager, next"
              @current-change="handlePageChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { adminApi } from '@/api'
import { formatDate } from '@/utils/date'
import { required } from '@/utils/validators'
import { ElMessage, ElMessageBox } from 'element-plus'

const formRef = ref(null)
const submitting = ref(false)
const loading = ref(false)
const noticeList = ref([])
const pagination = ref({ page: 1, size: 10, total: 0 })

const form = ref({
  title: '',
  content: ''
})

const rules = {
  title: [required('请输入公告标题')],
  content: [required('请输入公告内容')]
}

const fetchNotices = async () => {
  loading.value = true
  try {
    const data = await adminApi.getAnnouncements({
      page: pagination.value.page,
      size: pagination.value.size
    })
    noticeList.value = data.records || []
    pagination.value.total = data.total || 0
  } catch (error) {
    console.error('获取公告列表失败:', error)
  } finally {
    loading.value = false
  }
}
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await adminApi.createAnnouncement(form.value)
        ElMessage.success('发布成功')
        resetForm()
        fetchNotices()
      } catch (error) {
        console.error('发布失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const resetForm = () => {
  form.value = { title: '', content: '' }
  formRef.value?.resetFields()
}

const handleDelete = async (notice) => {
  try {
    await ElMessageBox.confirm('确定要删除这条公告吗？', '确认删除', { type: 'warning' })
    await adminApi.deleteAnnouncement(notice.id)
    ElMessage.success('删除成功')
    fetchNotices()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handlePageChange = (page) => {
  pagination.value.page = page
  fetchNotices()
}

onMounted(fetchNotices)
</script>

<style scoped>
.notice-management {
  padding-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 16px;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-title {
  font-weight: 600;
  font-size: 15px;
}

.notice-content {
  color: #666;
  line-height: 1.6;
  margin: 0;
}

.notice-footer {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.notice-author {
  font-size: 12px;
  color: #999;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
