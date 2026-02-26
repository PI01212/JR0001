<template>
  <div class="questionnaire-data">
    <!-- 顶部选择问卷 -->
    <el-card shadow="hover" class="select-card">
      <el-form :inline="true">
        <el-form-item label="选择问卷">
          <el-select
            v-model="selectedQuestionnaireId"
            placeholder="请选择已发布的问卷"
            filterable
            @change="loadAnswers"
          >
            <el-option
              v-for="q in publishedList"
              :key="q.id"
              :label="q.title"
              :value="q.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 图表区域 -->
    <div v-if="selectedQuestionnaireId && answerSheets.length > 0" class="charts-container">
      <el-row :gutter="20">
        <el-col :span="12">
          <div id="pieChart" style="width: 100%; height: 400px;"></div>
        </el-col>
        <el-col :span="12">
          <div id="barChart" style="width: 100%; height: 400px;"></div>
        </el-col>
      </el-row>
    </div>

    <!-- 答卷列表 -->
    <el-card shadow="never" v-if="selectedQuestionnaireId" class="table-card">
      <div class="question-title">
        <h3>{{ currentTitle }}</h3>
      </div>

      <el-table :data="answerSheets" v-loading="loading" border stripe>
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="submitTime" label="提交时间" width="180" />

        <el-table-column
          v-for="q in questions"
          :key="q.id"
          :label="q.content"
          :min-width="q.type === 4 ? 200 : 120"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span v-if="row.answersMap && row.answersMap[q.id]">
              {{ formatAnswer(q, row.answersMap[q.id]) }}
            </span>
            <span v-else style="color: #999">未答</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container" v-if="total > pageSize">
        <el-pagination
          background
          @current-change="handlePageChange"
          :current-page="pageNum"
          :page-size="pageSize"
          layout="prev, pager, next, jumper"
          :total="total"
        />
      </div>
    </el-card>

    <el-empty v-else description="请先选择一份问卷" />
  </div>
</template>

<script>
import * as echarts from 'echarts';
import {
  getPublishedQuestionnaires,
  getAnswerSheets,
  getQuestionnaireDetail
} from '@/api/questionnaire';
import { ElMessage } from 'element-plus';

export default {
  name: 'QuestionnaireData',
  data() {
    return {
      publishedList: [],
      selectedQuestionnaireId: null,
      currentTitle: '',
      questions: [],
      answerSheets: [],
      loading: false,
      pageNum: 1,
      pageSize: 100,
      total: 0
    };
  },
  created() {
    this.loadPublished();
  },
  methods: {
    loadPublished() {
      getPublishedQuestionnaires()
        .then(res => {
          this.publishedList = res.data || [];
        })
        .catch(() => {
          ElMessage.error('加载问卷列表失败');
        });
    },

    loadAnswers(id) {
      if (!id) return;
      this.loading = true;

      // 获取问卷详情（含题目）
      getQuestionnaireDetail(id)
        .then(detailRes => {
          const detail = detailRes.data;
          this.currentTitle = detail.questionnaire.title;
          this.questions = detail.questions;

          // 获取答卷
          getAnswerSheets(id)
            .then(answerRes => {
              const sheets = answerRes.data || [];
              this.answerSheets = sheets.map(sheet => {
                const map = {};
                sheet.answers.forEach(a => {
                  map[a.questionId] = a.answerText;
                });
                return {
                  studentId: sheet.studentId,
                  studentName: sheet.studentName,
                  submitTime: sheet.createTime,
                  answersMap: map
                };
              });
              this.total = this.answerSheets.length;
              this.loading = false;

              // 初始化图表
              this.$nextTick(() => {
                this.renderCharts();
              });
            })
            .catch(() => {
              this.answerSheets = [];
              this.total = 0;
              this.loading = false;
              ElMessage.error('加载答卷失败');
            });
        })
        .catch(() => {
          this.questions = [];
          this.currentTitle = '';
          this.loading = false;
          ElMessage.error('加载问卷题目失败');
        });
    },

    renderCharts() {
      this.initPieChart();
      this.initBarChart();
    },

    initPieChart() {
      const chartDom = document.getElementById('pieChart');
      if (!chartDom) return;
      const myChart = echarts.init(chartDom);

      // 性别选项映射
      const genderMap = {
        A: '男',
        B: '女',
        C: '其他/不愿透露'
      };

      const counts = { A: 0, B: 0, C: 0 };
      this.answerSheets.forEach(sheet => {
        const ans = sheet.answersMap[1];
        if (ans && counts.hasOwnProperty(ans)) {
          counts[ans]++;
        }
      });

      const data = Object.entries(counts)
        .filter(([key]) => counts[key] > 0)
        .map(([key, value]) => ({
          name: genderMap[key],
          value
        }));

      const option = {
        title: {
          text: '性别分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '性别',
            type: 'pie',
            radius: '50%',
            data,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      };

      myChart.setOption(option);
    },

    initBarChart() {
      const chartDom = document.getElementById('barChart');
      if (!chartDom) return;
      const myChart = echarts.init(chartDom);

      // 情绪选项顺序必须与问卷一致
      const emotionLabels = ['焦虑', '抑郁', '易怒', '情绪平稳', '兴奋'];
      const counts = [0, 0, 0, 0, 0];

      this.answerSheets.forEach(sheet => {
        const raw = sheet.answersMap[2];
        if (raw) {
          try {
            const selectedIndices = JSON.parse(raw); // 如 ["0","1","2"]
            selectedIndices.forEach(idxStr => {
              const idx = parseInt(idxStr, 10);
              if (!isNaN(idx) && idx >= 0 && idx < counts.length) {
                counts[idx]++;
              }
            });
          } catch (e) {
            console.warn('解析多选题答案失败:', raw);
          }
        }
      });

      const option = {
        title: {
          text: '情绪状态统计（近两周）',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: emotionLabels
        },
        yAxis: {
          type: 'value',
          name: '选择人数'
        },
        series: [
          {
            data: counts,
            type: 'bar',
            itemStyle: {
              color: '#5470c6'
            }
          }
        ]
      };

      myChart.setOption(option);
    },

    formatAnswer(question, answerText) {
      try {
        if (question.type === 2) {
          // 多选：JSON 数组字符串 → 转为标签
          const indices = JSON.parse(answerText);
          return indices
            .map(i => question.options[i])
            .filter(Boolean)
            .join('；');
        } else if (question.type === 1 || question.type === 3) {
          // 单选或量表题：直接返回选项文本
          const index = isNaN(answerText) ? answerText : parseInt(answerText, 10);
          if (typeof index === 'number' && question.options[index]) {
            return question.options[index];
          }
          return answerText;
        } else {
          // 文本题
          return answerText || '（空）';
        }
      } catch (e) {
        return answerText || '（格式错误）';
      }
    },

    handlePageChange(page) {
      this.pageNum = page;
      // 当前为前端分页，可扩展为后端分页
    },

    exportData() {
      ElMessage.warning('答卷导出功能将在后续版本支持');
    }
  },

  beforeUnmount() {
    // 销毁图表实例，防止内存泄漏
    const pieChart = document.getElementById('pieChart');
    const barChart = document.getElementById('barChart');
    if (pieChart) echarts.dispose(pieChart);
    if (barChart) echarts.dispose(barChart);
  }
};
</script>

<style scoped>
.select-card {
  margin-bottom: 20px;
}
.charts-container {
  margin-bottom: 24px;
}
.question-title {
  margin-bottom: 16px;
}
.table-card ::v-deep .el-table th {
  background-color: #f9fafb;
}
.pagination-container {
  margin-top: 16px;
  text-align: center;
}
</style>