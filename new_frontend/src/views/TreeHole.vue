<template>
  <div class="tree-hole-container">
    <div class="header-actions">
      <h2>🌳 树洞广场</h2>
      <el-button type="primary" size="small" @click="showAddPostDialog = true">
        + 发布树洞
      </el-button>
    </div>

    <!-- 加载状态 -->
    <el-skeleton v-if="loading" :rows="5" animated />

    <!-- 问题列表 -->
    <el-card
      v-for="post in postList"
      :key="post.postId"
      class="post-item"
      shadow="hover"
      @click="openPostDetail(post.postId)"
    >
      <div class="post-header">
        <span class="post-title">{{ post.title }}</span>
        <el-tag size="small" type="info">{{ formatDate(post.createdTime) }}</el-tag>
      </div>
      <p class="post-content">{{ post.content }}</p>
    </el-card>

    <!-- 发布树洞弹窗 -->
    <el-dialog v-model="showAddPostDialog" title="发布新树洞" width="500px" @close="resetAddForm">
      <el-form :model="addPostForm" :rules="addPostRules" ref="addPostFormRef" label-width="60px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="addPostForm.title" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="addPostForm.content"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddPostDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAddPost" :loading="addPostLoading">发布</el-button>
      </template>
    </el-dialog>

    <!-- 树洞详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      width="600px"
      top="10vh"
      :title="selectedPost.title || '树洞详情'"
      @close="resetDialog"
    >
      <div v-if="selectedPost.postId">
        <p><strong>内容：</strong>{{ selectedPost.content }}</p>
        <p class="post-time">发布时间：{{ formatDate(selectedPost.createdTime) }}</p>

        <el-divider>💬 回答 ({{ replies.length }})</el-divider>

        <!-- 回复输入框 -->
        <el-input
          v-model="newReplyContent"
          type="textarea"
          :rows="2"
          placeholder="写下你的暖心回复..."
          maxlength="200"
          show-word-limit
          style="margin-bottom: 12px;"
        />
        <el-button type="primary" size="small" @click="submitReply" :loading="replySubmitLoading">
          发送回复
        </el-button>

        <!-- 回复列表 -->
        <div v-if="replyLoading" class="reply-loading">
          <el-skeleton :rows="3" />
        </div>
        <div v-else>
          <div v-for="(reply, index) in replies" :key="index" class="reply-item">
            <img :src="getRandomAvatar()" class="reply-avatar" />
            <div class="reply-info">
              <div class="reply-name">{{ getRandomName() }}</div>
              <div class="reply-content">{{ reply.content }}</div>
              <div class="reply-time">{{ formatDate(reply.createdTime) }}</div>
            </div>
          </div>

          <el-empty v-if="replies.length === 0" description="暂无回答" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth' 
const router = useRouter()
const authStore = useAuthStore()
// ====== 数据 ======
const loading = ref(false)
const postList = ref([])
const dialogVisible = ref(false)
const selectedPost = ref({})
const replies = ref([])
const replyLoading = ref(false)
const newReplyContent = ref('')
const replySubmitLoading = ref(false)

// ====== 发布树洞 ======
const showAddPostDialog = ref(false)
const addPostFormRef = ref()
const addPostLoading = ref(false)
const addPostForm = reactive({
  title: '',
  content: ''
})
const addPostRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

// ====== 工具函数 ======
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getRandomAvatar = () => {
  const gender = Math.random() > 0.5 ? 'men' : 'women'
  const id = Math.floor(Math.random() * 99) + 1
  return `https://randomuser.me/api/portraits/${gender}/${id}.jpg`
}

const getRandomName = () => {
  const names = ['星辰', '小鹿', '匿名者', '树洞旅人', '夜行者', '微光', '风语者', '云游僧', '静水流深']
  return names[Math.floor(Math.random() * names.length)]
}

// ====== 错误处理 ======
const handleError = (error) => {
  if (error.response?.status === 401) {
    ElMessage.error('登录已过期，请重新登录')
    router.push('/login')
  } else {
    ElMessage.error(error.response?.data?.msg || '请求失败')
  }
  console.error('Request error:', error)
}

// ====== 获取树洞列表 ======
const fetchPosts = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/posts/list',
      method: 'post',
      data: {
        pageNum: 1,
        pageSize: 20,
        filterForm: {}
      }
    })
    postList.value = res.data.rows || [] // 注意：你返回的是 rows，不是 list！
  } catch (error) {
    handleError(error)
  } finally {
    loading.value = false
  }
}

// ====== 打开详情 ======
const openPostDetail = async (postId) => {
  const post = postList.value.find(p => p.postId === postId)
  if (!post) return

  selectedPost.value = post
  dialogVisible.value = true
  await fetchReplies(postId)
}

// ====== 获取回复 ======
const fetchReplies = async (postId) => {
  replyLoading.value = true
  try {
    const res = await request({
      url: `/replies/list/${postId}`,
      method: 'get'
    })
    replies.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    handleError(error)
    replies.value = []
  } finally {
    replyLoading.value = false
  }
}

const submitReply = async () => {
  if (!newReplyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  replySubmitLoading.value = true
  try {
    const studentId = authStore.userInfo?.studentId || authStore.userInfo?.id
    if (!studentId) {
      ElMessage.error('用户信息异常，请重新登录')
      return
    }

    await request({
      url: '/replies/add',
      method: 'post',
      data: {
        postId: selectedPost.value.postId,
        content: newReplyContent.value.trim(),
        studentId: studentId // 👈 回复也需要 studentId
      }
    })
    ElMessage.success('回复成功')
    newReplyContent.value = ''
    await fetchReplies(selectedPost.value.postId)
  } catch (error) {
    handleError(error)
  } finally {
    replySubmitLoading.value = false
  }
}
const submitAddPost = async () => {
  await addPostFormRef.value.validate(async (valid) => {
    if (!valid) return

    addPostLoading.value = true
    try {
      // 👇 从 store 获取 studentId
      const studentId = authStore.userInfo?.studentId || authStore.userInfo?.id
      if (!studentId) {
        ElMessage.error('用户信息异常，请重新登录')
        return
      }

      await request({
        url: '/posts/add',
        method: 'post',
        data: {
          title: addPostForm.title,
          content: addPostForm.content,
          studentId: studentId // 👈 关键：传给后端
        }
      })
      ElMessage.success('树洞发布成功')
      showAddPostDialog.value = false
      await fetchPosts()
    } catch (error) {
      handleError(error)
    } finally {
      addPostLoading.value = false
    }
  })
}
// ====== 重置 ======
const resetAddForm = () => {
  addPostForm.title = ''
  addPostForm.content = ''
  if (addPostFormRef.value) addPostFormRef.value.clearValidate()
}

const resetDialog = () => {
  replies.value = []
  newReplyContent.value = ''
  replyLoading.value = false
  replySubmitLoading.value = false
}

// ====== 初始化 ======
fetchPosts()
</script>

<style scoped>
.tree-hole-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}
.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.post-item {
  margin-bottom: 16px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}
.post-item:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.1) !important;
}
.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.post-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}
.post-content {
  color: #666;
  line-height: 1.5;
  white-space: pre-wrap;
}
.post-time {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}
.reply-item {
  display: flex;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px dashed #eee;
}
.reply-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 12px;
}
.reply-info {
  flex: 1;
}
.reply-name {
  font-weight: bold;
  color: #409eff;
}
.reply-content {
  margin: 4px 0;
  color: #333;
  line-height: 1.5;
}
.reply-time {
  font-size: 12px;
  color: #999;
}
.reply-loading {
  padding: 10px 0;
}
</style>