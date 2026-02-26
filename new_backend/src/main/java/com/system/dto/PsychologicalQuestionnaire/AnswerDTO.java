package com.system.dto.PsychologicalQuestionnaire;

import lombok.Data;

@Data
public class AnswerDTO {
    private Long questionId;
    private String answerText; // 单选/量表："2"；多选："[\"A\",\"C\"]"；简答："学业压力大"
}