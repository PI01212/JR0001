package com.system.dto.PsychologicalQuestionnaire;

import lombok.Data;

import java.util.List;

@Data
public class CreateQuestionnaireDTO {
    private String title;
    private String description;
    private List<QuestionDTO> questions; // 创建时可直接带题目
}


