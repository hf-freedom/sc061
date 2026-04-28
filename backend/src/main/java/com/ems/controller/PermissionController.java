package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Permission;
import com.ems.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @GetMapping
    public Result<List<Permission>> getAll() {
        return Result.success(permissionService.getAll());
    }

    @GetMapping("/{id}")
    public Result<Permission> getById(@PathVariable String id) {
        Permission permission = permissionService.getById(id);
        return permission != null ? Result.success(permission) : Result.error("权限不存在");
    }

    @PostMapping
    public Result<Permission> create(@RequestBody Permission permission) {
        try {
            Permission created = permissionService.create(permission, "system", "系统管理员");
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Permission> update(@PathVariable String id, @RequestBody Permission permission) {
        try {
            permission.setId(id);
            Permission updated = permissionService.update(permission, "system", "系统管理员");
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        try {
            permissionService.delete(id, "system", "系统管理员");
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
