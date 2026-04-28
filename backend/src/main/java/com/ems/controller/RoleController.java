package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Role;
import com.ems.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping
    public Result<List<Role>> getAll() {
        return Result.success(roleService.getAll());
    }

    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable String id) {
        Role role = roleService.getById(id);
        return role != null ? Result.success(role) : Result.error("角色不存在");
    }

    @PostMapping
    public Result<Role> create(@RequestBody Role role) {
        try {
            Role created = roleService.create(role, "system", "系统管理员");
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Role> update(@PathVariable String id, @RequestBody Role role) {
        try {
            role.setId(id);
            Role updated = roleService.update(role, "system", "系统管理员");
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        try {
            roleService.delete(id, "system", "系统管理员");
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/permissions")
    public Result<Role> assignPermissions(@PathVariable String id, @RequestBody Map<String, List<String>> body) {
        try {
            List<String> permissionIds = body.get("permissionIds");
            Role updated = roleService.assignPermissions(id, permissionIds, "system", "系统管理员");
            return Result.success("权限分配成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
