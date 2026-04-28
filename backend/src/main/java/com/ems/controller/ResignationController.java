package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.HandoverTask;
import com.ems.entity.ResignationApplication;
import com.ems.service.ResignationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resignations")
public class ResignationController {

    @Autowired
    private ResignationService resignationService;

    @GetMapping
    public Result<List<ResignationApplication>> getAll() {
        return Result.success(resignationService.getAll());
    }

    @GetMapping("/{id}")
    public Result<ResignationApplication> getById(@PathVariable String id) {
        ResignationApplication application = resignationService.getById(id);
        return application != null ? Result.success(application) : Result.error("离职申请不存在");
    }

    @GetMapping("/employee/{employeeId}")
    public Result<List<ResignationApplication>> getByEmployee(@PathVariable String employeeId) {
        return Result.success(resignationService.getByEmployee(employeeId));
    }

    @PostMapping
    public Result<ResignationApplication> apply(@RequestBody ResignationApplication application) {
        try {
            ResignationApplication created = resignationService.apply(application, "system", "系统管理员");
            return Result.success("申请成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/approve")
    public Result<ResignationApplication> approve(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        try {
            String approverId = body != null && body.containsKey("approverId") ? 
                    body.get("approverId") : "system";
            ResignationApplication updated = resignationService.approve(id, approverId, "system", "系统管理员");
            return Result.success("批准成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/check-handover")
    public Result<ResignationApplication> checkHandoverStatus(@PathVariable String id) {
        try {
            ResignationApplication updated = resignationService.checkHandoverStatus(id);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete")
    public Result<ResignationApplication> completeResignation(
            @PathVariable String id,
            @RequestBody(required = false) Map<String, Object> body) {
        try {
            BigDecimal compensation = null;
            if (body != null && body.containsKey("compensation")) {
                Object comp = body.get("compensation");
                if (comp instanceof Number) {
                    compensation = new BigDecimal(comp.toString());
                } else if (comp instanceof String) {
                    compensation = new BigDecimal((String) comp);
                }
            }
            ResignationApplication updated = resignationService.completeResignation(
                    id, compensation, "system", "系统管理员");
            return Result.success("离职完成", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/tasks")
    public Result<List<HandoverTask>> getHandoverTasks(@PathVariable String id) {
        return Result.success(resignationService.getHandoverTasks(id));
    }

    @PostMapping("/tasks/{taskId}/complete")
    public Result<HandoverTask> completeHandoverTask(@PathVariable String taskId) {
        try {
            HandoverTask updated = resignationService.completeHandoverTask(taskId, "system", "系统管理员");
            return Result.success("任务完成", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
