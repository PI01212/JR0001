// com.system.vo.AnswerSheetWithStudentVO.java
package com.system.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AnswerSheetWithStudentVO {
    private Long id;
    private Long questionnaireId;
    private Long studentId;
    private String studentName;      // ← 有这个字段！
    private LocalDateTime submitTime;
    // 可选：status 等其他字段
}