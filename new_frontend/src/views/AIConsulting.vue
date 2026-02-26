<template>
  <div class="ai-counseling-page">
    <header class="chat-header">
      <h1>心灵陪伴助手</h1>
      <p>你可以在这里倾诉压力、焦虑、孤独或任何困扰。我会认真倾听，并尽力给予支持。</p>
    </header>

    <main class="chat-main">
      <div class="chat-history" ref="chatHistoryRef">
        <!-- 欢迎语（首次进入时显示） -->
        <div v-if="messages.length === 0 && !isLoading" class="welcome-message">
          <p>你好呀 👋</p>
          <p>最近过得怎么样？有什么想说的吗？</p>
        </div>

        <!-- 历史消息 -->
        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message', msg.role]"
        >
          <div class="message-bubble">
            {{ msg.content }}
          </div>
        </div>

        <!-- AI 正在生成回复 -->
        <div v-if="isLoading" class="message ai streaming">
          <div class="message-bubble">
            {{ streamingContent }}
            <span class="typing-cursor">▍</span>
          </div>
        </div>
      </div>
    </main>

    <footer class="chat-input-area">
      <div class="input-wrapper">
        <textarea
          v-model="inputMessage"
          @keydown.enter.exact.prevent="sendMessage"
          placeholder="例如：'我最近总是失眠'、'感觉没人理解我'..."
          :disabled="isLoading"
          rows="2"
          maxlength="500"
        ></textarea>
        <button
          @click="sendMessage"
          :disabled="!inputMessage.trim() || isLoading || inputMessage.length > 500"
          class="send-button"
        >
          {{ isLoading ? '倾听中...' : '发送' }}
        </button>
      </div>
      <div class="disclaimer">
        <small>
          💬 本服务为心理支持陪伴，不能替代专业心理咨询。如遇紧急情况，请立即联系学校心理中心或拨打心理援助热线（如北京：010-82951332）。
        </small>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'

// 类型定义
interface ChatMessage {
  role: 'user' | 'ai'
  content: string
}

// 路由（可选，用于跳转回首页等）
const router = useRouter()

// 响应式数据
const messages = ref<ChatMessage[]>([])
const inputMessage = ref('')
const isLoading = ref(false)
const streamingContent = ref('')
const chatHistoryRef = ref<HTMLDivElement | null>(null)

// 自动滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (chatHistoryRef.value) {
      chatHistoryRef.value.scrollTop = chatHistoryRef.value.scrollHeight
    }
  })
}

// 发送消息
const sendMessage = async () => {
  const text = inputMessage.value.trim()
  if (!text || isLoading.value || text.length > 500) return

  // 添加用户消息
  messages.value.push({ role: 'user', content: text })
  inputMessage.value = ''
  scrollToBottom()

  // 开始 AI 回复
  isLoading.value = true
  streamingContent.value = ''

  try {
    const encodedMsg = encodeURIComponent(text)
    const eventSource = new EventSource(`/api/ai/chat/stream?message=${encodedMsg}`)

    eventSource.onmessage = (event) => {
      streamingContent.value += event.data
      scrollToBottom()
    }

    eventSource.onerror = () => {
      console.error('SSE 连接出错')
      eventSource.close()
      if (!streamingContent.value) {
        streamingContent.value = '抱歉，当前无法连接到心理支持服务，请稍后再试。'
      }
      finalizeResponse()
    }

    // 注意：EventSource 在后端调用 sink.complete() 后会自动关闭
    // 但我们无法监听 close 事件，因此依赖流自然结束
    // 实际体验中，用户看到完整内容即可
  } catch (error) {
    console.error('发送失败:', error)
    streamingContent.value = '网络异常，请检查后重试。'
    finalizeResponse()
  }
}

// 将流式内容转为正式消息
const finalizeResponse = () => {
  if (streamingContent.value) {
    messages.value.push({ role: 'ai', content: streamingContent.value })
    streamingContent.value = ''
  }
  isLoading.value = false
  scrollToBottom()
}

// 页面卸载时清理（可选）
// 注意：EventSource 通常在响应完成后自动关闭，无需手动 close
</script>

<style scoped>
.ai-counseling-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.chat-header {
  padding: 20px;
  text-align: center;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chat-header h1 {
  color: #4a6fa5;
  margin: 0 0 8px;
  font-size: 1.5rem;
}

.chat-header p {
  color: #666;
  font-size: 0.95rem;
  max-width: 600px;
  margin: 0 auto;
}

.chat-main {
  flex: 1;
  overflow: hidden;
  padding: 16px;
  display: flex;
  flex-direction: column;
}

.chat-history {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.welcome-message {
  color: #555;
  text-align: center;
  padding: 20px;
  background: #f0f7ff;
  border-radius: 16px;
  margin: 0 auto;
  max-width: 80%;
}

.message {
  display: flex;
  justify-content: flex-start;
}

.message.ai {
  justify-content: flex-end;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 20px;
  max-width: 85%;
  line-height: 1.6;
  font-size: 1rem;
  word-break: break-word;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}

.message.user .message-bubble {
  background: #e3f2fd;
  color: #1565c0;
  border-bottom-left-radius: 6px;
}

.message.ai .message-bubble {
  background: #f1f8e9;
  color: #2e7d32;
  border-bottom-right-radius: 6px;
}

.typing-cursor {
  animation: blink 1s infinite;
  margin-left: 4px;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.chat-input-area {
  padding: 16px;
  background: white;
  border-top: 1px solid #eee;
}

.input-wrapper {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.input-wrapper textarea {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #ccc;
  border-radius: 24px;
  resize: none;
  font-size: 1rem;
  outline: none;
  transition: border-color 0.2s;
}

.input-wrapper textarea:focus {
  border-color: #4a6fa5;
}

.send-button {
  padding: 0 24px;
  background: #4a6fa5;
  color: white;
  border: none;
  border-radius: 24px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  transition: background 0.2s;
}

.send-button:hover:not(:disabled) {
  background: #3a5a80;
}

.send-button:disabled {
  background: #cccccc;
  cursor: not-allowed;
}

.disclaimer {
  text-align: center;
  color: #888;
  font-size: 0.85rem;
}
</style>