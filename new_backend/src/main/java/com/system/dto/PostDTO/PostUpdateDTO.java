package com.system.dto.PostDTO;

import lombok.Data;

@Data
public class PostUpdateDTO {
    private Long postId;

    private String title;
    private String content;
}
