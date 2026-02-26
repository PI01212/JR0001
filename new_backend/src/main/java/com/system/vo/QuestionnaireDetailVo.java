package com.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class QuestionnaireDetailVo {
    private QuestionnaireVo questionnaire;
    private List<QuestionVo> questions;
}