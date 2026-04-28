package com.ems.controller;

import com.ems.common.Result;
import com.ems.entity.Attendance;
import com.ems.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/employee/{employeeId}")
    public Result<List<Attendance>> getByEmployeeAndMonth(
            @PathVariable String employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        return Result.success(attendanceService.getByEmployeeAndMonth(employeeId, year, month));
    }

    @GetMapping("/month")
    public Result<List<Attendance>> getByMonth(
            @RequestParam int year,
            @RequestParam int month) {
        return Result.success(attendanceService.getByMonth(year, month));
    }

    @PostMapping("/check-in")
    public Result<Attendance> checkIn(@RequestBody Map<String, String> body) {
        try {
            String employeeId = body.get("employeeId");
            String timeStr = body.get("time");
            LocalTime time = timeStr != null ? LocalTime.parse(timeStr) : LocalTime.now();
            Attendance attendance = attendanceService.checkIn(employeeId, time, "system", "系统管理员");
            return Result.success("打卡成功", attendance);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/check-out")
    public Result<Attendance> checkOut(@RequestBody Map<String, String> body) {
        try {
            String employeeId = body.get("employeeId");
            String timeStr = body.get("time");
            LocalTime time = timeStr != null ? LocalTime.parse(timeStr) : LocalTime.now();
            Attendance attendance = attendanceService.checkOut(employeeId, time, "system", "系统管理员");
            return Result.success("打卡成功", attendance);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
