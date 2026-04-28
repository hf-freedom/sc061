package com.ems.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Employee {
    private String id;
    private String employeeNo;
    private String name;
    private String gender;
    private LocalDate birthday;
    private String idCard;
    private String phone;
    private String email;
    private String address;
    private String departmentId;
    private String positionId;
    private String supervisorId;
    private String roleId;
    private List<String> permissionIds = new ArrayList<>();

    private LocalDate entryDate;
    private LocalDate probationEndDate;
    private Integer probationMonths;
    private EmployeeStatus status;

    private BigDecimal baseSalary;
    private BigDecimal probationBaseSalary;
    private BigDecimal performanceSalary;
    private BigDecimal allowance;
    private BigDecimal bonus;
    private BigDecimal socialSecurityBase;
    private BigDecimal housingFundBase;

    private String education;
    private String major;
    private String school;
    private LocalDate graduationDate;

    private String bankAccount;
    private String bankName;

    private LocalDateTime lastLoginTime;
    private Boolean accountEnabled;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum EmployeeStatus {
        PROBATION,
        FORMAL,
        TRANSFERRING,
        RESIGNING,
        RESIGNED,
        INACTIVE
    }
}
