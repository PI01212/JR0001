<script setup>
import { ref, computed } from 'vue'
import {
  HomeFilled,
  User as UserIcon,
  Box,
  SoldOut,
  Setting,
  SwitchButton,
  Key,
  ArrowDown,
  Avatar,
  View,
  StarFilled
} from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth' // 修正路径

const authStore = useAuthStore()
const router = useRouter()

const avatarUrl = computed(() =>
  authStore.userInfo?.avatar ||
  'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
)
const username = computed(() => authStore.userInfo?.username || '用户昵称')

const breadcrumb = ref(['系统概览'])

const menuItems = [
  {
    index: '1',
    icon: HomeFilled,
    title: '系统概览',
    path: '/homepage/default'
  },
  {
    index: '2',
    icon: UserIcon,
    title: '学生信息管理',
    children: [{ index: '2-1', title: '学生列表', path: '/student/manage' }]
  },
  {
    index: '3',
    icon: Box,
    title: '问卷管理',
    children: [
      { index: '3-1', title: '问卷列表', path: '/questionnaire/manage' },
      { index: '3-2', title: '问卷数据', path: '/questionnaire/data' }
    ]
  },
  {
    index: '4',
    icon: View,
    title: '新闻管理',
    children: [{ index: '4-1', title: '新闻列表', path: '/news/manage' }]
  },
  {
    index: '5',
    title: '预约管理',
    icon: StarFilled,
    children: [{ index: '5-1', title: '预约列表', path: '/appointment/manage' }]
  },
  {
    index: '6',
    icon: Avatar,
    title: '管理员管理',
    children: [{ index: '6-1', title: '管理员列表', path: '/user/manage' }]
  },
  {
    index: '7',
    icon: Setting,
    title: '系统管理',
    children: [
      { index: '7-1', title: '修改个人信息', path: '/settings/profile' },
      { index: '7-2', title: '修改密码', path: '/settings/password' }
    ]
  }
]

const handleOpen = (key, keyPath) => {}
const handleClose = (key, keyPath) => {}

import { ElMessageBox, ElMessage } from 'element-plus'

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    authStore.logout()
    router.push('/login')
  }).catch(() => {
    ElMessage.info('取消退出登录')
  })
}

const handleMenuSelect = (index) => {
  if (index === '6-4') {
    handleLogout()
    return
  }

  const paths = index.split('-')
  const mainMenu = menuItems.find(item => item.index === paths[0])

  if (paths.length === 1) {
    breadcrumb.value = [mainMenu.title]
    if (mainMenu.path) router.push(mainMenu.path)
  } else {
    const subMenu = mainMenu.children.find(item => item.index === index)
    breadcrumb.value = [mainMenu.title, subMenu.title]
    if (subMenu.path) router.push(subMenu.path)
  }
}

const handleDropdownClick = (path) => {
  if (path === '/settings/profile') {
    breadcrumb.value = ['系统管理', '修改个人信息']
  } else if (path === '/settings/password') {
    breadcrumb.value = ['系统管理', '修改密码']
  }
  router.push(path)
}
</script>

<template>
  <div class="homepage-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo">高校心理健康评估跟踪系统</div>
      </div>

      <div class="header-right">
        <el-dropdown trigger="click" placement="bottom-end">
          <div class="user-info">
            <span class="nickname">{{ username }}</span>
            <el-avatar :size="36" :src="avatarUrl" class="avatar" />
            <el-icon class="arrow-icon"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu class="user-dropdown">
              <el-dropdown-item @click="handleDropdownClick('/settings/profile')">
                <el-icon><UserIcon /></el-icon>
                修改个人信息
              </el-dropdown-item>
              <el-dropdown-item @click="handleDropdownClick('/settings/password')">
                <el-icon><Key /></el-icon>
                修改密码
              </el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主体内容区 -->
    <el-container class="main-container">
      <!-- 左侧菜单 -->
      <el-aside width="220px" class="aside">
        <el-menu
          default-active="1"
          class="el-menu-vertical-demo"
          :collapse="false"
          background-color="#0A192F"
          text-color="rgba(255,255,255,0.7)"
          active-text-color="#2563EB"
          @select="handleMenuSelect"
          unique-opened
        >
          <template v-for="item in menuItems" :key="item.index">
            <el-menu-item v-if="!item.children" :index="item.index">
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </el-menu-item>

            <el-sub-menu v-else :index="item.index">
              <template #title>
                <el-icon><component :is="item.icon" /></el-icon>
                <span>{{ item.title }}</span>
              </template>
              <el-menu-item
                v-for="child in item.children"
                :key="child.index"
                :index="child.index"
              >
                {{ child.title }}
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-aside>

      <!-- 右侧主体内容 -->
      <el-main class="main">
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item v-for="item in breadcrumb" :key="item">
            {{ item }}
          </el-breadcrumb-item>
        </el-breadcrumb>
        <router-view></router-view>
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.homepage-container {
  height: 100vh;
  background-color: #f1f5f9;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 顶部导航 */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 64px;
  padding: 0 32px;
  background: white;
  box-shadow: 0 2px 12px rgba(37, 99, 235, 0.1);
  z-index: 100;
}

.logo {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  letter-spacing: 0.5px;
}

.user-info {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  border-radius: 12px;
  transition: all 0.25s ease;
  background: #f8fafc;
}

.user-info:hover {
  background: #fdf2e6; /* 暖杏色浅底 */
}

.nickname {
  margin: 0 14px;
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}

.avatar {
  border: 2px solid #e2e8f0;
}

.arrow-icon {
  color: #94a3b8;
  margin-left: 6px;
  font-size: 14px;
}

/* 主容器 */
.main-container {
  flex: 1;
  display: flex;
  height: calc(100vh - 64px);
  overflow: hidden;
}

.aside {
  background: #0A192F;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.12);
  flex-shrink: 0;
  overflow-y: auto;
}

.main {
  flex: 1;
  background: #f1f5f9;
  padding: 0;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.breadcrumb {
  padding: 18px 32px 18px 32px;
  background: white;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  margin: 0;
  flex-shrink: 0;
}

/* Element Plus 样式覆盖 */
:deep(.el-menu) {
  border: none;
  background: #0A192F;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 52px;
  line-height: 52px;
  font-size: 15px;
  margin: 4px 0;
  border-radius: 0 20px 20px 0;
  margin-left: 8px;
}

:deep(.el-menu-item.is-active) {
  background: rgba(37, 99, 235, 0.2) !important;
  color: #2563EB !important;
  font-weight: 600;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.08) !important;
  color: white !important;
}

:deep(.el-sub-menu .el-menu-item.is-active) {
  background: rgba(37, 99, 235, 0.3) !important;
  color: #2563EB !important;
}

:deep(.el-sub-menu .el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06) !important;
  color: white !important;
}

/* 下拉菜单 */
:deep(.el-dropdown-menu) {
  border: none;
  border-radius: 10px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
  padding: 6px 0;
  background: white;
}

:deep(.el-dropdown-menu__item) {
  padding: 10px 20px;
  font-size: 14px;
  color: #334155;
}

:deep(.el-dropdown-menu__item:hover) {
  background: #fdf2e6; /* 暖杏色 hover */
  color: #2563EB;
}

:deep(.el-dropdown-menu__item i) {
  margin-right: 10px;
  font-size: 16px;
}

/* 响应式 */
@media (max-width: 768px) {
  .header {
    padding: 0 16px;
  }
  .aside {
    width: 64px;
  }
  .logo {
    font-size: 18px;
  }
}
</style>