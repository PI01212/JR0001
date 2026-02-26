package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.AnswerSheet;
import com.system.vo.AnswerSheetWithStudentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Mapper
public interface AnswerSheetMapper extends BaseMapper<AnswerSheet> {

    @Select("SELECT " +
            "asheet.id, " +
            "asheet.questionnaire_id, " +
            "asheet.student_id, " +
            "asheet.submit_time, " +
            "asheet.status, " +
            "s.student_name AS student_name " +  // ← 改为下划线
            "FROM answer_sheet asheet " +
            "LEFT JOIN student s ON asheet.student_id = s.id " +
            "WHERE asheet.questionnaire_id = #{questionnaireId} " +
            "ORDER BY asheet.submit_time DESC")
    List<AnswerSheetWithStudentVO> selectSheetsWithStudentName(@Param("questionnaireId") Long questionnaireId);

    @Select("SELECT " +
            "asheet.id, " +
            "asheet.questionnaire_id, " +
            "asheet.student_id, " +
            "asheet.submit_time, " +
            "asheet.status, " +
            "s.student_name AS student_name " +  // ← 改为下划线
            "FROM answer_sheet asheet " +
            "LEFT JOIN student s ON asheet.student_id = s.id " +
            "WHERE asheet.student_id = #{studentId} " +
            "ORDER BY asheet.submit_time DESC")
    List<AnswerSheetWithStudentVO> selectSheetsWithStudentNameByStudentId(@Param("studentId") Long studentId);
}