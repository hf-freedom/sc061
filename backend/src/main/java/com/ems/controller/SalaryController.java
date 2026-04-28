package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.SalaryRecord;
import com.ems.service.SalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salaries")
public class SalaryController {

    @Autowired
    private SalaryService salaryService;

    @GetMapping
    public Result<List<SalaryRecord>> getAll() {
        return Result.success(salaryService.getAll());
    }

    @GetMapping("/employee/{employeeId}")
    public Result<List<SalaryRecord>> getByEmployee(@PathVariable String employeeId) {
        return Result.success(salaryService.getByEmployee(employeeId));
    }

    @GetMapping("/month")
    public Result<List<SalaryRecord>> getByMonth(
            @RequestParam int year,
            @RequestParam int month) {
        return Result.success(salaryService.getByMonth(year, month));
    }

    @PostMapping("/calculate")
    public Result<SalaryRecord> calculateMonthlySalary(
            @RequestParam String employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        try {
            SalaryRecord record = salaryService.calculateMonthlySalary(
                    employeeId, year, month, "system", "系统管理员");
            return Result.success("计算成功", record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/settle-resignation")
    public Result<SalaryRecord> settleResignationSalary(
            @RequestParam String employeeId,
            @RequestParam(required = false) java.math.BigDecimal compensation) {
        try {
            SalaryRecord record = salaryService.settleResignationSalary(
                    employeeId, compensation, "system", "系统管理员");
            return Result.success("结算成功", record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
