package com.ems.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Role {
    private String id;
    private String name;
    private String code;
    private String departmentId;
    private String description;
    private Integer level;
    private List<String> permissionIds = new ArrayList<>();
    private Boolean enabled;
    private Boolean isDefault;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
