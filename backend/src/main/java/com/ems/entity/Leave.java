package com.ems.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Leave {
    private String id;
    private String employeeId;
    private LeaveType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer days;
    private String reason;
    private LeaveStatus status;
    private String approverId;
    private LocalDateTime approveTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum LeaveType {
        ANNUAL,
        SICK,
        MATERNITY,
        PATERNITY,
        MARRIAGE,
        BEREAVEMENT,
        PERSONAL,
        UNPAID
    }

    public enum LeaveStatus {
        PENDING,
        APPROVED,
        REJECTED,
        CANCELLED
    }
}
