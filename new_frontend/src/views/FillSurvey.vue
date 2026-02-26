<template>
  <div class="survey-container">
    <!-- 步骤1：选择问卷 -->
    <div v-if="!currentQuestionnaire" class="step-select">
      <h2 class="page-title">请选择要填写的问卷</h2>
      <el-empty v-if="questionnaires.length === 0" description="暂无可用问卷" />
      <el-card
        v-for="q in questionnaires"
        :key="q.id"
        shadow="hover"
        class="questionnaire-card"
        @click="loadQuestionnaire(q.id)"
      >
        <template #header>
          <div class="card-header">
            <span class="title">{{ q.title }}</span>
            <el-tag size="small" type="success">已发布</el-tag>
          </div>
        </template>
        <p class="description">{{ q.description || '无描述' }}</p>
        <div class="meta">
          <span>创建时间：{{ formatDate(q.createTime) }}</span>
        </div>
      </el-card>
    </div>

    <!-- 步骤2：填写问卷 -->
    <div v-else class="step-fill">
      <div class="header-actions">
        <el-button icon="ArrowLeft" @click="goBackToList">返回问卷列表</el-button>
        <h2 class="survey-title">{{ currentQuestionnaire.title }}</h2>
      </div>
      <p class="survey-desc">{{ currentQuestionnaire.description }}</p>

      <el-form
        ref="formRef"
        :model="answers"
        label-position="top"
        class="questions-form"
      >
        <div
          v-for="question in sortedQuestions"
          :key="question.id"
          class="question-item"
        >
          <el-form-item
            :label="`${question.sortOrder}. ${question.content}`"
            :required="question.required"
            :class="{ 'is-required': question.required }"
          >
            <!-- 单选 (type=1) 或 量表 (type=3) -->
            <el-radio-group
              v-if="question.type === 1 || question.type === 3"
              v-model="answers[question.id]"
            >
              <el-radio
                v-for="(opt, index) in question.options"
                :key="index"
                :label="String(index)"
                border
                style="margin-bottom: 8px"
              >
                {{ opt }}
              </el-radio>
            </el-radio-group>

            <!-- 多选 (type=2) -->
            <el-checkbox-group
              v-else-if="question.type === 2"
              v-model="answers[question.id]"
            >
              <el-checkbox
                v-for="(opt, index) in question.options"
                :key="index"
                :label="String(index)"
                border
                style="margin-bottom: 8px"
              >
                {{ opt }}
              </el-checkbox>
            </el-checkbox-group>

            <!-- 简答 (type=4) -->
            <el-input
              v-else-if="question.type === 4"
              v-model="answers[question.id]"
              type="textarea"
              :autosize="{ minRows: 2, maxRows: 6 }"
              placeholder="请输入您的回答..."
            />

            <!-- 未知题型 -->
            <el-alert
              v-else
              type="warning"
              :closable="false"
              title="不支持的题型"
            />
          </el-form-item>
        </div>
      </el-form>

      <div class="action-buttons">
        <el-button @click="goBackToList">取消</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          @click="handleSubmit"
        >
          {{ submitting ? '提交中...' : '提交答卷' }}
        </el-button>
      </div>
    </div>

    <!-- 提交成功提示 -->
    <el-dialog
      v-model="showSuccessDialog"
      title="提交成功"
      width="300px"
      :show-close="false"
      center
    >
      <el-result icon="success" title="问卷已成功提交！" />
      <template #footer>
        <el-button type="primary" @click="goBackToList">返回问卷列表</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getPublishedQuestionnaires,
  getQuestionnaireDetail,
  submitAnswerSheet
} from '@/api/questionnaire'

// 状态
const questionnaires = ref([])
const currentQuestionnaire = ref(null)
const questions = ref([])
const answers = reactive({})
const submitting = ref(false)
const showSuccessDialog = ref(false)

// 获取问卷列表
const fetchQuestionnaires = async () => {
  try {
    const res = await getPublishedQuestionnaires()
    if (res.code === 200) {
      questionnaires.value = res.data || []
    }
  } catch (err) {
    ElMessage.error('获取问卷列表失败')
  }
}

// 加载问卷详情
const loadQuestionnaire = async (id) => {
  try {
    const res = await getQuestionnaireDetail(id)
    if (res.code === 200) {
      const detail = res.data
      currentQuestionnaire.value = detail.questionnaire
      questions.value = detail.questions || []

      // 初始化 answers 对象（清空之前数据）
      Object.keys(answers).forEach(key => delete answers[key])
    } else {
      ElMessage.error(res.msg || '无法加载该问卷')
    }
  } catch (err) {
    ElMessage.error('加载问卷失败')
  }
}

// 按 sortOrder 排序题目
const sortedQuestions = computed(() => {
  return [...questions.value].sort((a, b) => a.sortOrder - b.sortOrder)
})

// 返回列表
const goBackToList = () => {
  currentQuestionnaire.value = null
  showSuccessDialog.value = false
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// 提交答卷
const handleSubmit = async () => {
  // 基础校验：必答题是否填写
  let hasError = false
  for (const q of questions.value) {
    if (q.required && (!answers[q.id] || answers[q.id].length === 0)) {
      ElMessage.warning(`请填写必答题：${q.content}`)
      hasError = true
      break
    }
  }
  if (hasError) return

  // 构造 SubmitAnswerSheetDTO
  const dto = {
    questionnaireId: currentQuestionnaire.value.id,
    answers: Object.entries(answers).map(([questionId, answerValue]) => {
      let answerText
      const question = questions.value.find(q => q.id == questionId)
      if (question?.type === 2) {
        // 多选：转为 JSON 字符串 ["0","2"]
        answerText = JSON.stringify(answerValue)
      } else {
        // 单选/量表/简答：直接字符串
        answerText = String(answerValue)
      }
      return {
        questionId: Number(questionId),
        answerText
      }
    })
  }

  submitting.value = true
  try {
    const res = await submitAnswerSheet(dto)
    if (res.code === 200) {
      showSuccessDialog.value = true
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (err) {
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 初始加载
fetchQuestionnaires()
</script>

<style scoped>
.survey-container {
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
.questionnaire-card {
  margin-bottom: 16px;
  cursor: pointer;
  transition: transform 0.2s;
}
.questionnaire-card:hover {
  transform: translateY(-2px);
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
.meta {
  color: #999;
  font-size: 13px;
}

/* 填写界面 */
.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
.survey-title {
  margin: 0;
  font-size: 22px;
}
.survey-desc {
  color: #666;
  margin-bottom: 24px;
}

.questions-form {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.question-item {
  margin-bottom: 24px;
}
.question-item :deep(.el-form-item__label) {
  font-weight: bold;
  color: #333;
}
.is-required :deep(.el-form-item__label)::before {
  content: '* ';
  color: #f56c6c;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}
</style>