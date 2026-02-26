package com.system.dto.PsychologicalQuestionnaire;

import lombok.Data;

@Data
public class QuestionnaireListDTO {
    private Integer pageNum;
    private Integer pageSize;
    private QuestionnaireFilterDTO filterForm;
}