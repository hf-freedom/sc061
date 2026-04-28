package com.ems.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuditLog {
    private String id;
    private String module;
    private String action;
    private String targetType;
    private String targetId;
    private String operatorId;
    private String operatorName;
    private String oldValue;
    private String newValue;
    private String description;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createTime;

    public enum Module {
        DEPARTMENT,
        POSITION,
        EMPLOYEE,
        ROLE,
        PERMISSION,
        ASSET,
        ATTENDANCE,
        LEAVE,
        SALARY,
        TRANSFER,
        RESIGNATION,
        HANDOVER,
        SYSTEM
    }

    public enum Action {
        CREATE,
        UPDATE,
        DELETE,
        QUERY,
        APPROVE,
        REJECT,
        ENABLE,
        DISABLE,
        ASSIGN,
        REVOKE,
        TRANSFER,
        RESIGN,
        SETTLE,
        LOGIN,
        LOGOUT
    }
}
