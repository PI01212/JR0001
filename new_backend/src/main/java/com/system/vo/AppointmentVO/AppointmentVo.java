// com.system.vo.AppointmentVO.AppointmentVo
package com.system.vo.AppointmentVO;

import lombok.Data;

import java.util.Date;

@Data
public class AppointmentVo {
    private Long id;
    private Long studentId;
    private String studentName;      // ← 对应 s.student_name
    private String studentContact;   // ← 对应 COALESCE(s.email, s.phone)
    private Date appointmentTime;
    private String consultationTopic;
    private String status;
    private String rejectionReason;
    private Date createdAt;
    private Date updatedAt;
}