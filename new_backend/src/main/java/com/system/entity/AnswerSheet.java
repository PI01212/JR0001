package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 答卷主表(AnswerSheet)实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("answer_sheet")
public class AnswerSheet {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 问卷ID
    private Long questionnaireId;

    // 学生ID
    private Long studentId;

    // 提交时间
    private Date submitTime;

    // 状态：1-已提交（通常不存草稿）
    private Integer status;
}