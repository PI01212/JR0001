// com.system.dto.AppointmentDTO.AppointmentUpdateStatusDTO
package com.system.dto.AppointmentDTO;

import lombok.Data;

@Data
public class AppointmentUpdateStatusDTO {
    private Long id;

    private String status; // "completed" 或 "cancelled"
}