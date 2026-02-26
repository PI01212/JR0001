<template>
  <div class="questionnaire-manage">
    <!-- 搜索与操作区 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="问卷标题">
          <el-input v-model="filterForm.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="0"></el-option>
            <el-option label="已发布" :value="1"></el-option>
            <el-option label="已关闭" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="fetchList">查询</el-button>
          <el-button type="success" icon="Plus" @click="openCreateDialog">新建问卷</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 问卷列表 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="问卷标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">已关闭</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row.id)">查看/编辑</el-button>
            <el-button
              v-if="row.status === 0"
              size="small"
              type="success"
              @click="publish(row.id)"
            >发布</el-button>
            <el-button
              v-if="row.status === 1"
              size="small"
              type="warning"
              @click="close(row.id)"
            >关闭</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageNum"
          :page-sizes="[10, 20, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        />
      </div>
    </el-card>

    <!-- 创建/编辑问卷对话框 -->
    <el-dialog
      :title="editMode ? '编辑问卷' : '新建问卷'"
      v-model="dialogVisible"
      width="70%"
      destroy-on-close
    >
      <el-form :model="questionnaireForm" label-width="80px" ref="formRef">
        <el-form-item label="标题" prop="title" required>
          <el-input v-model="questionnaireForm.title" placeholder="请输入问卷标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="questionnaireForm.description"
            type="textarea"
            placeholder="请输入问卷描述"
            :rows="2"
          />
        </el-form-item>

        <el-divider>题目列表</el-divider>
        <div v-for="(q, index) in questionnaireForm.questions" :key="index" class="question-item">
          <el-card shadow="light">
            <el-row :gutter="10">
              <el-col :span="18">
                <el-form-item label="题干" :prop="'questions.' + index + '.content'" required>
                  <el-input v-model="q.content" placeholder="请输入题目内容" />
                </el-form-item>
              </el-col>
              <el-col :span="4">
                <el-form-item label="类型">
                  <el-select v-model="q.type" placeholder="题型">
                    <el-option :value="1" label="单选" />
                    <el-option :value="2" label="多选" />
                    <el-option :value="3" label="量表" />
                    <el-option :value="4" label="简答" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="2">
                <el-button type="danger" icon="Delete" circle @click="removeQuestion(index)" />
              </el-col>
            </el-row>

            <!-- 选项输入（仅适用于单选、多选、量表） -->
            <div v-if="[1, 2, 3].includes(q.type)" class="options-section">
              <el-form-item label="选项">
                <el-tag
                  v-for="(opt, idx) in q.options"
                  :key="idx"
                  closable
                  @close="removeOption(index, idx)"
                  style="margin-right: 8px; margin-bottom: 6px"
                >
                  {{ opt }}
                </el-tag>
                <el-input
                  v-model="newOption"
                  placeholder="输入选项后回车"
                  size="small"
                  @keyup.enter="addOption(index)"
                  style="width: 150px; margin-top: 6px"
                />
              </el-form-item>
            </div>

            <el-checkbox v-model="q.required">必答</el-checkbox>
          </el-card>
        </div>

        <el-button type="primary" plain @click="addQuestion" style="margin-top: 10px">
          + 添加题目
        </el-button>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveQuestionnaire">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
  getQuestionnaireList,
  createQuestionnaire,
  updateQuestionnaire,
  publishQuestionnaire,
  closeQuestionnaire,
  getQuestionnaireDetail
} from '@/api/questionnaire'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      filterForm: {
        title: '',
        status: null
      },
      dialogVisible: false,
      editMode: false,
      currentId: null,
      newOption: '',
      questionnaireForm: {
        title: '',
        description: '',
        questions: []
      }
    }
  },
  created() {
    this.fetchList()
  },
  methods: {
    fetchList() {
      this.loading = true
      getQuestionnaireList({
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        ...this.filterForm // 注意：后端 DTO 应包含 title/status 字段
      })
        .then(res => {
          this.list = res.data.rows || []
          this.total = res.data.total || 0
        })
        .finally(() => (this.loading = false))
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.fetchList()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.fetchList()
    },
    openCreateDialog() {
      this.editMode = false
      this.currentId = null
      this.questionnaireForm = {
        title: '',
        description: '',
        questions: [{ type: 1, content: '', required: true, options: [] }]
      }
      this.dialogVisible = true
    },
    viewDetail(id) {
      this.editMode = true
      this.currentId = id
      getQuestionnaireDetail(id).then(res => {
        const detail = res.data
        this.questionnaireForm = {
          title: detail.questionnaire.title,
          description: detail.questionnaire.description,
          questions: detail.questions.map(q => ({
            id: q.id,
            type: q.type,
            content: q.content,
            required: q.required,
            options: q.options || [],
            sortOrder: q.sortOrder
          }))
        }
        this.dialogVisible = true
      })
    },
    addQuestion() {
      this.questionnaireForm.questions.push({
        type: 1,
        content: '',
        required: true,
        options: []
      })
    },
    removeQuestion(index) {
      this.questionnaireForm.questions.splice(index, 1)
    },
    addOption(qIndex) {
      if (this.newOption.trim()) {
        this.questionnaireForm.questions[qIndex].options.push(this.newOption.trim())
        this.newOption = ''
      }
    },
    removeOption(qIndex, optIndex) {
      this.questionnaireForm.questions[qIndex].options.splice(optIndex, 1)
    },
    saveQuestionnaire() {
      const dto = {
        title: this.questionnaireForm.title,
        description: this.questionnaireForm.description,
        questions: this.questionnaireForm.questions.map((q, idx) => ({
          id: q.id,
          type: q.type,
          content: q.content,
          required: q.required,
          options: q.options,
          sortOrder: idx + 1
        }))
      }

      if (this.editMode) {
        dto.id = this.currentId
        updateQuestionnaire(dto).then(() => {
          ElMessage.success('更新成功')
          this.dialogVisible = false
          this.fetchList()
        })
      } else {
        createQuestionnaire(dto).then(() => {
          ElMessage.success('创建成功')
          this.dialogVisible = false
          this.fetchList()
        })
      }
    },
    publish(id) {
      ElMessageBox.confirm('确定要发布该问卷吗？', '提示', {
        type: 'warning'
      }).then(() => {
        publishQuestionnaire(id).then(() => {
          ElMessage.success('发布成功')
          this.fetchList()
        })
      })
    },
    close(id) {
      ElMessageBox.confirm('确定要关闭该问卷吗？关闭后学生无法再提交！', '提示', {
        type: 'warning'
      }).then(() => {
        closeQuestionnaire(id).then(() => {
          ElMessage.success('已关闭')
          this.fetchList()
        })
      })
    }
  }
}
</script>

<style scoped>
.question-item {
  margin-bottom: 16px;
}
.options-section {
  margin-top: 10px;
}
.pagination-container {
  margin-top: 16px;
  text-align: right;
}
</style>