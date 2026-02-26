package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("appointment_request")
public class AppointmentRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 关联学生ID
    private Long studentId;

    // 预约时间（学生希望的咨询时间）
    private Date appointmentTime;

    // 咨询主题或内容
    private String consultationTopic;

    // 状态：pending / approved / rejected / completed / cancelled
    private String status;

    // 驳回理由（仅当状态为 rejected 时有效）
    private String rejectionReason;

    // 创建时间和更新时间
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updatedAt;
}