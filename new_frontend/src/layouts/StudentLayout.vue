<!-- src/layouts/StudentLayout.vue -->
<template>
  <el-container class="student-layout">
    <el-header class="header">
      <div class="logo">高校大学生心理健康评估跟踪系统</div>

      <!-- 学生导航菜单 -->
      <el-menu
        mode="horizontal"
        :default-active="$route.path"
        router
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
        class="nav-menu"
      >
        <el-menu-item index="/student/main">首页</el-menu-item>
        <el-menu-item index="/student/fill">问卷填写</el-menu-item>
        <el-menu-item index="/student/records">问卷记录</el-menu-item>
        <el-menu-item index="/student/counseling">心理咨询预约</el-menu-item>
        <el-menu-item index="/student/ai-report">AI分析报告</el-menu-item>
        <el-menu-item index="/student/treehole">树洞空间</el-menu-item>
        <el-menu-item index="/student/ai-consulting">AI咨询</el-menu-item>
      </el-menu>

      <!-- 退出登录按钮（放在菜单外，靠右） -->
      <el-button
        type="danger"
        size="small"
        @click="handleLogout"
        class="logout-btn"
      >
        退出登录
      </el-button>
    </el-header>

    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'

const router = useRouter()
const authStore = useAuthStore()

const handleLogout = () => {
  // 清除登录状态（根据你的 authStore 实现）
  authStore.logout() // 假设你有 logout 方法

  // 跳转到登录页
  router.push('/login')
}
</script>

<style scoped>
.student-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  align-items: center;
  padding: 0 20px;
  background-color: #545c64;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.logo {
  color: white;
  font-size: 20px;
  margin-right: 30px;
  font-weight: bold;
}

.nav-menu {
  flex: 1;
  border: none;
}

/* 退出按钮样式 */
.logout-btn {
  margin-left: auto; /* 关键：靠右对齐 */
  background-color: #f56c6c;
  border-color: #f56c6c;
}

.logout-btn:hover {
  opacity: 0.9;
}

.main-content {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}
</style>