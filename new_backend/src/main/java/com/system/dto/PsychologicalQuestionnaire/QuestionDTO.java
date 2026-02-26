package com.system.dto.PsychologicalQuestionnaire;

import lombok.Data;

import java.util.List;

@Data
public class QuestionDTO {
    private Long id; // 更新时可能有ID，创建时可为null
    private Integer type; // 1-单选, 2-多选, 3-量表, 4-简答
    private String content;
    private Boolean required = true;
    private List<String> options; // 前端传List，后端转JSON存DB
    private Integer sortOrder;
}


