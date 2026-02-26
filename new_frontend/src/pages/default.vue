<template>
  <div class="mental-health-dashboard" :style="{ backgroundColor: 'var(--bg-fog)' }">
    <!-- 顶部导航 -->
    <header class="app-header">
      <h1>🧠 高校心理健康评估跟踪系统</h1>
    </header>

    <!-- 主内容区 -->
    <main class="dashboard-main">
      <!-- 功能快捷入口（8项） -->
      <div class="quick-access-grid">
        <FeatureCard
          v-for="item in features"
          :key="item.id"
          :title="item.title"
          :icon="item.icon"
          :color="item.color"
          @click="navigateTo(item.route)"
        />
      </div>

      <!-- 数据概览（双栏） -->
      <div class="overview-section">
        <!-- 左：预警学生统计 + 趋势图 -->
        <el-card class="data-card" shadow="never">
          <template #header>
            <div class="card-header">
              <h3>⚠️ 心理风险预警</h3>
              <el-tag type="danger" size="small">实时更新</el-tag>
            </div>
          </template>
          <div class="chart-container">
            <div id="riskChart" style="width: 100%; height: 240px;"></div>
          </div>
          <div class="stats-summary">
            <div class="stat-item warning">
              <span>高风险</span>
              <strong>23人</strong>
            </div>
            <div class="stat-item normal">
              <span>中低风险</span>
              <strong>156人</strong>
            </div>
          </div>
        </el-card>

        <!-- 右：AI助手 + 报告生成 -->
        <el-card class="ai-card" shadow="never">
          <template #header>
            <h3>🤖 AI 心理支持中心</h3>
          </template>
          <div class="ai-content">
            <img src="@/assets/VCG41N1362690636.jpg" alt="校园心理咨询" class="real-photo" />
            <p>基于大模型的匿名倾诉与初步评估，已服务 <strong>1,248</strong> 名学生</p>
            <el-button plain @click="generateReport">开启对话</el-button>
            <el-button plain @click="generateReport">生成群体心理报告</el-button>
          </div>
        </el-card>
      </div>

      <!-- 最新预约 & 新闻 -->
      <div class="bottom-section">
        <el-card class="news-card" shadow="never">
          <template #header>
            <h3>📰 心理健康新闻</h3>
            <el-link type="primary" @click="goToNews">更多</el-link>
          </template>
          <ul class="news-list">
            <li v-for="news in latestNews" :key="news.id">
              <span class="news-date">{{ news.date }}</span>
              {{ news.title }}
            </li>
          </ul>
        </el-card>

        <el-card class="appointments-card" shadow="never">
          <template #header>
            <h3>📅 今日预约</h3>
            <el-tag type="info" size="small">{{ todayAppointments.length }} 项</el-tag>
          </template>
          <div v-if="todayAppointments.length === 0" class="empty-tip">
            今日暂无预约
          </div>
          <div v-else class="appointment-list">
            <div v-for="apt in todayAppointments" :key="apt.id" class="apt-item">
              <div class="apt-student">{{ apt.studentName }}</div>
              <div class="apt-time">{{ apt.time }}</div>
              <el-tag :type="apt.status === '待确认' ? 'warning' : 'success'">
                {{ apt.status }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import FeatureCard from '@/pages/FeatureCard.vue'

// 模拟数据
const adminName = ref('张老师')
const latestNews = ref([
  { id: 1, date: '02-14', title: '春季情绪波动应对指南发布' },
  { id: 2, date: '02-10', title: '“树洞计划”新增匿名倾诉通道' },
  { id: 3, date: '02-05', title: '心理健康周活动预告' }
])
const todayAppointments = ref([
  { id: 1, studentName: '李明', time: '10:00', status: '待确认' },
  { id: 2, studentName: '王芳', time: '14:30', status: '已确认' }
])

// 功能入口
const features = [
  { id: 1, title: '学生管理', icon: '👥', route: '/students', color: '#2563EB' },
  { id: 2, title: '问卷管理', icon: '📋', route: '/surveys', color: '#2563EB' },
  { id: 3, title: '数据可视化', icon: '📊', route: '/analytics', color: '#10B981' },
  { id: 4, title: 'AI咨询助手', icon: '🤖', route: '/ai-chat', color: '#FDE6B4' },
  { id: 5, title: 'AI报告分析', icon: '📄', route: '/reports', color: '#FDE6B4' },
  { id: 6, title: '新闻管理', icon: '📰', route: '/news', color: '#64748B' },
  { id: 7, title: '心理预约', icon: '📅', route: '/appointments', color: '#8B5CF6' },
  { id: 8, title: '系统管理', icon: '⚙️', route: '/system', color: '#000000' }
]

// 图表初始化
onMounted(() => {
  const chart = echarts.init(document.getElementById('riskChart'))
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月'] },
    yAxis: { type: 'value' },
    series: [{
      name: '高风险人数',
      type: 'line',
      data: [18, 22, 23, 20, 19],
      lineStyle: { color: '#EF4444' },
      itemStyle: { color: '#EF4444' }
    }, {
      name: '中低风险人数',
      type: 'line',
      data: [140, 148, 156, 152, 149],
      lineStyle: { color: '#10B981' },
      itemStyle: { color: '#10B981' }
    }]
  })
})

// 方法
const navigateTo = (route) => { /* 路由跳转 */ }
const openAIChat = () => { /* 打开AI对话 */ }
const generateReport = () => { /* 生成报告 */ }
const goToNews = () => { /* 跳转新闻页 */ }
const logout = () => { /* 退出登录 */ }
</script>

<style scoped>
.mental-health-dashboard {
  min-height: 100vh;
  padding: 24px;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e2e8f0;
}
.app-header h1 {
  color: var(--primary-blue);
  font-weight: 700;
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.overview-section {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  margin-bottom: 24px;
}

.data-card, .ai-card, .news-card, .appointments-card {
  border-radius: 12px;
  background: white;
  box-shadow: var(--card-shadow);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  margin: 16px 0;
}

.stats-summary {
  display: flex;
  gap: 24px;
  margin-top: 12px;
}
.stat-item {
  padding: 8px 0;
}
.stat-item.warning span { color: var(--warning-red); }
.stat-item.normal span { color: var(--success-green); }

.ai-content {
  text-align: center;
}
.real-photo {
  width: 100%;
  border-radius: 8px;
  margin-bottom: 16px;
  height: 120px;
  object-fit: cover;
}

.bottom-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.news-list li {
  padding: 8px 0;
  border-bottom: 1px dashed #eee;
  display: flex;
}
.news-date {
  color: #94a3b8;
  margin-right: 12px;
  min-width: 50px;
}

.appointment-list .apt-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
}
</style>