// com.system.service.PsychologicalQuestionnaireService.java
package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.PsychologicalQuestionnaire.*;
import com.system.entity.PsychologicalQuestionnaire;
import com.system.entity.ResponseResult;

public interface PsychologicalQuestionnaireService extends IService<PsychologicalQuestionnaire> {

    ResponseResult createQuestionnaire(CreateQuestionnaireDTO dto, Long userId);

    ResponseResult updateQuestionnaire(UpdateQuestionnaireDTO dto);

    ResponseResult publishQuestionnaire(Long id);

    ResponseResult closeQuestionnaire(Long id);

    ResponseResult getQuestionnaireList(QuestionnaireListDTO dto);

    ResponseResult getQuestionnaireDetail(Long id);

    // 学生端
    ResponseResult getPublishedQuestionnaires();

    ResponseResult getQuestionnaireForStudent(Long id);

    ResponseResult submitAnswerSheet(SubmitAnswerSheetDTO dto,Long studentId);

    ResponseResult getAnswerSheets(Long questionnaireId);

    ResponseResult getMyAnswerSheets(Long studentId);
}


