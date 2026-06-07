<template>
  <div class="notices-page">
    <div class="page-banner">
      <div class="banner-content">
        <h1 class="banner-title">系统公告</h1>
        <p class="banner-desc">了解实验室最新动态与重要通知</p>
      </div>
      <div class="banner-decoration">
        <div class="deco-circle deco-1"></div>
        <div class="deco-circle deco-2"></div>
        <div class="deco-circle deco-3"></div>
      </div>
    </div>

    <div class="notice-list">
      <div
        v-for="notice in notices"
        :key="notice.id"
        class="notice-card"
        :class="'notice-' + notice.type"
        @click="openDetail(notice)"
      >
        <div class="card-accent"></div>
        <div class="card-body">
          <div class="notice-header">
            <div class="notice-title-row">
              <span class="type-badge" :class="'badge-' + notice.type">{{ getTypeName(notice.type) }}</span>
              <h3 class="notice-title">{{ notice.title }}</h3>
            </div>
            <span class="notice-date">{{ formatDate(notice.createTime) }}</span>
          </div>
          <div class="notice-body">
            <p>{{ notice.content }}</p>
          </div>
          <div class="notice-footer">
            <div class="notice-author">
              <div class="author-avatar">{{ (notice.username || '?')[0] }}</div>
              <span>{{ notice.username }}</span>
            </div>
            <div class="notice-actions">
              <span class="action-item" :class="{ 'is-liked': likedNotices.has(notice.id) }" @click.stop="handleLike(notice)">
                <svg class="icon-heart" :class="{ 'is-liked': likedNotices.has(notice.id) }" viewBox="0 0 1024 1024" width="16" height="16"><path d="M923 283.6c-13.4-31.1-32.6-58.9-56.9-82.8-24.3-23.8-52.5-42.4-84-55.5-32.5-13.5-66.9-20.3-102.4-20.3-49.3 0-97.4 13.5-139.2 39-10 6.1-19.5 12.8-28.5 20.1-9-7.3-18.5-14-28.5-20.1-41.8-25.5-89.9-39-139.2-39-35.5 0-69.9 6.8-102.4 20.3-31.4 13-59.7 31.7-84 55.5-24.4 23.9-43.5 51.7-56.9 82.8-13.9 32.3-21 66.6-21 101.9 0 33.3 6.8 68 20.3 103.3 11.3 29.5 27.5 60.1 48.2 91 32.8 48.9 77.7 99.9 133.4 151.6 92.7 86.3 184.4 147.5 188.1 150.1l23.8 15.7c9.5 6.3 21.8 6.3 31.3 0l23.8-15.7c3.7-2.6 95.3-63.8 188.1-150.1 55.7-51.7 100.6-102.7 133.4-151.6 20.7-30.9 37-61.5 48.2-91 13.5-35.3 20.3-70 20.3-103.3 0.1-35.3-7-69.6-20.9-101.9z" fill="currentColor"/></svg>
                <span class="like-count">{{ notice.likes || 0 }}</span>
              </span>
              <span class="action-item" @click.stop="openDetail(notice)">
                <el-icon><ChatDotRound /></el-icon>
                <span>{{ notice.commentCount || 0 }}</span>
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="notices.length === 0" description="暂无公告" />

    <el-dialog v-model="detailVisible" width="720px" top="5vh" class="detail-dialog">
      <template #header>
        <div class="dialog-header">
          <span class="type-badge" :class="'badge-' + currentNotice?.type">{{ getTypeName(currentNotice?.type) }}</span>
          <span class="dialog-title">{{ currentNotice?.title }}</span>
        </div>
      </template>
      <div class="detail-meta">
        <div class="meta-author">
          <div class="author-avatar-lg">{{ (currentNotice?.username || '?')[0] }}</div>
          <div>
            <div class="meta-name">{{ currentNotice?.username }}</div>
            <div class="meta-time">{{ formatDate(currentNotice?.createTime) }}</div>
          </div>
        </div>
        <el-button :type="likedNotices.has(currentNotice?.id) ? 'danger' : 'default'" round @click="handleLike(currentNotice)">
          <svg class="icon-heart" :class="{ 'is-liked': likedNotices.has(currentNotice?.id) }" viewBox="0 0 1024 1024" width="14" height="14" style="margin-right: 4px;"><path d="M923 283.6c-13.4-31.1-32.6-58.9-56.9-82.8-24.3-23.8-52.5-42.4-84-55.5-32.5-13.5-66.9-20.3-102.4-20.3-49.3 0-97.4 13.5-139.2 39-10 6.1-19.5 12.8-28.5 20.1-9-7.3-18.5-14-28.5-20.1-41.8-25.5-89.9-39-139.2-39-35.5 0-69.9 6.8-102.4 20.3-31.4 13-59.7 31.7-84 55.5-24.4 23.9-43.5 51.7-56.9 82.8-13.9 32.3-21 66.6-21 101.9 0 33.3 6.8 68 20.3 103.3 11.3 29.5 27.5 60.1 48.2 91 32.8 48.9 77.7 99.9 133.4 151.6 92.7 86.3 184.4 147.5 188.1 150.1l23.8 15.7c9.5 6.3 21.8 6.3 31.3 0l23.8-15.7c3.7-2.6 95.3-63.8 188.1-150.1 55.7-51.7 100.6-102.7 133.4-151.6 20.7-30.9 37-61.5 48.2-91 13.5-35.3 20.3-70 20.3-103.3 0.1-35.3-7-69.6-20.9-101.9z" fill="currentColor"/></svg>
          {{ likedNotices.has(currentNotice?.id) ? '已点赞' : '点赞' }} {{ currentNotice?.likes || 0 }}
        </el-button>
      </div>
      <div class="detail-content">{{ currentNotice?.content }}</div>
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
          <el-button type="primary" round @click="submitComment" :loading="commentSubmitting" style="margin-top: 8px;">
            发表评论
          </el-button>
        </div>
        <el-alert v-else title="请先登录后评论" type="info" :closable="false" show-icon style="margin-bottom: 16px;" />
        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <div class="comment-avatar">{{ (c.username || '?')[0] }}</div>
            <div class="comment-body">
              <div class="comment-item-header">
                <span class="comment-user">{{ c.username }}</span>
                <span class="comment-time">{{ formatDate(c.createTime) }}</span>
              </div>
              <div class="comment-item-content">{{ c.content }}</div>
            </div>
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
    // 更新当前公告的评论数
    if (currentNotice.value.commentCount !== undefined) {
      currentNotice.value.commentCount += 1
    } else {
      currentNotice.value.commentCount = 1
    }
    // 同步更新列表中的评论数
    const noticeInList = notices.value.find(n => n.id === currentNotice.value.id)
    if (noticeInList) {
      noticeInList.commentCount = currentNotice.value.commentCount
    }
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

