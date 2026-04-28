package com.ems.service;

import com.ems.entity.Attendance;
import com.ems.entity.AuditLog;
import com.ems.entity.Employee;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    public List<Attendance> getByEmployeeAndMonth(String employeeId, int year, int month) {
        return memoryStore.getAttendances().values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()) &&
                        a.getAttendanceDate().getYear() == year &&
                        a.getAttendanceDate().getMonthValue() == month)
                .sorted(Comparator.comparing(Attendance::getAttendanceDate))
                .collect(Collectors.toList());
    }

    public List<Attendance> getByMonth(int year, int month) {
        return memoryStore.getAttendances().values().stream()
                .filter(a -> a.getAttendanceDate().getYear() == year &&
                        a.getAttendanceDate().getMonthValue() == month)
                .sorted(Comparator.comparing(Attendance::getAttendanceDate))
                .collect(Collectors.toList());
    }

    public Attendance checkIn(String employeeId, LocalTime checkInTime, 
                               String operatorId, String operatorName) {
        LocalDate today = LocalDate.now();
        Attendance attendance = memoryStore.getAttendances().values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()) && today.equals(a.getAttendanceDate()))
                .findFirst()
                .orElse(null);

        if (attendance == null) {
            attendance = new Attendance();
            attendance.setId(memoryStore.generateId());
            attendance.setEmployeeId(employeeId);
            attendance.setAttendanceDate(today);
            attendance.setCheckInTime(checkInTime);
            attendance.setStatus(determineCheckInStatus(checkInTime));
            attendance.setCreateTime(LocalDateTime.now());
            attendance.setUpdateTime(LocalDateTime.now());
            memoryStore.getAttendances().put(attendance.getId(), attendance);
        } else {
            if (attendance.getCheckInTime() != null) {
                throw new RuntimeException("今天已打卡上班");
            }
            attendance.setCheckInTime(checkInTime);
            attendance.setStatus(determineCheckInStatus(checkInTime));
            attendance.setUpdateTime(LocalDateTime.now());
        }

        Employee employee = memoryStore.getEmployees().get(employeeId);
        auditLogService.log(
            AuditLog.Module.ATTENDANCE,
            AuditLog.Action.CREATE,
            "Attendance",
            attendance.getId(),
            operatorId,
            operatorName,
            null,
            attendance,
            "员工打卡上班: " + (employee != null ? employee.getName() : employeeId)
        );

        return attendance;
    }

    public Attendance checkOut(String employeeId, LocalTime checkOutTime,
                                String operatorId, String operatorName) {
        LocalDate today = LocalDate.now();
        Attendance attendance = memoryStore.getAttendances().values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()) && today.equals(a.getAttendanceDate()))
                .findFirst()
                .orElse(null);

        if (attendance == null) {
            throw new RuntimeException("今天未打卡上班");
        }
        if (attendance.getCheckOutTime() != null) {
            throw new RuntimeException("今天已打卡下班");
        }

        attendance.setCheckOutTime(checkOutTime);
        if (attendance.getStatus() == Attendance.AttendanceStatus.PRESENT) {
            attendance.setStatus(determineCheckOutStatus(checkOutTime));
        }
        attendance.setUpdateTime(LocalDateTime.now());

        Employee employee = memoryStore.getEmployees().get(employeeId);
        auditLogService.log(
            AuditLog.Module.ATTENDANCE,
            AuditLog.Action.UPDATE,
            "Attendance",
            attendance.getId(),
            operatorId,
            operatorName,
            null,
            attendance,
            "员工打卡下班: " + (employee != null ? employee.getName() : employeeId)
        );

        return attendance;
    }

    public int countWorkDays(String employeeId, int year, int month) {
        return (int) memoryStore.getAttendances().values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()) &&
                        a.getAttendanceDate().getYear() == year &&
                        a.getAttendanceDate().getMonthValue() == month &&
                        a.getStatus() != Attendance.AttendanceStatus.ABSENT &&
                        a.getStatus() != Attendance.AttendanceStatus.LEAVE)
                .count();
    }

    public int countLeaveDays(String employeeId, int year, int month) {
        return (int) memoryStore.getAttendances().values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()) &&
                        a.getAttendanceDate().getYear() == year &&
                        a.getAttendanceDate().getMonthValue() == month &&
                        a.getStatus() == Attendance.AttendanceStatus.LEAVE)
                .count();
    }

    private Attendance.AttendanceStatus determineCheckInStatus(LocalTime checkInTime) {
        LocalTime workStartTime = LocalTime.of(9, 0);
        if (checkInTime.isAfter(workStartTime.plusMinutes(30))) {
            return Attendance.AttendanceStatus.LATE;
        }
        return Attendance.AttendanceStatus.PRESENT;
    }

    private Attendance.AttendanceStatus determineCheckOutStatus(LocalTime checkOutTime) {
        LocalTime workEndTime = LocalTime.of(18, 0);
        if (checkOutTime.isBefore(workEndTime.minusMinutes(30))) {
            return Attendance.AttendanceStatus.EARLY_LEAVE;
        }
        return Attendance.AttendanceStatus.PRESENT;
    }
}
