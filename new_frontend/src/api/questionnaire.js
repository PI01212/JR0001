// api/questionnaire.js
import request from '@/utils/request'; // 假设你已封装 axios 实例为 request

/**
 * 问卷管理 API
 */

// 创建问卷
export function createQuestionnaire(data) {
  return request({
    url: '/questionnaire/create',
    method: 'post',
    data
  });
}

// 更新问卷
export function updateQuestionnaire(data) {
  return request({
    url: '/questionnaire/update',
    method: 'post',
    data
  });
}

// 发布问卷
export function publishQuestionnaire(id) {
  return request({
    url: `/questionnaire/publish/${id}`,
    method: 'post'
  });
}

// 关闭问卷
export function closeQuestionnaire(id) {
  return request({
    url: `/questionnaire/close/${id}`,
    method: 'post'
  });
}

// 获取问卷列表（分页 + 过滤）
export function getQuestionnaireList(data) {
  return request({
    url: '/questionnaire/list',
    method: 'post',
    data
  });
}

// 获取问卷详情（含题目）
export function getQuestionnaireDetail(id) {
  return request({
    url: `/questionnaire/detail/${id}`,
    method: 'get'
  });
}

/**
 * 获取某问卷的所有答卷（管理端）
 */
export function getAnswerSheets(questionnaireId) {
  return request({
    url: `/questionnaire/answers/${questionnaireId}`,
    method: 'get'
  });
}
/**
 * 获取已发布的问卷列表（供学生或管理员选择）
 */
export function getPublishedQuestionnaires() {
  return request({
    url: '/questionnaire/student/list', 
    method: 'get'
  });
}
// 【可选】导出答卷（如需）
// export function exportAnswerSheets(questionnaireId) {
//   return request({
//     url: `/questionnaire/export/${questionnaireId}`,
//     method: 'get',
//     responseType: 'blob' // 用于下载文件
//   });
// }
export function submitAnswerSheet(data) {
  return request({
    url: '/questionnaire/student/submit',
    method: 'post',
    data
  });
}
export function getMyAnswerSheets() {
  return request({
    url: '/questionnaire/student/my-submissions',
    method: 'get'
  });
}
export function getAnswerSheetDetail(answerSheetId) {
  return request({
    url: `/questionnaire/my/answer-sheet/${answerSheetId}`,
    method: 'get'
  });
}
