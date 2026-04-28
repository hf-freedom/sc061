package com.ems.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class Attendance {
    private String id;
    private String employeeId;
    private LocalDate attendanceDate;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private AttendanceStatus status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum AttendanceStatus {
        PRESENT,
        ABSENT,
        LATE,
        EARLY_LEAVE,
        LEAVE,
        HOLIDAY,
        BUSINESS_TRIP,
        WORK_FROM_HOME
    }
}
