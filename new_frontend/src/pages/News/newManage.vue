<template>
  <div class="news-management">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="searchForm" inline @submit.prevent="handleSearch">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <div class="action-bar">
      <el-button type="primary" icon="Plus" @click="openAddDialog">新增新闻</el-button>
    </div>

    <!-- 新闻列表 -->
    <el-table
      :data="tableData"
      border
      style="width: 100%; margin-top: 16px"
      v-loading="loading"
      row-key="id"
    >
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column label="封面图" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.imageUrl"
            :src="row.imageUrl"
            fit="cover"
            style="width: 80px; height: 50px; border-radius: 4px"
            :preview-src-list="[row.imageUrl]"
            :initial-index="0"
          />
          <span v-else>无</span>
        </template>
      </el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button type="info" size="small" @click="openDetailDialog(row)">详情</el-button>
          <el-button type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.pageNum"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      layout="total, sizes, prev, pager, next, jumper"
      :page-sizes="[10, 20, 30, 50]"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      style="margin-top: 20px; justify-content: flex-end"
    />

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="新闻详情"
      width="800px"
      top="5vh"
      :close-on-click-modal="false"
    >
      <div v-if="detailData" class="news-detail">
        <h2 class="detail-title">{{ detailData.title }}</h2>
        <div class="detail-meta">
          <el-tag size="small" type="info">ID: {{ detailData.id }}</el-tag>
          <span class="detail-time">发布时间：{{ detailData.createdTime }}</span>
        </div>
        <div v-if="detailData.imageUrl" class="detail-cover">
          <el-image
            :src="detailData.imageUrl"
            fit="cover"
            style="width: 100%; max-height: 300px; border-radius: 6px; margin: 16px 0"
            :preview-src-list="[detailData.imageUrl]"
          />
        </div>
        <div class="detail-content" v-html="detailData.content || '暂无内容'"></div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增新闻对话框 -->
    <el-dialog v-model="addDialogVisible" title="新增新闻" width="800px" @close="resetAddForm">
      <el-form ref="addFormRef" :model="addForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入新闻标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <RichTextEditor v-model="addForm.content" />
        </el-form-item>
        <el-form-item label="封面图：">
          <div class="cover-upload-area" @click="$refs.addCoverUploader?.$el.querySelector('input').click()">
            <div v-if="addForm.imageUrl" class="cover-preview">
              <el-image :src="addForm.imageUrl" fit="cover" class="cover-img" />
              <div class="cover-mask">点击更换</div>
            </div>
            <div v-else class="cover-placeholder">
              <i class="el-icon-upload"></i>
              <span>点击上传封面图</span>
            </div>
          </div>
          <el-upload
            ref="addCoverUploader"
            :show-file-list="false"
            :auto-upload="true"
            action="/api/upload"
            name="file"
            :headers="{ 'Authorization': authStore?.token }"
            :on-success="(res) => handleCoverSuccess(res, 'add')"
            :on-error="() => ElMessage.error('封面图上传失败')"
            style="display: none"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑新闻对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑新闻" width="800px" @close="resetEditForm">
      <el-form ref="editFormRef" :model="updateForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="updateForm.title" placeholder="请输入新闻标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <RichTextEditor v-model="updateForm.content" />
        </el-form-item>
        <el-form-item label="封面图：">
          <div class="cover-upload-area" @click="$refs.updateCoverUploader?.$el.querySelector('input').click()">
            <div v-if="updateForm.imageUrl" class="cover-preview">
              <el-image :src="updateForm.imageUrl" fit="cover" class="cover-img" />
              <div class="cover-mask">点击更换</div>
            </div>
            <div v-else class="cover-placeholder">
              <i class="el-icon-upload"></i>
              <span>点击上传封面图</span>
            </div>
          </div>
          <el-upload
            ref="updateCoverUploader"
            :show-file-list="false"
            :auto-upload="true"
            action="/api/upload"
            name="file"
            :headers="{ 'Authorization': authStore?.token }"
            :on-success="(res) => handleCoverSuccess(res, 'update')"
            :on-error="() => ElMessage.error('封面图上传失败')"
            style="display: none"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUpdateForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/utils/auth'
import {
  getNewsList,
  addNews,
  updateNews,
  deleteNews
} from '@/api/news'
import RichTextEditor from '@/pages/News/RichTextEditor.vue'

