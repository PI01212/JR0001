// com.system.controller.PsychologicalQuestionnaireController.java
package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.PsychologicalQuestionnaire.CreateQuestionnaireDTO;
import com.system.dto.PsychologicalQuestionnaire.QuestionnaireListDTO;
import com.system.dto.PsychologicalQuestionnaire.SubmitAnswerSheetDTO;
import com.system.dto.PsychologicalQuestionnaire.UpdateQuestionnaireDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.PsychologicalQuestionnaireService;
import com.system.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
@Slf4j
@RestController
@RequestMapping("/questionnaire")
@Validated
public class PsychologicalQuestionnaireController {

    @Autowired
    private PsychologicalQuestionnaireService questionnaireService;
    @Autowired
    private JwtUtil jwtUtil;
    // 创建问卷（管理员）
    @PostMapping("/create")
    @RequireAuth // 假设这个注解确保有合法 Token
    public ResponseResult createQuestionnaire(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody CreateQuestionnaireDTO dto) {
        try {
            // 从 Authorization Header 提取 Token 并解析用户 ID
            String token = authHeader;
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            String userIdStr = jwtUtil.getUserIdFromToken(token);
            if (userIdStr == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.INVALID_TOKEN);
            }
            Long userId = Long.valueOf(userIdStr);

            return questionnaireService.createQuestionnaire(dto, userId);
        } catch (NumberFormatException e) {
            log.warn("用户ID格式错误: {}", e.getMessage());
            return ResponseResult.errorResult(AppHttpCodeEnum.INVALID_TOKEN);
        } catch (Exception e) {
            log.error("创建问卷失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    // 更新问卷（含题目）
    @PostMapping("/update")
    @RequireAuth
    public ResponseResult updateQuestionnaire(@RequestBody UpdateQuestionnaireDTO dto) {
        try {
            return questionnaireService.updateQuestionnaire(dto);
        } catch (Exception e) {
            log.error("更新问卷失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 发布问卷
    @PostMapping("/publish/{id}")
    @RequireAuth
    public ResponseResult publishQuestionnaire(@PathVariable Long id) {
        try {
            return questionnaireService.publishQuestionnaire(id);
        } catch (Exception e) {
            log.error("发布问卷失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 关闭问卷
    @PostMapping("/close/{id}")
    @RequireAuth
    public ResponseResult closeQuestionnaire(@PathVariable Long id) {
        try {
            return questionnaireService.closeQuestionnaire(id);
        } catch (Exception e) {
            log.error("关闭问卷失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取问卷列表（分页）
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult getQuestionnaireList(@RequestBody QuestionnaireListDTO dto) {
        try {
            return questionnaireService.getQuestionnaireList(dto);
        } catch (Exception e) {
            log.error("获取问卷列表失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取问卷详情（含题目）
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult getQuestionnaireDetail(@PathVariable Long id) {
        try {
            return questionnaireService.getQuestionnaireDetail(id);
        } catch (Exception e) {
            log.error("获取问卷详情失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // ==================== 学生端接口 ====================

    // 获取已发布的问卷列表（学生可见）
    @GetMapping("/student/list")
    public ResponseResult getPublishedQuestionnaires() {
        try {
            return questionnaireService.getPublishedQuestionnaires();
        } catch (Exception e) {
            log.error("获取已发布问卷失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取问卷题目（供学生填写）
    @GetMapping("/student/{id}")
    public ResponseResult getQuestionnaireForStudent(@PathVariable Long id) {
        try {
            return questionnaireService.getQuestionnaireForStudent(id);
        } catch (Exception e) {
            log.error("获取问卷题目失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 学生提交答卷
    @PostMapping("/student/submit")
    public ResponseResult submitAnswerSheet(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody SubmitAnswerSheetDTO dto) {
        try {
            String token = authHeader;
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            String studentIdStr = jwtUtil.getUserIdFromToken(token);
            if (studentIdStr == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.INVALID_TOKEN);
            }
            Long studentId = Long.valueOf(studentIdStr);

            return questionnaireService.submitAnswerSheet(dto, studentId);
        } catch (NumberFormatException e) {
            log.warn("学生ID格式错误: {}", e.getMessage());
            return ResponseResult.errorResult(AppHttpCodeEnum.INVALID_TOKEN);
        } catch (Exception e) {
            log.error("提交答卷失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    // 管理员查看答卷（需登录）
    @GetMapping("/answers/{questionnaireId}")
    @RequireAuth
    public ResponseResult getAnswerSheets(@PathVariable Long questionnaireId) {
        try {
            return questionnaireService.getAnswerSheets(questionnaireId);
        } catch (Exception e) {
            log.error("获取答卷数据失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    // 学生获取自己的答卷记录
    @GetMapping("/student/my-submissions")
    @RequireAuth
    public ResponseResult getMyAnswerSheets(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader;
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }
            String studentIdStr = jwtUtil.getUserIdFromToken(token);
            if (studentIdStr == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.INVALID_TOKEN);
            }
            Long studentId = Long.valueOf(studentIdStr);

            return questionnaireService.getMyAnswerSheets(studentId);
        } catch (NumberFormatException e) {
            log.warn("学生ID格式错误: {}", e.getMessage());
            return ResponseResult.errorResult(AppHttpCodeEnum.INVALID_TOKEN);
        } catch (Exception e) {
            log.error("获取我的答卷记录失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

}


