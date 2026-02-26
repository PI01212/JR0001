// com.system.dto.NewsDTO.NewsAddDTO
package com.system.dto.NewsDTO;

import lombok.Data;


@Data
public class NewsAddDTO {
    private String title;

    private String content;

    private String imageUrl;
}