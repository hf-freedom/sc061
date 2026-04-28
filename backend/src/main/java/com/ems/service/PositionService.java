package com.ems.service;

import com.ems.entity.AuditLog;
import com.ems.entity.Position;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PositionService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    public List<Position> getAll() {
        return memoryStore.getPositions().values().stream()
                .sorted(Comparator.comparing(Position::getLevel))
                .collect(Collectors.toList());
    }

    public List<Position> getByDepartment(String departmentId) {
        return memoryStore.getPositions().values().stream()
                .filter(p -> departmentId.equals(p.getDepartmentId()))
                .sorted(Comparator.comparing(Position::getLevel))
                .collect(Collectors.toList());
    }

    public Position getById(String id) {
        return memoryStore.getPositions().get(id);
    }

    public Position create(Position position, String operatorId, String operatorName) {
        position.setId(memoryStore.generateId());
        position.setEnabled(true);
        position.setCreateTime(LocalDateTime.now());
        position.setUpdateTime(LocalDateTime.now());

        memoryStore.getPositions().put(position.getId(), position);

        auditLogService.log(
            AuditLog.Module.POSITION,
            AuditLog.Action.CREATE,
            "Position",
            position.getId(),
            operatorId,
            operatorName,
            null,
            position,
            "创建岗位: " + position.getName()
        );

        return position;
    }

    public Position update(Position position, String operatorId, String operatorName) {
        Position existing = memoryStore.getPositions().get(position.getId());
        if (existing == null) {
            throw new RuntimeException("岗位不存在");
        }

        Position oldValue = clonePosition(existing);

        existing.setName(position.getName());
        existing.setCode(position.getCode());
        existing.setDepartmentId(position.getDepartmentId());
        existing.setDescription(position.getDescription());
        if (position.getLevel() != null) {
            existing.setLevel(position.getLevel());
        }
        existing.setBaseSalaryMin(position.getBaseSalaryMin());
        existing.setBaseSalaryMax(position.getBaseSalaryMax());
        existing.setDefaultRoleId(position.getDefaultRoleId());
        existing.setDefaultPermissionIds(position.getDefaultPermissionIds());
        if (position.getEnabled() != null) {
            existing.setEnabled(position.getEnabled());
        }
        existing.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.POSITION,
            AuditLog.Action.UPDATE,
            "Position",
            existing.getId(),
            operatorId,
            operatorName,
            oldValue,
            existing,
            "更新岗位: " + existing.getName()
        );

        return existing;
    }

    public void delete(String id, String operatorId, String operatorName) {
        Position position = memoryStore.getPositions().get(id);
        if (position == null) {
            throw new RuntimeException("岗位不存在");
        }

        long employeeCount = memoryStore.getEmployees().values().stream()
                .filter(e -> id.equals(e.getPositionId()))
                .count();
        if (employeeCount > 0) {
            throw new RuntimeException("岗位下有员工，无法删除");
        }

        memoryStore.getPositions().remove(id);

        auditLogService.log(
            AuditLog.Module.POSITION,
            AuditLog.Action.DELETE,
            "Position",
            id,
            operatorId,
            operatorName,
            position,
            null,
            "删除岗位: " + position.getName()
        );
    }

    private Position clonePosition(Position p) {
        Position clone = new Position();
        clone.setId(p.getId());
        clone.setName(p.getName());
        clone.setCode(p.getCode());
        clone.setDepartmentId(p.getDepartmentId());
        clone.setDescription(p.getDescription());
        clone.setLevel(p.getLevel());
        clone.setBaseSalaryMin(p.getBaseSalaryMin());
        clone.setBaseSalaryMax(p.getBaseSalaryMax());
        clone.setDefaultRoleId(p.getDefaultRoleId());
        clone.setDefaultPermissionIds(p.getDefaultPermissionIds());
        clone.setEnabled(p.getEnabled());
        return clone;
    }
}
