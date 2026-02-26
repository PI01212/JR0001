package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 心理问卷表(PsychologicalQuestionnaire)实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("psychological_questionnaire")
public class PsychologicalQuestionnaire {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 问卷标题
    private String title;

    // 问卷描述
    private String description;

    // 状态：0-草稿，1-已发布，2-已关闭
    private Integer status;

    // 创建人（管理员ID）
    private Long createdBy;

    private Date createTime;
    private Date updateTime;
}