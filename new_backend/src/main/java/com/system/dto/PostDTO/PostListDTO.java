package com.system.dto.PostDTO;

import lombok.Data;

@Data
public class PostListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private PostFilterForm filterForm = new PostFilterForm();
}
