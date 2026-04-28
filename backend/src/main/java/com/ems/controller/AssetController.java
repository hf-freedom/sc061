package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Asset;
import com.ems.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    @Autowired
    private AssetService assetService;

    @GetMapping
    public Result<List<Asset>> getAll() {
        return Result.success(assetService.getAll());
    }

    @GetMapping("/available")
    public Result<List<Asset>> getAvailable() {
        return Result.success(assetService.getAvailable());
    }

    @GetMapping("/{id}")
    public Result<Asset> getById(@PathVariable String id) {
        Asset asset = assetService.getById(id);
        return asset != null ? Result.success(asset) : Result.error("资产不存在");
    }

    @GetMapping("/employee/{employeeId}")
    public Result<List<Asset>> getByEmployee(@PathVariable String employeeId) {
        return Result.success(assetService.getByEmployee(employeeId));
    }

    @PostMapping
    public Result<Asset> create(@RequestBody Asset asset) {
        try {
            Asset created = assetService.create(asset, "system", "系统管理员");
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Asset> update(@PathVariable String id, @RequestBody Asset asset) {
        try {
            asset.setId(id);
            Asset updated = assetService.update(asset, "system", "系统管理员");
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/assign")
    public Result<Asset> assign(@PathVariable String id, @RequestBody Map<String, Object> body) {
        try {
            String employeeId = (String) body.get("employeeId");
            String expectedReturnDateStr = (String) body.get("expectedReturnDate");
            LocalDate expectedReturnDate = expectedReturnDateStr != null ? 
                    LocalDate.parse(expectedReturnDateStr) : null;
            Asset updated = assetService.assign(id, employeeId, expectedReturnDate, "system", "系统管理员");
            return Result.success("分配成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/return")
    public Result<Asset> returnAsset(@PathVariable String id) {
        try {
            Asset updated = assetService.returnAsset(id, "system", "系统管理员");
            return Result.success("归还成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        try {
            assetService.delete(id, "system", "系统管理员");
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
