// com.system.dto.AppointmentDTO.AppointmentListDTO
package com.system.dto.AppointmentDTO;

import lombok.Data;

import java.util.Date;

@Data
public class AppointmentListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private Long studentId;          // 按学生筛选
    private String status;           // 状态过滤：pending/approved/...
    private Date startTime;          // 预约开始时间范围
    private Date endTime;            // 预约结束时间范围
}