package com.ems.service;

import com.ems.entity.AuditLog;
import com.ems.entity.Department;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DepartmentService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    public List<Department> getAll() {
        return buildTree(memoryStore.getDepartments().values(), "");
    }

    public Department getById(String id) {
        return memoryStore.getDepartments().get(id);
    }

    public Department create(Department department, String operatorId, String operatorName) {
        department.setId(memoryStore.generateId());
        department.setEnabled(true);
        department.setCreateTime(LocalDateTime.now());
        department.setUpdateTime(LocalDateTime.now());
        
        if (!StringUtils.hasText(department.getParentId())) {
            department.setParentId("");
        }

        memoryStore.getDepartments().put(department.getId(), department);

        auditLogService.log(
            AuditLog.Module.DEPARTMENT,
            AuditLog.Action.CREATE,
            "Department",
            department.getId(),
            operatorId,
            operatorName,
            null,
            department,
            "创建部门: " + department.getName()
        );

        return department;
    }

    public Department update(Department department, String operatorId, String operatorName) {
        Department existing = memoryStore.getDepartments().get(department.getId());
        if (existing == null) {
            throw new RuntimeException("部门不存在");
        }

        Department oldValue = new Department();
        oldValue.setName(existing.getName());
        oldValue.setCode(existing.getCode());
        oldValue.setParentId(existing.getParentId());
        oldValue.setManagerId(existing.getManagerId());
        oldValue.setDescription(existing.getDescription());
        oldValue.setSort(existing.getSort());
        oldValue.setEnabled(existing.getEnabled());

        existing.setName(department.getName());
        existing.setCode(department.getCode());
        if (StringUtils.hasText(department.getParentId())) {
            existing.setParentId(department.getParentId());
        }
        existing.setManagerId(department.getManagerId());
        existing.setDescription(department.getDescription());
        existing.setSort(department.getSort());
        if (department.getEnabled() != null) {
            existing.setEnabled(department.getEnabled());
        }
        existing.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.DEPARTMENT,
            AuditLog.Action.UPDATE,
            "Department",
            existing.getId(),
            operatorId,
            operatorName,
            oldValue,
            existing,
            "更新部门: " + existing.getName()
        );

        return existing;
    }

    public void delete(String id, String operatorId, String operatorName) {
        Department department = memoryStore.getDepartments().get(id);
        if (department == null) {
            throw new RuntimeException("部门不存在");
        }

        long childCount = memoryStore.getDepartments().values().stream()
                .filter(d -> id.equals(d.getParentId()))
                .count();
        if (childCount > 0) {
            throw new RuntimeException("存在子部门，无法删除");
        }

        long employeeCount = memoryStore.getEmployees().values().stream()
                .filter(e -> id.equals(e.getDepartmentId()))
                .count();
        if (employeeCount > 0) {
            throw new RuntimeException("部门下有员工，无法删除");
        }

        memoryStore.getDepartments().remove(id);

        auditLogService.log(
            AuditLog.Module.DEPARTMENT,
            AuditLog.Action.DELETE,
            "Department",
            id,
            operatorId,
            operatorName,
            department,
            null,
            "删除部门: " + department.getName()
        );
    }

    private List<Department> buildTree(Collection<Department> departments, String parentId) {
        return departments.stream()
                .filter(d -> parentId.equals(d.getParentId() == null ? "" : d.getParentId()))
                .sorted(Comparator.comparing(Department::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .peek(d -> d.setChildren(buildTree(departments, d.getId())))
                .collect(Collectors.toList());
    }
}
