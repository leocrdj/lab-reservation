<template>
  <div class="notices-page">
    <h1 class="page-title">系统公告</h1>

    <div class="notice-list">
      <el-card
        v-for="notice in notices"
        :key="notice.id"
        class="notice-card"
        shadow="hover"
        @click="openDetail(notice)"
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
        <div class="notice-footer">
          <span class="notice-author">{{ notice.username }}</span>
          <div class="notice-actions">
            <span class="action-item" :class="{ 'is-liked': likedNotices.has(notice.id) }" @click.stop="handleLike(notice)">
              <svg class="icon-heart" :class="{ 'is-liked': likedNotices.has(notice.id) }" viewBox="0 0 1024 1024" width="16" height="16"><path d="M923 283.6c-13.4-31.1-32.6-58.9-56.9-82.8-24.3-23.8-52.5-42.4-84-55.5-32.5-13.5-66.9-20.3-102.4-20.3-49.3 0-97.4 13.5-139.2 39-10 6.1-19.5 12.8-28.5 20.1-9-7.3-18.5-14-28.5-20.1-41.8-25.5-89.9-39-139.2-39-35.5 0-69.9 6.8-102.4 20.3-31.4 13-59.7 31.7-84 55.5-24.4 23.9-43.5 51.7-56.9 82.8-13.9 32.3-21 66.6-21 101.9 0 33.3 6.8 68 20.3 103.3 11.3 29.5 27.5 60.1 48.2 91 32.8 48.9 77.7 99.9 133.4 151.6 92.7 86.3 184.4 147.5 188.1 150.1l23.8 15.7c9.5 6.3 21.8 6.3 31.3 0l23.8-15.7c3.7-2.6 95.3-63.8 188.1-150.1 55.7-51.7 100.6-102.7 133.4-151.6 20.7-30.9 37-61.5 48.2-91 13.5-35.3 20.3-70 20.3-103.3 0.1-35.3-7-69.6-20.9-101.9z" fill="currentColor"/></svg>
              {{ notice.likes || 0 }}
            </span>
            <span class="action-item" @click.stop="openDetail(notice)">
              <el-icon><ChatDotRound /></el-icon>
              评论
            </span>
          </div>
        </div>
      </el-card>
    </div>

    <el-empty v-if="notices.length === 0" description="暂无公告" />

    <!-- 公告详情对话框 -->
    <el-dialog v-model="detailVisible" :title="currentNotice?.title" width="700px" top="5vh">
      <div class="detail-header">
        <el-tag :type="getTagType(currentNotice?.type)" size="small">{{ getTypeName(currentNotice?.type) }}</el-tag>
        <span class="detail-meta">
          {{ currentNotice?.username }} · {{ formatDate(currentNotice?.createTime) }}
        </span>
      </div>
      <div class="detail-content">{{ currentNotice?.content }}</div>
      <div class="detail-actions">
        <el-button :type="likedNotices.has(currentNotice?.id) ? 'danger' : 'default'" @click="handleLike(currentNotice)">
          <svg class="icon-heart" :class="{ 'is-liked': likedNotices.has(currentNotice?.id) }" viewBox="0 0 1024 1024" width="14" height="14" style="margin-right: 4px;"><path d="M923 283.6c-13.4-31.1-32.6-58.9-56.9-82.8-24.3-23.8-52.5-42.4-84-55.5-32.5-13.5-66.9-20.3-102.4-20.3-49.3 0-97.4 13.5-139.2 39-10 6.1-19.5 12.8-28.5 20.1-9-7.3-18.5-14-28.5-20.1-41.8-25.5-89.9-39-139.2-39-35.5 0-69.9 6.8-102.4 20.3-31.4 13-59.7 31.7-84 55.5-24.4 23.9-43.5 51.7-56.9 82.8-13.9 32.3-21 66.6-21 101.9 0 33.3 6.8 68 20.3 103.3 11.3 29.5 27.5 60.1 48.2 91 32.8 48.9 77.7 99.9 133.4 151.6 92.7 86.3 184.4 147.5 188.1 150.1l23.8 15.7c9.5 6.3 21.8 6.3 31.3 0l23.8-15.7c3.7-2.6 95.3-63.8 188.1-150.1 55.7-51.7 100.6-102.7 133.4-151.6 20.7-30.9 37-61.5 48.2-91 13.5-35.3 20.3-70 20.3-103.3 0.1-35.3-7-69.6-20.9-101.9z" fill="currentColor"/></svg>
          {{ likedNotices.has(currentNotice?.id) ? '已点赞' : '点赞' }} {{ currentNotice?.likes || 0 }}
        </el-button>
      </div>
      <el-divider />
      <div class="comment-section">
        <h4 class="comment-title">评论 ({{ comments.length }})</h4>
        <div class="comment-input" v-if="userStore.isLoggedIn()">
          <el-input
            v-model="commentText"
            placeholder="写下你的评论..."
            :rows="2"
            type="textarea"
          />
          <el-button type="primary" @click="submitComment" :loading="commentSubmitting" style="margin-top: 8px;">
            发表评论
          </el-button>
        </div>
        <el-alert v-else title="请先登录后评论" type="info" :closable="false" show-icon style="margin-bottom: 16px;" />
        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <div class="comment-item-header">
              <span class="comment-user">{{ c.username }}</span>
              <span class="comment-time">{{ formatDate(c.createTime) }}</span>
            </div>
            <div class="comment-item-content">{{ c.content }}</div>
          </div>
          <el-empty v-if="comments.length === 0" description="暂无评论" :image-size="60" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNoticeList, likeNotice, getLikeStatus, getComments, addComment } from '../api/notice'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { ChatDotRound } from '@element-plus/icons-vue'

