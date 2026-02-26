package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 问卷题目表(Question)实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("question")
public class Question {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 所属问卷ID
    private Long questionnaireId;

    // 题型：1-单选，2-多选，3-量表(Likert)，4-简答
    private Integer type;

    // 题干内容
    private String content;

    // 是否必答
    private Boolean required;

    // 选项（JSON字符串，如 ["A. 很不同意", "B. 不同意", ...]）
    private String options;

    // 排序序号
    private Integer sortOrder;

    private Date createTime;
}