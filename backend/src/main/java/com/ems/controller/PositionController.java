package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Position;
import com.ems.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    @Autowired
    private PositionService positionService;

    @GetMapping
    public Result<List<Position>> getAll() {
        return Result.success(positionService.getAll());
    }

    @GetMapping("/department/{departmentId}")
    public Result<List<Position>> getByDepartment(@PathVariable String departmentId) {
        return Result.success(positionService.getByDepartment(departmentId));
    }

    @GetMapping("/{id}")
    public Result<Position> getById(@PathVariable String id) {
        Position position = positionService.getById(id);
        return position != null ? Result.success(position) : Result.error("岗位不存在");
    }

    @PostMapping
    public Result<Position> create(@RequestBody Position position) {
        try {
            Position created = positionService.create(position, "system", "系统管理员");
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Position> update(@PathVariable String id, @RequestBody Position position) {
        try {
            position.setId(id);
            Position updated = positionService.update(position, "system", "系统管理员");
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        try {
            positionService.delete(id, "system", "系统管理员");
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
