package com.system.vo.ReplyVo;

import lombok.Data;

import java.util.Date;

@Data
public class ReplyVoList {
    private Long replyId;
    private Long postId;
    private Long studentId;
    private String content;
    private Date createdTime;
    private Date updatedTime;
}
