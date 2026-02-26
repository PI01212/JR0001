package com.system.dto.PsychologicalQuestionnaire;

import lombok.Data;

import java.util.List;

@Data
public class SubmitAnswerSheetDTO {
    private Long questionnaireId;
    private List<AnswerDTO> answers;
}