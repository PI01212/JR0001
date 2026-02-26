// com.system.mapper.AppointmentRequestMapper.java
package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.system.entity.AppointmentRequest;
import com.system.vo.AppointmentVO.AppointmentVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
@Mapper
public interface AppointmentRequestMapper extends BaseMapper<AppointmentRequest> {

    @Select({
            "<script>",
            "SELECT",
            "  ar.id,",
            "  ar.student_id AS studentId,",
            "  ar.appointment_time AS appointmentTime,",
            "  ar.consultation_topic AS consultationTopic,",
            "  ar.status,",
            "  ar.rejection_reason AS rejectionReason,",
            "  ar.created_at AS createdAt,",
            "  ar.updated_at AS updatedAt,",
            "  s.student_name AS studentName,",
            "  COALESCE(s.email, s.phone) AS studentContact",
            "FROM appointment_request ar",
            "LEFT JOIN student s ON ar.student_id = s.id",
            "<where>",
            "  <if test='studentId != null'>",
            "    AND ar.student_id = #{studentId}",
            "  </if>",
            "  <if test='status != null and status != \"\"'>",
            "    AND ar.status = #{status}",
            "  </if>",
            "  <if test='startTime != null'>",
            "    AND ar.appointment_time &gt;= #{startTime}",
            "  </if>",
            "  <if test='endTime != null'>",
            "    AND ar.appointment_time &lt;= #{endTime}",
            "  </if>",
            "</where>",
            "ORDER BY ar.created_at DESC",
            "</script>"
    })
    IPage<AppointmentVo> selectAppointmentsWithStudent(
            Page<AppointmentVo> page,
            @Param("studentId") Long studentId,
            @Param("status") String status,
            @Param("startTime") java.util.Date startTime,
            @Param("endTime") java.util.Date endTime
    );
}