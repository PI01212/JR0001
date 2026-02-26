// com.system.dto.AppointmentDTO.AppointmentReviewDTO
package com.system.dto.AppointmentDTO;

import lombok.Data;

@Data
public class AppointmentReviewDTO {
    private Long id;

    private String action; // "approved" 或 "rejected"

    private String rejectionReason; // 驳回时必填
}