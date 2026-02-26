<template>
  <div class="student-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="学号" prop="studentNumber">
          <el-input
            placeholder="请输入学号"
            v-model="formInline.filterForm.studentNumber"
            clearable
            @clear="findByLike"
          ></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="studentName">
          <el-input
            placeholder="请输入姓名"
            v-model="formInline.filterForm.studentName"
            clearable
            @clear="findByLike"
          ></el-input>
        </el-form-item>
        <el-form-item label="学院" prop="college">
          <el-input
            placeholder="请输入学院"
            v-model="formInline.filterForm.college"
            clearable
            @clear="findByLike"
          ></el-input>
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input
            placeholder="请输入专业"
            v-model="formInline.filterForm.major"
            clearable
            @clear="findByLike"
          ></el-input>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input
            placeholder="请输入班级"
            v-model="formInline.filterForm.className"
            clearable
            @clear="findByLike"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="findByLike" :loading="listLoading">查询</el-button>
          <el-button type="primary" icon="el-icon-circle-plus-outline" @click="addDialog = true">添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="list"
        style="width: 100%"
        border
        stripe
        highlight-current-row
        v-loading="listLoading"
        :height="tableHeight"
      >
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="studentNumber" label="学号" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="studentName" label="姓名" min-width="100" show-overflow-tooltip></el-table-column>
        <el-table-column prop="account" label="账号" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="college" label="学院" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="major" label="专业" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="className" label="班级" min-width="100" show-overflow-tooltip></el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="phone" label="电话" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="info" icon="el-icon-view" @click="viewDetail(scope.row)" plain size="small">详情</el-button>
              <el-button type="primary" icon="el-icon-edit" @click="updateClick(scope.row)" plain size="small">编辑</el-button>
              <el-button type="danger" icon="el-icon-delete" @click="deleteClick(scope.row)" plain size="small">删除</el-button>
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
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 添加对话框 -->
    <el-dialog title="新增学生" v-model="addDialog" width="50%" center>
      <el-form :model="addForm" :rules="addrules" ref="addFormRef" label-width="100px">
        <el-form-item label="学号：" prop="studentNumber">
          <el-input v-model="addForm.studentNumber"></el-input>
        </el-form-item>
        <el-form-item label="姓名：" prop="studentName">
          <el-input v-model="addForm.studentName"></el-input>
        </el-form-item>
        <el-form-item label="账号：" prop="account">
          <el-input v-model="addForm.account"></el-input>
        </el-form-item>
        <el-form-item label="密码：" prop="password">
          <el-input v-model="addForm.password" type="password"></el-input>
        </el-form-item>
        <el-form-item label="邮箱：" prop="email">
          <el-input v-model="addForm.email"></el-input>
        </el-form-item>
        <el-form-item label="电话：" prop="phone">
          <el-input v-model="addForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="地址：" prop="address">
          <el-input v-model="addForm.address"></el-input>
        </el-form-item>
        <el-form-item label="性别：" prop="gender">
          <el-select v-model="addForm.gender" placeholder="请选择">
            <el-option :value="1" label="男"></el-option>
            <el-option :value="2" label="女"></el-option>
            <el-option :value="0" label="未知"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="学院：" prop="college">
          <el-input v-model="addForm.college"></el-input>
        </el-form-item>
        <el-form-item label="专业：" prop="major">
          <el-input v-model="addForm.major"></el-input>
        </el-form-item>
        <el-form-item label="班级：" prop="className">
          <el-input v-model="addForm.className"></el-input>
        </el-form-item>
        <el-form-item label="学历层次：" prop="educationLevel">
          <el-input v-model="addForm.educationLevel"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addStudent">立即添加</el-button>
          <el-button @click="addDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog title="编辑学生信息" v-model="updateDialog" width="50%" center>
      <el-form :model="updateForm" :rules="updaterules" ref="updateFormRef" label-width="100px">
        <el-form-item label="ID：" prop="id">
          <el-input v-model="updateForm.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="学号：" prop="studentNumber">
          <el-input v-model="updateForm.studentNumber"></el-input>
        </el-form-item>
        <el-form-item label="姓名：" prop="studentName">
          <el-input v-model="updateForm.studentName"></el-input>
        </el-form-item>
        <el-form-item label="账号：" prop="account">
          <el-input v-model="updateForm.account" disabled></el-input>
        </el-form-item>
        <el-form-item label="邮箱：" prop="email">
          <el-input v-model="updateForm.email"></el-input>
        </el-form-item>
        <el-form-item label="电话：" prop="phone">
          <el-input v-model="updateForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="地址：" prop="address">
          <el-input v-model="updateForm.address"></el-input>
        </el-form-item>
        <el-form-item label="性别：" prop="gender">
          <el-select v-model="updateForm.gender" placeholder="请选择">
            <el-option :value="1" label="男"></el-option>
            <el-option :value="2" label="女"></el-option>
            <el-option :value="0" label="未知"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="学院：" prop="college">
          <el-input v-model="updateForm.college"></el-input>
        </el-form-item>
        <el-form-item label="专业：" prop="major">
          <el-input v-model="updateForm.major"></el-input>
        </el-form-item>
        <el-form-item label="班级：" prop="className">
          <el-input v-model="updateForm.className"></el-input>
        </el-form-item>
        <el-form-item label="学历层次：" prop="educationLevel">
          <el-input v-model="updateForm.educationLevel"></el-input>
        </el-form-item>
        <!-- 👇 新增：状态字段 -->
        <el-form-item label="状态：" prop="status">
          <el-select v-model="updateForm.status" placeholder="请选择状态">
            <el-option :value="1" label="正常"></el-option>
            <el-option :value="0" label="禁用"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updateStudent">立即更新</el-button>
          <el-button @click="updateDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="学生信息详情" v-model="detailDialog" width="60%" center>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ detailForm.id }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ detailForm.studentNumber }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detailForm.studentName }}</el-descriptions-item>
        <el-descriptions-item label="账号">{{ detailForm.account }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ getGenderText(detailForm.gender) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detailForm.status === 1 ? 'success' : 'danger'">
            {{ detailForm.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detailForm.email || '—' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ detailForm.phone || '—' }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ detailForm.address || '—' }}</el-descriptions-item>
        <el-descriptions-item label="学历层次">{{ detailForm.educationLevel || '—' }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ detailForm.college || '—' }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ detailForm.major || '—' }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ detailForm.className || '—' }}</el-descriptions-item>
        <el-descriptions-item label="入学日期">{{ formatDate(detailForm.enrollmentDate) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(detailForm.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(detailForm.updateTime) }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ detailForm.role || '—' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
  getStudentList,
  addStudent,
  updateStudent,
  deleteStudent
} from '@/api/student'
import { useAuthStore } from '@/utils/auth'

export default {
  name: 'StudentManagement',
  data() {
    return {
      list: [],
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      tableHeight: window.innerHeight - 250,

      formInline: {
        filterForm: {
          studentNumber: '',
          studentName: '',
          college: '',
          major: '',
          className: ''
        }
      },

      addDialog: false,
      updateDialog: false,
      detailDialog: false,

      addForm: {
        studentNumber: '',
        studentName: '',
        account: '',
        password: '',
        email: '',
        phone: '',
        address: '',
        gender: null,
        college: '',
        major: '',
        className: '',
        educationLevel: ''
      },
      addrules: {
        studentNumber: [{ required: true, message: '请输入学号', trigger: 'blur' }],
        studentName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },

      updateForm: {
        id: null,
        studentNumber: '',
        studentName: '',
        account: '',
        email: '',
        phone: '',
        address: '',
        gender: null,
        college: '',
        major: '',
        className: '',
        educationLevel: '',
        status: null // 👈 默认正常
      },
      updaterules: {
        studentNumber: [{ required: true, message: '请输入学号', trigger: 'blur' }],
        studentName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
      },

      detailForm: {
        id: null,
        studentNumber: '',
        studentName: '',
        account: '',
        email: '',
        phone: '',
        address: '',
        gender: null,
        college: '',
        major: '',
        className: '',
        educationLevel: '',
        enrollmentDate: null,
        createTime: null,
        updateTime: null,
        status: 1,
        role: ''
      }
    }
  },
  created() {
    this.fetchData()
    const authStore = useAuthStore()
    // 若使用 axios 拦截器注入 token，则无需手动设置 headers
  },
  methods: {
    // 格式化日期
    formatDate(date) {
      if (!date) return '—'
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    },

    // 性别文本
    getGenderText(gender) {
      if (gender === 1) return '男'
      if (gender === 2) return '女'
      return '未知'
    },

    fetchData() {
      this.listLoading = true
      getStudentList({
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        filterForm: this.formInline.filterForm
      })
        .then(response => {
          this.list = response.data?.rows || []
          this.total = response.data?.total || 0
        })
        .catch(error => {
          this.$message.error('加载学生列表失败：' + (error.message || '未知错误'))
          console.error(error)
        })
        .finally(() => {
          this.listLoading = false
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
    findByLike() {
      this.pageNum = 1
      this.fetchData()
    },
    addStudent() {
      this.$refs.addFormRef.validate(valid => {
        if (valid) {
          addStudent(this.addForm)
            .then(() => {
              this.$message.success('新增成功')
              this.addDialog = false
              this.fetchData()
            })
            .catch(err => {
              this.$message.error('新增失败：' + (err.message || '请重试'))
            })
        }
      })
    },
    updateClick(row) {
      // 注意：确保 row 中包含 status 字段（后端需返回）
      this.updateForm = { ...row }
      this.updateDialog = true
    },
    updateStudent() {
      this.$refs.updateFormRef.validate(valid => {
        if (valid) {
          updateStudent(this.updateForm)
            .then(() => {
              this.$message.success('更新成功')
              this.updateDialog = false
              this.fetchData()
            })
            .catch(err => {
              this.$message.error('更新失败：' + (err.message || '请重试'))
            })
        }
      })
    },
    viewDetail(row) {
      this.detailForm = { ...row }
      this.detailDialog = true
    },
    deleteClick(row) {
      this.$confirm(`确定要删除学生 "${row.studentName}"（学号：${row.studentNumber}）吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteStudent([row.id])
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
.student-container {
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
    margin: 0 3px;
    &:first-child {
      margin-left: 0;
    }
    &:last-child {
      margin-right: 0;
    }
  }
}
</style>