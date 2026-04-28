package com.ems.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class SalaryRecord {
    private String id;
    private String employeeId;
    private Integer year;
    private Integer month;
    private LocalDate calculateDate;

    private BigDecimal baseSalary;
    private BigDecimal performanceSalary;
    private BigDecimal allowance;
    private BigDecimal bonus;
    private BigDecimal overtimePay;
    private BigDecimal otherIncome;

    private BigDecimal socialSecurityPersonal;
    private BigDecimal socialSecurityCompany;
    private BigDecimal housingFundPersonal;
    private BigDecimal housingFundCompany;
    private BigDecimal individualIncomeTax;
    private BigDecimal otherDeduction;

    private BigDecimal totalIncome;
    private BigDecimal totalDeduction;
    private BigDecimal netSalary;

    private Integer workDays;
    private Integer actualWorkDays;
    private Integer leaveDays;

    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
