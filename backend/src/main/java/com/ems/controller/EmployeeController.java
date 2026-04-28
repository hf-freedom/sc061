package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Employee;
import com.ems.entity.TransferRecord;
import com.ems.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public Result<List<Employee>> getAll() {
        return Result.success(employeeService.getAll());
    }

    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable String id) {
        Employee employee = employeeService.getById(id);
        return employee != null ? Result.success(employee) : Result.error("员工不存在");
    }

    @GetMapping("/no/{employeeNo}")
    public Result<Employee> getByEmployeeNo(@PathVariable String employeeNo) {
        Employee employee = employeeService.getByEmployeeNo(employeeNo);
        return employee != null ? Result.success(employee) : Result.error("员工不存在");
    }

    @PostMapping
    public Result<Employee> createFromCandidate(@RequestBody Employee employee) {
        try {
            Employee created = employeeService.createFromCandidate(employee, "system", "系统管理员");
            return Result.success("入职成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Employee> update(@PathVariable String id, @RequestBody Employee employee) {
        try {
            employee.setId(id);
            Employee updated = employeeService.update(employee, "system", "系统管理员");
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/confirm-probation")
    public Result<Employee> confirmProbation(@PathVariable String id) {
        try {
            Employee updated = employeeService.confirmProbation(id, "system", "系统管理员");
            return Result.success("转正成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/transfers")
    public Result<List<TransferRecord>> getAllTransfers() {
        return Result.success(employeeService.getAllTransferRecords());
    }

    @GetMapping("/{id}/transfers")
    public Result<List<TransferRecord>> getTransfers(@PathVariable String id) {
        return Result.success(employeeService.getTransferRecords(id));
    }

    @PostMapping("/transfers")
    public Result<TransferRecord> initiateTransfer(@RequestBody TransferRecord transferRecord) {
        try {
            TransferRecord created = employeeService.initiateTransfer(transferRecord, "system", "系统管理员");
            return Result.success("调岗申请已提交", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/transfers/{id}/approve")
    public Result<TransferRecord> approveTransfer(@PathVariable String id) {
        try {
            TransferRecord updated = employeeService.approveTransfer(id, "system", "系统管理员");
            return Result.success("调岗已批准", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
