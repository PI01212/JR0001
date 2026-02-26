<template>
  <div class="news-grid-container">
    <h2 class="page-title">校园新闻</h2>

    <!-- 新闻卡片网格 -->
    <div class="news-grid">
      <div
        v-for="item in newsList"
        :key="item.id"
        class="news-card"
        @click="showDetail(item)"
      >
        <!-- 封面图 -->
        <div class="card-image">
          <el-image
            v-if="item.imageUrl"
            :src="item.imageUrl"
            fit="cover"
            lazy
            :preview-src-list="[item.imageUrl]"
            preview-teleported
            style="width: 100%; height: 160px; border-radius: 8px"
          />
          <div v-else class="image-placeholder">
            <el-icon><Picture /></el-icon>
            <span>无封面</span>
          </div>
        </div>

        <!-- 标题 -->
        <div class="card-title">{{ item.title }}</div>

        <!-- 发布时间（可选） -->
        <div class="card-time">{{ formatDate(item.createdTime) }}</div>
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="detailData?.title || '新闻详情'"
      width="800px"
      top="5vh"
      :close-on-click-modal="false"
      append-to-body
    >
      <div v-if="detailData" class="news-detail">
        <div v-if="detailData.imageUrl" class="detail-cover">
          <el-image
            :src="detailData.imageUrl"
            fit="cover"
            style="width: 100%; max-height: 300px; border-radius: 6px; margin-bottom: 16px"
            :preview-src-list="[detailData.imageUrl]"
            preview-teleported
          />
        </div>
        <div class="detail-content" v-html="detailData.content || '暂无内容'"></div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { getNewsList } from '@/api/news'

const newsList = ref([])
const detailDialogVisible = ref(false)
const detailData = ref(null)

// 获取新闻列表
const fetchNews = async () => {
  try {
    const res = await getNewsList({
      pageNum: 1,
      pageSize: 100, // 一次性拉取全部（因 total=9）
      filterForm: {}
    })

    if (res.code === 200) {
      newsList.value = res.data.rows || []
    } else {
      ElMessage.error(res.msg || '获取新闻失败')
    }
  } catch (err) {
    console.error(err)
    ElMessage.error('网络错误')
  }
}

// 格式化日期（兼容 "2026-03-15" 字符串）
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.split('T')[0] // 若是 ISO 字符串也兼容
}

// 显示详情
const showDetail = (item) => {
  detailData.value = { ...item }
  detailDialogVisible.value = true
}

onMounted(() => {
  fetchNews()
})
</script>

<style scoped>
.news-grid-container {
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

/* 响应式网格布局 */
.news-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.news-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  padding: 16px;
}

.news-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
}

.card-image {
  width: 100%;
  height: 160px;
  margin-bottom: 12px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.image-placeholder .el-icon {
  font-size: 32px;
  margin-bottom: 6px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 8px;
}

.card-time {
  font-size: 13px;
  color: #999;
}

/* 详情弹窗内容样式 */
.news-detail {
  padding: 0 10px;
}

.detail-content {
  line-height: 1.8;
  font-size: 16px;
  color: #333;
  word-break: break-word;
}

.detail-content img {
  max-width: 100%;
  height: auto;
  border-radius: 6px;
  margin: 12px 0;
}
</style>