package com.system.dto.PsychologicalQuestionnaire;

import lombok.Data;

import java.util.List;

@Data
public class UpdateQuestionnaireDTO {
    private Long id;
    private String title;
    private String description;
    private List<QuestionDTO> questions; // 更新时全量替换题目
}


