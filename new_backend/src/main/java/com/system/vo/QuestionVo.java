package com.system.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class QuestionVo {
    private Long id;
    private Long questionnaireId;
    private Integer type;
    private String content;
    private Boolean required;
    private List<String> options; // 从DB JSON字符串反序列化为List
    private Integer sortOrder;
    private Date createTime;
}