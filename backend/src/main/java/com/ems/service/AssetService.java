package com.ems.service;

import com.ems.entity.Asset;
import com.ems.entity.AuditLog;
import com.ems.entity.Employee;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssetService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private AuditLogService auditLogService;

    public List<Asset> getAll() {
        return memoryStore.getAssets().values().stream()
                .sorted(Comparator.comparing(Asset::getAssetNo))
                .collect(Collectors.toList());
    }

    public Asset getById(String id) {
        return memoryStore.getAssets().get(id);
    }

    public List<Asset> getByEmployee(String employeeId) {
        return memoryStore.getAssets().values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()))
                .sorted(Comparator.comparing(Asset::getAssignDate).reversed())
                .collect(Collectors.toList());
    }

    public List<Asset> getAvailable() {
        return memoryStore.getAssets().values().stream()
                .filter(a -> a.getStatus() == Asset.AssetStatus.AVAILABLE)
                .sorted(Comparator.comparing(Asset::getAssetNo))
                .collect(Collectors.toList());
    }

    public Asset create(Asset asset, String operatorId, String operatorName) {
        asset.setId(memoryStore.generateId());
        asset.setAssetNo(memoryStore.generateAssetNo());
        asset.setStatus(Asset.AssetStatus.AVAILABLE);
        asset.setCreateTime(LocalDateTime.now());
        asset.setUpdateTime(LocalDateTime.now());

        memoryStore.getAssets().put(asset.getId(), asset);

        auditLogService.log(
            AuditLog.Module.ASSET,
            AuditLog.Action.CREATE,
            "Asset",
            asset.getId(),
            operatorId,
            operatorName,
            null,
            asset,
            "创建资产: " + asset.getName() + " (" + asset.getAssetNo() + ")"
        );

        return asset;
    }

    public Asset update(Asset asset, String operatorId, String operatorName) {
        Asset existing = memoryStore.getAssets().get(asset.getId());
        if (existing == null) {
            throw new RuntimeException("资产不存在");
        }

        Asset oldValue = cloneAsset(existing);

        existing.setName(asset.getName());
        existing.setCategory(asset.getCategory());
        existing.setBrand(asset.getBrand());
        existing.setModel(asset.getModel());
        existing.setSpecification(asset.getSpecification());
        existing.setValue(asset.getValue());
        existing.setPurchaseDate(asset.getPurchaseDate());
        existing.setSerialNumber(asset.getSerialNumber());
        existing.setDescription(asset.getDescription());
        existing.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.ASSET,
            AuditLog.Action.UPDATE,
            "Asset",
            existing.getId(),
            operatorId,
            operatorName,
            oldValue,
            existing,
            "更新资产: " + existing.getName()
        );

        return existing;
    }

    public Asset assign(String assetId, String employeeId, LocalDate expectedReturnDate,
                         String operatorId, String operatorName) {
        Asset asset = memoryStore.getAssets().get(assetId);
        if (asset == null) {
            throw new RuntimeException("资产不存在");
        }
        if (asset.getStatus() != Asset.AssetStatus.AVAILABLE) {
            throw new RuntimeException("资产不可领用");
        }

        Employee employee = memoryStore.getEmployees().get(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        Asset oldValue = cloneAsset(asset);

        asset.setStatus(Asset.AssetStatus.ASSIGNED);
        asset.setEmployeeId(employeeId);
        asset.setAssignDate(LocalDate.now());
        asset.setExpectedReturnDate(expectedReturnDate);
        asset.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.ASSET,
            AuditLog.Action.ASSIGN,
            "Asset",
            assetId,
            operatorId,
            operatorName,
            oldValue,
            asset,
            "分配资产: " + asset.getName() + " 给员工 " + employee.getName()
        );

        return asset;
    }

    public Asset returnAsset(String assetId, String operatorId, String operatorName) {
        Asset asset = memoryStore.getAssets().get(assetId);
        if (asset == null) {
            throw new RuntimeException("资产不存在");
        }
        if (asset.getStatus() != Asset.AssetStatus.ASSIGNED) {
            throw new RuntimeException("资产未被领用");
        }

        Asset oldValue = cloneAsset(asset);
        String employeeId = asset.getEmployeeId();
        Employee employee = memoryStore.getEmployees().get(employeeId);

        asset.setStatus(Asset.AssetStatus.AVAILABLE);
        asset.setEmployeeId(null);
        asset.setActualReturnDate(LocalDate.now());
        asset.setUpdateTime(LocalDateTime.now());

        auditLogService.log(
            AuditLog.Module.ASSET,
            AuditLog.Action.REVOKE,
            "Asset",
            assetId,
            operatorId,
            operatorName,
            oldValue,
            asset,
            "归还资产: " + asset.getName() + " 从员工 " + (employee != null ? employee.getName() : employeeId)
        );

        return asset;
    }

    public boolean hasUnreturnedAssets(String employeeId) {
        return memoryStore.getAssets().values().stream()
                .anyMatch(a -> employeeId.equals(a.getEmployeeId()) && 
                        a.getStatus() == Asset.AssetStatus.ASSIGNED);
    }

    public void delete(String id, String operatorId, String operatorName) {
        Asset asset = memoryStore.getAssets().get(id);
        if (asset == null) {
            throw new RuntimeException("资产不存在");
        }
        if (asset.getStatus() == Asset.AssetStatus.ASSIGNED) {
            throw new RuntimeException("资产已被领用，无法删除");
        }

        memoryStore.getAssets().remove(id);

        auditLogService.log(
            AuditLog.Module.ASSET,
            AuditLog.Action.DELETE,
            "Asset",
            id,
            operatorId,
            operatorName,
            asset,
            null,
            "删除资产: " + asset.getName()
        );
    }

    private Asset cloneAsset(Asset a) {
        Asset clone = new Asset();
        clone.setId(a.getId());
        clone.setAssetNo(a.getAssetNo());
        clone.setName(a.getName());
        clone.setCategory(a.getCategory());
        clone.setBrand(a.getBrand());
        clone.setModel(a.getModel());
        clone.setStatus(a.getStatus());
        clone.setEmployeeId(a.getEmployeeId());
        clone.setAssignDate(a.getAssignDate());
        clone.setExpectedReturnDate(a.getExpectedReturnDate());
        return clone;
    }
}
