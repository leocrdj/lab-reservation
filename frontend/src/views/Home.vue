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
          <el-card shadow="hover" class="feature-card lab-card-hover" @click="$router.push('/labs')">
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
          <el-card shadow="hover" class="feature-card notice-card-hover" @click="$router.push('/notices')">
            <div class="feature-icon notice-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="#67c23a" stroke-width="2">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
              </svg>
            </div>
            <h3>最近公告</h3>
            <p>查看系统最新公告通知，了解实验室动态与重要提醒</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="feature-card check-card-hover" @click="handleProfileClick">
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

    <div class="chart-section">
      <h2 class="section-title">数据分析</h2>
      <div class="stat-cards">
        <div class="stat-card stat-card--blue">
          <div class="stat-icon-wrap">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="9" y1="3" x2="9" y2="21"/><line x1="15" y1="3" x2="15" y2="21"/><line x1="3" y1="9" x2="21" y2="9"/></svg>
          </div>
          <div class="stat-number">{{ overview.labCount }}</div>
          <div class="stat-label">实验室总数</div>
        </div>
        <div class="stat-card stat-card--green">
          <div class="stat-icon-wrap">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>
          </div>
          <div class="stat-number">{{ overview.reservationCount }}</div>
          <div class="stat-label">预约总数</div>
        </div>
        <div class="stat-card stat-card--orange">
          <div class="stat-icon-wrap">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>
          </div>
          <div class="stat-number">{{ overview.noticeCount }}</div>
          <div class="stat-label">公告总数</div>
        </div>
        <div class="stat-card stat-card--purple">
          <div class="stat-icon-wrap">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
          </div>
          <div class="stat-number">{{ overview.userCount }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <span class="chart-title">各实验室预约数量</span>
            </template>
            <div ref="barChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <span class="chart-title">预约状态分布</span>
            </template>
            <div ref="pieChart1Ref" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <span class="chart-title">实验室状态</span>
            </template>
            <div ref="pieChart2Ref" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getLabList } from '../api/lab'
import { useUserStore } from '../stores/user'
import * as echarts from 'echarts'
import request from '../utils/request'

const router = useRouter()

const userStore = useUserStore()
const labs = ref([])
const searchKeyword = ref('')
const overview = ref({ labCount: 0, reservationCount: 0, noticeCount: 0, userCount: 0 })
const barChartRef = ref(null)
const pieChart1Ref = ref(null)
const pieChart2Ref = ref(null)
let barChart = null
let pieChart1 = null
let pieChart2 = null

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

const initBarChart = (data) => {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)
  const names = data.map(d => d.name)
  const values = data.map(d => d.value)
  barChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar',
      data: values,
      barWidth: '50%',
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409eff' },
          { offset: 1, color: '#a0cfff' }
        ])
      }
    }]
  })
}

const initPieChart1 = (data) => {
  if (!pieChart1Ref.value) return
  pieChart1 = echarts.init(pieChart1Ref.value)
  pieChart1.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data: data,
      color: ['#e6a23c', '#67c23a', '#f56c6c', '#909399']
    }]
  })
}

const initPieChart2 = (data) => {
  if (!pieChart2Ref.value) return
  pieChart2 = echarts.init(pieChart2Ref.value)
  pieChart2.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data: data,
      color: ['#67c23a', '#f56c6c']
    }]
  })
}

const loadStats = async () => {
  try {
    const [overviewRes, barRes, pie1Res, pie2Res] = await Promise.all([
      request.get('/stat/overview'),
      request.get('/stat/reservation-by-lab'),
      request.get('/stat/reservation-status'),
      request.get('/stat/lab-status')
    ])
    overview.value = overviewRes.data
    await nextTick()
    initBarChart(barRes.data)
    initPieChart1(pie1Res.data)
    initPieChart2(pie2Res.data)
  } catch (e) {
    // 静默处理
  }
}

const handleResize = () => {
  barChart?.resize()
  pieChart1?.resize()
  pieChart2?.resize()
}

onMounted(async () => {
  try {
    const res = await getLabList()
    labs.value = res.data
  } catch (e) {}
  await loadStats()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  barChart?.dispose()
  pieChart1?.dispose()
  pieChart2?.dispose()
})
</script>

<style scoped>
.home-page {
  padding-bottom: 20px;
}

/* ===== Hero Section ===== */
.hero-section {
  background: url('/hero-bg.jpg') center/cover no-repeat;
  border-radius: 16px;
  padding: 80px 60px;
  color: #fff;
  margin-bottom: 32px;
  position: relative;
  min-height: 320px;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: linear-gradient(135deg, rgba(10, 25, 47, 0.1) 0%, rgba(17, 34, 64, 0.05) 50%, rgba(10, 25, 47, 0.15) 100%);
  border-radius: 16px;
  z-index: 0;
}

