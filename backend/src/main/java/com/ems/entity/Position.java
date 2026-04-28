package com.ems.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Position {
    private String id;
    private String name;
    private String code;
    private String departmentId;
    private String description;
    private Integer level;
    private BigDecimal baseSalaryMin;
    private BigDecimal baseSalaryMax;
    private String defaultRoleId;
    private List<String> defaultPermissionIds;
    private Boolean enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