.page-banner {
  background: linear-gradient(180deg, #0a192f 0%, #112240 50%, #0d2137 100%);
  border-radius: 16px;
  padding: 40px 48px;
  margin-bottom: 32px;
  position: relative;
  overflow: hidden;
  color: #fff;
  box-shadow: inset 0 0 60px rgba(0, 150, 255, 0.1), 0 0 20px rgba(0, 150, 255, 0.05);
}

.banner-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px 0;
  letter-spacing: 1px;
}

.banner-desc {
  font-size: 16px;
  opacity: 0.85;
  margin: 0;
}

.banner-decoration {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 300px;
  pointer-events: none;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.deco-1 { width: 200px; height: 200px; top: -60px; right: -40px; }
.deco-2 { width: 120px; height: 120px; bottom: -30px; right: 80px; }
.deco-3 { width: 80px; height: 80px; top: 30px; right: 160px; background: rgba(255, 255, 255, 0.05); }

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.notice-card {
  background: #fff;
  border-radius: 14px;
  display: flex;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.notice-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-accent {
  width: 5px;
  flex-shrink: 0;
}

.notice-important .card-accent { background: linear-gradient(180deg, #f56c6c, #e6363a); }
.notice-notice .card-accent { background: linear-gradient(180deg, #409eff, #2b7de9); }
.notice-info .card-accent { background: linear-gradient(180deg, #67c23a, #4caf50); }
.notice-warning .card-accent { background: linear-gradient(180deg, #e6a23c, #f5a623); }

.card-body {
  flex: 1;
  padding: 24px 28px;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.type-badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  flex-shrink: 0;
}

.badge-important { background: rgba(245, 108, 108, 0.12); color: #f56c6c; }
.badge-notice { background: rgba(64, 158, 255, 0.12); color: #409eff; }
.badge-info { background: rgba(103, 194, 58, 0.12); color: #67c23a; }
.badge-warning { background: rgba(230, 162, 60, 0.12); color: #e6a23c; }

.notice-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-date {
  font-size: 13px;
  color: #c0c4cc;
  white-space: nowrap;
  flex-shrink: 0;
  margin-left: 16px;
}

.notice-body {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}

.notice-body p {
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #f5f5f5;
}

.notice-author {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #909399;
}

.author-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}

.notice-actions {
  display: flex;
  gap: 20px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #c0c4cc;
  cursor: pointer;
  transition: color 0.2s;
}

.action-item:hover {
  color: #409eff;
}

.icon-heart {
  flex-shrink: 0;
  color: #dcdfe6;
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

.like-count {
  font-variant-numeric: tabular-nums;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
}

.detail-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.meta-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-avatar-lg {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 600;
}

.meta-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.meta-time {
  font-size: 13px;
  color: #c0c4cc;
  margin-top: 2px;
}

.detail-content {
  font-size: 15px;
  color: #303133;
  line-height: 2;
  margin-bottom: 20px;
  padding: 20px;
  background: #fafbfc;
  border-radius: 10px;
}

.comment-section {
  margin-top: 8px;
}

.comment-title {
  font-size: 16px;
  color: #303133;
  margin: 0 0 16px 0;
  font-weight: 600;
}

.comment-input {
  margin-bottom: 20px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 14px 16px;
  background: #f8f9fb;
  border-radius: 10px;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #764ba2);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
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
