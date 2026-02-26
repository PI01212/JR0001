// src/api/psychologyReport.js
import request from '@/utils/request';

/**
 * 心理健康报告生成 API（独立于问卷系统）
 */

/**
 * 提交心理自评数据，生成 PDF 报告（返回 Blob）
 * @param {Object} data - 自评数据
 * 示例：
 * {
 *   gender: '男',
 *   emotions: ['焦虑', '抑郁'],
 *   moodScore: 2,
 *   focusScore: 4,
 *   stressSource: '期末考试压力大'
 * }
 */
export function generatePsychologyReport(data) {
  return request({
    url: '/psychology/generate-report',
    method: 'post',
    data,
    responseType: 'blob' // 关键：接收 PDF 二进制流
  });
}