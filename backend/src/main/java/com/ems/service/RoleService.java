package com.ems.service;

import com.ems.entity.AuditLog;
import com.ems.entity.Role;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    public List<Role> getAll() {
        return memoryStore.getRoles().values().stream()
                .sorted(Comparator.comparing(Role::getLevel))
                .collect(Collectors.toList());
    }

    public Role getById(String id) {
        return memoryStore.getRoles().get(id);
    }

    public Role create(Role role, String operatorId, String operatorName) {
        role.setId(memoryStore.generateId());
        role.setEnabled(true);
        if (role.getIsDefault() == null) {
            role.setIsDefault(false);
        }
        if (role.getPermissionIds() == null) {
            role.setPermissionIds(new ArrayList<>());
        }
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());

        memoryStore.getRoles().put(role.getId(), role);

        auditLogService.log(
            AuditLog.Module.ROLE,
            AuditLog.Action.CREATE,
            "Role",
            role.getId(),
            operatorId,
            operatorName,
            null,
            role,
            "创建角色: " + role.getName()
        );

        return role;
    }

    public Role update(Role role, String operatorId, String operatorName) {
        Role existing = memoryStore.getRoles().get(role.getId());
        if (existing == null) {
            throw new RuntimeException("角色不存在");
        }

        Role oldValue = cloneRole(existing);

        existing.setName(role.getName());
        existing.setCode(role.getCode());
        existing.setDepartmentId(role.getDepartmentId());
        existing.setDescription(role.getDescription());
        if (role.getLevel() != null) {
            existing.setLevel(role.getLevel());
        }
        if (role.getPermissionIds() != null) {
            existing.setPermissionIds(role.getPermissionIds());
        }
        if (role.getEnabled() != null) {
            existing.setEnabled(role.getEnabled());
        }
        if (role.getIsDefault() != null) {
            existing.setIsDefault(role.getIsDefault());
        }
        existing.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.ROLE,
            AuditLog.Action.UPDATE,
            "Role",
            existing.getId(),
            operatorId,
            operatorName,
            oldValue,
            existing,
            "更新角色: " + existing.getName()
        );

        return existing;
    }

    public void delete(String id, String operatorId, String operatorName) {
        Role role = memoryStore.getRoles().get(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }

        if (role.getIsDefault() != null && role.getIsDefault()) {
            throw new RuntimeException("默认角色无法删除");
        }

        long employeeCount = memoryStore.getEmployees().values().stream()
                .filter(e -> id.equals(e.getRoleId()))
                .count();
        if (employeeCount > 0) {
            throw new RuntimeException("角色下有员工，无法删除");
        }

        memoryStore.getRoles().remove(id);

        auditLogService.log(
            AuditLog.Module.ROLE,
            AuditLog.Action.DELETE,
            "Role",
            id,
            operatorId,
            operatorName,
            role,
            null,
            "删除角色: " + role.getName()
        );
    }

    public Role assignPermissions(String roleId, List<String> permissionIds, 
                                   String operatorId, String operatorName) {
        Role role = memoryStore.getRoles().get(roleId);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }

        Role oldValue = cloneRole(role);
        role.setPermissionIds(permissionIds);
        role.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.ROLE,
            AuditLog.Action.ASSIGN,
            "Role",
            roleId,
            operatorId,
            operatorName,
            oldValue,
            role,
            "分配角色权限: " + role.getName()
        );

        return role;
    }

    private Role cloneRole(Role r) {
        Role clone = new Role();
        clone.setId(r.getId());
        clone.setName(r.getName());
        clone.setCode(r.getCode());
        clone.setDepartmentId(r.getDepartmentId());
        clone.setDescription(r.getDescription());
        clone.setLevel(r.getLevel());
        clone.setPermissionIds(r.getPermissionIds() != null ? new ArrayList<>(r.getPermissionIds()) : null);
        clone.setEnabled(r.getEnabled());
        clone.setIsDefault(r.getIsDefault());
        return clone;
    }
}