.hero-section::after {
  content: '';
  position: absolute;
  top: -50%; right: -20%;
  width: 500px; height: 500px;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.12) 0%, transparent 70%);
  border-radius: 50%;
  z-index: 0;
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-content h1 {
  font-size: 44px;
  margin-bottom: 12px;
  font-weight: 700;
  letter-spacing: 2px;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.3);
}

.hero-desc {
  font-size: 17px;
  opacity: 0.85;
  margin-bottom: 28px;
  max-width: 500px;
  letter-spacing: 1px;
}

.hero-search {
  margin-bottom: 28px;
  max-width: 520px;
}

.hero-search :deep(.search-input) {
  --el-input-bg-color: rgba(255, 255, 255, 0.95);
  --el-input-border-color: transparent;
  --el-input-hover-border-color: #409eff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.2);
}

.hero-search :deep(.el-input__wrapper) {
  border-radius: 12px 0 0 12px;
  padding: 4px 16px;
}

.hero-search :deep(.el-input-group__append) {
  background: linear-gradient(135deg, #409eff, #337ecc);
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
  background: linear-gradient(135deg, #66b1ff, #409eff);
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-actions :deep(.el-button--primary) {
  background: linear-gradient(135deg, #409eff, #337ecc);
  border: none;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.4);
}

.hero-actions :deep(.el-button--default) {
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.4);
  color: #fff;
  backdrop-filter: blur(4px);
}

/* ===== Section Title ===== */
.section-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #1a1a2e;
  position: relative;
  padding-left: 14px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  border-radius: 2px;
  background: linear-gradient(180deg, #409eff, #337ecc);
}

/* ===== Feature Cards ===== */
.features-section {
  margin-bottom: 32px;
}

.feature-card {
  text-align: center;
  padding: 28px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  height: 240px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  border: 1px solid #eef2f7;
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
  border-radius: 16px 16px 0 0;
  opacity: 0;
  transition: opacity 0.3s;
}

.feature-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
  border-color: transparent;
}

.feature-card:hover::before {
  opacity: 1;
}

.feature-card.lab-card-hover::before { background: linear-gradient(90deg, #409eff, #66b1ff); }
.feature-card.notice-card-hover::before { background: linear-gradient(90deg, #67c23a, #95d475); }
.feature-card.check-card-hover::before { background: linear-gradient(90deg, #e6a23c, #eebe77); }

.feature-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
  transition: all 0.3s ease;
}

.feature-icon svg {
  width: 28px;
  height: 28px;
}

.lab-icon {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.12) 0%, rgba(64, 158, 255, 0.04) 100%);
  border: 1px solid rgba(64, 158, 255, 0.25);
}

.notice-icon {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.12) 0%, rgba(103, 194, 58, 0.04) 100%);
  border: 1px solid rgba(103, 194, 58, 0.25);
}

.check-icon {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.12) 0%, rgba(230, 162, 60, 0.04) 100%);
  border: 1px solid rgba(230, 162, 60, 0.25);
}

.feature-card:hover .feature-icon {
  transform: scale(1.1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.feature-card h3 {
  font-size: 17px;
  margin-bottom: 8px;
  color: #1a1a2e;
  font-weight: 600;
}

.feature-card p {
  color: #8c8c9a;
  font-size: 13px;
  line-height: 1.7;
}

/* ===== Lab Cards ===== */
.labs-preview {
  margin-bottom: 32px;
}

.lab-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 180px;
  border-radius: 16px;
  border: 1px solid #eef2f7;
  position: relative;
  overflow: hidden;
}

.lab-card::after {
  content: '';
  position: absolute;
  bottom: 0; left: 0; right: 0;
  height: 3px;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  opacity: 0;
  transition: opacity 0.3s;
}

.lab-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
  border-color: transparent;
}

.lab-card:hover::after {
  opacity: 1;
}

.lab-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.lab-card-header h3 {
  font-size: 16px;
  color: #1a1a2e;
  font-weight: 600;
}

.lab-location,
.lab-capacity,
.lab-equipment {
  font-size: 13px;
  color: #606266;
  margin-bottom: 6px;
}

/* ===== Chart Section ===== */
.chart-section {
  margin-bottom: 24px;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 14px;
  padding: 22px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  color: #fff;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: -30px; right: -30px;
  width: 100px; height: 100px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.stat-card--blue {
  background: linear-gradient(135deg, #409eff, #337ecc);
}

.stat-card--green {
  background: linear-gradient(135deg, #67c23a, #529b2e);
}

.stat-card--orange {
  background: linear-gradient(135deg, #e6a23c, #cf8e24);
}

.stat-card--purple {
  background: linear-gradient(135deg, #9b59b6, #7d3c98);
}

.stat-icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon-wrap svg {
  width: 24px;
  height: 24px;
}

.stat-number {
  font-size: 30px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  opacity: 0.85;
}

.chart-card {
  border-radius: 14px;
  border: 1px solid #eef2f7;
}

.chart-card :deep(.el-card__header) {
  padding: 14px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a2e;
}

.chart-container {
  height: 300px;
}
</style>
