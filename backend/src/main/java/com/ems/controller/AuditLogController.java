package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.AuditLog;
import com.ems.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping
    public Result<List<AuditLog>> getAll() {
        return Result.success(auditLogService.getAll());
    }

    @GetMapping("/target/{targetType}/{targetId}")
    public Result<List<AuditLog>> getByTarget(
            @PathVariable String targetType,
            @PathVariable String targetId) {
        return Result.success(auditLogService.getByTarget(targetType, targetId));
    }

    @GetMapping("/module/{module}")
    public Result<List<AuditLog>> getByModule(@PathVariable String module) {
        return Result.success(auditLogService.getByModule(module));
    }

    @GetMapping("/operator/{operatorId}")
    public Result<List<AuditLog>> getByOperator(@PathVariable String operatorId) {
        return Result.success(auditLogService.getByOperator(operatorId));
    }
}
