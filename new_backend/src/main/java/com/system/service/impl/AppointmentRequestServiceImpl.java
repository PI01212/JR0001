// com.system.service.impl.AppointmentRequestServiceImpl.java
package com.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.AppointmentDTO.AppointmentAddDTO;
import com.system.dto.AppointmentDTO.AppointmentListDTO;
import com.system.dto.AppointmentDTO.AppointmentReviewDTO;
import com.system.dto.AppointmentDTO.AppointmentUpdateStatusDTO;
import com.system.entity.AppointmentRequest;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.AppointmentRequestMapper;
import com.system.service.AppointmentRequestService;
import com.system.vo.AppointmentVO.AppointmentVo;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Service
public class AppointmentRequestServiceImpl extends ServiceImpl<AppointmentRequestMapper, AppointmentRequest>
        implements AppointmentRequestService {
    @Autowired
    private AppointmentRequestMapper appointmentRequestMapper;
    @Override
    public ResponseResult submitAppointment(AppointmentAddDTO dto) {
        // 校验学生是否存在（可选）
        // 此处假设前端传入的 studentId 是合法的

        AppointmentRequest request = new AppointmentRequest();
        request.setStudentId(dto.getStudentId());
        request.setAppointmentTime(dto.getAppointmentTime());
        request.setConsultationTopic(dto.getConsultationTopic());
        request.setStatus("pending"); // 默认待审核
        request.setCreatedAt(new Date());
        request.setUpdatedAt(new Date());

        boolean saved = this.save(request);
        if (saved) {
            return ResponseResult.okResult("预约申请提交成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    // 在你的 Service 实现类中
    @Override
    public ResponseResult getAppointmentList(AppointmentListDTO dto) {
        Integer pageNum = Optional.ofNullable(dto.getPageNum()).orElse(1);
        Integer pageSize = Optional.ofNullable(dto.getPageSize()).orElse(10);

        Page<AppointmentVo> page = new Page<>(pageNum, pageSize);

        // 调用自定义 JOIN 查询
        IPage<AppointmentVo> result = appointmentRequestMapper.selectAppointmentsWithStudent(
                page,
                dto.getStudentId(),
                dto.getStatus(),
                dto.getStartTime(),
                dto.getEndTime()
        );

        PageVo pageVo = new PageVo(result.getRecords(), result.getTotal());
        return ResponseResult.okResult(pageVo);
    }
    @Override
    public ResponseResult reviewAppointment(AppointmentReviewDTO dto) {
        AppointmentRequest request = this.getById(dto.getId());
        if (request == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        if (!"pending".equals(request.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.OPERATION_NOT_ALLOWED, "该预约已处理，无法再次审核");
        }

        if ("approved".equals(dto.getAction())) {
            request.setStatus("approved");
            request.setRejectionReason(null);
        } else if ("rejected".equals(dto.getAction())) {
            if (!StringUtils.hasText(dto.getRejectionReason())) {
                return ResponseResult.errorResult(AppHttpCodeEnum.REQUIRED_PARAM_MISSING, "驳回需提供理由");
            }
            request.setStatus("rejected");
            request.setRejectionReason(dto.getRejectionReason());
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "操作类型无效");
        }

        request.setUpdatedAt(new Date());
        boolean updated = this.updateById(request);
        if (updated) {
            return ResponseResult.okResult("审核成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult updateStatus(AppointmentUpdateStatusDTO dto) {
        AppointmentRequest request = this.getById(dto.getId());
        if (request == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        String newStatus = dto.getStatus();
        if (!Arrays.asList("completed", "cancelled").contains(newStatus)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "仅支持标记为已完成或已取消");
        }

        // 可加业务校验：例如只有 approved 状态才能标记 completed
        if ("completed".equals(newStatus) && !"approved".equals(request.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.OPERATION_NOT_ALLOWED, "仅已通过的预约可标记为已完成");
        }

        request.setStatus(newStatus);
        request.setUpdatedAt(new Date());
        boolean updated = this.updateById(request);
        if (updated) {
            return ResponseResult.okResult("状态更新成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult deleteAppointment(Long id) {
        // 建议：实际业务中不物理删除，而是用“已取消”状态代替
        boolean removed = this.removeById(id);
        if (removed) {
            return ResponseResult.okResult("删除成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
    }
}