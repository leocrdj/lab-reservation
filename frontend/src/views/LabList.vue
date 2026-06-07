<template>
  <div class="lab-list-page">
    <div class="page-banner">
      <div class="banner-content">
        <h2>实验室列表</h2>
        <p>浏览所有可用实验室，点击查看详情并进行预约</p>
      </div>
      <div class="banner-decoration">
        <div class="deco-circle deco-1"></div>
        <div class="deco-circle deco-2"></div>
        <div class="deco-circle deco-3"></div>
      </div>
    </div>
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索实验室名称、位置、设备..."
        clearable
        size="large"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>
    <div class="lab-grid">
      <div
        v-for="lab in filteredLabs"
        :key="lab.id"
        class="lab-card"
        :class="lab.status === 1 ? 'lab-available' : 'lab-unavailable'"
        @click="$router.push(`/lab/${lab.id}`)"
      >
        <div class="card-accent"></div>
        <div class="card-body">
          <div class="lab-card-top">
            <h3 class="lab-name">{{ lab.name }}</h3>
            <span class="status-dot" :class="lab.status === 1 ? 'dot-available' : 'dot-unavailable'"></span>
          </div>
          <div class="lab-info">
            <div class="info-item">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#909399" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              <span>{{ lab.location }}</span>
            </div>
            <div class="info-item">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#909399" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
              <span>{{ lab.capacity }} 人</span>
            </div>
            <div class="info-item">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#909399" stroke-width="2"><rect x="2" y="3" width="20" height="14" rx="2" ry="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>
              <span>{{ lab.equipment }}</span>
            </div>
          </div>
          <div class="lab-desc">{{ lab.description }}</div>
          <div class="card-footer">
            <span class="status-tag" :class="lab.status === 1 ? 'tag-available' : 'tag-unavailable'">
              {{ lab.status === 1 ? '可用' : '不可用' }}
            </span>
            <span class="view-detail">查看详情 →</span>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="filteredLabs.length === 0" :description="searchKeyword ? '未找到匹配的实验室' : '暂无实验室数据'" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getLabList } from '../api/lab'

const route = useRoute()
const labs = ref([])
const searchKeyword = ref(route.query.keyword || '')

const filteredLabs = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) return labs.value
  return labs.value.filter(lab =>
    lab.name?.toLowerCase().includes(keyword) ||
    lab.location?.toLowerCase().includes(keyword) ||
    lab.equipment?.toLowerCase().includes(keyword)
  )
})

const handleSearch = () => {
  // 搜索通过 computed 自动触发，此处可扩展
}

onMounted(async () => {
  try {
    const res = await getLabList()
    labs.value = res.data
  } catch (e) {}
})
</script>

<style scoped>
.page-banner {
  background: linear-gradient(180deg, #0a192f 0%, #112240 50%, #0d2137 100%);
  border-radius: 16px;
  padding: 40px 48px;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
  color: #fff;
  box-shadow: inset 0 0 60px rgba(0, 150, 255, 0.1), 0 0 20px rgba(0, 150, 255, 0.05);
}

.page-banner h2 {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px 0;
  letter-spacing: 1px;
}

.page-banner p {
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

.search-bar {
  max-width: 560px;
  margin-bottom: 28px;
}

.search-bar :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-bar :deep(.el-input-group__append) {
  background: #112240;
  color: #fff;
  border: none;
  border-radius: 0 10px 10px 0;
}

.search-bar :deep(.el-input-group__append .el-button) {
  color: #fff;
}

.lab-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.lab-card {
  background: #fff;
  border-radius: 12px;
  display: flex;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.lab-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-accent {
  width: 4px;
  flex-shrink: 0;
}

.lab-available .card-accent {
  background: linear-gradient(180deg, #67c23a, #4caf50);
}

.lab-unavailable .card-accent {
  background: linear-gradient(180deg, #f56c6c, #e6363a);
}

.card-body {
  flex: 1;
  padding: 20px 22px;
  min-width: 0;
}

.lab-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.lab-name {
  font-size: 17px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.dot-available {
  background: #67c23a;
  box-shadow: 0 0 6px rgba(103, 194, 58, 0.4);
}

.dot-unavailable {
  background: #f56c6c;
  box-shadow: 0 0 6px rgba(245, 108, 108, 0.4);
}

.lab-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
}

.lab-desc {
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 14px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f5f5f5;
}

.status-tag {
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 10px;
  font-weight: 500;
}

.tag-available {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.tag-unavailable {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.view-detail {
  font-size: 12px;
  color: #c0c4cc;
  transition: color 0.2s;
}

.lab-card:hover .view-detail {
  color: #409eff;
}
</style>