export default {
  name: 'NewsManagement',
  components: {
    RichTextEditor
  },
  setup() {
    const authStore = useAuthStore()

    // 搜索表单
    const searchForm = reactive({ title: '' })

    // 表格数据
    const tableData = ref([])
    const loading = ref(false)

    // 分页
    const pagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    // 新增表单
    const addFormRef = ref(null)
    const addForm = reactive({
      title: '',
      content: '',
      imageUrl: ''
    })
    const addDialogVisible = ref(false)

    // 编辑表单
    const editFormRef = ref(null)
    const updateForm = reactive({
      id: null,
      title: '',
      content: '',
      imageUrl: ''
    })
    const editDialogVisible = ref(false)

    // 详情
    const detailDialogVisible = ref(false)
    const detailData = ref(null)

    // 表单规则
    const rules = {
      title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
      content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
    }

    // 获取新闻列表 —— ✅ 关键修复：使用 filterForm 结构
    const fetchNewsList = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.pageNum,
          pageSize: pagination.pageSize,
          filterForm: {
            title: searchForm.title || '' // ← 修复点：包裹在 filterForm 中
          }
        }
        const res = await getNewsList(params)
        if (res.code === 200) {
          tableData.value = res.data.rows || []
          pagination.total = res.data.total || 0
        } else {
          ElMessage.error(res.msg || '获取新闻列表失败')
        }
      } catch (error) {
        ElMessage.error('网络错误，请稍后重试')
        console.error('fetchNewsList error:', error)
      } finally {
        loading.value = false
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.pageNum = 1
      fetchNewsList()
    }

    // 重置搜索
    const resetSearch = () => {
      searchForm.title = ''
      pagination.pageNum = 1
      fetchNewsList()
    }

    // 分页事件
    const handleSizeChange = (val) => {
      pagination.pageSize = val
      fetchNewsList()
    }
    const handleCurrentChange = (val) => {
      pagination.pageNum = val
      fetchNewsList()
    }

    // 打开新增
    const openAddDialog = () => {
      addDialogVisible.value = true
    }

    // 重置新增表单
    const resetAddForm = () => {
      addFormRef.value?.resetFields()
      addForm.content = ''
      addForm.imageUrl = ''
    }

    // 提交新增
    const submitAddForm = async () => {
      try {
        await addFormRef.value.validate()
        await addNews(addForm)
        ElMessage.success('新增成功')
        addDialogVisible.value = false
        fetchNewsList()
      } catch (error) {
        ElMessage.error(error.message || '新增失败')
      }
    }

    // 打开编辑
    const openEditDialog = (row) => {
      Object.assign(updateForm, { ...row })
      editDialogVisible.value = true
    }

    // 重置编辑表单
    const resetEditForm = () => {
      editFormRef.value?.resetFields()
      updateForm.content = ''
      updateForm.imageUrl = ''
    }

    // 提交编辑
    const submitUpdateForm = async () => {
      try {
        await editFormRef.value.validate()
        await updateNews(updateForm)
        ElMessage.success('更新成功')
        editDialogVisible.value = false
        fetchNewsList()
      } catch (error) {
        ElMessage.error(error.message || '更新失败')
      }
    }

    // 删除
    const handleDelete = (id) => {
      ElMessageBox.confirm('确定要删除这条新闻吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        await deleteNews([id])
        ElMessage.success('删除成功')
        fetchNewsList()
      }).catch(() => {})
    }

    // 封面图上传成功回调
    const handleCoverSuccess = (response, type) => {
      if (response && response.code === 200) {
        const url = response.data
        if (type === 'add') {
          addForm.imageUrl = url
        } else if (type === 'update') {
          updateForm.imageUrl = url
        }
        ElMessage.success('封面图上传成功')
      } else {
        ElMessage.error('上传失败：' + (response?.msg || ''))
      }
    }

    // 打开详情
    const openDetailDialog = (row) => {
      detailData.value = { ...row }
      detailDialogVisible.value = true
    }

    // 初始化
    onMounted(() => {
      fetchNewsList()
    })

    return {
      authStore,
      searchForm,
      tableData,
      loading,
      pagination,
      addFormRef,
      addForm,
      addDialogVisible,
      editFormRef,
      updateForm,
      editDialogVisible,
      detailDialogVisible,
      detailData,
      rules,
      handleSearch,
      resetSearch,
      handleSizeChange,
      handleCurrentChange,
      openAddDialog,
      resetAddForm,
      submitAddForm,
      openEditDialog,
      resetEditForm,
      submitUpdateForm,
      handleDelete,
      handleCoverSuccess,
      openDetailDialog,
      ElMessage
    }
  }
}
</script>

<style scoped>
.news-management {
  padding: 20px;
}

.search-card {
  border-radius: 8px;
}

.action-bar {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

/* 封面图上传区域 */
.cover-upload-area {
  width: 120px;
  height: 80px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}

.cover-upload-area:hover {
  border-color: #409eff;
}

.cover-preview {
  width: 100%;
  height: 100%;
  position: relative;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-mask {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  text-align: center;
  font-size: 12px;
  padding: 2px 0;
}

.cover-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #999;
  font-size: 12px;
}

.cover-placeholder i {
  font-size: 24px;
  margin-bottom: 4px;
}

/* 详情样式 */
.news-detail {
  padding: 0 10px;
}

.detail-title {
  font-size: 22px;
  color: #333;
  margin-bottom: 12px;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  color: #666;
  font-size: 14px;
}

.detail-time {
  color: #999;
}

.detail-content {
  line-height: 1.8;
  font-size: 16px;
  word-break: break-word;
}

/* 富文本内容通用样式 */
.detail-content :deep(h1),
.detail-content :deep(h2),
.detail-content :deep(h3) {
  margin: 18px 0 12px;
  color: #333;
}

.detail-content :deep(p) {
  margin: 10px 0;
}

.detail-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 16px 0;
}

.detail-content :deep(ul),
.detail-content :deep(ol) {
  padding-left: 20px;
  margin: 12px 0;
}

.detail-content :deep(a) {
  color: #409eff;
  text-decoration: underline;
}

.detail-content :deep(blockquote) {
  border-left: 4px solid #ddd;
  padding-left: 16px;
  margin: 16px 0;
  color: #666;
}
</style>