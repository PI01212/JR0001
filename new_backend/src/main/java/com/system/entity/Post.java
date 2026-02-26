package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.system.handler.BlobToStringTypeHandler;
import lombok.Data;

import java.util.Date;

@Data
@TableName("posts")
public class Post {

    @TableId(type = IdType.AUTO)
    private Long postId; // 对应 post_id

    private Long studentId; // 对应 student_id

    private String title;

    @TableField(typeHandler = BlobToStringTypeHandler.class)
    private String content; // 存为 BLOB，逻辑为 String

    @TableField("created_at")
    private Date createdTime; // 对应 created_at
    @TableField("updated_at")
    private Date updatedTime; // 对应 updated_at
}