<template>
  <div class="home-page">
    <div class="hero-section">
      <div class="hero-content">
        <h1>实验室预约系统</h1>
        <p class="hero-desc">减少排队等待，透明可查，科学管理实验资源</p>
        <div class="hero-search">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索实验室名称、位置、设备..."
            size="large"
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="$router.push('/labs')">
            浏览实验室
          </el-button>
          <el-button size="large" @click="$router.push('/register')" v-if="!userStore.isLoggedIn()">
            立即注册
          </el-button>
        </div>
      </div>
    </div>

    <div class="features-section">
      <h2 class="section-title">快捷操作</h2>
      <el-row :gutter="24">
        <el-col :span="8">
          <el-card shadow="hover" class="feature-card" @click="$router.push('/labs')">
            <div class="feature-icon lab-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="#409eff" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2" stroke-linejoin="round"/>
                <line x1="9" y1="3" x2="9" y2="21"/>
                <line x1="15" y1="3" x2="15" y2="21"/>
                <line x1="3" y1="9" x2="21" y2="9"/>
              </svg>
            </div>
            <h3>实验室浏览</h3>
            <p>查看所有实验室的详细信息，包括位置、设备、容量等</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="feature-card" @click="handleReserveClick">
            <div class="feature-icon calendar-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="#67c23a" stroke-width="2">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                <line x1="16" y1="2" x2="16" y2="6"/>
                <line x1="8" y1="2" x2="8" y2="6"/>
                <line x1="3" y1="10" x2="21" y2="10"/>
              </svg>
            </div>
            <h3>在线预约</h3>
            <p>选择日期和时间段，一键提交实验室使用预约申请</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="feature-card" @click="handleProfileClick">
            <div class="feature-icon check-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="#e6a23c" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="16 10 10 16 8 14" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
            <h3>个人中心</h3>
            <p>查看预约记录，包括已预约、待审核和已取消的预约</p>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="labs-preview">
      <h2 class="section-title">热门实验室</h2>
      <el-row :gutter="20">
        <el-col :span="8" v-for="lab in labs.slice(0, 3)" :key="lab.id">
          <el-card shadow="hover" class="lab-card" @click="$router.push(`/lab/${lab.id}`)">
            <div class="lab-card-header">
              <h3>{{ lab.name }}</h3>
              <el-tag :type="lab.status === 1 ? 'success' : 'danger'" size="small">
                {{ lab.status === 1 ? '可用' : '不可用' }}
              </el-tag>
            </div>
            <p class="lab-location">📍 {{ lab.location }}</p>
            <p class="lab-capacity">👥 容纳 {{ lab.capacity }} 人</p>
            <p class="lab-equipment">🔧 {{ lab.equipment }}</p>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getLabList } from '../api/lab'
import { useUserStore } from '../stores/user'

const router = useRouter()

const userStore = useUserStore()
const labs = ref([])
const searchKeyword = ref('')

const handleSearch = () => {
  const keyword = searchKeyword.value.trim()
  if (!keyword) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push({ path: '/labs', query: { keyword } })
}

const handleReserveClick = () => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录后再进行预约')
    router.push('/login')
    return
  }
  router.push('/labs')
}

const handleProfileClick = () => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录后查看个人中心')
    router.push('/login')
    return
  }
  router.push('/profile')
}

onMounted(async () => {
  try {
    const res = await getLabList()
    labs.value = res.data
  } catch (e) {
    // 静默处理
  }
})
</script>

<style scoped>
.hero-section {
  /* 使用背景图片 */
  background: url('/hero-bg.jpg') center/cover no-repeat;
  background-size: cover;
  background-position: center;
  border-radius: 16px;
  padding: 80px 60px;
  color: #fff;
  margin-bottom: 24px;
  position: relative;
  min-height: 300px;
}

.hero-section::before {
  /* 渐变遮罩层，确保文字可读 */
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-radius: 16px;
  z-index: 0;
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-content h1 {
  font-size: 42px;
  margin-bottom: 16px;
  font-weight: 700;
}

.hero-desc {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 24px;
  max-width: 500px;
}

.hero-search {
  margin-bottom: 24px;
  max-width: 520px;
}

.hero-search :deep(.search-input) {
  --el-input-bg-color: rgba(255, 255, 255, 0.95);
  --el-input-border-color: transparent;
  --el-input-hover-border-color: #409eff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.hero-search :deep(.el-input__wrapper) {
  border-radius: 12px 0 0 12px;
  padding: 4px 16px;
}

.hero-search :deep(.el-input-group__append) {
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 0 12px 12px 0;
  padding: 0 20px;
}

.hero-search :deep(.el-input-group__append .el-button) {
  color: #fff;
  font-weight: 500;
}

.hero-search :deep(.el-input-group__append:hover) {
  background: #66b1ff;
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #303133;
}

.features-section {
  margin-bottom: 24px;
}

.feature-card {
  text-align: center;
  padding: 24px 20px;
  cursor: pointer;
  transition: transform 0.3s;
  height: 240px;  /* 固定高度确保卡片大小一致 */
  border-radius: 16px;  /* 增加圆角 */
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.feature-card:hover {
  transform: translateY(-4px);
}

.feature-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
  transition: all 0.3s ease;
}

.feature-icon svg {
  width: 28px;
  height: 28px;
}

/* 实验室浏览图标 - 蓝色科技感 */
.lab-icon {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(64, 158, 255, 0.05) 100%);
  border: 1px solid rgba(64, 158, 255, 0.3);
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.2);
}

/* 在线预约图标 - 绿色科技感 */
.calendar-icon {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(103, 194, 58, 0.05) 100%);
  border: 1px solid rgba(103, 194, 58, 0.3);
  box-shadow: 0 4px 15px rgba(103, 194, 58, 0.2);
}

/* 审核管理图标 - 橙色科技感 */
.check-icon {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.1) 0%, rgba(230, 162, 60, 0.05) 100%);
  border: 1px solid rgba(230, 162, 60, 0.3);
  box-shadow: 0 4px 15px rgba(230, 162, 60, 0.2);
}

.feature-card:hover .feature-icon {
  transform: scale(1.1);
}

.feature-card h3 {
  font-size: 18px;
  margin-bottom: 8px;
  color: #303133;
}

.feature-card p {
  color: #909399;
  font-size: 14px;
  line-height: 1.6;
}

.labs-preview {
  margin-bottom: 24px;
}

.lab-card {
  cursor: pointer;
  transition: transform 0.3s;
  height: 180px;  /* 固定高度确保卡片大小一致 */
  border-radius: 16px;  /* 增加圆角 */
}

.lab-card:hover {
  transform: translateY(-4px);
}

.lab-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.lab-card-header h3 {
  font-size: 16px;
  color: #303133;
}

.lab-location,
.lab-capacity,
.lab-equipment {
  font-size: 13px;
  color: #606266;
  margin-bottom: 6px;
}
</style>
