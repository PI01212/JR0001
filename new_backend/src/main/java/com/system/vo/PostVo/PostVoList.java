package com.system.vo.PostVo;

import lombok.Data;

import java.util.Date;

@Data
public class PostVoList {
    private Long postId;
    private Long studentId;
    private String title;
    private String content;
    private Date createdTime;
    private Date updatedTime;
}
