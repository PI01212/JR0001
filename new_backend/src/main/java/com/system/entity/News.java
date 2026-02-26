package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.system.handler.BlobToStringTypeHandler;
import lombok.Data;

import java.util.Date;

@Data
@TableName("news")
public class News {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;


    @TableField(typeHandler = BlobToStringTypeHandler.class)
    private String content; // 逻辑上是 String，物理存为 BLOB

    private String imageUrl;

    private Date createdTime;
    private Date updatedTime;
}