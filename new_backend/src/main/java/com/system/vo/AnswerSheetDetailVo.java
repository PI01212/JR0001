// com.system.vo.AnswerSheetDetailVo
package com.system.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class AnswerSheetDetailVo {
    private Long answerSheetId;
    private Long questionnaireId;
    private String questionnaireTitle;
    private Date submitTime;
    private List<AnswerItemVo> answers; // 每题的答案
}