package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.system.handler.BlobToStringTypeHandler;
import lombok.Data;

import java.util.Date;

@Data
@TableName("replies")
public class Reply {

    @TableId(type = IdType.AUTO)
    private Long replyId; // 对应 reply_id

    private Long postId; // 关联的问题 ID

    private Long studentId; // 回答者

    @TableField(typeHandler = BlobToStringTypeHandler.class)
    private String content; // 回答内容，存为 BLOB
    @TableField("created_at")
    private Date createdTime;
    @TableField("updated_at")
    private Date updatedTime;
}