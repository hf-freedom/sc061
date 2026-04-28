package com.ems.service;

import com.ems.entity.*;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PositionService positionService;

    public List<Employee> getAll() {
        return memoryStore.getEmployees().values().stream()
                .sorted(Comparator.comparing(Employee::getEmployeeNo))
                .collect(Collectors.toList());
    }

    public Employee getById(String id) {
        return memoryStore.getEmployees().get(id);
    }

    public Employee getByEmployeeNo(String employeeNo) {
        return memoryStore.getEmployees().values().stream()
                .filter(e -> employeeNo.equals(e.getEmployeeNo()))
                .findFirst()
                .orElse(null);
    }

    public Employee createFromCandidate(Employee employee, String operatorId, String operatorName) {
        employee.setId(memoryStore.generateId());
        employee.setEmployeeNo(memoryStore.generateEmployeeNo());
        employee.setStatus(Employee.EmployeeStatus.PROBATION);
        
        if (employee.getProbationMonths() == null) {
            employee.setProbationMonths(3);
        }
        if (employee.getEntryDate() == null) {
            employee.setEntryDate(LocalDate.now());
        }
        if (employee.getProbationEndDate() == null) {
            employee.setProbationEndDate(employee.getEntryDate().plusMonths(employee.getProbationMonths()));
        }
        
        if (employee.getAccountEnabled() == null) {
            employee.setAccountEnabled(true);
        }

        autoAssignRoleAndPermissions(employee);

        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());

        memoryStore.getEmployees().put(employee.getId(), employee);

        auditLogService.log(
            AuditLog.Module.EMPLOYEE,
            AuditLog.Action.CREATE,
            "Employee",
            employee.getId(),
            operatorId,
            operatorName,
            null,
            employee,
            "员工入职: " + employee.getName() + " (" + employee.getEmployeeNo() + ")"
        );

        return employee;
    }

    private void autoAssignRoleAndPermissions(Employee employee) {
        if (StringUtils.hasText(employee.getPositionId())) {
            Position position = positionService.getById(employee.getPositionId());
            if (position != null) {
                if (StringUtils.hasText(position.getDefaultRoleId())) {
                    employee.setRoleId(position.getDefaultRoleId());
                    Role role = roleService.getById(position.getDefaultRoleId());
                    if (role != null && role.getPermissionIds() != null) {
                        employee.setPermissionIds(new ArrayList<>(role.getPermissionIds()));
                    }
                }
                if (position.getDefaultPermissionIds() != null && !position.getDefaultPermissionIds().isEmpty()) {
                    if (employee.getPermissionIds() == null) {
                        employee.setPermissionIds(new ArrayList<>());
                    }
                    for (String permId : position.getDefaultPermissionIds()) {
                        if (!employee.getPermissionIds().contains(permId)) {
                            employee.getPermissionIds().add(permId);
                        }
                    }
                }
            }
        }

        if (!StringUtils.hasText(employee.getRoleId())) {
            Role defaultRole = memoryStore.getRoles().values().stream()
                    .filter(r -> r.getIsDefault() != null && r.getIsDefault())
                    .findFirst()
                    .orElse(null);
            if (defaultRole != null) {
                employee.setRoleId(defaultRole.getId());
                if (defaultRole.getPermissionIds() != null) {
                    employee.setPermissionIds(new ArrayList<>(defaultRole.getPermissionIds()));
                }
            }
        }
    }

    public Employee update(Employee employee, String operatorId, String operatorName) {
        Employee existing = memoryStore.getEmployees().get(employee.getId());
        if (existing == null) {
            throw new RuntimeException("员工不存在");
        }

        Employee oldValue = cloneEmployee(existing);

        if (StringUtils.hasText(employee.getName())) {
            existing.setName(employee.getName());
        }
        existing.setGender(employee.getGender());
        existing.setBirthday(employee.getBirthday());
        existing.setIdCard(employee.getIdCard());
        existing.setPhone(employee.getPhone());
        existing.setEmail(employee.getEmail());
        existing.setAddress(employee.getAddress());
        existing.setBankAccount(employee.getBankAccount());
        existing.setBankName(employee.getBankName());
        existing.setEducation(employee.getEducation());
        existing.setMajor(employee.getMajor());
        existing.setSchool(employee.getSchool());
        existing.setGraduationDate(employee.getGraduationDate());
        existing.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.EMPLOYEE,
            AuditLog.Action.UPDATE,
            "Employee",
            existing.getId(),
            operatorId,
            operatorName,
            oldValue,
            existing,
            "更新员工信息: " + existing.getName()
        );

        return existing;
    }

    public Employee confirmProbation(String employeeId, String operatorId, String operatorName) {
        Employee employee = memoryStore.getEmployees().get(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }
        if (employee.getStatus() != Employee.EmployeeStatus.PROBATION) {
            throw new RuntimeException("只有试用期员工可以转正");
        }

        Employee oldValue = cloneEmployee(employee);

        employee.setStatus(Employee.EmployeeStatus.FORMAL);
        if (employee.getBaseSalary() != null && employee.getProbationBaseSalary() != null) {
            employee.setProbationBaseSalary(null);
        }
        employee.setUpdateTime(LocalDateTime.now());

        TransferRecord transferRecord = new TransferRecord();
        transferRecord.setId(memoryStore.generateId());
        transferRecord.setEmployeeId(employeeId);
        transferRecord.setType(TransferRecord.TransferType.PROBATION_CONFIRMATION);
        transferRecord.setStatus(TransferRecord.TransferStatus.COMPLETED);
        transferRecord.setOldDepartmentId(employee.getDepartmentId());
        transferRecord.setOldPositionId(employee.getPositionId());
        transferRecord.setOldSupervisorId(employee.getSupervisorId());
        transferRecord.setOldRoleId(employee.getRoleId());
        transferRecord.setNewDepartmentId(employee.getDepartmentId());
        transferRecord.setNewPositionId(employee.getPositionId());
        transferRecord.setNewSupervisorId(employee.getSupervisorId());
        transferRecord.setNewRoleId(employee.getRoleId());
        transferRecord.setEffectiveDate(LocalDate.now());
        transferRecord.setReason("试用期转正");
        transferRecord.setApproverId(operatorId);
        transferRecord.setApproveTime(LocalDateTime.now());
        transferRecord.setCreateTime(LocalDateTime.now());
        transferRecord.setUpdateTime(LocalDateTime.now());
        
        memoryStore.getTransferRecords().put(transferRecord.getId(), transferRecord);

        auditLogService.log(
            AuditLog.Module.TRANSFER,
            AuditLog.Action.APPROVE,
            "Employee",
            employeeId,
            operatorId,
            operatorName,
            oldValue,
            employee,
            "员工转正: " + employee.getName()
        );

        return employee;
    }

    public TransferRecord initiateTransfer(TransferRecord transferRecord, 
                                             String operatorId, String operatorName) {
        Employee employee = memoryStore.getEmployees().get(transferRecord.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        transferRecord.setId(memoryStore.generateId());
        transferRecord.setStatus(TransferRecord.TransferStatus.PENDING);
        transferRecord.setOldDepartmentId(employee.getDepartmentId());
        transferRecord.setOldPositionId(employee.getPositionId());
        transferRecord.setOldSupervisorId(employee.getSupervisorId());
        transferRecord.setOldRoleId(employee.getRoleId());
        if (transferRecord.getEffectiveDate() == null) {
            transferRecord.setEffectiveDate(LocalDate.now());
        }
        transferRecord.setCreateTime(LocalDateTime.now());
        transferRecord.setUpdateTime(LocalDateTime.now());

        memoryStore.getTransferRecords().put(transferRecord.getId(), transferRecord);

        employee.setStatus(Employee.EmployeeStatus.TRANSFERRING);
        employee.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.TRANSFER,
            AuditLog.Action.TRANSFER,
            "Employee",
            employee.getId(),
            operatorId,
            operatorName,
            null,
            transferRecord,
            "发起调岗申请: " + employee.getName()
        );

        return transferRecord;
    }

    public TransferRecord approveTransfer(String transferId, String operatorId, String operatorName) {
        TransferRecord transferRecord = memoryStore.getTransferRecords().get(transferId);
        if (transferRecord == null) {
            throw new RuntimeException("调岗记录不存在");
        }
        if (transferRecord.getStatus() != TransferRecord.TransferStatus.PENDING) {
            throw new RuntimeException("调岗申请状态不正确");
        }

        Employee employee = memoryStore.getEmployees().get(transferRecord.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        TransferRecord oldRecord = cloneTransferRecord(transferRecord);
        Employee oldEmployee = cloneEmployee(employee);

        transferRecord.setStatus(TransferRecord.TransferStatus.IN_PROGRESS);
        transferRecord.setApproverId(operatorId);
        transferRecord.setApproveTime(LocalDateTime.now());
        transferRecord.setUpdateTime(LocalDateTime.now());

        String oldDepartmentId = employee.getDepartmentId();
        String oldRoleId = employee.getRoleId();

        employee.setDepartmentId(transferRecord.getNewDepartmentId());
        employee.setPositionId(transferRecord.getNewPositionId());
        employee.setSupervisorId(transferRecord.getNewSupervisorId());
        
        if (StringUtils.hasText(transferRecord.getNewRoleId())) {
            employee.setRoleId(transferRecord.getNewRoleId());
            Role newRole = roleService.getById(transferRecord.getNewRoleId());
            if (newRole != null && newRole.getPermissionIds() != null) {
                employee.setPermissionIds(new ArrayList<>(newRole.getPermissionIds()));
            }
        } else {
            autoAssignRoleAndPermissions(employee);
        }

        employee.setStatus(Employee.EmployeeStatus.FORMAL);
        employee.setUpdateTime(LocalDateTime.now());

        transferRecord.setStatus(TransferRecord.TransferStatus.COMPLETED);
        transferRecord.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.TRANSFER,
            AuditLog.Action.APPROVE,
            "TransferRecord",
            transferId,
            operatorId,
            operatorName,
            oldRecord,
            transferRecord,
            "批准调岗: " + employee.getName() + ", 从部门 " + oldDepartmentId + " 调至 " + transferRecord.getNewDepartmentId()
        );

        return transferRecord;
    }

    public List<TransferRecord> getTransferRecords(String employeeId) {
        return memoryStore.getTransferRecords().values().stream()
                .filter(r -> employeeId.equals(r.getEmployeeId()))
                .sorted(Comparator.comparing(TransferRecord::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public List<TransferRecord> getAllTransferRecords() {
        return memoryStore.getTransferRecords().values().stream()
                .sorted(Comparator.comparing(TransferRecord::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    private Employee cloneEmployee(Employee e) {
        Employee clone = new Employee();
        clone.setId(e.getId());
        clone.setEmployeeNo(e.getEmployeeNo());
        clone.setName(e.getName());
        clone.setStatus(e.getStatus());
        clone.setDepartmentId(e.getDepartmentId());
        clone.setPositionId(e.getPositionId());
        clone.setSupervisorId(e.getSupervisorId());
        clone.setRoleId(e.getRoleId());
        clone.setPermissionIds(e.getPermissionIds() != null ? new ArrayList<>(e.getPermissionIds()) : null);
        clone.setBaseSalary(e.getBaseSalary());
        clone.setProbationBaseSalary(e.getProbationBaseSalary());
        clone.setAccountEnabled(e.getAccountEnabled());
        return clone;
    }

    private TransferRecord cloneTransferRecord(TransferRecord t) {
        TransferRecord clone = new TransferRecord();
        clone.setId(t.getId());
        clone.setEmployeeId(t.getEmployeeId());
        clone.setType(t.getType());
        clone.setStatus(t.getStatus());
        clone.setOldDepartmentId(t.getOldDepartmentId());
        clone.setOldPositionId(t.getOldPositionId());
        clone.setOldSupervisorId(t.getOldSupervisorId());
        clone.setOldRoleId(t.getOldRoleId());
        clone.setNewDepartmentId(t.getNewDepartmentId());
        clone.setNewPositionId(t.getNewPositionId());
        clone.setNewSupervisorId(t.getNewSupervisorId());
        clone.setNewRoleId(t.getNewRoleId());
        clone.setEffectiveDate(t.getEffectiveDate());
        clone.setReason(t.getReason());
        return clone;
    }
}
