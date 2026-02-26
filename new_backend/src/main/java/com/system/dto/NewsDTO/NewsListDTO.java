// com.system.dto.NewsDTO.NewsListDTO
package com.system.dto.NewsDTO;

import lombok.Data;

@Data
public class NewsListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private NewsFilterForm filterForm = new NewsFilterForm();
}