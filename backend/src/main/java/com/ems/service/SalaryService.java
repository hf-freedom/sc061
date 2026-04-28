package com.ems.service;

import com.ems.entity.*;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SalaryService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private AttendanceService attendanceService;

    private static final BigDecimal SOCIAL_SECURITY_RATE_PERSONAL = new BigDecimal("0.105");
    private static final BigDecimal SOCIAL_SECURITY_RATE_COMPANY = new BigDecimal("0.27");
    private static final BigDecimal HOUSING_FUND_RATE_PERSONAL = new BigDecimal("0.12");
    private static final BigDecimal HOUSING_FUND_RATE_COMPANY = new BigDecimal("0.12");
    private static final int STANDARD_WORK_DAYS = 22;

    public List<SalaryRecord> getAll() {
        return memoryStore.getSalaryRecords().values().stream()
                .sorted(Comparator.comparing(SalaryRecord::getYear)
                        .thenComparing(SalaryRecord::getMonth).reversed())
                .collect(Collectors.toList());
    }

    public List<SalaryRecord> getByEmployee(String employeeId) {
        return memoryStore.getSalaryRecords().values().stream()
                .filter(s -> employeeId.equals(s.getEmployeeId()))
                .sorted(Comparator.comparing(SalaryRecord::getYear)
                        .thenComparing(SalaryRecord::getMonth).reversed())
                .collect(Collectors.toList());
    }

    public List<SalaryRecord> getByMonth(int year, int month) {
        return memoryStore.getSalaryRecords().values().stream()
                .filter(s -> s.getYear() == year && s.getMonth() == month)
                .sorted(Comparator.comparing(SalaryRecord::getEmployeeId))
                .collect(Collectors.toList());
    }

    public SalaryRecord calculateMonthlySalary(String employeeId, int year, int month,
                                                 String operatorId, String operatorName) {
        Employee employee = memoryStore.getEmployees().get(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        SalaryRecord existing = memoryStore.getSalaryRecords().values().stream()
                .filter(s -> employeeId.equals(s.getEmployeeId()) &&
                        s.getYear() == year && s.getMonth() == month)
                .findFirst()
                .orElse(null);
        
        if (existing != null) {
            return existing;
        }

        SalaryRecord record = new SalaryRecord();
        record.setId(memoryStore.generateId());
        record.setEmployeeId(employeeId);
        record.setYear(year);
        record.setMonth(month);
        record.setCalculateDate(LocalDate.now());

        int workDays = attendanceService.countWorkDays(employeeId, year, month);
        int leaveDays = attendanceService.countLeaveDays(employeeId, year, month);
        int totalDays = YearMonth.of(year, month).lengthOfMonth();
        int actualWorkDays = Math.min(workDays, STANDARD_WORK_DAYS);

        record.setWorkDays(STANDARD_WORK_DAYS);
        record.setActualWorkDays(actualWorkDays);
        record.setLeaveDays(leaveDays);

        BigDecimal baseSalary = employee.getBaseSalary();
        if (employee.getStatus() == Employee.EmployeeStatus.PROBATION && 
            employee.getProbationBaseSalary() != null) {
            baseSalary = employee.getProbationBaseSalary();
        }
        if (baseSalary == null) {
            baseSalary = BigDecimal.ZERO;
        }

        BigDecimal dailyRate = baseSalary.divide(BigDecimal.valueOf(STANDARD_WORK_DAYS), 2, RoundingMode.HALF_UP);
        BigDecimal actualBaseSalary = dailyRate.multiply(BigDecimal.valueOf(actualWorkDays));

        record.setBaseSalary(actualBaseSalary);
        record.setPerformanceSalary(employee.getPerformanceSalary() != null ? 
                employee.getPerformanceSalary() : BigDecimal.ZERO);
        record.setAllowance(employee.getAllowance() != null ? 
                employee.getAllowance() : BigDecimal.ZERO);
        record.setBonus(BigDecimal.ZERO);
        record.setOvertimePay(BigDecimal.ZERO);
        record.setOtherIncome(BigDecimal.ZERO);

        BigDecimal socialSecurityBase = employee.getSocialSecurityBase() != null ?
                employee.getSocialSecurityBase() : actualBaseSalary;
        BigDecimal housingFundBase = employee.getHousingFundBase() != null ?
                employee.getHousingFundBase() : actualBaseSalary;

        record.setSocialSecurityPersonal(socialSecurityBase.multiply(SOCIAL_SECURITY_RATE_PERSONAL)
                .setScale(2, RoundingMode.HALF_UP));
        record.setSocialSecurityCompany(socialSecurityBase.multiply(SOCIAL_SECURITY_RATE_COMPANY)
                .setScale(2, RoundingMode.HALF_UP));
        record.setHousingFundPersonal(housingFundBase.multiply(HOUSING_FUND_RATE_PERSONAL)
                .setScale(2, RoundingMode.HALF_UP));
        record.setHousingFundCompany(housingFundBase.multiply(HOUSING_FUND_RATE_COMPANY)
                .setScale(2, RoundingMode.HALF_UP));

        BigDecimal totalIncome = record.getBaseSalary()
                .add(record.getPerformanceSalary())
                .add(record.getAllowance())
                .add(record.getBonus())
                .add(record.getOvertimePay())
                .add(record.getOtherIncome());

        BigDecimal taxableIncome = totalIncome
                .subtract(record.getSocialSecurityPersonal())
                .subtract(record.getHousingFundPersonal())
                .subtract(new BigDecimal("5000"));

        BigDecimal tax = calculateIndividualIncomeTax(taxableIncome);
        record.setIndividualIncomeTax(tax);
        record.setOtherDeduction(BigDecimal.ZERO);

        record.setTotalIncome(totalIncome);
        record.setTotalDeduction(record.getSocialSecurityPersonal()
                .add(record.getHousingFundPersonal())
                .add(record.getIndividualIncomeTax())
                .add(record.getOtherDeduction()));
        record.setNetSalary(totalIncome.subtract(record.getTotalDeduction()));

        record.setStatus("CALCULATED");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        memoryStore.getSalaryRecords().put(record.getId(), record);

        auditLogService.log(
            AuditLog.Module.SALARY,
            AuditLog.Action.CREATE,
            "SalaryRecord",
            record.getId(),
            operatorId,
            operatorName,
            null,
            record,
            "计算薪资: " + employee.getName() + " " + year + "年" + month + "月"
        );

        return record;
    }

    private BigDecimal calculateIndividualIncomeTax(BigDecimal taxableIncome) {
        if (taxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal remaining = taxableIncome;

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal bracket = new BigDecimal("3000");
            if (remaining.compareTo(bracket) > 0) {
                tax = tax.add(bracket.multiply(new BigDecimal("0.03")));
                remaining = remaining.subtract(bracket);
            } else {
                tax = tax.add(remaining.multiply(new BigDecimal("0.03")));
                remaining = BigDecimal.ZERO;
            }
        }

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal bracket = new BigDecimal("9000");
            if (remaining.compareTo(bracket) > 0) {
                tax = tax.add(bracket.multiply(new BigDecimal("0.10")));
                remaining = remaining.subtract(bracket);
            } else {
                tax = tax.add(remaining.multiply(new BigDecimal("0.10")));
                remaining = BigDecimal.ZERO;
            }
        }

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal bracket = new BigDecimal("13000");
            if (remaining.compareTo(bracket) > 0) {
                tax = tax.add(bracket.multiply(new BigDecimal("0.20")));
                remaining = remaining.subtract(bracket);
            } else {
                tax = tax.add(remaining.multiply(new BigDecimal("0.20")));
                remaining = BigDecimal.ZERO;
            }
        }

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            tax = tax.add(remaining.multiply(new BigDecimal("0.25")));
        }

        return tax.setScale(2, RoundingMode.HALF_UP);
    }

    public SalaryRecord settleResignationSalary(String employeeId, BigDecimal compensation,
                                                  String operatorId, String operatorName) {
        Employee employee = memoryStore.getEmployees().get(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();

        SalaryRecord record = calculateMonthlySalary(employeeId, year, month, operatorId, operatorName);

        if (compensation != null && compensation.compareTo(BigDecimal.ZERO) > 0) {
            record.setOtherIncome(record.getOtherIncome().add(compensation));
            record.setTotalIncome(record.getTotalIncome().add(compensation));
            record.setNetSalary(record.getNetSalary().add(compensation));
            record.setRemark("离职结算，补偿金: " + compensation);
            record.setUpdateTime(LocalDateTime.now());
        }

        auditLogService.log(
            AuditLog.Module.SALARY,
            AuditLog.Action.SETTLE,
            "SalaryRecord",
            record.getId(),
            operatorId,
            operatorName,
            null,
            record,
            "离职薪资结算: " + employee.getName()
        );

        return record;
    }
}
