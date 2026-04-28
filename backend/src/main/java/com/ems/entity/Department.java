package com.ems.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Department {
    private String id;
    private String name;
    private String code;
    private String parentId;
    private String managerId;
    private String description;
    private Integer sort;
    private Boolean enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<Department> children = new ArrayList<>();
}
