<template>
  <div class="survey-history-container">
    <h2 class="page-title">我的问卷历史</h2>

    <!-- 列表为空时显示 -->
    <el-empty v-if="submissions.length === 0" description="暂无提交记录" />

    <!-- 有记录时显示 -->
    <el-card v-for="submission in submissions" :key="submission.questionnaireId" shadow="hover" class="submission-card">
      <template #header>
        <div class="card-header">
          <span class="title">{{ submission.questionnaireTitle }}</span>
          <el-tag size="small" type="info">{{ formatDate(submission.submitTime) }}</el-tag>
        </div>
      </template>
      <p class="description">您于 {{ formatDate(submission.submitTime) }} 提交了这份问卷。</p>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyAnswerSheets } from '@/api/questionnaire'

// 状态
const submissions = ref([])

// 获取我的答卷记录
const fetchMySubmissions = async () => {
  try {
    const res = await getMyAnswerSheets()
    if (res.code === 200) {
      submissions.value = res.data || []
    }
  } catch (err) {
    ElMessage.error('获取我的问卷记录失败')
  }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 查看详情（可自定义逻辑）
const viewDetails = (submission) => {
  console.log('查看详情', submission)
  // 可以在这里添加跳转到详情页的逻辑或者弹窗显示详情等
}

// 初始加载
onMounted(() => {
  fetchMySubmissions()
})
</script>

<style scoped>
.survey-history-container {
  padding: 20px;
  background-color: #f9fafb;
  min-height: 100vh;
}

.page-title {
  text-align: center;
  margin-bottom: 24px;
  color: #333;
  font-size: 24px;
}

/* 问卷卡片 */
.submission-card {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title {
  font-weight: bold;
  font-size: 18px;
}
.description {
  color: #666;
  margin: 8px 0;
}
</style>