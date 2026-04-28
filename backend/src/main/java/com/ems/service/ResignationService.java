package com.ems.service;

import com.ems.entity.*;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResignationService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private AssetService assetService;

    @Autowired
    private SalaryService salaryService;

    public List<ResignationApplication> getAll() {
        return memoryStore.getResignationApplications().values().stream()
                .sorted(Comparator.comparing(ResignationApplication::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public ResignationApplication getById(String id) {
        return memoryStore.getResignationApplications().get(id);
    }

    public List<ResignationApplication> getByEmployee(String employeeId) {
        return memoryStore.getResignationApplications().values().stream()
                .filter(r -> employeeId.equals(r.getEmployeeId()))
                .sorted(Comparator.comparing(ResignationApplication::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public ResignationApplication apply(ResignationApplication application, 
                                          String operatorId, String operatorName) {
        Employee employee = memoryStore.getEmployees().get(application.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }
        if (employee.getStatus() == Employee.EmployeeStatus.RESIGNED ||
            employee.getStatus() == Employee.EmployeeStatus.RESIGNING) {
            throw new RuntimeException("员工已离职或正在办理离职");
        }

        application.setId(memoryStore.generateId());
        application.setStatus(ResignationApplication.ResignationStatus.PENDING);
        application.setApplicationDate(LocalDate.now());
        if (application.getExpectedLastDate() == null) {
            application.setExpectedLastDate(LocalDate.now().plusDays(30));
        }
        application.setAssetsReturned(false);
        application.setPermissionsRevoked(false);
        application.setSalarySettled(false);
        application.setHandoverCompleted(false);
        application.setCreateTime(LocalDateTime.now());
        application.setUpdateTime(LocalDateTime.now());

        memoryStore.getResignationApplications().put(application.getId(), application);

        employee.setStatus(Employee.EmployeeStatus.RESIGNING);
        employee.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.RESIGNATION,
            AuditLog.Action.CREATE,
            "ResignationApplication",
            application.getId(),
            operatorId,
            operatorName,
            null,
            application,
            "员工申请离职: " + employee.getName()
        );

        return application;
    }

    public ResignationApplication approve(String applicationId, String approverId,
                                            String operatorId, String operatorName) {
        ResignationApplication application = memoryStore.getResignationApplications().get(applicationId);
        if (application == null) {
            throw new RuntimeException("离职申请不存在");
        }
        if (application.getStatus() != ResignationApplication.ResignationStatus.PENDING) {
            throw new RuntimeException("离职申请状态不正确");
        }

        application.setStatus(ResignationApplication.ResignationStatus.APPROVED);
        application.setApproverId(approverId);
        application.setApproveTime(LocalDateTime.now());
        application.setUpdateTime(LocalDateTime.now());

        createHandoverTasks(application);

        Employee employee = memoryStore.getEmployees().get(application.getEmployeeId());
        auditLogService.log(
            AuditLog.Module.RESIGNATION,
            AuditLog.Action.APPROVE,
            "ResignationApplication",
            applicationId,
            operatorId,
            operatorName,
            null,
            application,
            "批准离职申请: " + (employee != null ? employee.getName() : application.getEmployeeId())
        );

        return application;
    }

    private void createHandoverTasks(ResignationApplication application) {
        String employeeId = application.getEmployeeId();

        List<Asset> assignedAssets = assetService.getByEmployee(employeeId);
        if (!assignedAssets.isEmpty()) {
            HandoverTask task = new HandoverTask();
            task.setId(memoryStore.generateId());
            task.setResignationApplicationId(application.getId());
            task.setEmployeeId(employeeId);
            task.setType(HandoverTask.HandoverTaskType.ASSET_RETURN);
            task.setDescription("归还领用资产: " + assignedAssets.size() + " 件");
            task.setStatus(HandoverTask.HandoverTaskStatus.PENDING);
            task.setCreateTime(LocalDateTime.now());
            task.setUpdateTime(LocalDateTime.now());
            memoryStore.getHandoverTasks().put(task.getId(), task);
        }

        HandoverTask task2 = new HandoverTask();
        task2.setId(memoryStore.generateId());
        task2.setResignationApplicationId(application.getId());
        task2.setEmployeeId(employeeId);
        task2.setType(HandoverTask.HandoverTaskType.PERMISSION_REVOKE);
        task2.setDescription("撤销系统权限");
        task2.setStatus(HandoverTask.HandoverTaskStatus.PENDING);
        task2.setCreateTime(LocalDateTime.now());
        task2.setUpdateTime(LocalDateTime.now());
        memoryStore.getHandoverTasks().put(task2.getId(), task2);

        HandoverTask task3 = new HandoverTask();
        task3.setId(memoryStore.generateId());
        task3.setResignationApplicationId(application.getId());
        task3.setEmployeeId(employeeId);
        task3.setType(HandoverTask.HandoverTaskType.WORK_TRANSFER);
        task3.setDescription("工作交接");
        task3.setStatus(HandoverTask.HandoverTaskStatus.PENDING);
        task3.setCreateTime(LocalDateTime.now());
        task3.setUpdateTime(LocalDateTime.now());
        memoryStore.getHandoverTasks().put(task3.getId(), task3);

        HandoverTask task4 = new HandoverTask();
        task4.setId(memoryStore.generateId());
        task4.setResignationApplicationId(application.getId());
        task4.setEmployeeId(employeeId);
        task4.setType(HandoverTask.HandoverTaskType.SALARY_SETTLEMENT);
        task4.setDescription("薪资结算");
        task4.setStatus(HandoverTask.HandoverTaskStatus.PENDING);
        task4.setCreateTime(LocalDateTime.now());
        task4.setUpdateTime(LocalDateTime.now());
        memoryStore.getHandoverTasks().put(task4.getId(), task4);
    }

    public ResignationApplication checkHandoverStatus(String applicationId) {
        ResignationApplication application = memoryStore.getResignationApplications().get(applicationId);
        if (application == null) {
            throw new RuntimeException("离职申请不存在");
        }

        String employeeId = application.getEmployeeId();

        boolean assetsReturned = !assetService.hasUnreturnedAssets(employeeId);
        application.setAssetsReturned(assetsReturned);

        List<HandoverTask> tasks = getHandoverTasks(applicationId);
        boolean allCompleted = tasks.stream()
                .allMatch(t -> t.getStatus() == HandoverTask.HandoverTaskStatus.COMPLETED);
        application.setHandoverCompleted(allCompleted);

        application.setUpdateTime(LocalDateTime.now());

        return application;
    }

    public ResignationApplication completeResignation(String applicationId, BigDecimal compensation,
                                                        String operatorId, String operatorName) {
        ResignationApplication application = memoryStore.getResignationApplications().get(applicationId);
        if (application == null) {
            throw new RuntimeException("离职申请不存在");
        }

        application = checkHandoverStatus(applicationId);

        if (!application.getAssetsReturned()) {
            throw new RuntimeException("还有未归还的资产，无法完成离职");
        }
        if (!application.getHandoverCompleted()) {
            throw new RuntimeException("交接任务未全部完成，无法完成离职");
        }

        Employee employee = memoryStore.getEmployees().get(application.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        salaryService.settleResignationSalary(employee.getId(), compensation, operatorId, operatorName);
        application.setSalarySettled(true);
        application.setCompensation(compensation);

        revokePermissions(employee.getId());
        application.setPermissionsRevoked(true);

        employee.setStatus(Employee.EmployeeStatus.RESIGNED);
        employee.setAccountEnabled(false);
        employee.setUpdateTime(LocalDateTime.now());
        application.setActualLastDate(LocalDate.now());

        application.setStatus(ResignationApplication.ResignationStatus.COMPLETED);
        application.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.RESIGNATION,
            AuditLog.Action.SETTLE,
            "ResignationApplication",
            applicationId,
            operatorId,
            operatorName,
            null,
            application,
            "完成离职手续: " + employee.getName()
        );

        return application;
    }

    private void revokePermissions(String employeeId) {
        Employee employee = memoryStore.getEmployees().get(employeeId);
        if (employee != null) {
            employee.setPermissionIds(new ArrayList<>());
            employee.setAccountEnabled(false);
        }
    }

    public List<HandoverTask> getHandoverTasks(String applicationId) {
        return memoryStore.getHandoverTasks().values().stream()
                .filter(t -> applicationId.equals(t.getResignationApplicationId()))
                .sorted(Comparator.comparing(HandoverTask::getCreateTime))
                .collect(Collectors.toList());
    }

    public HandoverTask completeHandoverTask(String taskId, String operatorId, String operatorName) {
        HandoverTask task = memoryStore.getHandoverTasks().get(taskId);
        if (task == null) {
            throw new RuntimeException("交接任务不存在");
        }
        if (task.getStatus() != HandoverTask.HandoverTaskStatus.PENDING &&
            task.getStatus() != HandoverTask.HandoverTaskStatus.IN_PROGRESS) {
            throw new RuntimeException("任务状态不正确");
        }

        task.setStatus(HandoverTask.HandoverTaskStatus.COMPLETED);
        task.setCompletedTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());

        Employee employee = memoryStore.getEmployees().get(task.getEmployeeId());
        auditLogService.log(
            AuditLog.Module.HANDOVER,
            AuditLog.Action.UPDATE,
            "HandoverTask",
            taskId,
            operatorId,
            operatorName,
            null,
            task,
            "完成交接任务: " + task.getDescription() + " - " + 
                    (employee != null ? employee.getName() : task.getEmployeeId())
        );

        return task;
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void processResignationEffectiveDate() {
        LocalDate today = LocalDate.now();
        
        memoryStore.getResignationApplications().values().stream()
                .filter(a -> a.getStatus() == ResignationApplication.ResignationStatus.APPROVED ||
                        a.getStatus() == ResignationApplication.ResignationStatus.IN_HANDOVER)
                .filter(a -> today.equals(a.getExpectedLastDate()))
                .forEach(a -> {
                    try {
                        disableEmployeeAccount(a.getEmployeeId());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
    }

    private void disableEmployeeAccount(String employeeId) {
        Employee employee = memoryStore.getEmployees().get(employeeId);
        if (employee != null && employee.getStatus() != Employee.EmployeeStatus.RESIGNED) {
            employee.setAccountEnabled(false);
            employee.setUpdateTime(LocalDateTime.now());

            auditLogService.log(
                AuditLog.Module.SYSTEM,
                AuditLog.Action.DISABLE,
                "Employee",
                employeeId,
                "system",
                "系统定时任务",
                null,
                employee,
                "定时任务自动禁用离职员工账号: " + employee.getName()
            );
        }
    }
}
