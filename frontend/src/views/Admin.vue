<template>
  <div class="admin-page">
    <div class="page-banner">
      <div class="banner-content">
        <h2>管理后台</h2>
        <p>管理实验室和审核预约申请</p>
      </div>
      <div class="banner-decoration">
        <div class="deco-circle deco-1"></div>
        <div class="deco-circle deco-2"></div>
        <div class="deco-circle deco-3"></div>
      </div>
    </div>

    <el-tabs v-model="activeTab" type="border-card">
      <!-- 实验室管理 -->
      <el-tab-pane label="实验室管理" name="lab">
        <div class="tab-header">
          <el-button type="primary" @click="showLabDialog(null)">新增实验室</el-button>
        </div>
        <el-table :data="labs" stripe style="width: 100%;">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="名称" width="150" />
          <el-table-column prop="location" label="位置" width="140" />
          <el-table-column prop="capacity" label="容量" width="80" />
          <el-table-column prop="equipment" label="设备" show-overflow-tooltip />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '可用' : '不可用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button type="primary" size="small" text @click="showLabDialog(row)">编辑</el-button>
              <el-button type="danger" size="small" text @click="handleDeleteLab(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 预约审核 -->
      <el-tab-pane label="预约审核" name="reservation">
        <el-table :data="reservations" stripe style="width: 100%;">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="realName" label="申请人" width="100" />
          <el-table-column prop="username" label="用户名" width="100" />
          <el-table-column prop="labName" label="实验室" width="130" />
          <el-table-column prop="reserveDate" label="预约日期" width="110" />
          <el-table-column prop="timeSlot" label="时间段" width="130" />
          <el-table-column prop="purpose" label="目的" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <template v-if="row.status === 0">
                <el-button type="success" size="small" text @click="handleAudit(row.id, 1)">通过</el-button>
                <el-button type="danger" size="small" text @click="handleAudit(row.id, 2)">拒绝</el-button>
              </template>
              <span v-else style="color: #909399; font-size: 12px;">已处理</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 公告管理 -->
      <el-tab-pane label="公告管理" name="notice">
        <div class="tab-header">
          <el-button type="primary" @click="showNoticeDialog">发布公告</el-button>
        </div>
        <el-table :data="notices" stripe style="width: 100%;">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="title" label="标题" width="200" />
          <el-table-column label="类型" width="80">
            <template #default="{ row }">
              <el-tag :type="noticeTagType(row.type)" size="small">{{ noticeTypeName(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容" show-overflow-tooltip />
          <el-table-column prop="username" label="发布者" width="100" />
          <el-table-column label="发布时间" width="110">
            <template #default="{ row }">
              {{ row.createTime ? row.createTime.replace('T', ' ').substring(0, 10) : '' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button type="danger" size="small" text @click="handleDeleteNotice(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 实验室编辑对话框 -->
    <el-dialog v-model="labDialogVisible" :title="editingLab ? '编辑实验室' : '新增实验室'" width="500px">
      <el-form ref="labFormRef" :model="labForm" :rules="labRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="labForm.name" placeholder="请输入实验室名称" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="labForm.location" placeholder="请输入实验室位置" />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="labForm.capacity" :min="1" :max="500" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="设备" prop="equipment">
          <el-input v-model="labForm.equipment" placeholder="请输入设备描述" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="labForm.description" type="textarea" :rows="3" placeholder="请输入实验室描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="labForm.statusBool" active-text="可用" inactive-text="不可用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="labDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="labSubmitting" @click="handleSaveLab">确定</el-button>
      </template>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确定拒绝</el-button>
      </template>
    </el-dialog>

    <!-- 公告发布对话框 -->
    <el-dialog v-model="noticeDialogVisible" title="发布公告" width="550px">
      <el-form ref="noticeFormRef" :model="noticeForm" :rules="noticeRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="noticeForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="noticeForm.type" placeholder="请选择公告类型" style="width: 100%;">
            <el-option label="重要" value="important" />
            <el-option label="通知" value="notice" />
            <el-option label="信息" value="info" />
            <el-option label="提醒" value="warning" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="noticeForm.content" type="textarea" :rows="5" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="noticeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="noticeSubmitting" @click="handleSaveNotice">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getLabList, addLab, updateLab, deleteLab } from '../api/lab'
import { getAllReservations, auditReservation } from '../api/reservation'
import { getNoticeList, addNotice, deleteNotice } from '../api/notice'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const tabFromRoute = computed(() => route.params.tab || 'lab')
const activeTab = ref(tabFromRoute.value)

watch(tabFromRoute, (val) => {
  activeTab.value = val
})

watch(activeTab, (val) => {
  if (route.params.tab !== val) {
    router.push(`/admin/${val}`)
  }
})

const labs = ref([])
const reservations = ref([])
const notices = ref([])
const userStore = useUserStore()

const labDialogVisible = ref(false)
const editingLab = ref(null)
const labSubmitting = ref(false)
const labFormRef = ref()

const labForm = reactive({
  name: '',
  location: '',
  capacity: 30,
  equipment: '',
  description: '',
  statusBool: true,
})

const labRules = {
  name: [{ required: true, message: '请输入实验室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入实验室位置', trigger: 'blur' }],
}

const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const rejectingId = ref(null)

const noticeDialogVisible = ref(false)
const noticeSubmitting = ref(false)
const noticeFormRef = ref()
const noticeForm = reactive({
  title: '',
  type: 'notice',
  content: '',
})
const noticeRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
}

const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已取消' }
  return map[status] || '未知'
}

const statusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

const loadLabs = async () => {
  try {
    const res = await getLabList()
    labs.value = res.data
  } catch (e) { /* 静默 */ }
}

const loadReservations = async () => {
  try {
    const res = await getAllReservations()
    reservations.value = res.data
  } catch (e) { /* 静默 */ }
}

const showLabDialog = (lab) => {
  editingLab.value = lab
  if (lab) {
    labForm.name = lab.name
    labForm.location = lab.location
    labForm.capacity = lab.capacity
    labForm.equipment = lab.equipment || ''
    labForm.description = lab.description || ''
    labForm.statusBool = lab.status === 1
  } else {
    labForm.name = ''
    labForm.location = ''
    labForm.capacity = 30
    labForm.equipment = ''
    labForm.description = ''
    labForm.statusBool = true
  }
  labDialogVisible.value = true
}

const handleSaveLab = async () => {
  await labFormRef.value.validate()
  labSubmitting.value = true
  try {
    const data = {
      name: labForm.name,
      location: labForm.location,
      capacity: labForm.capacity,
      equipment: labForm.equipment,
      description: labForm.description,
      status: labForm.statusBool ? 1 : 0,
    }
    if (editingLab.value) {
      data.id = editingLab.value.id
      await updateLab(data)
      ElMessage.success('更新成功')
    } else {
      await addLab(data)
      ElMessage.success('添加成功')
    }
    labDialogVisible.value = false
    loadLabs()
  } catch (e) { /* 静默 */ }
  finally {
    labSubmitting.value = false
  }
}

const handleDeleteLab = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除此实验室吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await deleteLab(id)
    ElMessage.success('删除成功')
    loadLabs()
  } catch (e) { /* 静默 */ }
}

const handleAudit = (id, status) => {
  if (status === 1) {
    ElMessageBox.confirm('确定通过此预约申请？', '审核确认', {
      confirmButtonText: '通过',
      cancelButtonText: '取消',
      type: 'success',
    }).then(async () => {
      await auditReservation(id, { status: 1 })
      ElMessage.success('已通过')
      loadReservations()
    }).catch(() => {})
  } else {
    rejectingId.value = id
    rejectReason.value = ''
    rejectDialogVisible.value = true
  }
}

const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  try {
    await auditReservation(rejectingId.value, { status: 2, rejectReason: rejectReason.value })
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    loadReservations()
  } catch (e) { /* 静默 */ }
}

