package com.system.dto.PsychologicalQuestionnaire;

import lombok.Data;

@Data
public class QuestionnaireFilterDTO {
    private String title;
    private Integer status; // 0-草稿, 1-已发布, 2-已关闭
}