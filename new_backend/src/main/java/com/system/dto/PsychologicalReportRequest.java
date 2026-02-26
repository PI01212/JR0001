// src/main/java/com/system/AI/dto/PsychologicalReportRequest.java
package com.system.dto;

import lombok.Data;

@Data
public class PsychologicalReportRequest {
    private String name;
    private Integer age;

    private String gender; // "male", "female", "other"

    // 焦虑程度：1-5 分（1=无，5=严重）
    private Integer anxietyLevel;

    // 抑郁倾向：1-5
    private Integer depressionLevel;

    // 睡眠质量：1-5（1=极差，5=很好）
    private Integer sleepQuality;

    // 近期压力源（可选）
    private String stressSource;

    // 其他补充描述
    private String additionalNotes;
}