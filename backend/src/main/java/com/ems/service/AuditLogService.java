package com.ems.service;

import com.alibaba.fastjson.JSON;
import com.ems.entity.AuditLog;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogService {

    @Autowired
    private MemoryStore memoryStore;

    public void log(AuditLog.Module module, AuditLog.Action action, 
                    String targetType, String targetId, 
                    String operatorId, String operatorName,
                    Object oldValue, Object newValue, 
                    String description) {
        
        AuditLog log = new AuditLog();
        log.setId(memoryStore.generateId());
        log.setModule(module.name());
        log.setAction(action.name());
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setOldValue(oldValue != null ? JSON.toJSONString(oldValue) : null);
        log.setNewValue(newValue != null ? JSON.toJSONString(newValue) : null);
        log.setDescription(description);
        log.setCreateTime(LocalDateTime.now());
        
        memoryStore.getAuditLogs().put(log.getId(), log);
    }

    public List<AuditLog> getAll() {
        return memoryStore.getAuditLogs().values().stream()
                .sorted(Comparator.comparing(AuditLog::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public List<AuditLog> getByTarget(String targetType, String targetId) {
        return memoryStore.getAuditLogs().values().stream()
                .filter(log -> targetType.equals(log.getTargetType()) && targetId.equals(log.getTargetId()))
                .sorted(Comparator.comparing(AuditLog::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public List<AuditLog> getByModule(String module) {
        return memoryStore.getAuditLogs().values().stream()
                .filter(log -> module.equals(log.getModule()))
                .sorted(Comparator.comparing(AuditLog::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public List<AuditLog> getByOperator(String operatorId) {
        return memoryStore.getAuditLogs().values().stream()
                .filter(log -> operatorId.equals(log.getOperatorId()))
                .sorted(Comparator.comparing(AuditLog::getCreateTime).reversed())
                .collect(Collectors.toList());
    }
}
