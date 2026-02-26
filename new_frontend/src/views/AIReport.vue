<template>
  <div class="report-page">
    <h2>心理评估报告</h2>

    <!-- 表单 -->
    <div class="form-group">
      <label>姓名 *</label>
      <input v-model="form.name" placeholder="请输入姓名" />
    </div>
    <div class="form-group">
      <label>年龄</label>
      <input type="number" v-model.number="form.age" placeholder="请输入年龄" />
    </div>
    <div class="form-group">
      <label>性别</label>
      <select v-model="form.gender">
        <option value="">-- 请选择 --</option>
        <option value="male">男</option>
        <option value="female">女</option>
        <option value="other">其他</option>
      </select>
    </div>
    <div class="form-group">
      <label>焦虑程度 (1-5)</label>
      <input type="range" min="1" max="5" v-model.number="form.anxietyLevel" />
      <span>{{ form.anxietyLevel }}</span>
    </div>
    <div class="form-group">
      <label>抑郁倾向 (1-5)</label>
      <input type="range" min="1" max="5" v-model.number="form.depressionLevel" />
      <span>{{ form.depressionLevel }}</span>
    </div>
    <div class="form-group">
      <label>睡眠质量 (1=极差, 5=很好)</label>
      <input type="range" min="1" max="5" v-model.number="form.sleepQuality" />
      <span>{{ form.sleepQuality }}</span>
    </div>
    <div class="form-group">
      <label>近期压力源（可选）</label>
      <textarea v-model="form.stressSource" rows="2" placeholder="例如：工作压力、家庭矛盾等"></textarea>
    </div>
    <div class="form-group">
      <label>其他补充描述（可选）</label>
      <textarea v-model="form.additionalNotes" rows="3" placeholder="请描述您的感受或情况"></textarea>
    </div>

    <button @click="generateReport" :disabled="loading">
      {{ loading ? '生成中...' : '生成心理报告' }}
    </button>

    <!-- 错误提示 -->
    <div v-if="error" class="error">{{ error }}</div>

    <!-- 报告预览 -->
    <div v-if="reportHtml" class="report-container">
      <h3>报告预览</h3>
      <div v-html="reportHtml"></div>
    </div>

    <!-- 操作按钮 -->
    <div v-if="reportHtml" class="actions">
      <button @click="downloadReport">📥 下载 HTML 报告</button>
      <button v-if="ossUrl" @click="openOssUrl">🌐 查看云端报告</button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';

// 表单数据
const form = ref({
  name: '',
  age: null,
  gender: '',
  anxietyLevel: 3,
  depressionLevel: 3,
  sleepQuality: 3,
  stressSource: '',
  additionalNotes: ''
});

// 响应式状态
const reportHtml = ref('');
const ossUrl = ref('');
const loading = ref(false);
const error = ref('');

// 生成报告
const generateReport = async () => {
  if (!form.value.name?.trim()) {
    error.value = '请输入姓名';
    return;
  }

  loading.value = true;
  error.value = '';
  reportHtml.value = '';
  ossUrl.value = '';

  try {
    const response = await fetch('/api/report/generate', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(form.value)
    });

    if (!response.ok) {
      throw new Error(`请求失败：${response.status} ${response.statusText}`);
    }

    const data = await response.json();
    reportHtml.value = data.reportHtml || '<p>无报告内容</p>';
    ossUrl.value = data.ossUrl || '';
  } catch (err) {
    console.error('生成报告失败:', err);
    error.value = '生成失败：' + (err.message || '网络错误');
  } finally {
    loading.value = false;
  }
};

// 下载本地 HTML 文件
const downloadReport = () => {
  const blob = new Blob([reportHtml.value], { type: 'text/html;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `心理报告_${form.value.name || '用户'}_${new Date().toISOString().slice(0, 10)}.html`;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
};

// 打开 OSS 链接
const openOssUrl = () => {
  if (ossUrl.value) {
    window.open(ossUrl.value, '_blank', 'noopener,noreferrer');
  }
};
</script>

<style scoped>
.report-page {
  max-width: 700px;
  margin: 40px auto;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.form-group {
  margin-bottom: 16px;
}

label {
  display: block;
  margin-bottom: 6px;
  font-weight: bold;
  color: #333;
}

input,
select,
textarea {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 14px;
}

input[type='range'] {
  width: 80%;
}

button {
  background-color: #409eff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 10px;
  font-size: 14px;
}

button:hover:not(:disabled) {
  background-color: #53a8ff;
}

button:disabled {
  background-color: #b0b0b0;
  cursor: not-allowed;
}

.report-container {
  margin-top: 24px;
  padding: 16px;
  background: #f9f9f9;
  border: 1px solid #ddd;
  border-radius: 6px;
}

.actions {
  margin-top: 16px;
}

.error {
  color: #f56565;
  margin-top: 10px;
}
</style>