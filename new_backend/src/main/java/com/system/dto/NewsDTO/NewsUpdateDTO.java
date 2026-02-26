// com.system.dto.NewsDTO.NewsUpdateDTO
package com.system.dto.NewsDTO;

import lombok.Data;


@Data
public class NewsUpdateDTO {
    private Long id;

    private String title;
    private String content;
    private String imageUrl;
}