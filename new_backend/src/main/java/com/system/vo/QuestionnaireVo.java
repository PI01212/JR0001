package com.system.vo;

import lombok.Data;

import java.util.Date;

@Data
public class QuestionnaireVo {
    private Long id;
    private String title;
    private String description;
    private Integer status; // 0-草稿, 1-已发布, 2-已关闭
    private Long createdBy;
    private Date createTime;
    private Date updateTime;
}