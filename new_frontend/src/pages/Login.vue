<script setup>
import { ref, reactive, onMounted } from 'vue'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userLogin } from '@/api/user'
import { userRegister } from '@/api/student'

// 是否处于注册模式
const isRegister = ref(false)
const router = useRouter()

// 统一表单
const form = reactive({
  id:'',
  studentName: '',
  account: '',
  password: '',
  confirmPassword: ''
})

// 表单验证规则
const rules = {
  studentName: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^\S{2,16}$/, message: '用户名长度为2-16位，不能包含空格', trigger: 'blur' }
  ],
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^[\u4e00-\u9fa5a-zA-Z0-9]{2,10}$/, message: '账号长度为2-10位，可包含中文、字母、数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loginFormRef = ref(null)

// 处理注册
const handleRegister = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userRegister(form.studentName, form.account, form.password)
      if (res.code === 200) {
        ElMessage.success('注册成功')
        isRegister.value = false
      }
    }
  })
}

import { useAuthStore } from '@/utils/auth'

const authStore = useAuthStore()
// 处理登录
const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userLogin(form.account, form.password)
      if (res.code === 200) {
        ElMessage.success('登录成功')
        
        const token = res.data.token
        const userInfo = res.data.userInfo // 确保这里包含 role 字段！

        // 存储到 Pinia
        authStore.login(token, userInfo)

        // 👇 根据角色跳转不同首页
        if (userInfo.role === 'student') {
          await router.push('/student/main') // 学生主页面（你在路由中已定义）
        } else if (userInfo.role === 'admin') {
          await router.push('/homepage/default') // 管理员默认页
        } else {
          ElMessage.warning('未知用户角色，跳转至登录页')
          await router.push('/login')
        }
      }
    }
  })
}
// 处理找回密码
const handleForgotPassword = () => {
  ElMessage.info('请联系管理员或通过邮箱找回密码')
}

// 处理第三方登录
const handleThirdPartyLogin = (type) => {
  ElMessage.info(`使用 ${type.toUpperCase()} 登录`)
}

// ---------- 彩色气泡背景生成 ----------
const bubbles = ref([])

onMounted(() => {
  const bubbleCount = 35 // 气泡数量
  for (let i = 0; i < bubbleCount; i++) {
    const size = 20 + Math.random() * 70 // 20px ~ 90px
    const left = Math.random() * 100      // left 0% ~ 100%
    const duration = 10 + Math.random() * 25 // 10s ~ 35s 让速度有层次
    const delay = Math.random() * 10       // 延迟 0~10s
    const hue = Math.floor(Math.random() * 360) // 全色域随机
    const alpha = 0.4 + Math.random() * 0.5     // 透明度 0.4~0.9
    const bg = `hsla(${hue}, 80%, 70%, ${alpha})` // 彩色柔和气泡

    bubbles.value.push({
      left,
      size,
      duration,
      delay,
      bg
    })
  }
})
</script>

<template>
  <div class="login-container">
    <!-- 彩色气泡背景容器 -->
    <div class="bubble-background">
      <div
        v-for="(bubble, idx) in bubbles"
        :key="idx"
        class="bubble"
        :style="{
          left: bubble.left + '%',
          width: bubble.size + 'px',
          height: bubble.size + 'px',
          background: bubble.bg,
          animationDuration: bubble.duration + 's',
          animationDelay: bubble.delay + 's',
          boxShadow: `0 0 ${bubble.size / 6}px ${bubble.bg}, inset 0 0 8px rgba(255,255,255,0.8)`
        }"
      ></div>
    </div>

    <el-card class="login-card" shadow="hover">
      <div class="header-section">
        <h1 class="system-title">高校心理健康评估跟踪系统</h1>
        <h2 class="login-title">{{ isRegister ? '用户注册' : '欢迎登录' }}</h2>
      </div>

      <el-form ref="loginFormRef" :model="form" :rules="rules" class="login-form" label-width="0">
        <el-form-item prop="account">
          <el-input 
            v-model="form.account" 
            placeholder="账号" 
            :prefix-icon="User" 
            clearable 
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="studentName" v-if="isRegister">
          <el-input
            v-model="form.studentName"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item v-if="isRegister" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            :prefix-icon="Lock"
            show-password 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <el-form-item class="button-container">
          <el-button 
            type="primary" 
            @click="isRegister ? handleRegister() : handleLogin()" 
            class="submit-button"
          >
            {{ isRegister ? '注册' : '登录' }}
          </el-button>
        </el-form-item>

        <div class="operation-links">
          <el-link type="primary" @click="isRegister = !isRegister">
            {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
          </el-link>
          <el-link v-if="!isRegister" type="primary" @click="handleForgotPassword">
            忘记密码？
          </el-link>
        </div>

        <template v-if="!isRegister">
          <div class="divider">
            <span class="divider-text">其他登录方式</span>
          </div>

          <div class="third-party-login">
            <el-button @click="handleThirdPartyLogin('email')" class="third-party-button">
              <el-icon><Message /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('qq')" class="third-party-button">
              <el-icon><img src="@/assets/QQ.svg" alt="QQ" width="20" height="20" /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('wechat')" class="third-party-button">
              <el-icon><img src="@/assets/wechat-fill.svg" alt="WeChat" width="20" height="20" /></el-icon>
            </el-button>
          </div>
        </template>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
/* 整体容器：深色渐变背景衬托彩色气泡 */
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background: radial-gradient(ellipse at center, #f3f3f3 0%, #fdb8ff 100%);
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* 气泡背景层 */
.bubble-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none; /* 让气泡不干扰点击 */
  z-index: 1;
  overflow: hidden;
}

/* 单个气泡 */
.bubble {
  position: absolute;
  top: 0; /* 配合 transform: translateY(100vh) 从底部进入 */
  left: 0;
  border-radius: 50%;
  animation: bubbleUp linear infinite;
  opacity: 0; /* 初始透明，动画中显现 */
  filter: blur(1px); /* 轻微模糊增加柔和感 */
  will-change: transform, opacity;
  pointer-events: none;
}

/* 上升动画：从屏幕下方外部上升到上方外部 */
@keyframes bubbleUp {
  0% {
    transform: translateY(100vh); /* 从底部一个屏幕高度之外开始 */
    opacity: 0;
  }
  10% {
    opacity: 0.9; /* 淡入 */
  }
  50% {
    opacity: 0.8;
  }
  90% {
    opacity: 0.7;
  }
  100% {
    transform: translateY(-100vh); /* 上升到顶部一个屏幕高度之外 */
    opacity: 0;
  }
}

/* 登录卡片：半透明磨砂玻璃效果，突出显示在气泡之上 */
.login-card {
  width: 440px;
  padding: 30px 35px 40px 35px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(15px);
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.3), 0 0 0 1px rgba(255, 255, 255, 0.2) inset;
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.4s ease;
  z-index: 2;
  position: relative;
  animation: cardFloat 6s ease-in-out infinite;
}

