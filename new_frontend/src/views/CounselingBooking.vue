<template>
  <div class="appointment-container">
    <!-- 标题 -->
    <h2 class="page-title">提交预约申请</h2>

    <!-- 表单 -->
    <el-form
      :model="appointmentForm"
      :rules="rules"
      ref="appointmentFormRef"
      label-width="100px"
      class="appointment-form"
    >
      <!-- 学生ID（隐藏） -->
      <el-form-item prop="studentId" v-if="false">
        <el-input v-model="appointmentForm.studentId"></el-input>
      </el-form-item>

      <!-- 预约时间 -->
      <el-form-item label="预约时间" prop="appointmentTime">
        <el-date-picker
          v-model="appointmentForm.appointmentTime"
          type="datetime"
          placeholder="选择预约时间"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DDTHH:mm:ss"
          style="width: 100%;"
        />
      </el-form-item>

      <!-- 咨询主题 -->
      <el-form-item label="咨询主题" prop="consultationTopic">
        <el-input
          v-model="appointmentForm.consultationTopic"
          type="textarea"
          :rows="4"
          placeholder="请输入咨询的主题或内容"
        />
      </el-form-item>

      <!-- 提交按钮 -->
      <el-form-item>
        <el-button type="primary" @click="submitForm">提交预约</el-button>
        <el-button @click="resetForm">重置表单</el-button>
      </el-form-item>
    </el-form>

    <!-- 成功提示 -->
    <el-alert
      v-if="successMessage"
      :title="successMessage"
      type="success"
      show-icon
      center
      closable
      @close="successMessage = ''"
    />

    <!-- 错误提示 -->
    <el-alert
      v-if="errorMessage"
      :title="errorMessage"
      type="error"
      show-icon
      center
      closable
      @close="errorMessage = ''"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { submitAppointment } from '@/api/appointment' // 假设你把 API 放在 api/appointment.js
import { useAuthStore } from '@/utils/auth'

// 表单引用
const appointmentFormRef = ref(null)

// 表单数据
const appointmentForm = reactive({
  studentId: null,
  appointmentTime: null,
  consultationTopic: ''
})

// 错误和成功消息
const successMessage = ref('')
const errorMessage = ref('')

// 表单验证规则
const rules = {
  appointmentTime: [
    { required: true, message: '请选择预约时间', trigger: 'change' }
  ],
  consultationTopic: [
    { required: true, message: '请填写咨询主题', trigger: 'blur' },
    { min: 5, max: 200, message: '长度应在 5 到 200 字符之间', trigger: 'blur' }
  ]
}

// 获取当前登录的学生ID
const authStore = useAuthStore()
onMounted(() => {
  if (authStore.userInfo?.id) {
    appointmentForm.studentId = authStore.userInfo.id
  } else {
    ElMessage.error('未获取到学生信息，请重新登录')
  }
})

// 提交表单
const submitForm = () => {
  appointmentFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res = await submitAppointment(appointmentForm)
        if (res.code === 200) {
          ElMessage.success('预约申请提交成功！')
          resetForm()
        } else {
          errorMessage.value = res.msg || '提交失败，请稍后再试'
        }
      } catch (err) {
        console.error(err)
        errorMessage.value = '网络错误，请检查您的网络连接'
      }
    } else {
      ElMessage.error('请检查表单输入')
      return false
    }
  })
}

// 重置表单
const resetForm = () => {
  appointmentFormRef.value.resetFields()
  successMessage.value = ''
  errorMessage.value = ''
}
</script>

<style scoped>
.appointment-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  max-width: 600px;
  margin: 40px auto;
}

.page-title {
  text-align: center;
  margin-bottom: 24px;
  color: #333;
  font-size: 24px;
}

.appointment-form {
  width: 100%;
}
</style>