const userStore = useUserStore()
const notices = ref([])
const detailVisible = ref(false)
const currentNotice = ref(null)
const comments = ref([])
const commentText = ref('')
const commentSubmitting = ref(false)
const likedNotices = ref(new Set())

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

const openDetail = async (notice) => {
  currentNotice.value = notice
  detailVisible.value = true
  commentText.value = ''
  // 查询当前用户是否已点赞
  if (userStore.isLoggedIn()) {
    try {
      const res = await getLikeStatus(notice.id, userStore.userInfo.userId)
      if (res.data) {
        likedNotices.value.add(notice.id)
      } else {
        likedNotices.value.delete(notice.id)
      }
    } catch (e) {}
  }
  try {
    const res = await getComments(notice.id)
    comments.value = res.data
  } catch (e) {}
}

const handleLike = async (notice) => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const res = await likeNotice(notice.id, userStore.userInfo.userId)
    const isLiked = res.data
    if (isLiked) {
      likedNotices.value.add(notice.id)
      notice.likes = (notice.likes || 0) + 1
      ElMessage.success('点赞成功')
    } else {
      likedNotices.value.delete(notice.id)
      notice.likes = Math.max((notice.likes || 0) - 1, 0)
      ElMessage.info('已取消点赞')
    }
  } catch (e) {}
}

const submitComment = async () => {
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentSubmitting.value = true
  try {
    await addComment({
      noticeId: currentNotice.value.id,
      userId: userStore.userInfo.userId,
      content: commentText.value.trim()
    })
    ElMessage.success('评论成功')
    commentText.value = ''
    const res = await getComments(currentNotice.value.id)
    comments.value = res.data
  } catch (e) {}
  finally {
    commentSubmitting.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getNoticeList()
    notices.value = res.data
    // 查询当前用户已点赞的公告
    if (userStore.isLoggedIn()) {
      for (const notice of notices.value) {
        try {
          const likeRes = await getLikeStatus(notice.id, userStore.userInfo.userId)
          if (likeRes.data) {
            likedNotices.value.add(notice.id)
          }
        } catch (e) {}
      }
    }
  } catch (e) {}
})
</script>

<style scoped>
.notices-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 32px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.notice-card {
  border-radius: 14px;
  transition: transform 0.3s;
  cursor: pointer;
}

.notice-card :deep(.el-card__body) {
  padding: 28px 32px;
}

.notice-card:hover {
  transform: translateY(-2px);
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.notice-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.notice-date {
  font-size: 15px;
  color: #909399;
  white-space: nowrap;
}

.notice-body {
  color: #606266;
  font-size: 16px;
  line-height: 2;
}

.notice-body p {
  margin: 0;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.notice-author {
  font-size: 14px;
  color: #909399;
}

.notice-actions {
  display: flex;
  gap: 20px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #909399;
  cursor: pointer;
  transition: color 0.2s;
}

.action-item:hover {
  color: #409eff;
}

.icon-heart {
  flex-shrink: 0;
  color: #c0c4cc;
  transition: all 0.3s;
}

.icon-heart.is-liked {
  color: #f56c6c;
}

.icon-heart:hover {
  transform: scale(1.2);
}

.action-item.is-liked {
  color: #f56c6c;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.detail-meta {
  font-size: 14px;
  color: #909399;
}

.detail-content {
  font-size: 16px;
  color: #303133;
  line-height: 2;
  margin-bottom: 20px;
}

.detail-actions {
  display: flex;
  gap: 12px;
}

.comment-section {
  margin-top: 8px;
}

.comment-title {
  font-size: 16px;
  color: #303133;
  margin: 0 0 16px 0;
}

.comment-input {
  margin-bottom: 20px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.comment-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.comment-user {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #c0c4cc;
}

.comment-item-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}
</style>
