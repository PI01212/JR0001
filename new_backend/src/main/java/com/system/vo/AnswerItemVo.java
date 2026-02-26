// com.system.vo.AnswerItemVo
package com.system.vo;

import lombok.Data;

@Data
public class AnswerItemVo {
    private Long questionId;
    private String questionContent;
    private Integer questionType; // 1-单选, 2-多选, 3-量表, 4-简答
    private Boolean required;
    private java.util.List<String> options; // 题目选项（反序列化后的）
    private String rawAnswerText; // 原始 answerText（用于调试）
    private Object formattedAnswer; // 格式化后的答案（前端友好）
}