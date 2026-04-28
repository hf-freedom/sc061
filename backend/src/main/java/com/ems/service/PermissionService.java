package com.ems.service;

import com.ems.entity.AuditLog;
import com.ems.entity.Permission;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    public List<Permission> getAll() {
        return buildTree(memoryStore.getPermissions().values(), "");
    }

    public Permission getById(String id) {
        return memoryStore.getPermissions().get(id);
    }

    public List<Permission> getByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        return ids.stream()
                .map(memoryStore.getPermissions()::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public Permission create(Permission permission, String operatorId, String operatorName) {
        permission.setId(memoryStore.generateId());
        permission.setEnabled(true);
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        
        if (!StringUtils.hasText(permission.getParentId())) {
            permission.setParentId("");
        }

        memoryStore.getPermissions().put(permission.getId(), permission);

        auditLogService.log(
            AuditLog.Module.PERMISSION,
            AuditLog.Action.CREATE,
            "Permission",
            permission.getId(),
            operatorId,
            operatorName,
            null,
            permission,
            "创建权限: " + permission.getName()
        );

        return permission;
    }

    public Permission update(Permission permission, String operatorId, String operatorName) {
        Permission existing = memoryStore.getPermissions().get(permission.getId());
        if (existing == null) {
            throw new RuntimeException("权限不存在");
        }

        Permission oldValue = clonePermission(existing);

        existing.setName(permission.getName());
        existing.setCode(permission.getCode());
        if (StringUtils.hasText(permission.getParentId())) {
            existing.setParentId(permission.getParentId());
        }
        existing.setType(permission.getType());
        existing.setPath(permission.getPath());
        existing.setIcon(permission.getIcon());
        existing.setDescription(permission.getDescription());
        existing.setSort(permission.getSort());
        if (permission.getEnabled() != null) {
            existing.setEnabled(permission.getEnabled());
        }
        existing.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.PERMISSION,
            AuditLog.Action.UPDATE,
            "Permission",
            existing.getId(),
            operatorId,
            operatorName,
            oldValue,
            existing,
            "更新权限: " + existing.getName()
        );

        return existing;
    }

    public void delete(String id, String operatorId, String operatorName) {
        Permission permission = memoryStore.getPermissions().get(id);
        if (permission == null) {
            throw new RuntimeException("权限不存在");
        }

        long childCount = memoryStore.getPermissions().values().stream()
                .filter(p -> id.equals(p.getParentId()))
                .count();
        if (childCount > 0) {
            throw new RuntimeException("存在子权限，无法删除");
        }

        memoryStore.getPermissions().remove(id);

        auditLogService.log(
            AuditLog.Module.PERMISSION,
            AuditLog.Action.DELETE,
            "Permission",
            id,
            operatorId,
            operatorName,
            permission,
            null,
            "删除权限: " + permission.getName()
        );
    }

    private List<Permission> buildTree(Collection<Permission> permissions, String parentId) {
        return permissions.stream()
                .filter(p -> parentId.equals(p.getParentId() == null ? "" : p.getParentId()))
                .sorted(Comparator.comparing(Permission::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .peek(p -> p.setChildren(buildTree(permissions, p.getId())))
                .collect(Collectors.toList());
    }

    private Permission clonePermission(Permission p) {
        Permission clone = new Permission();
        clone.setId(p.getId());
        clone.setName(p.getName());
        clone.setCode(p.getCode());
        clone.setParentId(p.getParentId());
        clone.setType(p.getType());
        clone.setPath(p.getPath());
        clone.setIcon(p.getIcon());
        clone.setDescription(p.getDescription());
        clone.setSort(p.getSort());
        clone.setEnabled(p.getEnabled());
        return clone;
    }
}
