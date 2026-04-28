package com.ems.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ResignationApplication {
    private String id;
    private String employeeId;
    private ResignationType type;
    private LocalDate applicationDate;
    private LocalDate expectedLastDate;
    private LocalDate actualLastDate;
    private String reason;

    private ResignationStatus status;
    private String approverId;
    private LocalDateTime approveTime;

    private Boolean assetsReturned;
    private Boolean permissionsRevoked;
    private Boolean salarySettled;
    private Boolean handoverCompleted;

    private BigDecimal compensation;
    private String remark;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum ResignationType {
        VOLUNTARY,
        INVOLUNTARY,
        RETIREMENT,
        CONTRACT_EXPIRY
    }

    public enum ResignationStatus {
        PENDING,
        APPROVED,
        IN_HANDOVER,
        COMPLETED,
        REJECTED,
        CANCELLED
    }
}
