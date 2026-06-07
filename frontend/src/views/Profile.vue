<template>
  <div class="profile-page">
    <div class="page-banner">
      <div class="banner-content">
        <h2>个人中心</h2>
        <p>查看和管理您的预约记录</p>
      </div>
      <div class="banner-decoration">
        <div class="deco-circle deco-1"></div>
        <div class="deco-circle deco-2"></div>
        <div class="deco-circle deco-3"></div>
      </div>
    </div>

    <el-card class="user-info-card">
      <div class="user-info">
        <div class="avatar-wrapper">
          <img v-if="userStore.userInfo.avatar" :src="avatarUrl" class="avatar-img" />
          <div v-else class="avatar">{{ (userStore.userInfo.realName || userStore.userInfo.username || '?')[0] }}</div>
          <div class="avatar-upload" @click="triggerUpload">
            <el-icon><Camera /></el-icon>
          </div>
          <input ref="fileInput" type="file" accept="image/*" style="display: none;" @change="handleAvatarChange" />
        </div>
        <div class="info">
          <h3>{{ userStore.userInfo.realName || userStore.userInfo.username }}</h3>
          <p>用户名：{{ userStore.userInfo.username }}</p>
          <el-tag :type="userStore.isAdmin() ? 'danger' : 'primary'" size="small">
            {{ userStore.isAdmin() ? '管理员' : '学生' }}
          </el-tag>
          <el-button type="primary" size="small" style="margin-left: 12px;" @click="showEditDialog">编辑资料</el-button>
        </div>
      </div>
    </el-card>

    <!-- 编辑资料对话框 -->
    <el-dialog v-model="editVisible" title="编辑个人资料" width="450px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input :value="userStore.userInfo.username" disabled />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="角色">
          <el-input :value="userStore.isAdmin() ? '管理员' : '学生'" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateInfo" :loading="updateLoading">保存</el-button>
      </template>
    </el-dialog>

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
import { ref, computed, onMounted } from 'vue'
import { getMyReservations, cancelReservation } from '../api/reservation'
import { updateUserInfo, uploadAvatar } from '../api/user'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'

const userStore = useUserStore()
const reservations = ref([])
const editVisible = ref(false)
const updateLoading = ref(false)
const fileInput = ref(null)

const editForm = ref({
  realName: ''
})

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  if (!avatar) return ''
  // 如果已经是完整URL则直接返回，否则拼接后端地址
  if (avatar.startsWith('http')) return avatar
  return 'http://localhost:8088' + avatar
})

const showEditDialog = () => {
  editForm.value.realName = userStore.userInfo.realName || ''
  editVisible.value = true
}

const handleUpdateInfo = async () => {
  updateLoading.value = true
  try {
    const res = await updateUserInfo({
      realName: editForm.value.realName,
      avatar: userStore.userInfo.avatar || ''
    })
    // 更新本地存储
    userStore.userInfo.realName = res.data.realName
    userStore.userInfo.avatar = res.data.avatar
    localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    ElMessage.success('修改成功')
    editVisible.value = false
  } catch (e) {}
  finally {
    updateLoading.value = false
  }
}

const triggerUpload = () => {
  fileInput.value.click()
}

const handleAvatarChange = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过5MB')
    return
  }
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await uploadAvatar(formData)
    // 更新本地存储
    userStore.userInfo.avatar = res.data.url
    localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    ElMessage.success('头像上传成功')
  } catch (e) {}
  finally {
    // 清空input，允许重复选择同一文件
    e.target.value = ''
  }
}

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
  } catch (e) {}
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
  } catch (e) {}
}

onMounted(() => {
  loadReservations()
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

.user-info-card {
  margin-bottom: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-wrapper {
  position: relative;
  width: 64px;
  height: 64px;
  flex-shrink: 0;
}

.avatar-img {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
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
}

.avatar-upload {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.2s;
  font-size: 12px;
}

.avatar-upload:hover {
  transform: scale(1.1);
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
