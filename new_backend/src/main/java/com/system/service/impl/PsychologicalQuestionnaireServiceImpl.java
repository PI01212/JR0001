// com.system.service.impl.PsychologicalQuestionnaireServiceImpl.java
package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.system.dto.PsychologicalQuestionnaire.*;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.AnswerMapper;
import com.system.mapper.AnswerSheetMapper;
import com.system.mapper.PsychologicalQuestionnaireMapper;
import com.system.mapper.QuestionMapper;
import com.system.service.PsychologicalQuestionnaireService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("psychologicalQuestionnaireService")
public class PsychologicalQuestionnaireServiceImpl
        extends ServiceImpl<PsychologicalQuestionnaireMapper, PsychologicalQuestionnaire>
        implements PsychologicalQuestionnaireService {

    @Autowired
    private PsychologicalQuestionnaireMapper questionnaireMapper;
    @Autowired
    private QuestionMapper questionMapper;
    @Autowired
    private AnswerSheetMapper answerSheetMapper;
    @Autowired
    private AnswerMapper answerMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Override
    @Transactional
    public ResponseResult createQuestionnaire(CreateQuestionnaireDTO dto, Long userId) {
        PsychologicalQuestionnaire questionnaire = BeanCopyUtils.copyBean(dto, PsychologicalQuestionnaire.class);
        questionnaire.setStatus(0); // 草稿
        questionnaire.setCreatedBy(userId);
        questionnaireMapper.insert(questionnaire);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult updateQuestionnaire(UpdateQuestionnaireDTO dto) {
        PsychologicalQuestionnaire questionnaire = BeanCopyUtils.copyBean(dto, PsychologicalQuestionnaire.class);
        questionnaireMapper.updateById(questionnaire);

        // 删除旧题目
        LambdaQueryWrapper<Question> delWrapper = new LambdaQueryWrapper<>();
        delWrapper.eq(Question::getQuestionnaireId, dto.getId());
        questionMapper.delete(delWrapper);

        // 插入新题目
        if (dto.getQuestions() != null) {
            for (int i = 0; i < dto.getQuestions().size(); i++) {
                QuestionDTO qDto = dto.getQuestions().get(i);
                Question question = BeanCopyUtils.copyBean(qDto, Question.class);
                question.setQuestionnaireId(dto.getId());
                question.setSortOrder(i + 1);
                if (qDto.getOptions() != null && !qDto.getOptions().isEmpty()) {
                    try {
                        String json = objectMapper.writeValueAsString(qDto.getOptions());
                        question.setOptions(json);
                    } catch (Exception e) {
                        log.error("序列化 options 失败", e);
                        question.setOptions("[]");
                    }
                }
                questionMapper.insert(question);
            }
        }
        return ResponseResult.okResult();
    }


    @Override
    public ResponseResult publishQuestionnaire(Long id) {
        PsychologicalQuestionnaire questionnaire = questionnaireMapper.selectById(id);
        if (questionnaire == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        questionnaire.setStatus(1); // 已发布
        questionnaireMapper.updateById(questionnaire);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult closeQuestionnaire(Long id) {
        PsychologicalQuestionnaire questionnaire = questionnaireMapper.selectById(id);
        if (questionnaire == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        questionnaire.setStatus(2); // 已关闭
        questionnaireMapper.updateById(questionnaire);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getQuestionnaireList(QuestionnaireListDTO dto) {
        Integer pageNum = Optional.ofNullable(dto.getPageNum()).orElse(1);
        Integer pageSize = Optional.ofNullable(dto.getPageSize()).orElse(10);

        Page<PsychologicalQuestionnaire> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PsychologicalQuestionnaire> queryWrapper = new LambdaQueryWrapper<>();
        if (dto.getFilterForm() != null) {
            String title = dto.getFilterForm().getTitle();
            if (title != null && !title.trim().isEmpty()) {
                queryWrapper.like(PsychologicalQuestionnaire::getTitle, title.trim());
            }
            Integer status = dto.getFilterForm().getStatus();
            if (status != null) {
                queryWrapper.eq(PsychologicalQuestionnaire::getStatus, status);
            }
        }
        queryWrapper.orderByDesc(PsychologicalQuestionnaire::getCreateTime);
        page(page, queryWrapper);

        List<QuestionnaireVo> voList = BeanCopyUtils.copyBeanList(page.getRecords(), QuestionnaireVo.class);
        return ResponseResult.okResult(new PageVo(voList, page.getTotal()));
    }

    @Override
    public ResponseResult getQuestionnaireDetail(Long id) {
        PsychologicalQuestionnaire questionnaire = questionnaireMapper.selectById(id);
        if (questionnaire == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        LambdaQueryWrapper<Question> qWrapper = new LambdaQueryWrapper<>();
        qWrapper.eq(Question::getQuestionnaireId, id)
                .orderByAsc(Question::getSortOrder);
        List<Question> questions = questionMapper.selectList(qWrapper);

        List<QuestionVo> questionVos = questions.stream().map(q -> {
            QuestionVo vo = BeanCopyUtils.copyBean(q, QuestionVo.class);
            if (q.getOptions() != null && !q.getOptions().trim().isEmpty()) {
                try {
                    List<String> options = objectMapper.readValue(q.getOptions(), new TypeReference<List<String>>() {});
                    vo.setOptions(options);
                } catch (Exception e) {
                    log.warn("反序列化 options 失败, ID: {}", q.getId());
                    vo.setOptions(new ArrayList<>());
                }
            } else {
                vo.setOptions(new ArrayList<>());
            }
            return vo;
        }).collect(Collectors.toList());

        QuestionnaireDetailVo detailVo = new QuestionnaireDetailVo();
        detailVo.setQuestionnaire(BeanCopyUtils.copyBean(questionnaire, QuestionnaireVo.class));
        detailVo.setQuestions(questionVos);
        return ResponseResult.okResult(detailVo);
    }

    // ==================== 学生端 ====================

    @Override
    public ResponseResult getPublishedQuestionnaires() {
        LambdaQueryWrapper<PsychologicalQuestionnaire> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PsychologicalQuestionnaire::getStatus, 1); // 仅已发布
        wrapper.orderByDesc(PsychologicalQuestionnaire::getCreateTime);
        List<PsychologicalQuestionnaire> list = questionnaireMapper.selectList(wrapper);
        List<QuestionnaireVo> voList = BeanCopyUtils.copyBeanList(list, QuestionnaireVo.class);
        return ResponseResult.okResult(voList);
    }

    @Override
    public ResponseResult getQuestionnaireForStudent(Long id) {
        PsychologicalQuestionnaire questionnaire = questionnaireMapper.selectById(id);
        if (questionnaire == null || !questionnaire.getStatus().equals(1)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.QUESTIONNAIRE_NOT_PUBLISHED);
        }

        LambdaQueryWrapper<Question> qWrapper = new LambdaQueryWrapper<>();
        qWrapper.eq(Question::getQuestionnaireId, id)
                .orderByAsc(Question::getSortOrder);
        List<Question> questions = questionMapper.selectList(qWrapper);

        List<QuestionVo> questionVos = questions.stream().map(q -> {
            QuestionVo vo = BeanCopyUtils.copyBean(q, QuestionVo.class);
            if (q.getOptions() != null && !q.getOptions().trim().isEmpty()) {
                try {
                    List<String> options = objectMapper.readValue(q.getOptions(), new TypeReference<List<String>>() {});
                    vo.setOptions(options);
                } catch (Exception e) {
                    log.warn("反序列化 options 失败, ID: {}", q.getId());
                    vo.setOptions(new ArrayList<>());
                }
            } else {
                vo.setOptions(new ArrayList<>());
            }
            return vo;
        }).collect(Collectors.toList());

        QuestionnaireDetailVo detailVo = new QuestionnaireDetailVo();
        detailVo.setQuestionnaire(BeanCopyUtils.copyBean(questionnaire, QuestionnaireVo.class));
        detailVo.setQuestions(questionVos);
        return ResponseResult.okResult(detailVo);
    }

    @Override
    @Transactional
    public ResponseResult submitAnswerSheet(SubmitAnswerSheetDTO dto, Long studentId) {
        // 检查是否已提交
        LambdaQueryWrapper<AnswerSheet> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(AnswerSheet::getStudentId, studentId)
                .eq(AnswerSheet::getQuestionnaireId, dto.getQuestionnaireId());
        if (answerSheetMapper.selectCount(checkWrapper) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.QUESTIONNAIRE_ALREADY_SUBMITTED);
        }

        // 检查问卷是否存在且已发布
        PsychologicalQuestionnaire questionnaire = questionnaireMapper.selectById(dto.getQuestionnaireId());
        if (questionnaire == null || !questionnaire.getStatus().equals(1)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.QUESTIONNAIRE_NOT_PUBLISHED);
        }

        // 创建答卷
        AnswerSheet sheet = new AnswerSheet();
        sheet.setQuestionnaireId(dto.getQuestionnaireId());
        sheet.setStudentId(studentId);
        sheet.setStatus(1);
        answerSheetMapper.insert(sheet);

        // 保存答案
        for (AnswerDTO answerDto : dto.getAnswers()) {
            Answer answer = new Answer();
            answer.setAnswerSheetId(sheet.getId());
            answer.setQuestionId(answerDto.getQuestionId());
            answer.setAnswerText(answerDto.getAnswerText());
            answerMapper.insert(answer);
        }

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getAnswerSheets(Long questionnaireId) {
        PsychologicalQuestionnaire questionnaire = questionnaireMapper.selectById(questionnaireId);
        if (questionnaire == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 使用 VO
        List<AnswerSheetWithStudentVO> sheets = answerSheetMapper.selectSheetsWithStudentName(questionnaireId);
        if (sheets.isEmpty()) {
            return ResponseResult.okResult(new ArrayList<>());
        }

        List<Long> sheetIds = sheets.stream().map(AnswerSheetWithStudentVO::getId).collect(Collectors.toList());

        LambdaQueryWrapper<Answer> answerWrapper = new LambdaQueryWrapper<>();
        answerWrapper.in(Answer::getAnswerSheetId, sheetIds);
        List<Answer> answers = answerMapper.selectList(answerWrapper);

        Map<Long, List<Answer>> answerMap = answers.stream()
                .collect(Collectors.groupingBy(Answer::getAnswerSheetId));

        List<Map<String, Object>> result = new ArrayList<>();
        for (AnswerSheetWithStudentVO sheet : sheets) {
            Map<String, Object> item = new HashMap<>();
            item.put("studentId", sheet.getStudentId());
            item.put("studentName", sheet.getStudentName()); // ✅ 安全调用
            item.put("createTime", sheet.getSubmitTime());
            item.put("answers", answerMap.getOrDefault(sheet.getId(), new ArrayList<>()));
            result.add(item);
        }

        return ResponseResult.okResult(result);
    }
    @Override
    public ResponseResult getMyAnswerSheets(Long studentId) {
        List<AnswerSheetWithStudentVO> sheets = answerSheetMapper.selectSheetsWithStudentNameByStudentId(studentId);
        if (sheets.isEmpty()) {
            return ResponseResult.okResult(new ArrayList<>());
        }

        Set<Long> questionnaireIds = sheets.stream()
                .map(AnswerSheetWithStudentVO::getQuestionnaireId)
                .collect(Collectors.toSet());

        // 直接构建 Map，不先初始化空 map
        Map<Long, String> questionnaireTitleMap;
        if (!questionnaireIds.isEmpty()) {
            LambdaQueryWrapper<PsychologicalQuestionnaire> qWrapper = new LambdaQueryWrapper<>();
            qWrapper.in(PsychologicalQuestionnaire::getId, questionnaireIds);
            List<PsychologicalQuestionnaire> questionnaires = questionnaireMapper.selectList(qWrapper);
            questionnaireTitleMap = questionnaires.stream()
                    .collect(Collectors.toMap(PsychologicalQuestionnaire::getId, PsychologicalQuestionnaire::getTitle));
        } else {
            questionnaireTitleMap = Collections.emptyMap(); // 不可变空 map，更安全
        }

        List<Map<String, Object>> result = sheets.stream().map(sheet -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", sheet.getId());
            item.put("questionnaireId", sheet.getQuestionnaireId());
            item.put("questionnaireTitle", questionnaireTitleMap.getOrDefault(sheet.getQuestionnaireId(), "已删除问卷"));
            item.put("submitTime", sheet.getSubmitTime());
            item.put("studentName", sheet.getStudentName());
            return item;
        }).collect(Collectors.toList());

        return ResponseResult.okResult(result);
    }
}


