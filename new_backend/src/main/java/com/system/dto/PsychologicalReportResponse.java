// src/main/java/com/system/AI/dto/PsychologicalReportResponse.java
package com.system.dto;

import lombok.Data;

@Data
public class PsychologicalReportResponse {
    private String reportHtml; // Thymeleaf 渲染后的 HTML
    private String rawAiContent; // 原始 AI 回复（用于调试或存档）
}