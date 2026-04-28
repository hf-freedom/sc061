package com.ems.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Permission {
    private String id;
    private String name;
    private String code;
    private String parentId;
    private String type;
    private String path;
    private String icon;
    private String description;
    private Integer sort;
    private Boolean enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<Permission> children = new ArrayList<>();
}
