<template>
  <div class="notices-page">
    <h1 class="page-title">系统公告</h1>

    <div class="notice-list">
      <el-card
        v-for="notice in notices"
        :key="notice.id"
        class="notice-card"
        shadow="hover"
      >
        <div class="notice-header">
          <div class="notice-title-row">
            <el-tag :type="getTagType(notice.type)" size="small">{{ getTypeName(notice.type) }}</el-tag>
            <h3 class="notice-title">{{ notice.title }}</h3>
          </div>
          <span class="notice-date">{{ formatDate(notice.createTime) }}</span>
        </div>
        <div class="notice-body">
          <p>{{ notice.content }}</p>
        </div>
      </el-card>
    </div>

    <el-empty v-if="notices.length === 0" description="暂无公告" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNoticeList } from '../api/notice'

const notices = ref([])

const getTypeName = (type) => {
  const map = {
    important: '重要',
    notice: '通知',
    info: '信息',
    warning: '提醒'
  }
  return map[type] || '通知'
}

const getTagType = (type) => {
  const map = {
    important: 'danger',
    notice: 'primary',
    info: 'success',
    warning: 'warning'
  }
  return map[type] || 'info'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.replace('T', ' ').substring(0, 10)
}

onMounted(async () => {
  try {
    const res = await getNoticeList()
    notices.value = res.data
  } catch (e) {
    // 静默处理
  }
})
</script>

<style scoped>
.notices-page {
  max-width: 900px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 24px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notice-card {
  border-radius: 12px;
  transition: transform 0.3s;
}

.notice-card:hover {
  transform: translateY(-2px);
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notice-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.notice-date {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
}

.notice-body {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}

.notice-body p {
  margin: 0;
}
</style>