const noticeTypeName = (type) => {
  const map = { important: '重要', notice: '通知', info: '信息', warning: '提醒' }
  return map[type] || '通知'
}

const noticeTagType = (type) => {
  const map = { important: 'danger', notice: 'primary', info: 'success', warning: 'warning' }
  return map[type] || 'info'
}

const loadNotices = async () => {
  try {
    const res = await getNoticeList()
    notices.value = res.data
  } catch (e) { /* 静默 */ }
}

const showNoticeDialog = () => {
  noticeForm.title = ''
  noticeForm.type = 'notice'
  noticeForm.content = ''
  noticeDialogVisible.value = true
}

const handleSaveNotice = async () => {
  await noticeFormRef.value.validate()
  noticeSubmitting.value = true
  try {
    await addNotice({
      title: noticeForm.title,
      type: noticeForm.type,
      content: noticeForm.content,
    })
    ElMessage.success('发布成功')
    noticeDialogVisible.value = false
    loadNotices()
  } catch (e) { /* 静默 */ }
  finally {
    noticeSubmitting.value = false
  }
}

const handleDeleteNotice = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除此公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await deleteNotice(id)
    ElMessage.success('删除成功')
    loadNotices()
  } catch (e) { /* 静默 */ }
}

onMounted(() => {
  const tab = tabFromRoute.value
  if (tab === 'lab') loadLabs()
  else if (tab === 'reservation') loadReservations()
  else if (tab === 'notice') loadNotices()
})

watch(tabFromRoute, (val) => {
  if (val === 'lab') loadLabs()
  else if (val === 'reservation') loadReservations()
  else if (val === 'notice') loadNotices()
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

.tab-header {
  margin-bottom: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
