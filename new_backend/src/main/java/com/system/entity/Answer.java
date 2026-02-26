package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 答案明细表(Answer)实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("answer")
public class Answer {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 所属答卷ID
    private Long answerSheetId;

    // 题目ID
    private Long questionId;

    // 答案内容：
    // - 单选/量表：存储选项索引（如 "1"）或值（如 "A"）
    // - 多选：JSON数组字符串（如 "[\"A\",\"C\"]"）
    // - 简答：直接存储文本
    private String answerText;

    private Date createTime;
}