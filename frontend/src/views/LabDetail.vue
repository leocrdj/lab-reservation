<template>
  <div class="lab-detail-page" v-if="lab">
    <el-page-header @back="$router.back()" content="实验室详情" class="page-back" />

    <el-row :gutter="24" style="margin-top: 20px;">
      <el-col :span="14">
        <el-card>
          <div class="detail-header">
            <div class="detail-icon">🔬</div>
            <div>
              <h2>{{ lab.name }}</h2>
              <el-tag :type="lab.status === 1 ? 'success' : 'danger'">
                {{ lab.status === 1 ? '可用' : '不可用' }}
              </el-tag>
            </div>
          </div>
          <el-divider />
          <el-descriptions :column="1" border>
            <el-descriptions-item label="实验室位置">{{ lab.location }}</el-descriptions-item>
            <el-descriptions-item label="容纳人数">{{ lab.capacity }} 人</el-descriptions-item>
            <el-descriptions-item label="实验设备">{{ lab.equipment }}</el-descriptions-item>
            <el-descriptions-item label="实验室描述">{{ lab.description }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="10">
        <el-card>
          <template #header>
            <span style="font-weight: 600;">提交预约</span>
          </template>
          <el-form ref="reserveFormRef" :model="reserveForm" :rules="reserveRules" label-width="80px" size="default">
            <el-form-item label="预约日期" prop="reserveDate">
              <el-date-picker
                v-model="reserveForm.reserveDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                :disabled-date="disabledDate"
                style="width: 100%;"
              />
            </el-form-item>
            <el-form-item label="时间段" prop="timeSlot">
              <el-select v-model="reserveForm.timeSlot" placeholder="选择时间段" style="width: 100%;">
                <el-option label="08:00 - 10:00" value="08:00-10:00" />
                <el-option label="10:00 - 12:00" value="10:00-12:00" />
                <el-option label="14:00 - 16:00" value="14:00-16:00" />
                <el-option label="16:00 - 18:00" value="16:00-18:00" />
                <el-option label="19:00 - 21:00" value="19:00-21:00" />
              </el-select>
            </el-form-item>
            <el-form-item label="预约目的" prop="purpose">
              <el-input v-model="reserveForm.purpose" type="textarea" :rows="3" placeholder="请简述预约目的" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleReserve" style="width: 100%;">
                提交预约
              </el-button>
            </el-form-item>
          </el-form>
          <div v-if="!userStore.isLoggedIn()" class="login-tip">
            <el-alert title="请先登录后再提交预约" type="warning" :closable="false" show-icon />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getLabDetail } from '../api/lab'
import { createReservation } from '../api/reservation'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const lab = ref(null)
const reserveFormRef = ref()
const submitting = ref(false)

const reserveForm = reactive({
  reserveDate: '',
  timeSlot: '',
  purpose: '',
})

const reserveRules = {
  reserveDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  timeSlot: [{ required: true, message: '请选择时间段', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入预约目的', trigger: 'blur' }],
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 86400000
}

onMounted(async () => {
  try {
    const res = await getLabDetail(route.params.id)
    lab.value = res.data
  } catch (e) {
    ElMessage.error('获取实验室信息失败')
  }
})

const handleReserve = async () => {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  await reserveFormRef.value.validate()
  submitting.value = true
  try {
    await createReservation({
      labId: Number(route.params.id),
      reserveDate: reserveForm.reserveDate,
      timeSlot: reserveForm.timeSlot,
      purpose: reserveForm.purpose,
    })
    ElMessage.success('预约提交成功，请等待审核')
    reserveForm.reserveDate = ''
    reserveForm.timeSlot = ''
    reserveForm.purpose = ''
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.page-back {
  margin-bottom: 16px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.detail-icon {
  font-size: 48px;
}

.detail-header h2 {
  font-size: 22px;
  color: #303133;
  margin-bottom: 8px;
}

.login-tip {
  margin-top: 12px;
}
</style>
