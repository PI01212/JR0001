// com.system.vo.NewsVO.NewsVoList
package com.system.vo.NewsVO;

import lombok.Data;

import java.util.Date;

@Data
public class NewsVoList {
    private Long id;
    private String title;
    private String imageUrl;
    // 富文本内容（含HTML等）
    private String content;
    private Date createdTime;
    private Date updatedTime;
}