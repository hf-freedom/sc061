package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Leave;
import com.ems.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @GetMapping
    public Result<List<Leave>> getAll() {
        return Result.success(leaveService.getAll());
    }

    @GetMapping("/{id}")
    public Result<Leave> getById(@PathVariable String id) {
        Leave leave = leaveService.getById(id);
        return leave != null ? Result.success(leave) : Result.error("请假申请不存在");
    }

    @GetMapping("/employee/{employeeId}")
    public Result<List<Leave>> getByEmployee(@PathVariable String employeeId) {
        return Result.success(leaveService.getByEmployee(employeeId));
    }

    @PostMapping
    public Result<Leave> apply(@RequestBody Leave leave) {
        try {
            Leave created = leaveService.apply(leave, "system", "系统管理员");
            return Result.success("申请成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/approve")
    public Result<Leave> approve(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        try {
            String approverId = body != null && body.containsKey("approverId") ? 
                    body.get("approverId") : "system";
            Leave updated = leaveService.approve(id, approverId, "system", "系统管理员");
            return Result.success("批准成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/reject")
    public Result<Leave> reject(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        try {
            String remark = body != null && body.containsKey("remark") ? body.get("remark") : null;
            Leave updated = leaveService.reject(id, remark, "system", "系统管理员");
            return Result.success("已拒绝", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
