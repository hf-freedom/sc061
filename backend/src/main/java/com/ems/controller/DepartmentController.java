package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Department;
import com.ems.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping
    public Result<List<Department>> getAll() {
        return Result.success(departmentService.getAll());
    }

    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable String id) {
        Department dept = departmentService.getById(id);
        return dept != null ? Result.success(dept) : Result.error("部门不存在");
    }

    @PostMapping
    public Result<Department> create(@RequestBody Department department) {
        try {
            Department created = departmentService.create(department, "system", "系统管理员");
            return Result.success("创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Department> update(@PathVariable String id, @RequestBody Department department) {
        try {
            department.setId(id);
            Department updated = departmentService.update(department, "system", "系统管理员");
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        try {
            departmentService.delete(id, "system", "系统管理员");
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
