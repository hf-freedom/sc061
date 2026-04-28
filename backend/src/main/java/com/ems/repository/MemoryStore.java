package com.ems.repository;

import com.ems.entity.*;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MemoryStore {

    private final Map<String, Department> departments = new ConcurrentHashMap<>();
    private final Map<String, Position> positions = new ConcurrentHashMap<>();
    private final Map<String, Role> roles = new ConcurrentHashMap<>();
    private final Map<String, Permission> permissions = new ConcurrentHashMap<>();
    private final Map<String, Employee> employees = new ConcurrentHashMap<>();
    private final Map<String, Asset> assets = new ConcurrentHashMap<>();
    private final Map<String, Attendance> attendances = new ConcurrentHashMap<>();
    private final Map<String, Leave> leaves = new ConcurrentHashMap<>();
    private final Map<String, SalaryRecord> salaryRecords = new ConcurrentHashMap<>();
    private final Map<String, TransferRecord> transferRecords = new ConcurrentHashMap<>();
    private final Map<String, ResignationApplication> resignationApplications = new ConcurrentHashMap<>();
    private final Map<String, HandoverTask> handoverTasks = new ConcurrentHashMap<>();
    private final Map<String, AuditLog> auditLogs = new ConcurrentHashMap<>();

    private int employeeNoCounter = 10000;
    private int assetNoCounter = 1000;

    public String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public String generateEmployeeNo() {
        return "EMP" + String.format("%06d", ++employeeNoCounter);
    }

    public String generateAssetNo() {
        return "AST" + String.format("%06d", ++assetNoCounter);
    }

    public Map<String, Department> getDepartments() {
        return departments;
    }

    public Map<String, Position> getPositions() {
        return positions;
    }

    public Map<String, Role> getRoles() {
        return roles;
    }

    public Map<String, Permission> getPermissions() {
        return permissions;
    }

    public Map<String, Employee> getEmployees() {
        return employees;
    }

    public Map<String, Asset> getAssets() {
        return assets;
    }

    public Map<String, Attendance> getAttendances() {
        return attendances;
    }

    public Map<String, Leave> getLeaves() {
        return leaves;
    }

    public Map<String, SalaryRecord> getSalaryRecords() {
        return salaryRecords;
    }

    public Map<String, TransferRecord> getTransferRecords() {
        return transferRecords;
    }

    public Map<String, ResignationApplication> getResignationApplications() {
        return resignationApplications;
    }

    public Map<String, HandoverTask> getHandoverTasks() {
        return handoverTasks;
    }

    public Map<String, AuditLog> getAuditLogs() {
        return auditLogs;
    }
}
