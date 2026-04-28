package com.ems.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HandoverTask {
    private String id;
    private String resignationApplicationId;
    private String employeeId;
    private HandoverTaskType type;
    private String description;

    private String assigneeId;
    private String receiverId;

    private HandoverTaskStatus status;
    private LocalDateTime completedTime;

    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum HandoverTaskType {
        ASSET_RETURN,
        PERMISSION_REVOKE,
        WORK_TRANSFER,
        DOCUMENT_TRANSFER,
        KEY_CARD_RETURN,
        SALARY_SETTLEMENT
    }

    public enum HandoverTaskStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }
}
