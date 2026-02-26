<template>
  <div class="appointment-container">
    <!-- 搜索区域 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="学生">
          <!-- ✅ 改为下拉选择 -->
          <el-select
            v-model="searchForm.studentId"
            placeholder="请选择学生"
            clearable
            filterable
            @change="fetchData"
            style="width: 200px"
          >
            <el-option
              v-for="stu in studentOptions"
              :key="stu.id"
              :label="`${stu.studentName} (${stu.studentNumber})`"
              :value="stu.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable @clear="fetchData">
            <el-option value="pending" label="待处理"></el-option>
            <el-option value="approved" label="已通过"></el-option>
            <el-option value="rejected" label="已驳回"></el-option>
            <el-option value="completed" label="已完成"></el-option>
            <el-option value="cancelled" label="已取消"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
            @change="onDateChange"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="fetchData" :loading="loading">查询</el-button>
          <el-button type="success" icon="el-icon-circle-plus-outline" @click="openSubmitDialog">提交预约</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域（不变） -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="list"
        style="width: 100%"
        border
        stripe
        highlight-current-row
        v-loading="loading"
        :height="tableHeight"
      >
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="studentId" label="学生ID" width="100" align="center"></el-table-column>
        <el-table-column prop="studentName" label="学生姓名" min-width="100" show-overflow-tooltip></el-table-column>
        <el-table-column prop="studentContact" label="联系方式" min-width="140" show-overflow-tooltip></el-table-column>
        <el-table-column prop="appointmentTime" label="预约时间" min-width="160" :formatter="formatDateTime"></el-table-column>
        <el-table-column prop="consultationTopic" label="咨询主题" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag
              :type="getStatusType(scope.row.status)"
              size="small"
            >
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rejectionReason" label="驳回理由" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createdAt" label="申请时间" min-width="160" :formatter="formatDateTime"></el-table-column>
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="info" icon="el-icon-view" @click="viewDetail(scope.row)" plain size="small">详情</el-button>
              <el-button
                v-if="scope.row.status === 'pending'"
                type="success"
                icon="el-icon-check"
                @click="review(scope.row, 'approved')"
                plain
                size="small"
              >通过</el-button>
              <el-button
                v-if="scope.row.status === 'pending'"
                type="warning"
                icon="el-icon-close"
                @click="openRejectDialog(scope.row)"
                plain
                size="small"
              >驳回</el-button>
              <el-button
                v-if="scope.row.status === 'approved'"
                type="primary"
                icon="el-icon-finished"
                @click="updateStatus(scope.row, 'completed')"
                plain
                size="small"
              >完成</el-button>
              <el-button
                v-if="['pending', 'approved'].includes(scope.row.status)"
                type="danger"
                icon="el-icon-delete"
                @click="cancelAppointment(scope.row)"
                plain
                size="small"
              >取消</el-button>
              <el-button
                type="danger"
                icon="el-icon-remove-outline"
                @click="deleteAppointment(scope.row)"
                plain
                size="small"
              >删除</el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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
        ></el-pagination>
      </div>
    </el-card>

    <!-- 提交预约对话框 -->
    <el-dialog title="提交预约申请" v-model="submitDialogVisible" width="50%" center>
      <el-form :model="submitForm" :rules="submitRules" ref="submitFormRef" label-width="100px">
        <!-- ✅ 学生改为下拉选择 -->
        <el-form-item label="学生：" prop="studentId">
          <el-select
            v-model="submitForm.studentId"
            placeholder="请选择学生"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="stu in studentOptions"
              :key="stu.id"
              :label="`${stu.studentName} (${stu.studentNumber})`"
              :value="stu.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间：" prop="appointmentTime">
          <el-date-picker
            v-model="submitForm.appointmentTime"
            type="datetime"
            placeholder="选择日期时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="咨询主题：" prop="consultationTopic">
          <el-input type="textarea" v-model="submitForm.consultationTopic" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppointment">提交</el-button>
      </template>
    </el-dialog>

    <!-- 驳回理由对话框（不变） -->
    <el-dialog title="驳回预约" v-model="rejectDialogVisible" width="40%" center>
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef" label-width="80px">
        <el-form-item label="驳回理由：" prop="rejectionReason">
          <el-input type="textarea" v-model="rejectForm.rejectionReason" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框（不变） -->
    <el-dialog title="预约详情" v-model="detailDialogVisible" width="60%" center>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ detailForm.id }}</el-descriptions-item>
        <el-descriptions-item label="学生ID">{{ detailForm.studentId }}</el-descriptions-item>
        <el-descriptions-item label="学生姓名">{{ detailForm.studentName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ detailForm.studentContact || '—' }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ formatDate(detailForm.appointmentTime) }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDate(detailForm.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(detailForm.status) }}</el-descriptions-item>
        <el-descriptions-item label="驳回理由">{{ detailForm.rejectionReason || '—' }}</el-descriptions-item>
        <el-descriptions-item label="咨询主题" :span="2">{{ detailForm.consultationTopic }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>




<script>
import {
  getAppointmentList,
  submitAppointment,
  reviewAppointment,
  updateAppointmentStatus,
  deleteAppointmentApi
} from '@/api/appointment'
import { getSimpleStudentList } from '@/api/student' // ✅ 新增导入

export default {
  name: 'AppointmentManagement',
  data() {
    return {
      list: [],
      loading: false,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      tableHeight: window.innerHeight - 250,

      // ✅ 新增：学生选项
      studentOptions: [],

      // 搜索表单
      searchForm: {
        studentId: null, // 现在是 Long 类型，不是字符串
        status: '',
        startTime: '',
        endTime: ''
      },
      dateRange: [],

      // 对话框控制
      submitDialogVisible: false,
      rejectDialogVisible: false,
      detailDialogVisible: false,

      // 表单数据
      submitForm: {
        studentId: null, // 改为下拉选择，值为 ID
        appointmentTime: '',
        consultationTopic: ''
      },
      submitRules: {
        studentId: [{ required: true, message: '请选择学生', trigger: 'change' }], // trigger 改为 change
        appointmentTime: [{ required: true, message: '请选择预约时间', trigger: 'change' }],
        consultationTopic: [{ required: true, message: '请输入咨询主题', trigger: 'blur' }]
      },

      rejectForm: {
        id: null,
        rejectionReason: ''
      },
      rejectRules: {
        rejectionReason: [{ required: true, message: '请输入驳回理由', trigger: 'blur' }]
      },

      detailForm: {}
    }
  },
  created() {
    this.loadStudents() // ✅ 先加载学生列表
    this.fetchData()
  },
  methods: {
    // ✅ 加载学生列表
    loadStudents() {
      getSimpleStudentList()
        .then(response => {
          this.studentOptions = response.data || []
        })
        .catch(err => {
          console.error('加载学生列表失败:', err)
          this.$message.warning('学生列表加载失败，可稍后重试')
        })
    },

    formatDate(dateStr) {
      if (!dateStr) return '—'
      let fullDateTime = dateStr
      if (typeof dateStr === 'string' && !dateStr.includes('T') && !dateStr.includes(':')) {
        fullDateTime = `${dateStr} 00:00:00`
      }
      const d = new Date(fullDateTime)
      if (isNaN(d.getTime())) {
        console.warn('Invalid date string:', dateStr)
        return '—'
      }
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    },

    formatDateTime(row, column, cellValue) {
      return this.formatDate(cellValue)
    },

    getStatusText(status) {
      const map = {
        pending: '待处理',
        approved: '已通过',
        rejected: '已驳回',
        completed: '已完成',
        cancelled: '已取消'
      }
      return map[status] || status
    },
    getStatusType(status) {
      const map = {
        pending: 'info',
        approved: 'success',
        rejected: 'danger',
        completed: 'primary',
        cancelled: 'warning'
      }
      return map[status] || ''
    },

    onDateChange(val) {
      if (val) {
        this.searchForm.startTime = val[0]
        this.searchForm.endTime = val[1]
      } else {
        this.searchForm.startTime = ''
        this.searchForm.endTime = ''
      }
    },

    fetchData() {
      this.loading = true
      getAppointmentList({
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        studentId: this.searchForm.studentId,
        status: this.searchForm.status,
        startTime: this.searchForm.startTime,
        endTime: this.searchForm.endTime
      })
        .then(response => {
          this.list = response.data?.rows || []
          this.total = response.data?.total || 0
        })
        .catch(err => {
          this.$message.error('加载预约列表失败：' + (err.message || '未知错误'))
        })
        .finally(() => {
          this.loading = false
        })
    },

    handleSizeChange(val) {
      this.pageSize = val
      this.fetchData()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.fetchData()
    },

    openSubmitDialog() {
      this.submitForm = { studentId: null, appointmentTime: '', consultationTopic: '' }
      this.submitDialogVisible = true
    },
    submitAppointment() {
      this.$refs.submitFormRef.validate(valid => {
        if (valid) {
          submitAppointment(this.submitForm)
            .then(() => {
              this.$message.success('预约提交成功')
              this.submitDialogVisible = false
              this.fetchData()
            })
            .catch(err => {
              this.$message.error('提交失败：' + (err.message || '请重试'))
            })
        }
      })
    },

    viewDetail(row) {
      this.detailForm = { ...row }
      this.detailDialogVisible = true
    },

    review(row, action) {
      reviewAppointment({ id: row.id, action })
        .then(() => {
          this.$message.success(action === 'approved' ? '审核通过' : '已驳回')
          this.fetchData()
        })
        .catch(err => {
          this.$message.error('操作失败：' + (err.message || '请重试'))
        })
    },

    openRejectDialog(row) {
      this.rejectForm.id = row.id
      this.rejectForm.rejectionReason = ''
      this.rejectDialogVisible = true
    },
    confirmReject() {
      this.$refs.rejectFormRef.validate(valid => {
        if (valid) {
          reviewAppointment({
            id: this.rejectForm.id,
            action: 'rejected',
            rejectionReason: this.rejectForm.rejectionReason
          })
            .then(() => {
              this.$message.success('已驳回')
              this.rejectDialogVisible = false
              this.fetchData()
            })
            .catch(err => {
              this.$message.error('驳回失败：' + (err.message || '请重试'))
            })
        }
      })
    },

    updateStatus(row, status) {
      this.$confirm(`确定将该预约标记为“${this.getStatusText(status)}”？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateAppointmentStatus({ id: row.id, status })
          .then(() => {
            this.$message.success('状态更新成功')
            this.fetchData()
          })
          .catch(err => {
            this.$message.error('更新失败：' + (err.message || '请重试'))
          })
      })
    },

    cancelAppointment(row) {
      this.$confirm(`确定取消该预约？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateAppointmentStatus({ id: row.id, status: 'cancelled' })
          .then(() => {
            this.$message.success('已取消')
            this.fetchData()
          })
          .catch(err => {
            this.$message.error('取消失败：' + (err.message || '请重试'))
          })
      })
    },

    deleteAppointment(row) {
      this.$confirm(`确定永久删除该预约记录？`, '危险操作', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        deleteAppointmentApi(row.id)
          .then(() => {
            this.$message.success('删除成功')
            this.fetchData()
          })
          .catch(err => {
            this.$message.error('删除失败：' + (err.message || '请重试'))
          })
      })
    }
  }
}
</script>



<style lang="scss" scoped>
.appointment-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
    ::v-deep .el-card__body {
      padding: 20px;
    }
    .el-form-item {
      margin-bottom: 0;
    }
  }

  .table-card {
    ::v-deep .el-card__body {
      padding: 0;
    }
    .el-table {
      font-size: 14px;
      th {
        background-color: #f5f7fa;
      }
    }
    .pagination-container {
      padding: 16px;
      text-align: right;
    }
  }

  .el-button-group .el-button {
    margin: 0 2px;
  }
}
</style>