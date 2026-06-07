<template>
  <el-container class="main-layout">
    <!-- 左侧侧边栏 -->
    <el-aside class="sidebar">
      <div class="logo-section" @click="$router.push('/')">
        <span class="logo-icon">🔬</span>
        <span class="logo-text">实验室预约系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        mode="vertical"
        class="sidebar-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/notices">
          <el-icon><Bell /></el-icon>
          <span>系统公告</span>
        </el-menu-item>
        <el-menu-item index="/labs">
          <el-icon><List /></el-icon>
          <span>实验室列表</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.isLoggedIn()" index="/profile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
        <el-sub-menu v-if="userStore.isAdmin()" index="admin-submenu">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>管理后台</span>
          </template>
          <el-menu-item index="/admin/lab">
            <el-icon><Monitor /></el-icon>
            <span>实验室管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/reservation">
            <el-icon><DocumentChecked /></el-icon>
            <span>预约审核</span>
          </el-menu-item>
          <el-menu-item index="/admin/notice">
            <el-icon><Notification /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
      <!-- 用户信息区域 -->
      <div class="user-section">
        <template v-if="userStore.isLoggedIn()">
          <div class="user-info">
            <div class="avatar">{{ (userStore.userInfo.realName || userStore.userInfo.username || '?')[0] }}</div>
            <div class="user-detail">
              <span class="user-name">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
              <el-tag :type="userStore.isAdmin() ? 'danger' : 'primary'" size="small">
                {{ userStore.isAdmin() ? '管理员' : '学生' }}
              </el-tag>
            </div>
          </div>
          <el-button type="danger" text @click="handleLogout" style="width: 100%;">退出</el-button>
        </template>
        <template v-else>
          <el-button type="primary" @click="$router.push('/login')" style="width: 100%; margin-bottom: 8px;">登录</el-button>
          <el-button @click="$router.push('/register')" style="width: 100%;">注册</el-button>
        </template>
      </div>
    </el-aside>
    <!-- 主内容区 -->
    <el-container>
      <el-main class="main-content">
        <router-view />
      </el-main>
      <el-footer class="footer">
        实验室预约系统 © 2024 课程设计项目
      </el-footer>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { HomeFilled, Bell, List, User, Setting, Monitor, DocumentChecked, Notification } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const handleMenuSelect = (index) => {
  if (index.startsWith('/')) {
    router.push(index)
  }
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
}

/* 左侧侧边栏 */
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #0a192f 0%, #112240 50%, #0d2137 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 1000;
  /* 科技感光泽效果 */
  box-shadow: 
    inset 0 0 60px rgba(0, 150, 255, 0.1),
    0 0 20px rgba(0, 150, 255, 0.05);
}

.sidebar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    105deg,
    transparent 40%,
    rgba(0, 150, 255, 0.05) 50%,
    transparent 60%
  );
  pointer-events: none;
}

.logo-section {
  display: flex;
  align-items: center;
  padding: 20px 16px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-icon {
  font-size: 28px;
  margin-right: 10px;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}

.sidebar-menu {
  flex: 1;
  background: transparent;
  border-right: none;
  padding: 16px 0;
}

.sidebar-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.9);
  margin: 4px 8px;
  border-radius: 8px;
}

.sidebar-menu :deep(.el-menu-item .el-icon),
.sidebar-menu :deep(.el-sub-menu__title .el-icon),
.sidebar-menu :deep(.el-sub-menu .el-menu-item .el-icon) {
  color: rgba(255, 255, 255, 0.9) !important;
  font-size: 18px !important;
  width: 1em !important;
  height: 1em !important;
}

.sidebar-menu :deep(.el-menu-item .el-icon svg),
.sidebar-menu :deep(.el-sub-menu__title .el-icon svg),
.sidebar-menu :deep(.el-sub-menu .el-menu-item .el-icon svg) {
  fill: currentColor !important;
  color: currentColor !important;
  width: 1em !important;
  height: 1em !important;
}

.sidebar-menu :deep(.el-menu-item:hover .el-icon),
.sidebar-menu :deep(.el-menu-item.is-active .el-icon),
.sidebar-menu :deep(.el-sub-menu__title:hover .el-icon),
.sidebar-menu :deep(.el-sub-menu .el-menu-item.is-active .el-icon) {
  color: #fff !important;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.sidebar-menu :deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.9);
  margin: 4px 8px;
  border-radius: 8px;
}



.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.1);
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  color: rgba(255, 255, 255, 0.75);
  padding-left: 52px !important;
}



.sidebar-menu :deep(.el-sub-menu .el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.sidebar-menu :deep(.el-sub-menu .el-menu) {
  background: transparent;
}

.user-section {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.user-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
}

/* 主内容区 */
.main-content {
  flex: 1;
  padding: 24px;
  margin-left: 220px;
  max-width: calc(100% - 220px);
}

.footer {
  text-align: center;
  color: #909399;
  font-size: 13px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  height: 50px;
  line-height: 50px;
  margin-left: 220px;
}
</style>
