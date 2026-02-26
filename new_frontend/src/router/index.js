import { createRouter, createWebHistory } from 'vue-router'
import { h } from 'vue'
import StudentLayout from '@/layouts/StudentLayout.vue'
// 公共页面
import Login from '@/pages/Login.vue'

// 管理端布局与页面
import HomePage from '@/pages/HomePage.vue'
import defaultPage from '@/pages/default.vue'

// 学生端页面（全部放在 @/views 下）
import StudentMain from '@/views/Main.vue'
import FillSurvey from '@/views/FillSurvey.vue'
import SurveyRecords from '@/views/SurveyRecords.vue'
import CounselingBooking from '@/views/CounselingBooking.vue'
import AIReport from '@/views/AIReport.vue'
import TreeHole from '@/views/TreeHole.vue'

// 工具
import { useAuthStore } from '@/utils/auth'

const routes = [
  // 默认重定向
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'Login', component: Login },

  // ======================
  // 👤 学生端路由（/student/*）
  // ======================
  {
    path: '/student',
    component: StudentLayout,
    meta: { requiresAuth: true },
    children: [
      { path: 'main', name: 'StudentMain', component: StudentMain },
      { path: 'fill', name: 'QuestionnaireFill', component: FillSurvey },
      { path: 'records', name: 'QuestionnaireRecords', component: SurveyRecords },
      { path: 'counseling', name: 'CounselingBooking', component: CounselingBooking },
      { path: 'ai-report', name: 'AIReport', component: AIReport },
      { path: 'treehole', name: 'TreeHole', component: TreeHole }
      ,{ path: 'ai-consulting', name: 'AIConsulting', component: () => import('@/views/AIConsulting.vue') }
    ]
  },

  // ======================
  // 👨‍💼 管理端路由（/admin/* 或保留 /homepage）
  // ======================
  {
    path: '/homepage',
    name: 'HomePage',
    component: HomePage,
    meta: { requiresAuth: true },
    children: [
      { path: 'default', name: 'DefaultPage', component: defaultPage },

      // 用户管理
      { path: '/user/manage', name: 'UsersManage', component: () => import('@/pages/Users/UsersManage.vue') },

      // 学生管理
      { path: '/student/manage', name: 'StudentManage', component: () => import('@/pages/Student/StudentManage.vue') },

      // 问卷管理
      { path: '/questionnaire/manage', name: 'PsychologicalQuestionnaireManage', component: () => import('@/pages/PsychologicalQuestionnaire/PsychologicalQuestionnaireManage.vue') },
      { path: '/questionnaire/data', name: 'PsychologicalQuestionnaireData', component: () => import('@/pages/PsychologicalQuestionnaire/PsychologicalQuestionnaireData.vue') },

      // 新闻管理
      { path: '/news/manage', name: 'NewsManage', component: () => import('@/pages/News/newManage.vue') },

      // 预约管理
      { path: '/appointment/manage', name: 'AppointmentManage', component: () => import('@/pages/AppointmentRequest/AppointmentRequest.vue') },

      // // 树洞管理（后台审核）
      // { path: '/treehole/manage', name: 'TreeHoleManage', component: () => import('@/pages/TreeHoleManage.vue') }, // 注意：这是管理端组件，不同于学生端的 TreeHole.vue

      // 设置
      { path: '/settings/profile', name: 'SettingsProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: '/settings/password', name: 'SettingsPassword', component: () => import('@/pages/Settings/ChangePassword.vue') }
    ]
  },

  // 404 重定向（可选）
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  const isLoggedIn = !!authStore.userToken

  if (to.meta.requiresAuth && !isLoggedIn) {
    console.log('🚨 需要登录但未登录，跳转至 /login')
    next('/login')
  } else {
    next()
  }
})

export default router