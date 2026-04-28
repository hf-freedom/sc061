package com.ems.service;

import com.ems.entity.Attendance;
import com.ems.entity.AuditLog;
import com.ems.entity.Employee;
import com.ems.entity.Leave;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    public List<Leave> getAll() {
        return memoryStore.getLeaves().values().stream()
                .sorted(Comparator.comparing(Leave::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public List<Leave> getByEmployee(String employeeId) {
        return memoryStore.getLeaves().values().stream()
                .filter(l -> employeeId.equals(l.getEmployeeId()))
                .sorted(Comparator.comparing(Leave::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public Leave getById(String id) {
        return memoryStore.getLeaves().get(id);
    }

    public Leave apply(Leave leave, String operatorId, String operatorName) {
        leave.setId(memoryStore.generateId());
        leave.setStatus(Leave.LeaveStatus.PENDING);
        if (leave.getDays() == null) {
            leave.setDays((int) ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1);
        }
        leave.setCreateTime(LocalDateTime.now());
        leave.setUpdateTime(LocalDateTime.now());

        memoryStore.getLeaves().put(leave.getId(), leave);

        Employee employee = memoryStore.getEmployees().get(leave.getEmployeeId());
        auditLogService.log(
            AuditLog.Module.LEAVE,
            AuditLog.Action.CREATE,
            "Leave",
            leave.getId(),
            operatorId,
            operatorName,
            null,
            leave,
            "员工申请请假: " + (employee != null ? employee.getName() : leave.getEmployeeId()) + 
                    ", 类型: " + leave.getType()
        );

        return leave;
    }

    public Leave approve(String leaveId, String approverId, 
                          String operatorId, String operatorName) {
        Leave leave = memoryStore.getLeaves().get(leaveId);
        if (leave == null) {
            throw new RuntimeException("请假申请不存在");
        }
        if (leave.getStatus() != Leave.LeaveStatus.PENDING) {
            throw new RuntimeException("请假申请状态不正确");
        }

        Leave oldValue = cloneLeave(leave);

        leave.setStatus(Leave.LeaveStatus.APPROVED);
        leave.setApproverId(approverId);
        leave.setApproveTime(LocalDateTime.now());
        leave.setUpdateTime(LocalDateTime.now());

        createAttendanceRecords(leave);

        Employee employee = memoryStore.getEmployees().get(leave.getEmployeeId());
        auditLogService.log(
            AuditLog.Module.LEAVE,
            AuditLog.Action.APPROVE,
            "Leave",
            leaveId,
            operatorId,
            operatorName,
            oldValue,
            leave,
            "批准请假: " + (employee != null ? employee.getName() : leave.getEmployeeId())
        );

        return leave;
    }

    public Leave reject(String leaveId, String remark,
                         String operatorId, String operatorName) {
        Leave leave = memoryStore.getLeaves().get(leaveId);
        if (leave == null) {
            throw new RuntimeException("请假申请不存在");
        }
        if (leave.getStatus() != Leave.LeaveStatus.PENDING) {
            throw new RuntimeException("请假申请状态不正确");
        }

        Leave oldValue = cloneLeave(leave);

        leave.setStatus(Leave.LeaveStatus.REJECTED);
        leave.setRemark(remark);
        leave.setUpdateTime(LocalDateTime.now());

        Employee employee = memoryStore.getEmployees().get(leave.getEmployeeId());
        auditLogService.log(
            AuditLog.Module.LEAVE,
            AuditLog.Action.REJECT,
            "Leave",
            leaveId,
            operatorId,
            operatorName,
            oldValue,
            leave,
            "拒绝请假: " + (employee != null ? employee.getName() : leave.getEmployeeId())
        );

        return leave;
    }

    private void createAttendanceRecords(Leave leave) {
        LocalDate start = leave.getStartDate();
        LocalDate end = leave.getEndDate();
        
        while (!start.isAfter(end)) {
            Attendance attendance = new Attendance();
            attendance.setId(memoryStore.generateId());
            attendance.setEmployeeId(leave.getEmployeeId());
            attendance.setAttendanceDate(start);
            attendance.setStatus(Attendance.AttendanceStatus.LEAVE);
            attendance.setRemark("请假: " + leave.getType());
            attendance.setCreateTime(LocalDateTime.now());
            attendance.setUpdateTime(LocalDateTime.now());
            
            memoryStore.getAttendances().put(attendance.getId(), attendance);
            
            start = start.plusDays(1);
        }
    }

    private Leave cloneLeave(Leave l) {
        Leave clone = new Leave();
        clone.setId(l.getId());
        clone.setEmployeeId(l.getEmployeeId());
        clone.setType(l.getType());
        clone.setStartDate(l.getStartDate());
        clone.setEndDate(l.getEndDate());
        clone.setDays(l.getDays());
        clone.setStatus(l.getStatus());
        clone.setReason(l.getReason());
        return clone;
    }
}
