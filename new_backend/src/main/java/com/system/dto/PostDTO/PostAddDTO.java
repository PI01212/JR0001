package com.system.dto.PostDTO;

import lombok.Data;

@Data
public class PostAddDTO {
    private String title;

    private String content;

    private Long studentId;
}
