// com.system.dto.AppointmentDTO.AppointmentAddDTO
package com.system.dto.AppointmentDTO;

import lombok.Data;

import java.util.Date;

@Data
public class AppointmentAddDTO {
    private Long studentId;

    private Date appointmentTime;

    private String consultationTopic;
}