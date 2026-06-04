<template>
  <div class="profile-page">
    <div class="page-header">
      <h2>个人中心</h2>
      <p>查看和管理您的预约记录</p>
    </div>

    <el-card class="user-info-card">
      <div class="user-info">
        <div class="avatar">{{ (userStore.userInfo.realName || userStore.userInfo.username || '?')[0] }}</div>
        <div class="info">
          <h3>{{ userStore.userInfo.realName || userStore.userInfo.username }}</h3>
          <p>用户名：{{ userStore.userInfo.username }}</p>
          <el-tag :type="userStore.isAdmin() ? 'danger' : 'primary'" size="small">
            {{ userStore.isAdmin() ? '管理员' : '学生' }}
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600;">我的预约记录</span>
          <el-button type="primary" size="small" @click="loadReservations">刷新</el-button>
        </div>
      </template>
      <el-table :data="reservations" stripe style="width: 100%;">
        <el-table-column prop="labName" label="实验室" width="150" />
        <el-table-column prop="labLocation" label="位置" width="140" />
        <el-table-column prop="reserveDate" label="预约日期" width="120" />
        <el-table-column prop="timeSlot" label="时间段" width="140" />
        <el-table-column prop="purpose" label="预约目的" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0 || row.status === 1"
              type="danger"
              size="small"
              text
              @click="handleCancel(row.id)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="reservations.length === 0" description="暂无预约记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyReservations, cancelReservation } from '../api/reservation'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const reservations = ref([])

const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已取消' }
  return map[status] || '未知'
}

const statusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

const loadReservations = async () => {
  try {
    const res = await getMyReservations()
    reservations.value = res.data
  } catch (e) {
    // 静默处理
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消此预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await cancelReservation(id)
    ElMessage.success('取消成功')
    loadReservations()
  } catch (e) {
    // 用户取消或请求失败
  }
}

onMounted(() => {
  loadReservations()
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

.user-info-card {
  margin-bottom: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #764ba2);
  color: #fff;
  font-size: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 4px;
}

.info p {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