@keyframes cardFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

.login-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 28px 60px rgba(0, 0, 0, 0.4), 0 0 0 1px rgba(255, 255, 255, 0.3) inset;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(18px);
}

.header-section {
  text-align: center;
  margin-bottom: 30px;
}

.system-title {
  font-size: 32px;
  color: #1e2b3c;
  font-weight: 600;
  margin-bottom: 12px;
  letter-spacing: 1.5px;
  text-shadow: 2px 2px 6px rgba(255, 255, 255, 0.6);
  background: linear-gradient(135deg, #2c5f8a, #1b3f5c);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-title {
  font-size: 26px;
  color: #1f2e3f;
  font-weight: 500;
  margin: 0;
  text-shadow: 0 2px 5px rgba(255,255,255,0.8);
}

.login-form {
  margin-top: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 14px;
  height: 48px;
  background: rgba(255, 255, 255, 0.7);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05), 0 0 0 1px rgba(255, 255, 255, 0.8) inset;
  transition: all 0.3s ease;
  padding-left: 18px;
}

.custom-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 6px 16px rgba(0, 100, 200, 0.15), 0 0 0 1px #409EFF inset;
  background: rgba(255, 255, 255, 0.9);
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.2), 0 0 0 2px #409EFF inset;
  background: #ffffff;
}

.custom-input :deep(.el-input__inner) {
  font-size: 16px;
  color: #1f2e3f;
}

.button-container {
  margin-top: 30px;
}

.submit-button {
  width: 100%;
  height: 50px;
  font-size: 18px;
  font-weight: 500;
  border-radius: 25px;
  background: linear-gradient(145deg, #409EFF, #2b7ed7);
  border: none;
  transition: all 0.3s ease;
  letter-spacing: 2px;
  box-shadow: 0 8px 18px rgba(64, 158, 255, 0.3);
}

.submit-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 26px rgba(64, 158, 255, 0.4);
  background: linear-gradient(145deg, #53aaff, #3a8ee6);
}

.operation-links {
  display: flex;
  justify-content: space-between;
  margin: 22px 0 18px;
  padding: 0 8px;
}

.operation-links :deep(.el-link) {
  font-size: 15px;
  font-weight: 450;
  color: #2c6b9e;
  text-shadow: 0 1px 2px rgba(255,255,255,0.5);
}

.divider {
  position: relative;
  text-align: center;
  margin: 30px 0 20px;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 32%;
  height: 1px;
  background: rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(2px);
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.divider-text {
  background: transparent;
  padding: 0 20px;
  color: #2f4b6b;
  font-size: 15px;
  font-weight: 450;
  text-shadow: 0 1px 3px rgba(255,255,255,0.7);
}

.third-party-login {
  display: flex;
  justify-content: center;
  gap: 22px;
  margin-top: 20px;
}

.third-party-button {
  width: 52px;
  height: 52px;
  padding: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(6px);
  border: 1px solid rgba(255, 255, 255, 0.7);
  transition: all 0.3s ease;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  font-size: 24px;
  color: #2e4e6e;
}

.third-party-button:hover {
  transform: translateY(-5px) scale(1.05);
  background: rgba(255, 255, 255, 0.9);
  border-color: #409EFF;
  box-shadow: 0 12px 24px rgba(0, 100, 200, 0.25);
  color: #409EFF;
}

.third-party-button i, .third-party-button img {
  filter: drop-shadow(0 2px 3px rgba(0,0,0,0.1));
}

/* 适配小屏幕 */
@media (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 25px 20px;
  }
  
  .system-title {
    font-size: 26px;
  }
  
  .login-title {
    font-size: 22px;
  }
}
</style>