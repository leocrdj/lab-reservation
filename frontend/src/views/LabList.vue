<template>
  <div class="lab-list-page">
    <div class="page-header">
      <h2>实验室列表</h2>
      <p>浏览所有可用实验室，点击查看详情并进行预约</p>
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
    <el-row :gutter="20">
      <el-col :span="8" v-for="lab in filteredLabs" :key="lab.id">
        <el-card shadow="hover" class="lab-card" @click="$router.push(`/lab/${lab.id}`)">
          <div class="lab-card-top">
            <div class="lab-icon">🔬</div>
            <el-tag :type="lab.status === 1 ? 'success' : 'danger'" size="small">
              {{ lab.status === 1 ? '可用' : '不可用' }}
            </el-tag>
          </div>
          <h3 class="lab-name">{{ lab.name }}</h3>
          <div class="lab-info">
            <p><span class="label">📍 位置：</span>{{ lab.location }}</p>
            <p><span class="label">👥 容量：</span>{{ lab.capacity }} 人</p>
            <p><span class="label">🔧 设备：</span>{{ lab.equipment }}</p>
          </div>
          <div class="lab-desc">{{ lab.description }}</div>
        </el-card>
      </el-col>
    </el-row>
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
.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 8px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.search-bar {
  max-width: 600px;
  margin-bottom: 24px;
}

.search-bar :deep(.el-input-group__append) {
  background: #409eff;
  color: #fff;
  border: none;
}

.search-bar :deep(.el-input-group__append .el-button) {
  color: #fff;
}

.lab-card {
  cursor: pointer;
  transition: transform 0.3s;
  margin-bottom: 20px;
}

.lab-card:hover {
  transform: translateY(-4px);
}

.lab-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.lab-icon {
  font-size: 36px;
}

.lab-name {
  font-size: 18px;
  color: #303133;
  margin-bottom: 12px;
}

.lab-info p {
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
}

.lab-info .label {
  color: #909399;
}

.lab-desc {
  margin-top: 12px;
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
