package com.ems.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TransferRecord {
    private String id;
    private String employeeId;
    private TransferType type;
    private TransferStatus status;

    private String oldDepartmentId;
    private String oldPositionId;
    private String oldSupervisorId;
    private String oldRoleId;

    private String newDepartmentId;
    private String newPositionId;
    private String newSupervisorId;
    private String newRoleId;

    private LocalDate effectiveDate;
    private String reason;

    private String approverId;
    private LocalDateTime approveTime;
    private String remark;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum TransferType {
        PROMOTION,
        DEMOTION,
        DEPARTMENT_TRANSFER,
        POSITION_CHANGE,
        PROBATION_CONFIRMATION
    }

    public enum TransferStatus {
        PENDING,
        APPROVED,
        IN_PROGRESS,
        COMPLETED,
        REJECTED,
        CANCELLED
    }
}
