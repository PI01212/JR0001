// com.system.service.AppointmentRequestService.java
package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.AppointmentDTO.AppointmentAddDTO;
import com.system.dto.AppointmentDTO.AppointmentListDTO;
import com.system.dto.AppointmentDTO.AppointmentReviewDTO;
import com.system.dto.AppointmentDTO.AppointmentUpdateStatusDTO;
import com.system.entity.AppointmentRequest;
import com.system.entity.ResponseResult;

public interface AppointmentRequestService extends IService<AppointmentRequest> {

    // 学生提交预约申请
    ResponseResult submitAppointment(AppointmentAddDTO dto);

    // 管理员/教师查看预约列表（分页 + 状态过滤）
    ResponseResult getAppointmentList(AppointmentListDTO dto);

    // 审核预约（通过 / 驳回）
    ResponseResult reviewAppointment(AppointmentReviewDTO dto);

    // 更新状态（如标记为“已完成”或“取消”）
    ResponseResult updateStatus(AppointmentUpdateStatusDTO dto);

    // 删除预约（可选，通常逻辑删除或仅允许取消）
    ResponseResult deleteAppointment(Long id);
}