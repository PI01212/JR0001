// com.system.controller.AppointmentRequestController.java
package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.AppointmentDTO.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.AppointmentRequestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/appointment")
@Validated
public class AppointmentRequestController {

    @Autowired
    private AppointmentRequestService appointmentService;

    // 学生提交预约
    @PostMapping("/submit")
    @RequireAuth
    public ResponseResult submit(@RequestBody AppointmentAddDTO dto) {
        try {
            return appointmentService.submitAppointment(dto);
        } catch (Exception e) {
            log.error("提交预约失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 管理员/教师查看预约列表（支持按状态、时间、学生ID筛选）
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult list(@RequestBody AppointmentListDTO dto) {
        try {
            return appointmentService.getAppointmentList(dto);
        } catch (Exception e) {
            log.error("查询预约列表失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 审核（通过/驳回）
    @PostMapping("/review")
    @RequireAuth
    public ResponseResult review(@RequestBody AppointmentReviewDTO dto) {
        try {
            return appointmentService.reviewAppointment(dto);
        } catch (Exception e) {
            log.error("审核预约失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 更新状态（如完成、取消）
    @PatchMapping("/status")
    @RequireAuth
    public ResponseResult updateStatus(@RequestBody AppointmentUpdateStatusDTO dto) {
        try {
            return appointmentService.updateStatus(dto);
        } catch (Exception e) {
            log.error("更新预约状态失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 删除（谨慎使用）
    @DeleteMapping("/{id}")
    @RequireAuth
    public ResponseResult delete(@PathVariable Long id) {
        try {
            return appointmentService.deleteAppointment(id);
        } catch (Exception e) {
            log.error("删除预约失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}