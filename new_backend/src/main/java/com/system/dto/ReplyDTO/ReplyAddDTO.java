package com.system.dto.ReplyDTO;

import lombok.Data;

@Data
public class ReplyAddDTO {
    private Long postId;

    private Long studentId;

    private String content;
}
